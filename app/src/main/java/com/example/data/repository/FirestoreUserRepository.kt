package com.example.data.repository

import android.content.Context
import com.example.core.appcheck.safeFirebaseAuth
import com.example.core.appcheck.safeFirestore
import com.example.data.model.BookmarkRecord
import com.example.data.model.ChatMessageRecord
import com.example.data.model.ChatSessionRecord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreUserRepository(
    private val db: FirebaseFirestore? = null,
    private val auth: FirebaseAuth? = null
) {
    constructor(context: Context) : this(
        db = safeFirestore(context),
        auth = safeFirebaseAuth(context)
    )

    private fun requireDb(): FirebaseFirestore {
        return db ?: throw IllegalStateException("Cloud Firestore is not configured in this build.")
    }

    private fun requireUserId(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Cloud Firestore.")
    }

    fun observeChatSessions(userId: String): Flow<List<ChatSessionRecord>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val firestore = requireDb()
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/chat_sessions"
        emitAll(
            firestore.collection("users").document(uid).collection("chat_sessions")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatSessionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSessionMessages(userId: String, sessionId: String): Flow<List<ChatMessageRecord>> = flow {
        require(userId.isNotBlank() && sessionId.isNotBlank()) { "IDs must not be blank" }
        val firestore = requireDb()
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/chat_sessions/$sessionId/messages"
        emitAll(
            firestore.collection("users").document(uid)
                .collection("chat_sessions").document(sessionId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatMessageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createOrGetSession(
        sessionId: String,
        title: String,
        languageCode: String,
        preview: String
    ): Result<Unit> {
        var path = "users/unauthenticated/chat_sessions/$sessionId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            require(sessionId.matches(Regex("^[a-zA-Z0-9_\\-]+$")) && sessionId.length <= 128)
            val safeTitle = title.trim().ifBlank { "Legal Consultation" }.take(120)
            val safePreview = preview.trim().take(300)
            val safeLang = if (languageCode in listOf("en", "hi", "gu")) languageCode else "en"
            val docRef = firestore.collection("users").document(uid).collection("chat_sessions").document(sessionId)
            path = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "title" to safeTitle,
                    "languageCode" to safeLang,
                    "lastMessagePreview" to safePreview,
                    "messageCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun appendChatMessage(
        sessionId: String,
        messageId: String,
        role: String,
        text: String,
        languageCode: String,
        citations: List<String>
    ): Result<Unit> {
        var path = "users/unauthenticated/chat_sessions/$sessionId/messages/$messageId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            require(sessionId.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
            require(messageId.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
            val safeRole = if (role == "model") "model" else "user"
            val safeText = text.trim().take(20000).ifBlank { "..." }
            val safeLang = if (languageCode in listOf("en", "hi", "gu")) languageCode else "en"
            val safeCitations = citations.map { it.trim().take(200) }.filter { it.isNotBlank() }.take(20)

            val sessionRef = firestore.collection("users").document(uid)
                .collection("chat_sessions").document(sessionId)
            val msgRef = sessionRef.collection("messages").document(messageId)
            path = msgRef.path

            val msgPayload = mapOf(
                "role" to safeRole,
                "text" to safeText,
                "languageCode" to safeLang,
                "citations" to safeCitations,
                "createdAt" to FieldValue.serverTimestamp()
            )
            msgRef.set(msgPayload).await()

            sessionRef.update(
                mapOf(
                    "languageCode" to safeLang,
                    "lastMessagePreview" to safeText.take(280),
                    "messageCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChatSession(sessionId: String): Result<Unit> {
        var path = "users/unauthenticated/chat_sessions/$sessionId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val sessionRef = firestore.collection("users").document(uid).collection("chat_sessions").document(sessionId)
            path = sessionRef.path
            val messages = sessionRef.collection("messages").get().await()
            for (doc in messages.documents) {
                doc.reference.delete().await()
            }
            sessionRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeBookmarks(userId: String): Flow<List<BookmarkRecord>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val firestore = requireDb()
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/bookmarks"
        emitAll(
            firestore.collection("users").document(uid).collection("bookmarks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        BookmarkRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleBookmark(
        documentId: String,
        title: String,
        category: String,
        jurisdiction: String
    ): Result<Boolean> {
        var path = "users/unauthenticated/bookmarks/$documentId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            require(documentId.matches(Regex("^[a-zA-Z0-9_\\-]+$")) && documentId.length <= 128)
            val docRef = firestore.collection("users").document(uid).collection("bookmarks").document(documentId)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "documentId" to documentId,
                    "title" to title.trim().take(200).ifBlank { "Legal Document" },
                    "category" to category.trim().take(60).ifBlank { "GENERAL" },
                    "jurisdiction" to jurisdiction.trim().take(100).ifBlank { "India" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitFeedback(
        category: String,
        subject: String,
        details: String,
        relatedDocId: String?,
        languageCode: String
    ): Result<Unit> {
        var path = "users/unauthenticated/feedback"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val safeCategory = if (category in listOf("INACCURACY", "TRANSLATION", "CITATION", "BUG", "SUGGESTION")) {
                category
            } else {
                "SUGGESTION"
            }
            val safeSubject = subject.trim().take(150)
            val safeDetails = details.trim().take(2000)
            require(safeSubject.isNotBlank() && safeDetails.isNotBlank()) {
                "Subject and details cannot be empty."
            }
            val safeLang = if (languageCode in listOf("en", "hi", "gu")) languageCode else "en"
            val docRef = firestore.collection("users").document(uid).collection("feedback").document()
            path = docRef.path

            val payload = buildMap<String, Any> {
                put("category", safeCategory)
                put("subject", safeSubject)
                put("details", safeDetails)
                if (!relatedDocId.isNullOrBlank()) {
                    put("relatedDocId", relatedDocId.trim().take(128))
                }
                put("languageCode", safeLang)
                put("status", "SUBMITTED")
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
