package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.localization.AppLanguage
import com.example.core.preferences.UserPreferencesRepository
import com.example.data.model.BookmarkRecord
import com.example.data.model.LegalDocument
import com.example.data.repository.FirestoreUserRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

sealed interface FeedbackSubmitState {
    data object Idle : FeedbackSubmitState
    data object Submitting : FeedbackSubmitState
    data object Success : FeedbackSubmitState
    data class Error(val message: String) : FeedbackSubmitState
}

class MainViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val firestoreRepository: FirestoreUserRepository,
    private val currentUserId: String?
) : ViewModel() {

    val language: StateFlow<AppLanguage> = preferencesRepository.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppLanguage.GUJARATI
        )

    val disclaimerSeen: StateFlow<Boolean> = preferencesRepository.disclaimerSeenFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = true
        )

    val bookmarkedDocumentIds: StateFlow<CloudUiState<Set<String>>> =
        if (!currentUserId.isNullOrBlank()) {
            firestoreRepository.observeBookmarks(currentUserId)
                .map<List<BookmarkRecord>, CloudUiState<Set<String>>> { list ->
                    CloudUiState.Success(list.map { it.documentId }.toSet())
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing bookmarks", rootError)
                    emit(CloudUiState.Error(rootError.localizedMessage ?: "Failed to load saved bookmarks"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = CloudUiState.Loading
                )
        } else {
            preferencesRepository.guestBookmarksFlow
                .map<Set<String>, CloudUiState<Set<String>>> { CloudUiState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = CloudUiState.Loading
                )
        }

    private val _feedbackState = MutableStateFlow<FeedbackSubmitState>(FeedbackSubmitState.Idle)
    val feedbackState: StateFlow<FeedbackSubmitState> = _feedbackState.asStateFlow()

    private val _bookmarkError = MutableStateFlow<String?>(null)
    val bookmarkError: StateFlow<String?> = _bookmarkError.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun acknowledgeDisclaimer() {
        viewModelScope.launch {
            preferencesRepository.markDisclaimerSeen()
        }
    }

    fun toggleBookmark(document: LegalDocument, language: AppLanguage) {
        viewModelScope.launch {
            _bookmarkError.value = null
            if (!currentUserId.isNullOrBlank()) {
                val title = when (language) {
                    AppLanguage.ENGLISH -> document.titleEn
                    AppLanguage.HINDI -> document.titleHi
                    AppLanguage.GUJARATI -> document.titleGu
                }
                val result = firestoreRepository.toggleBookmark(
                    documentId = document.id,
                    title = title,
                    category = document.category.key,
                    jurisdiction = document.jurisdictionName
                )
                result.onFailure { err ->
                    _bookmarkError.value = err.localizedMessage ?: "Unable to update bookmark."
                }
            } else {
                preferencesRepository.toggleGuestBookmark(document.id)
            }
        }
    }

    fun submitFeedback(
        category: String,
        subject: String,
        details: String,
        relatedDocId: String?,
        language: AppLanguage
    ) {
        if (currentUserId.isNullOrBlank()) {
            _feedbackState.value = FeedbackSubmitState.Error(
                "Please sign in with Google to submit feedback reports to Cloud Firestore."
            )
            return
        }
        viewModelScope.launch {
            _feedbackState.value = FeedbackSubmitState.Submitting
            val result = firestoreRepository.submitFeedback(
                category = category,
                subject = subject,
                details = details,
                relatedDocId = relatedDocId,
                languageCode = language.code
            )
            _feedbackState.value = result.fold(
                onSuccess = { FeedbackSubmitState.Success },
                onFailure = { err ->
                    FeedbackSubmitState.Error(err.localizedMessage ?: "Failed to submit feedback.")
                }
            )
        }
    }

    fun resetFeedbackState() {
        _feedbackState.value = FeedbackSubmitState.Idle
    }

    fun clearBookmarkError() {
        _bookmarkError.value = null
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
