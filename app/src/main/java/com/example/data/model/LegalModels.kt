package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class LegalCategory(val key: String) {
    CONSTITUTION("CONSTITUTION"),
    CENTRAL_LAW("CENTRAL_LAW"),
    STATE_LAW("STATE_LAW"),
    SUPREME_COURT("SUPREME_COURT"),
    HIGH_COURT("HIGH_COURT"),
    OTHER_COURT("OTHER_COURT"),
    AMENDMENT("AMENDMENT"),
    STOTRA("STOTRA")
}

enum class JurisdictionType {
    UNION,
    STATE,
    UNION_TERRITORY,
    SUPREME_COURT,
    HIGH_COURT,
    OTHER_COURT
}

data class JurisdictionEntry(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameGu: String,
    val type: JurisdictionType,
    val capitalOrSeat: String,
    val coverageNote: String,
    val isSampleCatalogOnly: Boolean = true
)

data class LegalDocument(
    val id: String,
    val category: LegalCategory,
    val jurisdictionId: String,
    val jurisdictionName: String,
    val titleEn: String,
    val titleHi: String,
    val titleGu: String,
    val citation: String,
    val effectiveOrJudgmentDate: String,
    val summaryEn: String,
    val summaryHi: String,
    val summaryGu: String,
    val fullTextEn: String,
    val fullTextHi: String,
    val fullTextGu: String,
    val tags: List<String>,
    val isSampleData: Boolean = true
)

data class AmendmentRecord(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val titleGu: String,
    val amendmentNumberOrAct: String,
    val effectiveDate: String,
    val status: String,
    val summaryEn: String,
    val summaryHi: String,
    val summaryGu: String,
    val impactedProvisions: List<String>,
    val linkedDocumentId: String? = null,
    val isSampleData: Boolean = true
)

data class GuestChatMessage(
    val id: String,
    val role: String,
    val text: String,
    val languageCode: String,
    val citations: List<String> = emptyList(),
    val timestampMs: Long = System.currentTimeMillis()
)

data class GuestChatSession(
    val id: String,
    val title: String,
    val languageCode: String,
    val updatedAtMs: Long = System.currentTimeMillis(),
    val messages: List<GuestChatMessage> = emptyList()
)

// --- Firestore Models (Strictly aligned with firestore.rules & firebase-blueprint.json) ---

@Keep
@IgnoreExtraProperties
data class ChatSessionRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val languageCode: String = "en",
    val lastMessagePreview: String = "",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageRecord(
    @DocumentId val id: String = "",
    val role: String = "user",
    val text: String = "",
    val languageCode: String = "en",
    val citations: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkRecord(
    @DocumentId val id: String = "",
    val documentId: String = "",
    val title: String = "",
    val category: String = "",
    val jurisdiction: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class FeedbackCategory(val key: String, val labelEn: String, val labelHi: String, val labelGu: String) {
    INACCURACY("INACCURACY", "Legal Inaccuracy", "कानूनी त्रुटि", "કાનૂની ભૂલ"),
    TRANSLATION("TRANSLATION", "Translation Issue", "अनुवाद सुधार", "ભાષાંતર સુધારો"),
    CITATION("CITATION", "Citation Missing/Wrong", "संदर्भ त्रुटि", "સંદર્ભ ભૂલ"),
    BUG("BUG", "App Bug", "ऐप बग", "એપ બગ"),
    SUGGESTION("SUGGESTION", "Feature / Law Request", "सुझाव / अनुरोध", "સૂચન / વિનંતી")
}

@Keep
@IgnoreExtraProperties
data class FeedbackReportRecord(
    @DocumentId val id: String = "",
    val category: String = FeedbackCategory.SUGGESTION.key,
    val subject: String = "",
    val details: String = "",
    val relatedDocId: String? = null,
    val languageCode: String = "en",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null
)
