package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.localization.AppLanguage
import com.example.core.preferences.UserPreferencesRepository
import com.example.data.model.ChatMessageRecord
import com.example.data.model.ChatSessionRecord
import com.example.data.model.GuestChatMessage
import com.example.data.model.GuestChatSession
import com.example.data.repository.AiStreamChunk
import com.example.data.repository.FirestoreUserRepository
import com.example.data.repository.LegalAiRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val partialText: String) : AiResponseState
    data class Error(val message: String, val failedPrompt: String) : AiResponseState
}

data class UiChatSessionSummary(
    val id: String,
    val title: String,
    val preview: String,
    val languageCode: String
)

data class UiChatMessage(
    val id: String,
    val role: String,
    val text: String,
    val citations: List<String>
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(
    private val aiRepository: LegalAiRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val firestoreRepository: FirestoreUserRepository,
    private val currentUserId: String?
) : ViewModel() {

    private val _activeSessionId = MutableStateFlow(newSessionId())
    val activeSessionId: StateFlow<String> = _activeSessionId.asStateFlow()

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()

    val sessions: StateFlow<CloudUiState<List<UiChatSessionSummary>>> =
        if (!currentUserId.isNullOrBlank()) {
            firestoreRepository.observeChatSessions(currentUserId)
                .map<List<ChatSessionRecord>, CloudUiState<List<UiChatSessionSummary>>> { list ->
                    CloudUiState.Success(
                        list.map { s ->
                            UiChatSessionSummary(
                                id = s.id,
                                title = s.title,
                                preview = s.lastMessagePreview,
                                languageCode = s.languageCode
                            )
                        }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Failed observing cloud chat sessions", root)
                    emit(CloudUiState.Error(root.localizedMessage ?: "Failed to load chat history"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = CloudUiState.Loading
                )
        } else {
            preferencesRepository.guestSessionsFlow
                .map<List<GuestChatSession>, CloudUiState<List<UiChatSessionSummary>>> { list ->
                    CloudUiState.Success(
                        list.sortedByDescending { it.updatedAtMs }.map { s ->
                            UiChatSessionSummary(
                                id = s.id,
                                title = s.title,
                                preview = s.messages.lastOrNull()?.text?.take(120).orEmpty(),
                                languageCode = s.languageCode
                            )
                        }
                    )
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = CloudUiState.Loading
                )
        }

    val messages: StateFlow<List<UiChatMessage>> =
        if (!currentUserId.isNullOrBlank()) {
            _activeSessionId
                .flatMapLatest { sessionId ->
                    firestoreRepository.observeSessionMessages(currentUserId, sessionId)
                        .map { records: List<ChatMessageRecord> ->
                            records.map { m ->
                                UiChatMessage(
                                    id = m.id,
                                    role = m.role,
                                    text = m.text,
                                    citations = m.citations
                                )
                            }
                        }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            Log.w(TAG, "Error observing messages for $sessionId", firestoreError ?: error)
                            emit(emptyList())
                        }
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = emptyList()
                )
        } else {
            combine(
                _activeSessionId,
                preferencesRepository.guestSessionsFlow
            ) { sessionId, guestSessions ->
                val session = guestSessions.firstOrNull { it.id == sessionId }
                session?.messages?.map { m ->
                    UiChatMessage(
                        id = m.id,
                        role = m.role,
                        text = m.text,
                        citations = m.citations
                    )
                } ?: emptyList()
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )
        }

    // Track in-flight guest messages immediately so user sees prompt while streaming before DataStore finishes
    private val _pendingGuestMessages = MutableStateFlow<List<UiChatMessage>>(emptyList())
    val pendingGuestMessages: StateFlow<List<UiChatMessage>> = _pendingGuestMessages.asStateFlow()

    fun startNewChat() {
        _activeSessionId.value = newSessionId()
        _aiState.value = AiResponseState.Idle
        _pendingGuestMessages.value = emptyList()
    }

    fun selectSession(sessionId: String) {
        _activeSessionId.value = sessionId
        _aiState.value = AiResponseState.Idle
        _pendingGuestMessages.value = emptyList()
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            if (!currentUserId.isNullOrBlank()) {
                firestoreRepository.deleteChatSession(sessionId)
            } else {
                val current = preferencesRepository.guestSessionsFlow
                    .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
                    .value
                    .filterNot { it.id == sessionId }
                preferencesRepository.saveGuestSessions(current)
            }
            if (_activeSessionId.value == sessionId) {
                startNewChat()
            }
        }
    }

    fun sendMessage(rawPrompt: String, language: AppLanguage) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank()) return
        if (_aiState.value is AiResponseState.Loading || _aiState.value is AiResponseState.Streaming) {
            return
        }

        val sessionId = _activeSessionId.value
        val existingHistory = messages.value.map { it.role to it.text }

        viewModelScope.launch {
            _aiState.value = AiResponseState.Loading
            val userMsgId = newMessageId()

            if (!currentUserId.isNullOrBlank()) {
                val createRes = firestoreRepository.createOrGetSession(
                    sessionId = sessionId,
                    title = prompt.take(80),
                    languageCode = language.code,
                    preview = prompt
                )
                if (createRes.isFailure) {
                    val err = createRes.exceptionOrNull()
                    _aiState.value = AiResponseState.Error(
                        err?.localizedMessage ?: "Unable to create cloud chat session.",
                        prompt
                    )
                    return@launch
                }
                firestoreRepository.appendChatMessage(
                    sessionId = sessionId,
                    messageId = userMsgId,
                    role = "user",
                    text = prompt,
                    languageCode = language.code,
                    citations = emptyList()
                )
            } else {
                val guestMsg = GuestChatMessage(
                    id = userMsgId,
                    role = "user",
                    text = prompt,
                    languageCode = language.code
                )
                appendGuestMessage(sessionId, prompt.take(80), language.code, guestMsg)
            }

            try {
                var finalReply = ""
                var finalCitations = emptyList<String>()

                aiRepository.streamLegalReply(
                    userMessage = prompt,
                    historyPairs = existingHistory,
                    language = language
                ).collect { chunk ->
                    when (chunk) {
                        is AiStreamChunk.Delta -> {
                            _aiState.value = AiResponseState.Streaming(chunk.accumulatedText)
                        }
                        is AiStreamChunk.Completed -> {
                            finalReply = chunk.fullText
                            finalCitations = chunk.citations
                        }
                    }
                }

                val modelMsgId = newMessageId()
                if (!currentUserId.isNullOrBlank()) {
                    firestoreRepository.appendChatMessage(
                        sessionId = sessionId,
                        messageId = modelMsgId,
                        role = "model",
                        text = finalReply,
                        languageCode = language.code,
                        citations = finalCitations
                    )
                } else {
                    val guestReply = GuestChatMessage(
                        id = modelMsgId,
                        role = "model",
                        text = finalReply,
                        languageCode = language.code,
                        citations = finalCitations
                    )
                    appendGuestMessage(sessionId, prompt.take(80), language.code, guestReply)
                }
                _aiState.value = AiResponseState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out after fallback", e)
                _aiState.value = AiResponseState.Error(
                    "Request timed out. Please check your connection and try again.",
                    prompt
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _aiState.value = AiResponseState.Error(
                    e.localizedMessage ?: "Failed to get AI response.",
                    prompt
                )
            }
        }
    }

    private suspend fun appendGuestMessage(
        sessionId: String,
        fallbackTitle: String,
        languageCode: String,
        newMessage: GuestChatMessage
    ) {
        val currentList = currentGuestSessionsCache.toMutableList()
        val idx = currentList.indexOfFirst { it.id == sessionId }
        if (idx >= 0) {
            val existing = currentList[idx]
            currentList[idx] = existing.copy(
                languageCode = languageCode,
                updatedAtMs = System.currentTimeMillis(),
                messages = existing.messages + newMessage
            )
        } else {
            currentList.add(
                0,
                GuestChatSession(
                    id = sessionId,
                    title = fallbackTitle,
                    languageCode = languageCode,
                    updatedAtMs = System.currentTimeMillis(),
                    messages = listOf(newMessage)
                )
            )
        }
        currentGuestSessionsCache = currentList
        preferencesRepository.saveGuestSessions(currentList)
    }

    private var currentGuestSessionsCache: List<GuestChatSession> = emptyList()

    init {
        if (currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                preferencesRepository.guestSessionsFlow.collect { list ->
                    currentGuestSessionsCache = list
                }
            }
        }
    }

    private fun newSessionId(): String = "sess_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    private fun newMessageId(): String = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private companion object {
        const val TAG = "ChatViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
