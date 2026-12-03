package com.dharmatone.app.domain.service

import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.AudioTelemetry
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.PlaybackState
import com.dharmatone.app.domain.model.RepeatMode
import com.dharmatone.app.domain.model.SceneRadio
import kotlinx.coroutines.flow.StateFlow

/**
 * Unified real-time audio playback, ambient mixer, and interactive instrument synthesis controller.
 */
interface DharmaPlaybackController {
    val playbackState: StateFlow<PlaybackState>
    val telemetry: StateFlow<AudioTelemetry>
    val activeSequencerStep: StateFlow<Int>
    val isSequencerPlaying: StateFlow<Boolean>

    /** Starts or toggles playback of the current track. */
    fun togglePlayPause()

    /** Plays a specific track immediately and optionally replaces the active queue. */
    fun playTrack(trackId: String, queueTrackIds: List<String>? = null)

    /** Advances to the next track according to [RepeatMode]. */
    fun skipNext()

    /** Returns to the previous track or restarts current track if past 4 seconds. */
    fun skipPrevious()

    /** Seeks to [positionSeconds] within the current track. */
    fun seekTo(positionSeconds: Float)

    /** Cycles through list loop, single loop, and shuffle modes. */
    fun cycleRepeatMode()

    /** Updates playback tempo multiplier (`0.8f`, `1.0f`, `1.2f`). */
    fun setTempoMultiplier(multiplier: Float)

    /** Sets sleep timer in minutes (`null` clears timer), or enables end-of-track stop. */
    fun setSleepTimer(minutes: Int?, stopAtEndOfTrack: Boolean = false)

    /** Adjusts an independent ambient soundscape layer level (`0f..1f`). */
    fun setAmbientLevel(layer: AmbientLayer, level: Float)

    /** Applies a complete ambient soundscape map at once. */
    fun applySoundscapeMix(levels: Map<AmbientLayer, Float>)

    /** Applies a curated [SceneRadio] preset across track, ambience, timer, and breath guide. */
    fun applySceneRadio(scene: SceneRadio)

    /** Toggles the synchronized breathing halo on the mandala stage. */
    fun toggleBreathGuide()

    /** Triggers a live interactive instrument note mixed cleanly over ongoing audio. */
    fun playInstrumentNote(
        tone: InstrumentTone,
        frequencyHz: Float,
        velocity: Float = 0.85f,
        pan: Float = 0f,
        isSustainedFriction: Boolean = false
    )

    /** Starts or stops the interactive 4x8 Zen percussion sequencer loop. */
    fun setSequencerPlaying(isPlaying: Boolean)

    /** Updates live sequencer pattern and BPM without restarting the audio stream. */
    fun updateSequencerConfig(rows: List<List<Boolean>>, bpm: Int)

    /** Called by activity/lifecycle when app goes background if background playback is disabled. */
    fun onAppBackgrounded(allowBackgroundPlayback: Boolean)

    /** Releases native AudioTrack resources cleanly. */
    fun release()
}

/**
 * Tactile haptic feedback service respecting user-configured [HapticStrength].
 */
interface HapticEngine {
    /** Performs a tactile pulse calibrated to [strength]. */
    fun pulse(strength: HapticStrength, isStrongAccent: Boolean = false)
}
