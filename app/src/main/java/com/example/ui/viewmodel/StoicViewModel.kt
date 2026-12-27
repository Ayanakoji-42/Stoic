package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackController
import com.example.audio.AudioTrackMetadata
import com.example.data.repository.LessonRepository
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository
import com.example.di.AppContainer
import com.example.domain.model.ConsistencyRange
import com.example.domain.model.Discipline
import com.example.domain.model.Lesson
import com.example.domain.model.ThemeMode
import com.example.domain.model.VirtueConcept
import com.example.domain.model.VoiceProfile
import com.example.scheduling.PracticeReminderScheduler
import com.example.scheduling.ReminderSchedule
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StoicViewModel(
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val audioController: AudioPlaybackController,
    private val reminderScheduler: PracticeReminderScheduler
) : ViewModel() {

    private val todayDayNumber = computeTodayDayOf366()
    private var hasLoggedInitialOpen = false

    private val _uiState = MutableStateFlow(
        StoicUiState(todayDayNumber = todayDayNumber)
    )
    val uiState: StateFlow<StoicUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            lessonRepository.ensureSeeded()
            if (!hasLoggedInitialOpen) {
                hasLoggedInitialOpen = true
                lessonRepository.markOpened(todayDayNumber)
            }
        }

        viewModelScope.launch {
            lessonRepository.observeAllLessons().collect { lessons ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = lessons.isEmpty(),
                        allLessons = lessons
                    )
                }
            }
        }

        viewModelScope.launch {
            lessonRepository.observeSavedLessons().collect { saved ->
                _uiState.update { it.copy(savedLessons = saved) }
            }
        }

        viewModelScope.launch {
            lessonRepository.observeRevisitLessons().collect { revisit ->
                _uiState.update { it.copy(revisitLessons = revisit) }
            }
        }

        viewModelScope.launch {
            lessonRepository.observeSavedPrinciples().collect { principles ->
                _uiState.update { it.copy(savedPrinciples = principles) }
            }
        }

        viewModelScope.launch {
            lessonRepository.observeAllThoughts().collect { thoughts ->
                _uiState.update { it.copy(thoughts = thoughts) }
            }
        }

        viewModelScope.launch {
            progressRepository.observeProgressSummary().collect { summary ->
                _uiState.update { it.copy(progressSummary = summary) }
            }
        }

        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
                audioController.setPlaybackSpeed(settings.playbackSpeed)
                reminderScheduler.applySchedule(
                    ReminderSchedule(
                        morningHour = settings.morningHour,
                        morningMinute = settings.morningMinute,
                        morningEnabled = settings.morningReminderEnabled,
                        eveningHour = settings.eveningHour,
                        eveningMinute = settings.eveningMinute,
                        eveningEnabled = settings.eveningReminderEnabled,
                        notificationsEnabled = settings.notificationsEnabled
                    )
                )
            }
        }

        viewModelScope.launch {
            audioController.state.collect { audioState ->
                _uiState.update { it.copy(audioState = audioState) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onSelectDiscipline(discipline: Discipline?) {
        _uiState.update { state ->
            state.copy(
                selectedDiscipline = if (state.selectedDiscipline == discipline) null else discipline
            )
        }
    }

    fun onSelectConcept(concept: VirtueConcept?) {
        _uiState.update { state ->
            state.copy(
                selectedConcept = if (state.selectedConcept == concept) null else concept
            )
        }
    }

    fun onClearLibraryFilters() {
        _uiState.update {
            it.copy(searchQuery = "", selectedDiscipline = null, selectedConcept = null)
        }
    }

    fun onSelectWisdomTab(tab: MyWisdomTab) {
        _uiState.update { it.copy(selectedWisdomTab = tab) }
    }

    fun onSelectRange(range: ConsistencyRange) {
        _uiState.update { it.copy(selectedRange = range) }
    }

    fun onOpenLesson(dayNumber: Int) {
        _uiState.update {
            it.copy(selectedLessonDay = dayNumber, detailThoughtDraft = "")
        }
        viewModelScope.launch {
            lessonRepository.markOpened(dayNumber)
        }
    }

    fun onCloseLessonDetail() {
        _uiState.update {
            it.copy(selectedLessonDay = null, detailThoughtDraft = "")
        }
    }

    fun onToggleSave(dayNumber: Int) {
        viewModelScope.launch {
            val saved = lessonRepository.toggleSaved(dayNumber)
            showSnackbar(if (saved) "Saved to My Wisdom" else "Removed from saved lessons")
        }
    }

    fun onToggleComplete(dayNumber: Int) {
        viewModelScope.launch {
            val completed = lessonRepository.toggleCompleted(dayNumber)
            showSnackbar(if (completed) "Marked complete" else "Marked incomplete")
        }
    }

    fun onToggleRevisit(dayNumber: Int) {
        viewModelScope.launch {
            val revisit = lessonRepository.toggleRevisit(dayNumber)
            showSnackbar(if (revisit) "Added to revisit list" else "Removed from revisit list")
        }
    }

    fun onToggleSavePrinciple(dayNumber: Int) {
        viewModelScope.launch {
            val saved = lessonRepository.toggleSavedPrinciple(dayNumber)
            showSnackbar(if (saved) "Principle saved" else "Principle removed")
        }
    }

    fun onThoughtDraftChange(text: String) {
        _uiState.update { it.copy(thoughtDraft = text) }
    }

    fun onDetailThoughtDraftChange(text: String) {
        _uiState.update { it.copy(detailThoughtDraft = text) }
    }

    fun onSubmitThought(dayNumber: Int, isDetail: Boolean) {
        val raw = if (isDetail) _uiState.value.detailThoughtDraft else _uiState.value.thoughtDraft
        if (raw.isBlank()) return
        viewModelScope.launch {
            val saved = lessonRepository.addThought(dayNumber, raw)
            if (saved) {
                _uiState.update { state ->
                    if (isDetail) state.copy(detailThoughtDraft = "")
                    else state.copy(thoughtDraft = "")
                }
                showSnackbar("Thought recorded")
            }
        }
    }

    fun onDeleteThought(thoughtId: Long) {
        viewModelScope.launch {
            lessonRepository.deleteThought(thoughtId)
            showSnackbar("Thought removed")
        }
    }

    fun onListenLesson(lesson: Lesson) {
        val track = AudioTrackMetadata(
            dayNumber = lesson.dayNumber,
            title = lesson.title,
            subtitle = "${lesson.formattedDate} • ${lesson.concept.displayName}",
            audioUri = lesson.audioRef,
            expectedDurationSeconds = lesson.audioDurationSeconds
        )
        audioController.selectAndToggle(track)
        viewModelScope.launch {
            lessonRepository.logAudioAttempt(lesson.dayNumber)
        }
    }

    fun onToggleMiniPlayer() {
        audioController.togglePlayPause()
    }

    fun onDismissMiniPlayer() {
        audioController.dismiss()
    }

    fun onClearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun onSetPreferredName(name: String) {
        viewModelScope.launch {
            settingsRepository.setPreferredName(name)
        }
    }

    fun onSetNarrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNarrationEnabled(enabled)
        }
    }

    fun onSetPlaybackSpeed(speed: Float) {
        viewModelScope.launch {
            settingsRepository.setPlaybackSpeed(speed)
        }
    }

    fun onSetVoiceProfile(profile: VoiceProfile) {
        viewModelScope.launch {
            settingsRepository.setVoiceProfile(profile)
        }
    }

    fun onSetAmbientBedEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAmbientBedEnabled(enabled)
        }
    }

    fun onSetMorningSchedule(hour: Int, minute: Int, enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setMorningSchedule(hour, minute, enabled)
        }
    }

    fun onSetEveningSchedule(hour: Int, minute: Int, enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setEveningSchedule(hour, minute, enabled)
        }
    }

    fun onSetThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun onSetNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
        }
    }

    fun onSetPrivacyLocalOnly(localOnly: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPrivacyLocalOnly(localOnly)
        }
    }

    private fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    companion object {
        /**
         * Maps the device's current calendar month and day onto the 366-day leap-year index
         * (using leap year 2024 as the reference calendar so Feb 29 maps cleanly to day 60).
         */
        fun computeTodayDayOf366(now: Calendar = Calendar.getInstance()): Int {
            val ref = Calendar.getInstance().apply {
                clear()
                set(Calendar.YEAR, 2024)
                set(Calendar.MONTH, now.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, now.get(Calendar.DAY_OF_MONTH))
            }
            return ref.get(Calendar.DAY_OF_YEAR).coerceIn(1, 366)
        }

        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StoicViewModel(
                        lessonRepository = container.lessonRepository,
                        progressRepository = container.progressRepository,
                        settingsRepository = container.settingsRepository,
                        audioController = container.audioController,
                        reminderScheduler = container.reminderScheduler
                    ) as T
                }
            }
    }
}
