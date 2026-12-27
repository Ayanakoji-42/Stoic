package com.example.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.VoiceProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.stoicSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "stoic_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val PREFERRED_NAME = stringPreferencesKey("preferred_name")
        val NARRATION_ENABLED = booleanPreferencesKey("narration_enabled")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val VOICE_PROFILE = stringPreferencesKey("voice_profile")
        val AMBIENT_BED_ENABLED = booleanPreferencesKey("ambient_bed_enabled")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MINUTE = intPreferencesKey("morning_minute")
        val MORNING_REMINDER_ENABLED = booleanPreferencesKey("morning_reminder_enabled")
        val EVENING_HOUR = intPreferencesKey("evening_hour")
        val EVENING_MINUTE = intPreferencesKey("evening_minute")
        val EVENING_REMINDER_ENABLED = booleanPreferencesKey("evening_reminder_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PRIVACY_LOCAL_ONLY = booleanPreferencesKey("privacy_local_only")
    }

    val settingsFlow: Flow<UserSettings> = context.stoicSettingsDataStore.data.map { prefs ->
        UserSettings(
            preferredName = prefs[Keys.PREFERRED_NAME] ?: "",
            narrationEnabled = prefs[Keys.NARRATION_ENABLED] ?: false,
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            voiceProfile = VoiceProfile.fromKey(prefs[Keys.VOICE_PROFILE] ?: VoiceProfile.MEASURED_BARITONE.name),
            ambientBedEnabled = prefs[Keys.AMBIENT_BED_ENABLED] ?: false,
            morningHour = prefs[Keys.MORNING_HOUR] ?: 7,
            morningMinute = prefs[Keys.MORNING_MINUTE] ?: 0,
            morningReminderEnabled = prefs[Keys.MORNING_REMINDER_ENABLED] ?: false,
            eveningHour = prefs[Keys.EVENING_HOUR] ?: 21,
            eveningMinute = prefs[Keys.EVENING_MINUTE] ?: 0,
            eveningReminderEnabled = prefs[Keys.EVENING_REMINDER_ENABLED] ?: false,
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            privacyLocalOnly = prefs[Keys.PRIVACY_LOCAL_ONLY] ?: true
        )
    }

    suspend fun setPreferredName(name: String) {
        context.stoicSettingsDataStore.edit { it[Keys.PREFERRED_NAME] = name.trim() }
    }

    suspend fun setNarrationEnabled(enabled: Boolean) {
        context.stoicSettingsDataStore.edit { it[Keys.NARRATION_ENABLED] = enabled }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.stoicSettingsDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    }

    suspend fun setVoiceProfile(profile: VoiceProfile) {
        context.stoicSettingsDataStore.edit { it[Keys.VOICE_PROFILE] = profile.name }
    }

    suspend fun setAmbientBedEnabled(enabled: Boolean) {
        context.stoicSettingsDataStore.edit { it[Keys.AMBIENT_BED_ENABLED] = enabled }
    }

    suspend fun setMorningSchedule(hour: Int, minute: Int, enabled: Boolean) {
        context.stoicSettingsDataStore.edit {
            it[Keys.MORNING_HOUR] = hour.coerceIn(0, 23)
            it[Keys.MORNING_MINUTE] = minute.coerceIn(0, 59)
            it[Keys.MORNING_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setEveningSchedule(hour: Int, minute: Int, enabled: Boolean) {
        context.stoicSettingsDataStore.edit {
            it[Keys.EVENING_HOUR] = hour.coerceIn(0, 23)
            it[Keys.EVENING_MINUTE] = minute.coerceIn(0, 59)
            it[Keys.EVENING_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.stoicSettingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.stoicSettingsDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setPrivacyLocalOnly(localOnly: Boolean) {
        context.stoicSettingsDataStore.edit { it[Keys.PRIVACY_LOCAL_ONLY] = localOnly }
    }
}
