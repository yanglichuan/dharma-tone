package com.dharmatone.app.ui.screens.stage

import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.AudioTelemetry
import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.RepeatMode
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.TuningStandard

/**
 * Immutable UI snapshot for the Mandala Player Stage screen.
 */
data class StageUiState(
    val currentTrack: BuddhistTrack = BuddhistMusicCatalog.tracks.first(),
    val isPlaying: Boolean = false,
    val positionSeconds: Float = 0f,
    val tempoMultiplier: Float = 1.0f,
    val repeatMode: RepeatMode = RepeatMode.LIST_LOOP,
    val sleepTimerRemainingSeconds: Int? = null,
    val isSleepTimerEndOfTrack: Boolean = false,
    val isFavorite: Boolean = false,
    val isBreathGuideActive: Boolean = false,
    val activeLyricIndex: Int = 0,
    val ambientLevels: Map<AmbientLayer, Float> = emptyMap(),
    val activeAmbientCount: Int = 0,
    val activeSceneLabel: String? = null,
    val visualStyle: StageVisualStyle = StageVisualStyle.GOLDEN_MANDALA,
    val tuningStandard: TuningStandard = TuningStandard.SACRED_432,
    val isReducedMotion: Boolean = false,
    val isLyricAnnotationVisible: Boolean = true,
    val telemetry: AudioTelemetry = AudioTelemetry()
)
