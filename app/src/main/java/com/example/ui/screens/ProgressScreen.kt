package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ConsistencyRange
import com.example.domain.model.LearningSession
import com.example.domain.model.SessionType
import com.example.ui.components.ConsistencyLineGraph
import com.example.ui.components.EditorialDivider
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HairlineCard
import com.example.ui.components.SectionHeader
import com.example.ui.viewmodel.StoicUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    uiState: StoicUiState,
    onSelectRange: (ConsistencyRange) -> Unit,
    onOpenLesson: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.progressSummary
    val activeSeries = when (uiState.selectedRange) {
        ConsistencyRange.WEEK -> summary.weekSeries
        ConsistencyRange.MONTH -> summary.monthSeries
        ConsistencyRange.YEAR -> summary.yearSeries
    }
    val activeRangeLabel = when (uiState.selectedRange) {
        ConsistencyRange.WEEK -> stringResource(R.string.range_week)
        ConsistencyRange.MONTH -> stringResource(R.string.range_month)
        ConsistencyRange.YEAR -> stringResource(R.string.range_year)
    }
    val journeyProgress = if (summary.totalLessons > 0) {
        (summary.completedCount.toFloat() / summary.totalLessons.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("progress_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.progress_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.progress_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "metrics") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricTile(
                            label = stringResource(R.string.metric_completed),
                            value = summary.completedCount.toString(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("metric_completed_card")
                        )
                        MetricTile(
                            label = stringResource(R.string.metric_revisited),
                            value = summary.revisitedCount.toString(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("metric_revisited_card")
                        )
                        MetricTile(
                            label = stringResource(R.string.metric_thoughts),
                            value = summary.thoughtsCount.toString(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("metric_thoughts_card")
                        )
                    }

                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Annual Journey",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${summary.completedCount} / ${summary.totalLessons}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { journeyProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                        }
                    }
                }
            }

            item(key = "consistency_section") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.label_consistency),
                        overline = "REFLECTION RHYTHM"
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ConsistencyRange.entries.forEach { range ->
                            val selected = uiState.selectedRange == range
                            val label = when (range) {
                                ConsistencyRange.WEEK -> stringResource(R.string.range_week)
                                ConsistencyRange.MONTH -> stringResource(R.string.range_month)
                                ConsistencyRange.YEAR -> stringResource(R.string.range_year)
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectRange(range) },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("range_chip_${range.name.lowercase()}")
                            )
                        }
                    }

                    HairlineCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ConsistencyLineGraph(
                                points = activeSeries,
                                rangeLabel = activeRangeLabel,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item(key = "history_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorialDivider()
                    SectionHeader(
                        title = stringResource(R.string.label_history),
                        overline = "RECENT PRACTICE"
                    )
                }
            }

            if (summary.recentSessions.isEmpty()) {
                item(key = "history_empty") {
                    EmptyStateCard(
                        icon = Icons.Outlined.History,
                        title = "No practice logged yet",
                        message = "Complete, revisit, or reflect on a daily lesson and your real learning history will appear here."
                    )
                }
            } else {
                items(
                    items = summary.recentSessions,
                    key = { "session_${it.id}" }
                ) { session ->
                    HistorySessionRow(
                        session = session,
                        onClick = { onOpenLesson(session.dayNumber) }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    HairlineCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HistorySessionRow(
    session: LearningSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }
    val formattedDate = remember(session.timestampEpochMillis) {
        dateFormat.format(Date(session.timestampEpochMillis))
    }
    val (icon, actionLabel) = when (session.sessionType) {
        SessionType.COMPLETED -> Icons.Rounded.CheckCircle to "Completed"
        SessionType.REVISITED -> Icons.Rounded.Replay to "Revisited"
        SessionType.REFLECTED -> Icons.Rounded.EditNote to "Reflected"
        SessionType.AUDIO_ATTEMPTED -> Icons.Rounded.GraphicEq to "Audio checked"
        SessionType.READ -> Icons.AutoMirrored.Rounded.MenuBook to "Opened"
    }

    HairlineCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("history_session_${session.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = actionLabel,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = session.lessonTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Day ${session.dayNumber} · $actionLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
