package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.AmendmentRecord
import com.example.data.model.JurisdictionEntry
import com.example.data.model.LegalCategory
import com.example.data.model.LegalDocument
import com.example.data.sample.SampleLegalCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

enum class LibraryTabFilter {
    ALL,
    CONSTITUTION,
    CENTRAL_LAWS,
    STATE_LAWS,
    SUPREME_COURT,
    HIGH_COURTS,
    OTHER_COURTS,
    STOTRAS,
    SAVED
}

data class LibraryUiState(
    val selectedTab: LibraryTabFilter = LibraryTabFilter.ALL,
    val searchQuery: String = "",
    val selectedStateOrUtId: String? = null,
    val selectedHighCourtId: String? = null,
    val selectedOtherCourtId: String? = null,
    val documents: List<LegalDocument> = SampleLegalCatalog.sampleDocuments,
    val statesAndUts: List<JurisdictionEntry> = SampleLegalCatalog.statesAndUnionTerritories,
    val highCourts: List<JurisdictionEntry> = SampleLegalCatalog.highCourts,
    val otherCourts: List<JurisdictionEntry> = SampleLegalCatalog.otherCourtsAndTribunals,
    val amendments: List<AmendmentRecord> = SampleLegalCatalog.sampleAmendments
)

class LibraryViewModel : ViewModel() {

    private val _selectedTab = MutableStateFlow(LibraryTabFilter.ALL)
    val selectedTab: StateFlow<LibraryTabFilter> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStateOrUtId = MutableStateFlow<String?>(null)
    val selectedStateOrUtId: StateFlow<String?> = _selectedStateOrUtId.asStateFlow()

    private val _selectedHighCourtId = MutableStateFlow<String?>(null)
    val selectedHighCourtId: StateFlow<String?> = _selectedHighCourtId.asStateFlow()

    private val _selectedOtherCourtId = MutableStateFlow<String?>(null)
    val selectedOtherCourtId: StateFlow<String?> = _selectedOtherCourtId.asStateFlow()

    val uiState = combine(
        _selectedTab,
        _searchQuery,
        _selectedStateOrUtId,
        _selectedHighCourtId,
        _selectedOtherCourtId
    ) { tab, query, stateId, hcId, ocId ->
        val q = query.trim().lowercase()

        val filteredDocs = SampleLegalCatalog.sampleDocuments.filter { doc ->
            val matchesTab = when (tab) {
                LibraryTabFilter.ALL -> q.isNotBlank() || doc.category != LegalCategory.STOTRA
                LibraryTabFilter.SAVED -> true
                LibraryTabFilter.CONSTITUTION -> doc.category == LegalCategory.CONSTITUTION
                LibraryTabFilter.CENTRAL_LAWS -> doc.category == LegalCategory.CENTRAL_LAW
                LibraryTabFilter.STATE_LAWS -> doc.category == LegalCategory.STATE_LAW &&
                    (stateId == null || doc.jurisdictionId == stateId)
                LibraryTabFilter.SUPREME_COURT -> doc.category == LegalCategory.SUPREME_COURT
                LibraryTabFilter.HIGH_COURTS -> doc.category == LegalCategory.HIGH_COURT &&
                    (hcId == null || doc.jurisdictionId == hcId)
                LibraryTabFilter.OTHER_COURTS -> doc.category == LegalCategory.OTHER_COURT &&
                    (ocId == null || doc.jurisdictionId == ocId)
                LibraryTabFilter.STOTRAS -> doc.category == LegalCategory.STOTRA
            }
            val matchesQuery = q.isBlank() ||
                doc.titleEn.lowercase().contains(q) ||
                doc.titleHi.lowercase().contains(q) ||
                doc.titleGu.lowercase().contains(q) ||
                doc.summaryEn.lowercase().contains(q) ||
                doc.summaryHi.lowercase().contains(q) ||
                doc.summaryGu.lowercase().contains(q) ||
                doc.citation.lowercase().contains(q) ||
                doc.jurisdictionName.lowercase().contains(q) ||
                doc.tags.any { it.lowercase().contains(q) }
            matchesTab && matchesQuery
        }

        val filteredStates = SampleLegalCatalog.statesAndUnionTerritories.filter { j ->
            q.isBlank() ||
                j.nameEn.lowercase().contains(q) ||
                j.nameHi.lowercase().contains(q) ||
                j.nameGu.lowercase().contains(q) ||
                j.capitalOrSeat.lowercase().contains(q)
        }

        val filteredHighCourts = SampleLegalCatalog.highCourts.filter { j ->
            q.isBlank() ||
                j.nameEn.lowercase().contains(q) ||
                j.nameHi.lowercase().contains(q) ||
                j.nameGu.lowercase().contains(q) ||
                j.capitalOrSeat.lowercase().contains(q) ||
                j.coverageNote.lowercase().contains(q)
        }

        val filteredOtherCourts = SampleLegalCatalog.otherCourtsAndTribunals.filter { j ->
            q.isBlank() ||
                j.nameEn.lowercase().contains(q) ||
                j.nameHi.lowercase().contains(q) ||
                j.nameGu.lowercase().contains(q) ||
                j.coverageNote.lowercase().contains(q)
        }

        val filteredAmendments = SampleLegalCatalog.sampleAmendments.filter { a ->
            q.isBlank() ||
                a.titleEn.lowercase().contains(q) ||
                a.titleHi.lowercase().contains(q) ||
                a.titleGu.lowercase().contains(q) ||
                a.summaryEn.lowercase().contains(q) ||
                a.amendmentNumberOrAct.lowercase().contains(q)
        }

        LibraryUiState(
            selectedTab = tab,
            searchQuery = query,
            selectedStateOrUtId = stateId,
            selectedHighCourtId = hcId,
            selectedOtherCourtId = ocId,
            documents = filteredDocs,
            statesAndUts = filteredStates,
            highCourts = filteredHighCourts,
            otherCourts = filteredOtherCourts,
            amendments = filteredAmendments
        )
    }

    fun selectTab(tab: LibraryTabFilter) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectStateOrUt(id: String?) {
        _selectedStateOrUtId.value = if (_selectedStateOrUtId.value == id) null else id
    }

    fun selectHighCourt(id: String?) {
        _selectedHighCourtId.value = if (_selectedHighCourtId.value == id) null else id
    }

    fun selectOtherCourt(id: String?) {
        _selectedOtherCourtId.value = if (_selectedOtherCourtId.value == id) null else id
    }
}
