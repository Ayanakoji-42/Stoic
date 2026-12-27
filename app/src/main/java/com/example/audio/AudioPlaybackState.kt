package com.example.audio

enum class PlaybackStatus {
    IDLE,
    PREPARING,
    PLAYING,
    PAUSED,
    UNAVAILABLE,
    ERROR,
}

data class AudioPlaybackState(
    val activeTrack: AudioTrackMetadata? = null,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val noticeMessage: String? = null,
    val isVisible: Boolean = false,
) {
    val isPlaying: Boolean
        get() = status == PlaybackStatus.PLAYING

    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}
