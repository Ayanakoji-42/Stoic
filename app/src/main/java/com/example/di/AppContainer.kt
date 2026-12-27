package com.example.di

import android.content.Context
import com.example.R
import com.example.audio.AudioPlaybackController
import com.example.data.datastore.SettingsDataStore
import com.example.data.local.StoicDatabase
import com.example.data.repository.LessonRepository
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository
import com.example.scheduling.PracticeReminderScheduler
import com.example.scheduling.StageOneReminderScheduler
import kotlinx.coroutines.CoroutineScope

class AppContainer(
    context: Context,
    applicationScope: CoroutineScope
) {
    private val database = StoicDatabase.create(context)
    private val settingsDataStore = SettingsDataStore(context)

    val lessonRepository = LessonRepository(database.stoicDao())
    val progressRepository = ProgressRepository(database.stoicDao())
    val settingsRepository = SettingsRepository(settingsDataStore)

    val audioController = AudioPlaybackController(
        context = context,
        scope = applicationScope,
        unavailableNotice = context.getString(R.string.audio_stage_one_notice)
    )

    val reminderScheduler: PracticeReminderScheduler = StageOneReminderScheduler()
}
