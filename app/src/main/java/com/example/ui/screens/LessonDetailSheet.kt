package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.domain.model.Lesson
import com.example.domain.model.PersonalThought
import com.example.ui.components.EditorialDivider

@Composable
fun LessonDetailSheet(
    lesson: Lesson,
    thoughts: List<PersonalThought>,
    thoughtDraft: String,
    audioState: AudioPlaybackState,
    onDismiss: () -> Unit,
    onListenLesson: (Lesson) -> Unit,
    onToggleSave: (Int) -> Unit,
    onToggleComplete: (Int) -> Unit,
    onToggleRevisit: (Int) -> Unit,
    onToggleSavePrinciple: (Int) -> Unit,
    onThoughtDraftChange: (String) -> Unit,
    onSubmitThought: (Int) -> Unit,
    onDeleteThought: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("lesson_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "Day ${lesson.dayNumber}  •  ${lesson.formattedDate}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("lesson_detail_close")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close lesson",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            EditorialDivider()

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    LessonReadingContent(
                        lesson = lesson,
                        thoughts = thoughts,
                        thoughtDraft = thoughtDraft,
                        audioState = audioState,
                        onListenClick = { onListenLesson(lesson) },
                        onToggleSave = { onToggleSave(lesson.dayNumber) },
                        onToggleComplete = { onToggleComplete(lesson.dayNumber) },
                        onToggleRevisit = { onToggleRevisit(lesson.dayNumber) },
                        onToggleSavePrinciple = { onToggleSavePrinciple(lesson.dayNumber) },
                        onThoughtDraftChange = onThoughtDraftChange,
                        onSubmitThought = { onSubmitThought(lesson.dayNumber) },
                        onDeleteThought = onDeleteThought,
                        tagPrefix = "detail"
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
