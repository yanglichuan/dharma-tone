package com.dharmatone.app.domain.model

/**
 * Real-time frequency band amplitudes extracted from the DSP synthesis output.
 */
data class AudioTelemetry(
    val spectrumBands: List<Float> = List(BAND_COUNT) { 0f },
    val rmsAmplitude: Float = 0f
) {
    companion object {
        const val BAND_COUNT = 32
    }
}

/**
 * Unified observable playback state shared across the Stage, Library, MiniPlayer, and MediaSession.
 */
data class PlaybackState(
    val currentTrackId: String,
    val queueTrackIds: List<String>,
    val isPlaying: Boolean = false,
    val positionSeconds: Float = 0f,
    val tempoMultiplier: Float = 1.0f,
    val repeatMode: RepeatMode = RepeatMode.LIST_LOOP,
    val sleepTimerRemainingSeconds: Int? = null,
    val isSleepTimerEndOfTrack: Boolean = false,
    val isBreathGuideActive: Boolean = false,
    val activeSceneLabel: String? = null,
    val ambientLevels: Map<AmbientLayer, Float> = AmbientLayer.entries.associateWith { 0f }
)
