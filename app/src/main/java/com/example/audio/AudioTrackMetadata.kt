package com.example.audio

data class AudioTrackMetadata(
    val dayNumber: Int,
    val title: String,
    val subtitle: String,
    val audioUri: String? = null,
    val expectedDurationSeconds: Int = 0,
)
