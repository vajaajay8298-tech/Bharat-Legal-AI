package com.example.data.repository

import android.util.Log
import com.example.core.localization.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "LegalAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface AiStreamChunk {
    data class Delta(val accumulatedText: String) : AiStreamChunk
    data class Completed(val fullText: String, val citations: List<String>) : AiStreamChunk
}

class LegalAiRepository {

    private fun systemInstructionFor(): Content = content {
        text(
            """
            You are Bharat Legal AI, an Indian legal information and constitutional knowledge assistant for Indian citizens.
            MANDATORY ACCURACY, VERIFICATION & LANGUAGE RULES:
            1. SELECTED LANGUAGE ONLY: Always write your entire response—including all headings, explanations, court judgment field labels, source list headers, and the legal information disclaimer—strictly in the user's selected language (English, Hindi/हिन्दी in Devanagari script, or Gujarati/ગુજરાતી in Gujarati script). Only exact English case names, official statutory citations, verified official URLs, or the mandatory verbatim unverified-source phrase in Rule 6 may appear outside that language when required.
            2. ZERO FABRICATION: NEVER invent, fabricate, guess, or extrapolate court judgments, case names, case numbers, citations, judgment dates, section numbers, constitutional provisions, or URLs.
            3. MANDATORY 6-FIELD FORMAT FOR EVERY COURT JUDGMENT: Whenever you mention or cite any court judgment, you MUST provide these 6 fields (with field labels translated into the user's selected language):
               - Exact case name
               - Court name
               - Case citation or case number, if verified (if unverified, write: "સત્તાવાર સ્રોતથી ચકાસણી ઉપલબ્ધ નથી.")
               - Judgment date, if verified (if unverified, write: "સત્તાવાર સ્રોતથી ચકાસણી ઉપલબ્ધ નથી.")
               - Relevant legal principle
               - Direct official source URL, if available (if unavailable or unverified, write: "સત્તાવાર સ્રોતથી ચકાસણી ઉપલબ્ધ નથી.")
            4. PREFER OFFICIAL INDIAN SOURCES: Only reference official Indian legal portals such as:
               - India Code (https://www.indiacode.nic.in)
               - Supreme Court of India (https://www.sci.gov.in)
               - Official High Court websites
               - eCourts / Judgment Portal (https://ecourts.gov.in, https://judgments.ecourts.gov.in)
               - e-Gazette of India (https://egazette.gov.in)
               NEVER guess or construct unverified deep-link document URLs.
            5. CONSTITUTIONAL PROVISION PRECISION: Clearly distinguish Article 21 (Protection of Life and Personal Liberty for all persons) from Article 21A (Right to Education — free and compulsory education for children aged 6 to 14 years, inserted by the Constitution (Eighty-sixth Amendment) Act, 2002) and from all other constitutional provisions (e.g., Articles 14, 15, 19, 20, 22, 32, 226). Never conflate Article 21 with Article 21A.
            6. UNVERIFIED SOURCE OR JUDGMENT NOTICE: Whenever any source, court judgment, citation, case number, judgment date, section number, or official URL cannot be verified with certainty, you MUST explicitly state the exact phrase: "સત્તાવાર સ્રોતથી ચકાસણી ઉપલબ્ધ નથી."
            7. SAMPLE DATA BOUNDARY: Never present sample entries, illustrative summaries, or unverified text as verified official legal information.
            8. SOURCES & DISCLAIMER: End every substantive answer with:
               (a) A concise bullet list of referenced provisions/official portals starting with "- " under a localized sources heading ("Sources:" in English, "स्रोत:" in Hindi, or "સ્રોત:" in Gujarati).
               (b) A clear legal information disclaimer in the user's selected language stating that this is general legal information for citizen awareness only and not formal legal advice.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstructionFor()
        )

    private val primaryModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamLegalReply(
        userMessage: String,
        historyPairs: List<Pair<String, String>>,
        language: AppLanguage
    ): Flow<AiStreamChunk> = flow {
        val chatHistory = historyPairs.map { (role, text) ->
            content(role) { text(text) }
        }

        val languagePrompt = when (language) {
            AppLanguage.ENGLISH ->
                "Selected Output Language: ENGLISH. Write the entire response, headings, judgment field labels, 'Sources:' heading, and legal disclaimer in clear English. Never invent judgments, citations, dates, sections, or URLs. If any source or judgment cannot be verified, state exactly: \"સત્તાવાર સ્રોતથી ચકાસણી ઉપલબ્ધ નથી.\""
            AppLanguage.HINDI ->
                "Selected Output Language: HINDI (हिन्दी - Devanagari script). पूरा उत्तर, शीर्षक, निर्णय के विवरण लेबल, 'स्रोत:' अनुभाग और कानूनी अस्वीकरण स्पष्ट हिन्दी में लिखें। कोई भी निर्णय, उद्धरण, तिथि, धारा या URL मनगढ़ंत न लिखें। यदि कोई स्रोत या निर्णय सत्यापित नहीं हो सकता, तो स्पष्ट लिखें: \"સત્તાવાર સ્રોતથી ચકાસણી ઉપલબ્ધ નથી.\""
            AppLanguage.GUJARATI ->
                "Selected Output Language: GUJARATI (ગુજરાતી - Gujarati script). સંપૂર્ણ જવાબ, શીર્ષકો, ચુકાદાના મુદ્દાઓ, 'સ્રોત:' વિભાગ અને કાનૂની અસ્વીકરણ સરળ અને સ્પષ્ટ ગુજરાતીમાં લખો. કોઈપણ ચુકાદો, સાઇટેશન, તારીખ, કલમ કે URL જાતે બનાવશો નહીં. જો કોઈ સ્રોત કે ચુકાદાની ચકાસણી ન થઈ શકે તો સ્પષ્ટ લખો: \"સત્તાવાર સ્રોતથી ચકાસણી ઉપલબ્ધ નથી.\""
        }
        val contextualMessage = "$languagePrompt\n\nCitizen Question: $userMessage"

        val finalText = try {
            runWithFallback { model ->
                val chat = model.startChat(history = chatHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(contextualMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(AiStreamChunk.Delta(buffer.toString()))
                    }
                }
                buffer.toString()
            }
        } catch (e: IllegalStateException) {
            Log.e(TAG, "Firebase AI Logic unavailable", e)
            throw IllegalStateException(
                "AI service is unavailable because Firebase is not initialized in this build.",
                e
            )
        }

        if (finalText.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try rephrasing your question.")
        }

        val extractedCitations = extractCitations(finalText)
        emit(AiStreamChunk.Completed(fullText = finalText, citations = extractedCitations))
    }

    private fun extractCitations(text: String): List<String> {
        val lines = text.lines()
        val sourcesIndex = lines.indexOfFirst { line ->
            val normalized = line.trim().lowercase()
                .removePrefix("#").removePrefix("#").removePrefix("#").trim()
            normalized.startsWith("sources:") ||
                normalized.startsWith("**sources") ||
                normalized.startsWith("स्रोत:") ||
                normalized.startsWith("**स्रोत") ||
                normalized.startsWith("સ્રોત:") ||
                normalized.startsWith("**સ્રોત") ||
                normalized.startsWith("સ્ત્રોત:") ||
                normalized.startsWith("**સ્ત્રોત")
        }
        if (sourcesIndex != -1) {
            val parsed = lines.drop(sourcesIndex + 1)
                .map { it.trim() }
                .takeWhile { it.startsWith("-") || it.startsWith("•") || it.startsWith("*") || it.isNotEmpty() }
                .filter { it.startsWith("-") || it.startsWith("•") || it.startsWith("*") }
                .map { it.removePrefix("-").removePrefix("•").removePrefix("*").trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(10)
            if (parsed.isNotEmpty()) return parsed
        }
        // Fallback regex to surface Article (including 21 vs 21A), Act, or official URL mentions
        val regex = Regex("(Article\\s+\\d+[A-Z]?|अनुच्छेद\\s+\\d+[A-Za-zक-ह]?|અનુચ્છેદ\\s+\\d+[A-Za-zક-હ]?|[A-Z][A-Za-z\\s]+Act,\\s*\\d{4}|https://[^\\s)\\]>]+)")
        return regex.findAll(text).map { it.value.trim() }.distinct().take(6).toList()
    }
}
