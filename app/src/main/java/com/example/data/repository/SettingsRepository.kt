package com.example.data.repository

import com.example.data.datastore.SettingsDataStore
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.VoiceProfile
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val settingsDataStore: SettingsDataStore,
) {
    val settingsFlow: Flow<UserSettings> = settingsDataStore.settingsFlow

    suspend fun setPreferredName(name: String) {
        settingsDataStore.setPreferredName(name.trim())
    }

    suspend fun setNarrationEnabled(enabled: Boolean) {
        settingsDataStore.setNarrationEnabled(enabled)
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        settingsDataStore.setPlaybackSpeed(speed)
    }

    suspend fun setVoiceProfile(profile: VoiceProfile) {
        settingsDataStore.setVoiceProfile(profile)
    }

    suspend fun setAmbientBedEnabled(enabled: Boolean) {
        settingsDataStore.setAmbientBedEnabled(enabled)
    }

    suspend fun setMorningSchedule(hour: Int, minute: Int, enabled: Boolean) {
        settingsDataStore.setMorningSchedule(hour, minute, enabled)
    }

    suspend fun setEveningSchedule(hour: Int, minute: Int, enabled: Boolean) {
        settingsDataStore.setEveningSchedule(hour, minute, enabled)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        settingsDataStore.setThemeMode(mode)
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        settingsDataStore.setNotificationsEnabled(enabled)
    }

    suspend fun setPrivacyLocalOnly(localOnly: Boolean) {
        settingsDataStore.setPrivacyLocalOnly(localOnly)
    }
}
