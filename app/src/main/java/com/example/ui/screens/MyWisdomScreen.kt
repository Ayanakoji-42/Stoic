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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.SavedPrinciple
import com.example.ui.components.ConceptPill
import com.example.ui.components.EditorialDivider
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HairlineCard
import com.example.ui.components.LessonRowCard
import com.example.ui.components.PrincipleBlock
import com.example.ui.viewmodel.MyWisdomTab
import com.example.ui.viewmodel.StoicUiState

@Composable
fun MyWisdomScreen(
    uiState: StoicUiState,
    onSelectTab: (MyWisdomTab) -> Unit,
    onOpenLesson: (Int) -> Unit,
    onToggleSaveLesson: (Int) -> Unit,
    onToggleSavePrinciple: (Int) -> Unit,
    onDeleteThought: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("my_wisdom_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.wisdom_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.wisdom_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "tabs") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(MyWisdomTab.entries, key = { it.name }) { tab ->
                            val selected = uiState.selectedWisdomTab == tab
                            val label = when (tab) {
                                MyWisdomTab.SAVED_LESSONS -> stringResource(R.string.tab_saved_lessons)
                                MyWisdomTab.PRINCIPLES -> stringResource(R.string.tab_principles)
                                MyWisdomTab.THOUGHTS -> stringResource(R.string.tab_thoughts)
                                MyWisdomTab.REVISIT -> stringResource(R.string.tab_revisit)
                            }
                            val count = when (tab) {
                                MyWisdomTab.SAVED_LESSONS -> uiState.savedLessons.size
                                MyWisdomTab.PRINCIPLES -> uiState.savedPrinciples.size
                                MyWisdomTab.THOUGHTS -> uiState.thoughts.size
                                MyWisdomTab.REVISIT -> uiState.revisitLessons.size
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                label = {
                                    Text(
                                        text = if (count > 0) "$label ($count)" else label,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                modifier = Modifier.testTag("wisdom_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                    EditorialDivider()
                }
            }

            when (uiState.selectedWisdomTab) {
                MyWisdomTab.SAVED_LESSONS -> {
                    if (uiState.savedLessons.isEmpty()) {
                        item(key = "empty_saved") {
                            EmptyStateCard(
                                icon = Icons.Outlined.BookmarkBorder,
                                title = "No saved lessons yet",
                                message = "Bookmark any daily reflection from Today or the Library to keep it close for future study."
                            )
                        }
                    } else {
                        items(
                            items = uiState.savedLessons,
                            key = { "saved_${it.dayNumber}" }
                        ) { lesson ->
                            LessonRowCard(
                                lesson = lesson,
                                onClick = { onOpenLesson(lesson.dayNumber) },
                                onToggleSave = { onToggleSaveLesson(lesson.dayNumber) }
                            )
                        }
                    }
                }

                MyWisdomTab.PRINCIPLES -> {
                    if (uiState.savedPrinciples.isEmpty()) {
                        item(key = "empty_principles") {
                            EmptyStateCard(
                                icon = Icons.Outlined.FormatQuote,
                                title = "No saved principles yet",
                                message = "When a principle resonates, save it from the lesson view to build your personal commonplace book."
                            )
                        }
                    } else {
                        items(
                            items = uiState.savedPrinciples,
                            key = { "principle_${it.id}" }
                        ) { principle ->
                            SavedPrincipleCard(
                                principle = principle,
                                onOpenLesson = { onOpenLesson(principle.dayNumber) },
                                onRemove = { onToggleSavePrinciple(principle.dayNumber) }
                            )
                        }
                    }
                }

                MyWisdomTab.THOUGHTS -> {
                    if (uiState.thoughts.isEmpty()) {
                        item(key = "empty_thoughts") {
                            EmptyStateCard(
                                icon = Icons.Outlined.EditNote,
                                title = "Your journal is quiet",
                                message = "Write a brief personal thought on any lesson to capture how a principle applies to your life."
                            )
                        }
                    } else {
                        items(
                            items = uiState.thoughts,
                            key = { "thought_${it.id}" }
                        ) { thought ->
                            ThoughtEntryCard(
                                thought = thought,
                                onDelete = { onDeleteThought(thought.id) },
                                showLessonHeader = true,
                                modifier = Modifier.clickable { onOpenLesson(thought.dayNumber) }
                            )
                        }
                    }
                }

                MyWisdomTab.REVISIT -> {
                    if (uiState.revisitLessons.isEmpty()) {
                        item(key = "empty_revisit") {
                            EmptyStateCard(
                                icon = Icons.Outlined.Replay,
                                title = "Nothing marked to revisit",
                                message = "Flag challenging lessons to return to later when you want deeper contemplation or practice."
                            )
                        }
                    } else {
                        items(
                            items = uiState.revisitLessons,
                            key = { "revisit_${it.dayNumber}" }
                        ) { lesson ->
                            LessonRowCard(
                                lesson = lesson,
                                onClick = { onOpenLesson(lesson.dayNumber) },
                                onToggleSave = { onToggleSaveLesson(lesson.dayNumber) }
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SavedPrincipleCard(
    principle: SavedPrinciple,
    onOpenLesson: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    HairlineCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenLesson)
            .testTag("saved_principle_card_${principle.dayNumber}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Day ${principle.dayNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ConceptPill(label = principle.concept.displayName)
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_principle_button_${principle.dayNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkRemove,
                        contentDescription = "Remove saved principle",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = principle.lessonTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            PrincipleBlock(
                statement = principle.principleStatement,
                sourceReference = principle.sourceReference
            )
        }
    }
}
