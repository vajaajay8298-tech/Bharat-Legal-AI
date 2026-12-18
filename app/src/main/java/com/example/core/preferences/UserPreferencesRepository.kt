package com.example.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.localization.AppLanguage
import com.example.data.model.GuestChatMessage
import com.example.data.model.GuestChatSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bharat_legal_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val DISCLAIMER_SEEN = booleanPreferencesKey("disclaimer_seen")
        val GUEST_CHAT_SESSIONS = stringPreferencesKey("guest_chat_sessions_json")
        val GUEST_BOOKMARKS = stringPreferencesKey("guest_bookmarks_json")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE])
    }

    val disclaimerSeenFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DISCLAIMER_SEEN] ?: false
    }

    val guestSessionsFlow: Flow<List<GuestChatSession>> = context.dataStore.data.map { prefs ->
        parseSessions(prefs[Keys.GUEST_CHAT_SESSIONS])
    }

    val guestBookmarksFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        parseBookmarks(prefs[Keys.GUEST_BOOKMARKS])
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun markDisclaimerSeen() {
        context.dataStore.edit { prefs ->
            prefs[Keys.DISCLAIMER_SEEN] = true
        }
    }

    suspend fun saveGuestSessions(sessions: List<GuestChatSession>) {
        val capped = sessions.take(20)
        val array = JSONArray()
        capped.forEach { session ->
            val messagesArray = JSONArray()
            session.messages.takeLast(50).forEach { msg ->
                val citationsArray = JSONArray()
                msg.citations.forEach { citationsArray.put(it) }
                messagesArray.put(
                    JSONObject().apply {
                        put("id", msg.id)
                        put("role", msg.role)
                        put("text", msg.text)
                        put("languageCode", msg.languageCode)
                        put("citations", citationsArray)
                        put("timestampMs", msg.timestampMs)
                    }
                )
            }
            array.put(
                JSONObject().apply {
                    put("id", session.id)
                    put("title", session.title)
                    put("languageCode", session.languageCode)
                    put("updatedAtMs", session.updatedAtMs)
                    put("messages", messagesArray)
                }
            )
        }
        context.dataStore.edit { prefs ->
            prefs[Keys.GUEST_CHAT_SESSIONS] = array.toString()
        }
    }

    suspend fun toggleGuestBookmark(documentId: String) {
        context.dataStore.edit { prefs ->
            val current = parseBookmarks(prefs[Keys.GUEST_BOOKMARKS]).toMutableSet()
            if (!current.add(documentId)) {
                current.remove(documentId)
            }
            val array = JSONArray()
            current.forEach { array.put(it) }
            prefs[Keys.GUEST_BOOKMARKS] = array.toString()
        }
    }

    private fun parseSessions(raw: String?): List<GuestChatSession> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                val msgArr = obj.optJSONArray("messages") ?: JSONArray()
                val messages = (0 until msgArr.length()).map { j ->
                    val m = msgArr.getJSONObject(j)
                    val citArr = m.optJSONArray("citations") ?: JSONArray()
                    val citations = (0 until citArr.length()).map { k -> citArr.optString(k) }
                        .filter { it.isNotBlank() }
                    GuestChatMessage(
                        id = m.optString("id"),
                        role = m.optString("role", "user"),
                        text = m.optString("text"),
                        languageCode = m.optString("languageCode", "en"),
                        citations = citations,
                        timestampMs = m.optLong("timestampMs", 0L)
                    )
                }
                GuestChatSession(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    languageCode = obj.optString("languageCode", "en"),
                    updatedAtMs = obj.optLong("updatedAtMs", 0L),
                    messages = messages
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseBookmarks(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { idx ->
                array.optString(idx).takeIf { it.isNotBlank() }
            }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }
}
