package com.example.domain.model

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Warm Cream"),
    DARK("Deep Charcoal");

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class VoiceProfile(val label: String, val description: String, val geminiVoiceName: String) {
    MEASURED_BARITONE("Measured Baritone", "Calm, unhurried, warm timbre", "Charon"),
    CALM_ALTO("Calm Alto", "Steady, clear, composed tone", "Aoede"),
    QUIET_TENOR("Quiet Tenor", "Reflective, gentle pacing", "Orus");

    companion object {
        fun fromStored(value: String?): VoiceProfile =
            entries.firstOrNull { it.name == value } ?: MEASURED_BARITONE
    }
}

data class UserSettings(
    val preferredName: String = "",
    val onboardingCompleted: Boolean = false,
    val narrationEnabled: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val voiceProfile: VoiceProfile = VoiceProfile.MEASURED_BARITONE,
    val preferDeviceVoiceFallback: Boolean = false,
    val lastOpenedDayNumber: Int = 0,
    val lastAudioDayNumber: Int = 0,
    val lastAudioPositionMs: Long = 0L,
    val morningHour: Int = 7,
    val morningMinute: Int = 0,
    val morningReminderEnabled: Boolean = false,
    val eveningHour: Int = 21,
    val eveningMinute: Int = 0,
    val eveningReminderEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = false,
    val privacyLocalOnly: Boolean = true
) {
    val morningTimeLabel: String
        get() = formatTime(morningHour, morningMinute)

    val eveningTimeLabel: String
        get() = formatTime(eveningHour, eveningMinute)

    private fun formatTime(hour: Int, minute: Int): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val period = if (hour < 12) "AM" else "PM"
        return "$h12:${minute.toString().padStart(2, '0')} $period"
    }
}
