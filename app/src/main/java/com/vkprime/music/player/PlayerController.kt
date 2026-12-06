package com.vkprime.music.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.vkprime.music.model.EqualizerState
import com.vkprime.music.model.PlaybackState
import com.vkprime.music.model.RepeatModeState
import com.vkprime.music.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlayerController(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var crossfadeSec: Int = 0
    private var currentQueue: List<Track> = emptyList()

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _equalizerState = MutableStateFlow(EqualizerState())
    val equalizerState: StateFlow<EqualizerState> = _equalizerState.asStateFlow()

    fun connect() {
        if (controller != null) return
        scope.launch {
            try {
                val token = SessionToken(
                    context,
                    ComponentName(context, PrimeMusicService::class.java)
                )
                val mc = MediaController.Builder(context, token).buildAsync().await()
                controller = mc
                mc.addListener(playerListener)
                syncStateFromPlayer(mc)
                startProgressLoop()
            } catch (_: Exception) {
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            controller?.let { syncStateFromPlayer(it) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            controller?.let { syncStateFromPlayer(it) }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            controller?.let { syncStateFromPlayer(it) }
            if (crossfadeSec > 0) {
                scope.launch { fadeIn(crossfadeSec) }
            }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            controller?.let { syncStateFromPlayer(it) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            controller?.let { syncStateFromPlayer(it) }
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mc = controller
                if (mc != null && mc.playbackState != Player.STATE_IDLE) {
                    val pos = mc.currentPosition.coerceAtLeast(0L)
                    val dur = mc.duration.takeIf { it > 0L }
                        ?: ((_playbackState.value.currentTrack?.durationSec ?: 0) * 1000L)
                    _playbackState.update {
                        it.copy(
                            positionMs = pos,
                            durationMs = dur,
                            isPlaying = mc.isPlaying,
                            isBuffering = mc.playbackState == Player.STATE_BUFFERING
                        )
                    }
                    if (crossfadeSec > 0 && mc.isPlaying && dur > 5000L) {
                        val remaining = dur - pos
                        val fadeWindow = crossfadeSec * 1000L
                        if (remaining in 150L..fadeWindow) {
                            val ratio = (remaining.toFloat() / fadeWindow.toFloat()).coerceIn(0.05f, 1f)
                            PrimeMusicService.setPlayerVolume(ratio)
                        } else if (remaining > fadeWindow) {
                            PrimeMusicService.setPlayerVolume(1f)
                        }
                    }
                }
                delay(350)
            }
        }
    }

    private suspend fun fadeIn(seconds: Int) {
        val steps = 15
        val stepDelay = (seconds * 500L / steps).coerceAtLeast(30L)
        for (i in 1..steps) {
            PrimeMusicService.setPlayerVolume(i.toFloat() / steps.toFloat())
            delay(stepDelay)
        }
        PrimeMusicService.setPlayerVolume(1f)
    }

    private fun syncStateFromPlayer(mc: MediaController) {
        val idx = mc.currentMediaItemIndex
        val track = currentQueue.getOrNull(idx) ?: _playbackState.value.currentTrack
        val repeat = when (mc.repeatMode) {
            Player.REPEAT_MODE_ALL -> RepeatModeState.ALL
            Player.REPEAT_MODE_ONE -> RepeatModeState.ONE
            else -> RepeatModeState.OFF
        }
        _playbackState.update {
            it.copy(
                currentTrack = track,
                queue = currentQueue,
                currentIndex = idx,
                isPlaying = mc.isPlaying,
                isBuffering = mc.playbackState == Player.STATE_BUFFERING,
                positionMs = mc.currentPosition.coerceAtLeast(0L),
                durationMs = mc.duration.takeIf { d -> d > 0L }
                    ?: ((track?.durationSec ?: 0) * 1000L),
                shuffleEnabled = mc.shuffleModeEnabled,
                repeatMode = repeat,
                playbackSpeed = mc.playbackParameters.speed
            )
        }
    }

    fun playTracks(tracks: List<Track>, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        currentQueue = tracks
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        val mediaItems = tracks.map { track ->
            val metadata = MediaMetadata.Builder()
                .setTitle(track.title)
                .setArtist(track.artist)
                .apply {
                    track.coverUrl?.let { setArtworkUri(Uri.parse(it)) }
                }
                .build()
            MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(track.url)
                .setMediaMetadata(metadata)
                .build()
        }

        _playbackState.update {
            it.copy(
                currentTrack = tracks[safeIndex],
                queue = tracks,
                currentIndex = safeIndex,
                durationMs = tracks[safeIndex].durationSec * 1000L,
                positionMs = 0L
            )
        }

        val mc = controller
        if (mc != null) {
            mc.setMediaItems(mediaItems, safeIndex, 0L)
            mc.prepare()
            mc.play()
            PrimeMusicService.setPlayerVolume(1f)
        } else {
            connect()
            scope.launch {
                delay(450)
                controller?.let { readyMc ->
                    readyMc.setMediaItems(mediaItems, safeIndex, 0L)
                    readyMc.prepare()
                    readyMc.play()
                }
            }
        }
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.isPlaying) mc.pause() else mc.play()
    }

    fun skipNext() {
        val mc = controller ?: return
        if (mc.hasNextMediaItem()) {
            mc.seekToNextMediaItem()
        } else if (currentQueue.isNotEmpty()) {
            mc.seekTo(0, 0L)
        }
    }

    fun skipPrevious() {
        val mc = controller ?: return
        if (mc.currentPosition > 3500L) {
            mc.seekTo(0L)
        } else if (mc.hasPreviousMediaItem()) {
            mc.seekToPreviousMediaItem()
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
        _playbackState.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun toggleShuffle() {
        val mc = controller ?: return
        mc.shuffleModeEnabled = !mc.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val mc = controller ?: return
        mc.repeatMode = when (mc.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safe = speed.coerceIn(0.5f, 2.0f)
        controller?.playbackParameters = PlaybackParameters(safe)
        _playbackState.update { it.copy(playbackSpeed = safe) }
    }

    fun updateAudioOptions(crossfadeSeconds: Int, skipSilence: Boolean) {
        crossfadeSec = crossfadeSeconds.coerceIn(0, 12)
        PrimeMusicService.applySkipSilence(skipSilence)
    }

    fun updateEqualizer(state: EqualizerState) {
        _equalizerState.value = state
        PrimeMusicService.applyEqualizer(state)
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _playbackState.update { it.copy(sleepTimerRemainingMin = 0) }
            return
        }
        _playbackState.update { it.copy(sleepTimerRemainingMin = minutes) }
        sleepTimerJob = scope.launch {
            var remaining = minutes
            while (remaining > 0 && isActive) {
                delay(60_000L)
                remaining--
                _playbackState.update { it.copy(sleepTimerRemainingMin = remaining) }
            }
            if (remaining <= 0) {
                controller?.pause()
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        controller?.removeListener(playerListener)
        controller?.release()
        controller = null
    }
}
