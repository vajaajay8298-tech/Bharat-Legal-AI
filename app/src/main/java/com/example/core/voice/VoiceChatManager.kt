package com.example.core.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.core.localization.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class VoiceLocale(
    val languageTag: String,
    val shortLabel: String,
    val displayLabel: String
) {
    ENGLISH_IN("en-IN", "EN-IN", "English (India)"),
    GUJARATI_IN("gu-IN", "ગુ-IN", "ગુજરાતી (Gujarati)");

    fun toLocale(): Locale = Locale.forLanguageTag(languageTag)

    companion object {
        fun fromAppLanguage(language: AppLanguage): VoiceLocale = when (language) {
            AppLanguage.GUJARATI -> GUJARATI_IN
            AppLanguage.ENGLISH, AppLanguage.HINDI -> ENGLISH_IN
        }
    }
}

sealed interface VoiceInputState {
    data object Idle : VoiceInputState
    data class Listening(val partialText: String = "", val rmsDb: Float = 0f) : VoiceInputState
    data class Error(val errorCode: Int, val message: String) : VoiceInputState
}

data class VoiceOutputState(
    val isReady: Boolean = false,
    val speakingMessageId: String? = null,
    val warningMessage: String? = null
)

private val URL_REGEX = Regex("https?://\\S+")
private val MARKDOWN_SYMBOLS_REGEX = Regex("[*_`#~>]+")
private val GUJARATI_SCRIPT_REGEX = Regex("[\\u0A80-\\u0AFF]")
private const val TAG = "VoiceChatManager"

/**
 * Lifecycle-aware wrapper around Android's built-in SpeechRecognizer and TextToSpeech APIs.
 * Supports Gujarati (gu-IN) and English (en-IN) on-device/system engines with graceful error states.
 */
