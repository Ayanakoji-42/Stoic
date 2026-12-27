package com.example.ui.viewmodel

import com.example.audio.AudioPlaybackState
import com.example.audio.PlaybackStatus
import com.example.domain.model.ConsistencyRange
import com.example.domain.model.Discipline
import com.example.domain.model.Lesson
import com.example.domain.model.PersonalThought
import com.example.domain.model.ProgressSummary
import com.example.domain.model.SavedPrinciple
import com.example.domain.model.UserSettings
import com.example.domain.model.VirtueConcept
import com.example.ui.components.MiniPlayerUiModel
import java.util.Calendar

enum class MyWisdomTab {
    SAVED_LESSONS,
    PRINCIPLES,
    THOUGHTS,
    REVISIT
}

data class StoicUiState(
    val isLoading: Boolean = true,
    val todayDayNumber: Int = 1,
    val allLessons: List<Lesson> = emptyList(),
    val savedLessons: List<Lesson> = emptyList(),
    val revisitLessons: List<Lesson> = emptyList(),
    val savedPrinciples: List<SavedPrinciple> = emptyList(),
    val thoughts: List<PersonalThought> = emptyList(),
    val progressSummary: ProgressSummary = ProgressSummary(),
    val settings: UserSettings = UserSettings(),
    val audioState: AudioPlaybackState = AudioPlaybackState(),
    val searchQuery: String = "",
    val selectedDiscipline: Discipline? = null,
    val selectedConcept: VirtueConcept? = null,
    val selectedWisdomTab: MyWisdomTab = MyWisdomTab.SAVED_LESSONS,
    val selectedRange: ConsistencyRange = ConsistencyRange.WEEK,
    val selectedLessonDay: Int? = null,
    val thoughtDraft: String = "",
    val detailThoughtDraft: String = "",
    val snackbarMessage: String? = null
) {
    val todayLesson: Lesson?
        get() = allLessons.find { it.dayNumber == todayDayNumber } ?: allLessons.firstOrNull()

    val selectedLesson: Lesson?
        get() = selectedLessonDay?.let { day -> allLessons.find { it.dayNumber == day } }

    val todayThoughts: List<PersonalThought>
        get() = thoughts.filter { it.dayNumber == todayDayNumber }

    val selectedLessonThoughts: List<PersonalThought>
        get() = selectedLessonDay?.let { day -> thoughts.filter { it.dayNumber == day } } ?: emptyList()

    val filteredLessons: List<Lesson>
        get() {
            val query = searchQuery.trim().lowercase()
            return allLessons.filter { lesson ->
                val matchesDiscipline = selectedDiscipline == null || lesson.discipline == selectedDiscipline
                val matchesConcept = selectedConcept == null || lesson.concept == selectedConcept
                val matchesQuery = query.isEmpty() ||
                    lesson.title.lowercase().contains(query) ||
                    lesson.dayNumber.toString() == query ||
                    lesson.formattedDate.lowercase().contains(query) ||
                    lesson.monthTheme.lowercase().contains(query) ||
                    lesson.concept.displayName.lowercase().contains(query) ||
                    lesson.sourceReference.lowercase().contains(query)
                matchesDiscipline && matchesConcept && matchesQuery
            }
        }

    val greetingText: String
        get() {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val salutation = when (hour) {
                in 4..11 -> "Good morning"
                in 12..16 -> "Good afternoon"
                else -> "Good evening"
            }
            val cleanName = settings.preferredName.trim()
            return if (cleanName.isNotEmpty()) "$salutation, $cleanName." else "$salutation."
        }

    val miniPlayerModel: MiniPlayerUiModel?
        get() {
            val track = audioState.activeTrack ?: return null
            if (!audioState.isVisible) return null
            val statusText = when (audioState.status) {
                PlaybackStatus.IDLE -> "Ready"
                PlaybackStatus.PREPARING -> "Preparing audio…"
                PlaybackStatus.PLAYING -> "Playing • ${audioState.playbackSpeed}×"
                PlaybackStatus.PAUSED -> "Paused • ${audioState.playbackSpeed}×"
                PlaybackStatus.UNAVAILABLE -> audioState.noticeMessage ?: "Audio narration arrives in Stage 2"
                PlaybackStatus.ERROR -> audioState.noticeMessage ?: "Playback unavailable"
            }
            return MiniPlayerUiModel(
                dayNumber = track.dayNumber,
                title = track.title,
                statusText = statusText,
                isPlaying = audioState.isPlaying,
                progress = audioState.progressFraction
            )
        }
}
