package com.example.audio

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Media3 ExoPlayer-backed controller shell prepared for Stage 2 audio narration.
 *
 * In Stage 1, lessons do not yet ship with synthesized narration streams. When a track
 * has a null or blank [AudioTrackMetadata.audioUri], the controller honestly reports
 * [PlaybackStatus.UNAVAILABLE] instead of faking playback progress.
 */
class AudioPlaybackController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val unavailableNotice: String,
) {
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var player: ExoPlayer? = null
    private var progressJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val current = player ?: return
            _state.update {
                it.copy(
                    status = when {
                        isPlaying -> PlaybackStatus.PLAYING
                        current.playbackState == Player.STATE_BUFFERING -> PlaybackStatus.PREPARING
                        current.playbackState == Player.STATE_IDLE -> PlaybackStatus.IDLE
                        else -> PlaybackStatus.PAUSED
                    },
                    durationMs = current.duration.coerceAtLeast(0L),
                    positionMs = current.currentPosition.coerceAtLeast(0L),
                )
            }
            if (isPlaying) {
                startProgressPolling()
            } else {
                stopProgressPolling()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val current = player ?: return
            if (playbackState == Player.STATE_ENDED) {
                stopProgressPolling()
                _state.update {
                    it.copy(
                        status = PlaybackStatus.PAUSED,
                        positionMs = current.duration.coerceAtLeast(0L),
                        durationMs = current.duration.coerceAtLeast(0L),
                    )
                }
            } else if (playbackState == Player.STATE_READY) {
                _state.update {
                    it.copy(
                        status = if (current.isPlaying) PlaybackStatus.PLAYING else PlaybackStatus.PAUSED,
                        durationMs = current.duration.coerceAtLeast(0L),
                    )
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopProgressPolling()
            _state.update {
                it.copy(
                    status = PlaybackStatus.ERROR,
                    noticeMessage = error.message ?: unavailableNotice,
                )
            }
        }
    }

    fun selectAndToggle(track: AudioTrackMetadata) {
        val current = _state.value
        if (current.activeTrack?.dayNumber == track.dayNumber && current.isVisible) {
            togglePlayPause()
            return
        }

        val uri = track.audioUri?.takeIf { it.isNotBlank() }
        if (uri == null) {
            stopProgressPolling()
            player?.stop()
            _state.value = AudioPlaybackState(
                activeTrack = track,
                status = PlaybackStatus.UNAVAILABLE,
                positionMs = 0L,
                durationMs = track.expectedDurationSeconds * 1000L,
                playbackSpeed = current.playbackSpeed,
                noticeMessage = unavailableNotice,
                isVisible = true,
            )
            return
        }

        val exoPlayer = ensurePlayer()
        exoPlayer.setPlaybackSpeed(current.playbackSpeed)
        exoPlayer.setMediaItem(MediaItem.fromUri(uri))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        _state.value = AudioPlaybackState(
            activeTrack = track,
            status = PlaybackStatus.PREPARING,
            positionMs = 0L,
            durationMs = track.expectedDurationSeconds * 1000L,
            playbackSpeed = current.playbackSpeed,
            noticeMessage = null,
            isVisible = true,
        )
    }

    fun togglePlayPause() {
        val current = _state.value
        val activeTrack = current.activeTrack ?: return
        val uri = activeTrack.audioUri?.takeIf { it.isNotBlank() }
        if (uri == null) {
            _state.update {
                it.copy(
                    status = PlaybackStatus.UNAVAILABLE,
                    noticeMessage = unavailableNotice,
                    isVisible = true,
                )
            }
            return
        }

        val exoPlayer = ensurePlayer()
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                exoPlayer.seekTo(0L)
            }
            exoPlayer.play()
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        player?.setPlaybackSpeed(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun dismiss() {
        stopProgressPolling()
        player?.pause()
        _state.update { it.copy(isVisible = false, status = PlaybackStatus.IDLE) }
    }

    fun release() {
        stopProgressPolling()
        player?.removeListener(playerListener)
        player?.release()
        player = null
    }

    private fun ensurePlayer(): ExoPlayer {
        val existing = player
        if (existing != null) return existing
        return ExoPlayer.Builder(context.applicationContext)
            .build()
            .also { created ->
                created.addListener(playerListener)
                player = created
            }
    }

    private fun startProgressPolling() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                val current = player ?: break
                _state.update {
                    it.copy(
                        positionMs = current.currentPosition.coerceAtLeast(0L),
                        durationMs = current.duration.coerceAtLeast(0L),
                    )
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }
}