class VoiceChatManager(
    context: Context,
    private val onFinalTranscript: (String) -> Unit,
    private val onRecognitionErrorText: (Int) -> String,
    private val onTtsUnavailableText: () -> String,
    private val onTtsLanguageMissingText: (VoiceLocale) -> String
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isDestroyed = false

    private val _inputState = MutableStateFlow<VoiceInputState>(VoiceInputState.Idle)
    val inputState: StateFlow<VoiceInputState> = _inputState.asStateFlow()

    private val _outputState = MutableStateFlow(VoiceOutputState())
    val outputState: StateFlow<VoiceOutputState> = _outputState.asStateFlow()

    private val _isRecognitionAvailable = MutableStateFlow(
        runCatching { SpeechRecognizer.isRecognitionAvailable(appContext) }.getOrDefault(false)
    )
    val isRecognitionAvailable: StateFlow<Boolean> = _isRecognitionAvailable.asStateFlow()

    init {
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        runCatching {
            textToSpeech = TextToSpeech(appContext) { status ->
                mainHandler.post {
                    if (isDestroyed) return@post
                    if (status == TextToSpeech.SUCCESS) {
                        attachUtteranceListener()
                        _outputState.value = _outputState.value.copy(
                            isReady = true,
                            warningMessage = null
                        )
                    } else {
                        Log.w(TAG, "TextToSpeech init failed with status=$status")
                        _outputState.value = VoiceOutputState(
                            isReady = false,
                            speakingMessageId = null,
                            warningMessage = onTtsUnavailableText()
                        )
                    }
                }
            }
        }.onFailure { error ->
            Log.w(TAG, "Unable to instantiate TextToSpeech", error)
            _outputState.value = VoiceOutputState(
                isReady = false,
                speakingMessageId = null,
                warningMessage = onTtsUnavailableText()
            )
        }
    }

    private fun attachUtteranceListener() {
        runCatching {
            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    mainHandler.post {
                        if (!isDestroyed) {
                            _outputState.value = _outputState.value.copy(
                                speakingMessageId = utteranceId,
                                warningMessage = null
                            )
                        }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        if (!isDestroyed && _outputState.value.speakingMessageId == utteranceId) {
                            _outputState.value = _outputState.value.copy(speakingMessageId = null)
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        if (!isDestroyed) {
                            _outputState.value = _outputState.value.copy(
                                speakingMessageId = null,
                                warningMessage = onTtsUnavailableText()
                            )
                        }
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post {
                        if (!isDestroyed) {
                            _outputState.value = _outputState.value.copy(
                                speakingMessageId = null,
                                warningMessage = onTtsUnavailableText()
                            )
                        }
                    }
                }

                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    mainHandler.post {
                        if (!isDestroyed && _outputState.value.speakingMessageId == utteranceId) {
                            _outputState.value = _outputState.value.copy(speakingMessageId = null)
                        }
                    }
                }
            })
        }.onFailure { error ->
            Log.w(TAG, "Unable to attach UtteranceProgressListener", error)
        }
    }

    private fun ensureSpeechRecognizer(): SpeechRecognizer? {
        if (isDestroyed) return null
        val available = runCatching { SpeechRecognizer.isRecognitionAvailable(appContext) }.getOrDefault(false)
        if (!available) {
            _isRecognitionAvailable.value = false
            return null
        }
        _isRecognitionAvailable.value = true
        speechRecognizer?.let { return it }

        val recognizer = runCatching {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        }.onFailure { error ->
            Log.w(TAG, "Unable to create SpeechRecognizer", error)
        }.getOrNull() ?: return null

        val listenerAttached = runCatching {
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _inputState.value = VoiceInputState.Listening(partialText = "", rmsDb = 0f)
                }

                override fun onBeginningOfSpeech() {
                    if (_inputState.value !is VoiceInputState.Listening) {
                        _inputState.value = VoiceInputState.Listening()
                    }
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val current = _inputState.value
                    if (current is VoiceInputState.Listening) {
                        _inputState.value = current.copy(rmsDb = rmsdB)
                    }
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    Log.w(TAG, "SpeechRecognizer error code=$error")
                    _inputState.value = VoiceInputState.Error(
                        errorCode = error,
                        message = onRecognitionErrorText(error)
                    )
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val transcript = matches?.firstOrNull()?.trim().orEmpty()
                    _inputState.value = VoiceInputState.Idle
                    if (transcript.isNotEmpty()) {
                        onFinalTranscript(transcript)
                    } else {
                        _inputState.value = VoiceInputState.Error(
                            errorCode = SpeechRecognizer.ERROR_NO_MATCH,
                            message = onRecognitionErrorText(SpeechRecognizer.ERROR_NO_MATCH)
                        )
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (partial.isNotEmpty()) {
                        val currentRms = (_inputState.value as? VoiceInputState.Listening)?.rmsDb ?: 0f
                        _inputState.value = VoiceInputState.Listening(partialText = partial, rmsDb = currentRms)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }.isSuccess
        if (!listenerAttached) {
            runCatching { recognizer.destroy() }
            return null
        }
        speechRecognizer = recognizer
        return recognizer
    }

    fun startListening(voiceLocale: VoiceLocale) {
        mainHandler.post {
            if (isDestroyed) return@post
            // Stop TTS so microphone doesn't pick up app playback
            stopSpeaking()

            val recognizer = ensureSpeechRecognizer()
            if (recognizer == null) {
                _inputState.value = VoiceInputState.Error(
                    errorCode = SpeechRecognizer.ERROR_CLIENT,
                    message = onRecognitionErrorText(SpeechRecognizer.ERROR_CLIENT)
                )
                return@post
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLocale.languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceLocale.languageTag)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            }

            runCatching {
                recognizer.cancel()
                _inputState.value = VoiceInputState.Listening()
                recognizer.startListening(intent)
            }.onFailure { error ->
                Log.w(TAG, "Failed starting SpeechRecognizer", error)
                _inputState.value = VoiceInputState.Error(
                    errorCode = SpeechRecognizer.ERROR_CLIENT,
                    message = onRecognitionErrorText(SpeechRecognizer.ERROR_CLIENT)
                )
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            if (isDestroyed) return@post
            runCatching { speechRecognizer?.stopListening() }
            if (_inputState.value is VoiceInputState.Listening) {
                _inputState.value = VoiceInputState.Idle
            }
        }
    }

    fun clearInputError() {
        if (_inputState.value is VoiceInputState.Error) {
            _inputState.value = VoiceInputState.Idle
        }
    }

    fun clearOutputWarning() {
        _outputState.value = _outputState.value.copy(warningMessage = null)
    }

    fun speak(messageId: String, rawText: String, preferredLocale: VoiceLocale) {
        mainHandler.post {
            if (isDestroyed) return@post
            val tts = textToSpeech
            if (tts == null || !_outputState.value.isReady) {
                _outputState.value = _outputState.value.copy(
                    speakingMessageId = null,
                    warningMessage = onTtsUnavailableText()
                )
                return@post
            }

            // Toggle off if already speaking this exact message
            if (_outputState.value.speakingMessageId == messageId) {
                stopSpeaking()
                return@post
            }

            val cleanText = sanitizeForSpeech(rawText)
            if (cleanText.isBlank()) return@post

            val effectiveLocale = if (GUJARATI_SCRIPT_REGEX.containsMatchIn(cleanText)) {
                VoiceLocale.GUJARATI_IN
            } else {
                preferredLocale
            }

            runCatching {
                val langResult = tts.setLanguage(effectiveLocale.toLocale())
                val missingLanguage = langResult == TextToSpeech.LANG_MISSING_DATA ||
                    langResult == TextToSpeech.LANG_NOT_SUPPORTED
                if (missingLanguage) {
                    _outputState.value = _outputState.value.copy(
                        warningMessage = onTtsLanguageMissingText(effectiveLocale)
                    )
                    // If Gujarati voice data is missing, do not silently garble it with English unless requested; stop cleanly.
                    if (effectiveLocale == VoiceLocale.GUJARATI_IN) {
                        return@post
                    }
                    // For en-IN fallback to standard English if available
                    val fallbackRes = tts.setLanguage(Locale.ENGLISH)
                    if (fallbackRes == TextToSpeech.LANG_MISSING_DATA ||
                        fallbackRes == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        return@post
                    }
                } else {
                    _outputState.value = _outputState.value.copy(warningMessage = null)
                }

                tts.setSpeechRate(0.95f)
                val maxChunk = TextToSpeech.getMaxSpeechInputLength().coerceAtLeast(3500)
                val speechText = if (cleanText.length > maxChunk) cleanText.take(maxChunk) else cleanText
                val speakResult = tts.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, messageId)
                if (speakResult == TextToSpeech.ERROR) {
                    _outputState.value = _outputState.value.copy(
                        speakingMessageId = null,
                        warningMessage = onTtsUnavailableText()
                    )
                }
            }.onFailure { error ->
                Log.w(TAG, "TextToSpeech speak failed", error)
                _outputState.value = _outputState.value.copy(
                    speakingMessageId = null,
                    warningMessage = onTtsUnavailableText()
                )
            }
        }
    }

    fun stopSpeaking() {
        mainHandler.post {
            runCatching { textToSpeech?.stop() }
            if (_outputState.value.speakingMessageId != null) {
                _outputState.value = _outputState.value.copy(speakingMessageId = null)
            }
        }
    }

    private fun sanitizeForSpeech(text: String): String {
        return text
            .replace(URL_REGEX, "")
            .replace(MARKDOWN_SYMBOLS_REGEX, "")
            .replace("•", ". ")
            .replace(Regex("\\n+"), ". ")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }

    fun destroy() {
        isDestroyed = true
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
        runCatching {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        }
        textToSpeech = null
    }
}
