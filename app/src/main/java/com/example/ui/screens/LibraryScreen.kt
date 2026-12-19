package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalizedStrings
import com.example.data.model.JurisdictionEntry
import com.example.data.model.LegalDocument
import com.example.ui.components.LegalDocumentCard
import com.example.ui.components.SampleDataBadge
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.LibraryTabFilter
import com.example.ui.viewmodel.LibraryUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    language: AppLanguage,
    strings: LocalizedStrings,
    bookmarksState: CloudUiState<Set<String>>,
    onSelectTab: (LibraryTabFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectStateOrUt: (String?) -> Unit,
    onSelectHighCourt: (String?) -> Unit,
    onSelectOtherCourt: (String?) -> Unit,
    onOpenDocument: (LegalDocument) -> Unit,
    onOpenPdf: (LegalDocument) -> Unit,
    onToggleBookmark: (LegalDocument) -> Unit,
    onAskAiAbout: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bookmarkedIds = (bookmarksState as? CloudUiState.Success)?.data ?: emptySet()
    val visibleDocuments = if (state.selectedTab == LibraryTabFilter.SAVED) {
        state.documents.filter { it.id in bookmarkedIds }
    } else {
        state.documents
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
        ) {
            // Search & Filter Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            if (onBack != null) {
                                IconButton(onClick = onBack, modifier = Modifier.testTag("library_back_button")) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = strings.libraryTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        SampleDataBadge(label = strings.sampleDataBadge)
                    }

                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = strings.searchPlaceholder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            LibraryTabFilter.ALL to "All",
                            LibraryTabFilter.CONSTITUTION to strings.constitutionTitle,
                            LibraryTabFilter.CENTRAL_LAWS to strings.centralLawsTitle,
                            LibraryTabFilter.STATE_LAWS to strings.stateLawsTitle,
                            LibraryTabFilter.SUPREME_COURT to strings.supremeCourtTitle,
                            LibraryTabFilter.HIGH_COURTS to strings.highCourtsTitle,
                            LibraryTabFilter.OTHER_COURTS to strings.otherCourtsTitle,
                            LibraryTabFilter.STOTRAS to strings.stotrasCategoryTitle,
                            LibraryTabFilter.SAVED to strings.navSaved
                        )
                        tabs.forEach { (tab, label) ->
                            FilterChip(
                                selected = state.selectedTab == tab,
                                onClick = { onSelectTab(tab) },
                                label = { Text(label, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("library_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Honest Sample Coverage Notice
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.sampleCoverageNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // State & Union Territory Directory (All 28 States + 8 UTs)
                if (state.selectedTab == LibraryTabFilter.STATE_LAWS) {
                    item {
                        JurisdictionDirectorySection(
                            title = strings.allStatesAndUtsLabel,
                            entries = state.statesAndUts,
                            selectedId = state.selectedStateOrUtId,
                            language = language,
                            icon = Icons.Default.Map,
                            onSelect = onSelectStateOrUt,
                            onAskAiAbout = { entry ->
                                val name = localizedJurisdictionName(entry, language)
                                onAskAiAbout("Give an informational overview of major citizen-relevant laws and portals in $name, India.")
                            }
                        )
                    }
                }

                // All 25 High Courts Directory
                if (state.selectedTab == LibraryTabFilter.HIGH_COURTS) {
                    item {
                        JurisdictionDirectorySection(
                            title = strings.allHighCourtsLabel,
                            entries = state.highCourts,
                            selectedId = state.selectedHighCourtId,
                            language = language,
                            icon = Icons.Default.Domain,
                            onSelect = onSelectHighCourt,
                            onAskAiAbout = { entry ->
                                val name = localizedJurisdictionName(entry, language)
                                onAskAiAbout("Explain the territorial jurisdiction and writ powers of the $name under Articles 226 and 227.")
                            }
                        )
                    }
                }

                // Other Courts & Tribunals Directory
                if (state.selectedTab == LibraryTabFilter.OTHER_COURTS) {
                    item {
                        JurisdictionDirectorySection(
                            title = strings.otherCourtsTitle,
                            entries = state.otherCourts,
                            selectedId = state.selectedOtherCourtId,
                            language = language,
                            icon = Icons.Default.Gavel,
                            onSelect = onSelectOtherCourt,
                            onAskAiAbout = { entry ->
                                val name = localizedJurisdictionName(entry, language)
                                onAskAiAbout("Explain the role and citizen filing process for $name in India.")
                            }
                        )
                    }
                }

                if (state.selectedTab == LibraryTabFilter.SAVED && bookmarksState is CloudUiState.Loading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (state.selectedTab == LibraryTabFilter.SAVED && bookmarksState is CloudUiState.Error) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = bookmarksState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                if (visibleDocuments.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.LibraryBooks,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = strings.emptyResultsTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = strings.emptyResultsSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(visibleDocuments, key = { it.id }) { doc ->
                        LegalDocumentCard(
                            document = doc,
                            language = language,
                            strings = strings,
                            isBookmarked = doc.id in bookmarkedIds,
                            onOpenDocument = { onOpenDocument(doc) },
                            onOpenPdf = { onOpenPdf(doc) },
                            onToggleBookmark = { onToggleBookmark(doc) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JurisdictionDirectorySection(
    title: String,
    entries: List<JurisdictionEntry>,
    selectedId: String?,
    language: AppLanguage,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onSelect: (String?) -> Unit,
    onAskAiAbout: (JurisdictionEntry) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "$title (${entries.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
                val isSelected = entry.id == selectedId
                val name = localizedJurisdictionName(entry, language)
                Card(
                    onClick = { onSelect(entry.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.width(210.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.capitalOrSeat,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.tertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.coverageNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        val selectedEntry = entries.firstOrNull { it.id == selectedId }
        if (selectedEntry != null) {
            val selectedName = localizedJurisdictionName(selectedEntry, language)
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedEntry.capitalOrSeat} • ${selectedEntry.coverageNote}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(onClick = { onAskAiAbout(selectedEntry) }) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ask AI")
                    }
                }
            }
        }
    }
}

private fun localizedJurisdictionName(entry: JurisdictionEntry, language: AppLanguage): String =
    when (language) {
        AppLanguage.ENGLISH -> entry.nameEn
        AppLanguage.HINDI -> entry.nameHi
        AppLanguage.GUJARATI -> entry.nameGu
    }
