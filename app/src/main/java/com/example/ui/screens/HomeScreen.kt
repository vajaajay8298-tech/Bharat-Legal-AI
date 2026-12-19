package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalizedStrings
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.SampleDataBadge
import com.example.ui.viewmodel.LibraryTabFilter

private data class CategoryGridCardItem(
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun CategoriesGridScreen(
    strings: LocalizedStrings,
    onAskAiPrompt: (String) -> Unit,
    onOpenLibraryTab: (LibraryTabFilter) -> Unit,
    onOpenAmendments: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modules = listOf(
        CategoryGridCardItem(
            title = strings.constitutionTitle,
            subtitle = strings.constitutionDesc,
            badgeText = "Sample • Art. 14–32",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            testTag = "module_constitution",
            onClick = { onOpenLibraryTab(LibraryTabFilter.CONSTITUTION) }
        ),
        CategoryGridCardItem(
            title = strings.centralLawsTitle,
            subtitle = strings.centralLawsDesc,
            badgeText = "Sample • Central",
            icon = Icons.Default.AccountBalance,
            testTag = "module_central_laws",
            onClick = { onOpenLibraryTab(LibraryTabFilter.CENTRAL_LAWS) }
        ),
        CategoryGridCardItem(
            title = strings.stateLawsTitle,
            subtitle = strings.stateLawsDesc,
            badgeText = "28 States • 8 UTs",
            icon = Icons.Default.Map,
            testTag = "module_state_laws",
            onClick = { onOpenLibraryTab(LibraryTabFilter.STATE_LAWS) }
        ),
        CategoryGridCardItem(
            title = strings.supremeCourtTitle,
            subtitle = strings.supremeCourtDesc,
            badgeText = "Sample Orders",
            icon = Icons.Default.Balance,
            testTag = "module_supreme_court",
            onClick = { onOpenLibraryTab(LibraryTabFilter.SUPREME_COURT) }
        ),
        CategoryGridCardItem(
            title = strings.highCourtsTitle,
            subtitle = strings.highCourtsDesc,
            badgeText = "All 25 HCs",
            icon = Icons.Default.Domain,
            testTag = "module_high_courts",
            onClick = { onOpenLibraryTab(LibraryTabFilter.HIGH_COURTS) }
        ),
        CategoryGridCardItem(
            title = strings.otherCourtsTitle,
            subtitle = strings.otherCourtsDesc,
            badgeText = "Tribunals",
            icon = Icons.Default.Gavel,
            testTag = "module_other_courts",
            onClick = { onOpenLibraryTab(LibraryTabFilter.OTHER_COURTS) }
        ),
        CategoryGridCardItem(
            title = strings.amendmentsTitle,
            subtitle = strings.amendmentsDesc,
            badgeText = "Tracker",
            icon = Icons.Default.HistoryEdu,
            testTag = "module_amendments",
            onClick = onOpenAmendments
        ),
        CategoryGridCardItem(
            title = strings.libraryTitle,
            subtitle = strings.libraryDesc,
            badgeText = "PDF & Search",
            icon = Icons.AutoMirrored.Filled.LibraryBooks,
            testTag = "module_library",
            onClick = { onOpenLibraryTab(LibraryTabFilter.ALL) }
        )
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val horizontalPad = if (maxWidth >= 600.dp) 24.dp else 16.dp
        val rows = modules.chunked(2)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = horizontalPad,
                end = horizontalPad,
                top = 18.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Suggestion Pill ("અનુચ્છેદ 32 બંધારણીય ઉપાયોનો અધિકાર સમજાવો")
            item {
                Surface(
                    onClick = { onAskAiPrompt(strings.topGridSuggestionPrompt) },
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grid_top_suggestion_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.topGridSuggestionPrompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Section Header: "કાનૂની જ્ઞાન વિભાગો" + badge "નમૂના ડેટા"
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.quickModulesTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    SampleDataBadge(label = strings.sampleDataBadge)
                }
            }

            // Neat 2-column grid of all 8 legal sections
            items(rows.size) { rowIndex ->
                val rowItems = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { card ->
                        CategoryGridCard(
                            item = card,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Subtle Disclaimer Banner & Honest Sample Coverage Notice
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    DisclaimerBanner(
                        shortText = strings.disclaimerShort,
                        onReadFullDisclaimer = onOpenDisclaimer
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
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
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    item: CategoryGridCardItem,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = item.onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .testTag(item.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = item.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
