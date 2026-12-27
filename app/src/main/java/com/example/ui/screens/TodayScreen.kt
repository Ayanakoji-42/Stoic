package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.domain.model.ContentStatus
import com.example.domain.model.Lesson
import com.example.domain.model.PersonalThought
import com.example.ui.components.ConceptPill
import com.example.ui.components.EditorialDivider
import com.example.ui.components.HairlineCard
import com.example.ui.components.PrincipleBlock
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.viewmodel.StoicUiState

@Composable
fun TodayScreen(
    uiState: StoicUiState,
    onListenLesson: (Lesson) -> Unit,
    onToggleSave: (Int) -> Unit,
    onToggleComplete: (Int) -> Unit,
    onToggleRevisit: (Int) -> Unit,
    onToggleSavePrinciple: (Int) -> Unit,
    onThoughtDraftChange: (String) -> Unit,
    onSubmitThought: (Int) -> Unit,
    onDeleteThought: (Long) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val lesson = uiState.todayLesson
    if (uiState.isLoading || lesson == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.dp
            )
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = uiState.greetingText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            LessonReadingContent(
                lesson = lesson,
                thoughts = uiState.todayThoughts,
                thoughtDraft = uiState.thoughtDraft,
                audioState = uiState.audioState,
                onListenClick = { onListenLesson(lesson) },
                onToggleSave = { onToggleSave(lesson.dayNumber) },
                onToggleComplete = { onToggleComplete(lesson.dayNumber) },
                onToggleRevisit = { onToggleRevisit(lesson.dayNumber) },
                onToggleSavePrinciple = { onToggleSavePrinciple(lesson.dayNumber) },
                onThoughtDraftChange = onThoughtDraftChange,
                onSubmitThought = { onSubmitThought(lesson.dayNumber) },
                onDeleteThought = onDeleteThought,
                tagPrefix = "today"
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonReadingContent(
    lesson: Lesson,
    thoughts: List<PersonalThought>,
    thoughtDraft: String,
    audioState: AudioPlaybackState,
    onListenClick: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleRevisit: () -> Unit,
    onToggleSavePrinciple: () -> Unit,
    onThoughtDraftChange: (String) -> Unit,
    onSubmitThought: () -> Unit,
    onDeleteThought: (Long) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    var deeperExpanded by rememberSaveable(lesson.dayNumber) { mutableStateOf(false) }
    val isThisPlaying = audioState.activeTrack?.dayNumber == lesson.dayNumber && audioState.isPlaying

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "DAY ${lesson.dayNumber} OF 366  •  ${lesson.formattedDate.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(status = lesson.contentStatus)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = lesson.title,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConceptPill(label = lesson.discipline.displayName)
            ConceptPill(label = lesson.monthTheme)
            ConceptPill(
                label = lesson.concept.displayName,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(title = stringResource(R.string.section_the_principle))
        Spacer(modifier = Modifier.height(12.dp))
        PrincipleBlock(
            statement = lesson.principleStatement,
            sourceReference = lesson.sourceReference
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onListenClick,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_listen_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = if (isThisPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (isThisPlaying) R.string.action_pause else R.string.action_listen
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                onClick = onToggleSave,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("${tagPrefix}_save_lesson_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = if (lesson.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (lesson.isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        if (lesson.isSaved) R.string.action_saved else R.string.action_save_lesson
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        if (lesson.contentStatus == ContentStatus.INDEX_ONLY) {
            Spacer(modifier = Modifier.height(16.dp))
            HairlineCard(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                Text(
                    text = stringResource(R.string.label_index_only),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Stage 1 preserves this day's authentic calendar position, title, discipline, and classical source reference. Original reflection prose and audio narration will be authored in Stage 2.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Original Stage 1 preview prose inspired by the day's theme.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontStyle = FontStyle.Italic
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        EditorialDivider()
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = lesson.essence,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader(title = stringResource(R.string.section_life_in_practice))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lesson.lifeInPractice,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader(title = stringResource(R.string.section_stoic_response))
        Spacer(modifier = Modifier.height(8.dp))
        HairlineCard {
            Text(
                text = lesson.stoicResponse,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader(title = stringResource(R.string.section_take_it_forward))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lesson.takeItForward,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontStyle = FontStyle.Italic
        )

        Spacer(modifier = Modifier.height(24.dp))
        HairlineCard(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
        ) {
            Text(
                text = stringResource(R.string.section_reflection_question).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = lesson.actionQuestion,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (!lesson.deeperExplanation.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = { deeperExpanded = !deeperExpanded },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("${tagPrefix}_deeper_toggle")
            ) {
                Icon(
                    imageVector = if (deeperExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_read_deeper),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            AnimatedVisibility(visible = deeperExpanded) {
                HairlineCard(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = lesson.deeperExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        EditorialDivider()
        Spacer(modifier = Modifier.height(16.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onToggleComplete,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("${tagPrefix}_complete_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = if (lesson.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (lesson.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        if (lesson.isCompleted) R.string.action_completed else R.string.action_mark_complete
                    )
                )
            }

            OutlinedButton(
                onClick = onToggleRevisit,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("${tagPrefix}_revisit_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (lesson.isRevisit) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lesson.isRevisit) "Marked to revisit" else stringResource(R.string.action_mark_revisit)
                )
            }

            OutlinedButton(
                onClick = onToggleSavePrinciple,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("${tagPrefix}_save_principle_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(
                    imageVector = Icons.Outlined.FormatQuote,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (lesson.isPrincipleSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lesson.isPrincipleSaved) "Principle saved" else stringResource(R.string.action_save_principle)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        SectionHeader(title = stringResource(R.string.section_personal_thought))
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = thoughtDraft,
            onValueChange = onThoughtDraftChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${tagPrefix}_thought_input"),
            placeholder = {
                Text(
                    text = stringResource(R.string.hint_personal_thought),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            minLines = 3,
            maxLines = 6,
            shape = MaterialTheme.shapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onSubmitThought,
                enabled = thoughtDraft.isNotBlank(),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("${tagPrefix}_save_thought_button"),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = stringResource(R.string.action_save_thought),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        if (thoughts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                thoughts.forEach { thought ->
                    ThoughtEntryCard(
                        thought = thought,
                        onDelete = { onDeleteThought(thought.id) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun ThoughtEntryCard(
    thought: PersonalThought,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    showLessonHeader: Boolean = false
) {
    HairlineCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (showLessonHeader) {
                    Text(
                        text = "DAY ${thought.dayNumber}  •  ${thought.lessonTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = thought.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = thought.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_thought_${thought.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete thought",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
