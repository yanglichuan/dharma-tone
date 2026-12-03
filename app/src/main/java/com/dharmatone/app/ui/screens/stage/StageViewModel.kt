package com.dharmatone.app.ui.screens.stage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.AudioTelemetry
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.PlaybackState
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.UserProgress
import com.dharmatone.app.domain.repository.PreferencesRepository
import com.dharmatone.app.domain.repository.UserProgressRepository
import com.dharmatone.app.domain.service.CultivationEngine
import com.dharmatone.app.domain.service.DharmaPlaybackController
import com.dharmatone.app.domain.service.HapticEngine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel driving the Mandala Stage player, synchronized lyrics, soundscape mixer, and timers.
 */
class StageViewModel(
    private val playbackController: DharmaPlaybackController,
    private val preferencesRepository: PreferencesRepository,
    private val userProgressRepository: UserProgressRepository,
    private val hapticEngine: HapticEngine
) : ViewModel() {

    private var currentHapticStrength: HapticStrength = HapticStrength.GENTLE

    val uiState: StateFlow<StageUiState> = combine(
        playbackController.playbackState,
        playbackController.telemetry,
        preferencesRepository.preferencesFlow,
        userProgressRepository.progressFlow
    ) { playback: PlaybackState, telemetry: AudioTelemetry, prefs: AppPreferences, progress: UserProgress ->
        currentHapticStrength = prefs.hapticStrength
        val track = BuddhistMusicCatalog.findTrackById(playback.currentTrackId)
        val activeLyricIndex = CultivationEngine.resolveActiveLyricIndex(
            lyrics = track.lyrics,
            positionSeconds = playback.positionSeconds,
            durationSeconds = track.durationSeconds
        )
        StageUiState(
            currentTrack = track,
            isPlaying = playback.isPlaying,
            positionSeconds = playback.positionSeconds,
            tempoMultiplier = playback.tempoMultiplier,
            repeatMode = playback.repeatMode,
            sleepTimerRemainingSeconds = playback.sleepTimerRemainingSeconds,
            isSleepTimerEndOfTrack = playback.isSleepTimerEndOfTrack,
            isFavorite = progress.favoriteTrackIds.contains(track.id),
            isBreathGuideActive = playback.isBreathGuideActive,
            activeLyricIndex = activeLyricIndex,
            ambientLevels = playback.ambientLevels,
            activeAmbientCount = playback.ambientLevels.values.count { level -> level > 0.02f },
            activeSceneLabel = playback.activeSceneLabel,
            visualStyle = prefs.visualStyle,
            tuningStandard = prefs.tuningStandard,
            isReducedMotion = prefs.isReducedMotion,
            isLyricAnnotationVisible = prefs.isLyricAnnotationVisible,
            telemetry = telemetry
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StageUiState()
    )

    /** Toggles track playback with subtle tactile feedback. */
    fun togglePlayPause() {
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = true)
        playbackController.togglePlayPause()
    }

    /** Advances to the next Buddhist track. */
    fun skipNext() {
        hapticEngine.pulse(currentHapticStrength)
        playbackController.skipNext()
    }

    /** Returns to the previous track or restarts the current one. */
    fun skipPrevious() {
        hapticEngine.pulse(currentHapticStrength)
        playbackController.skipPrevious()
    }

    /** Seeks within the current track to [positionSeconds]. */
    fun seekTo(positionSeconds: Float) {
        playbackController.seekTo(positionSeconds)
    }

    /** Jumps directly to the timestamp corresponding to [lyricIndex]. */
    fun jumpToLyric(lyricIndex: Int) {
        val track = uiState.value.currentTrack
        val targetLyric = track.lyrics.getOrNull(lyricIndex) ?: return
        val targetSecond = targetLyric.startRatio * track.durationSeconds
        hapticEngine.pulse(currentHapticStrength)
        playbackController.seekTo(targetSecond)
    }

    /** Cycles list loop -> single loop -> shuffle. */
    fun cycleRepeatMode() {
        hapticEngine.pulse(currentHapticStrength)
        playbackController.cycleRepeatMode()
    }

    /** Cycles tempo multipliers (`0.8x -> 1.0x -> 1.2x`). */
    fun cycleTempoMultiplier() {
        hapticEngine.pulse(currentHapticStrength)
        val current = uiState.value.tempoMultiplier
        val next = when {
            current < 0.9f -> 1.0f
            current < 1.1f -> 1.2f
            else -> 0.8f
        }
        playbackController.setTempoMultiplier(next)
    }

    /** Toggles favorite status for the currently playing track. */
    fun toggleFavorite() {
        val trackId = uiState.value.currentTrack.id
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch {
            userProgressRepository.toggleFavorite(trackId)
        }
    }

    /** Toggles the breath guide halo on the mandala stage. */
    fun toggleBreathGuide() {
        hapticEngine.pulse(currentHapticStrength)
        playbackController.toggleBreathGuide()
    }

    /** Cycles between Golden Mandala, Jade Ripple, and Cosmic Lotus visuals. */
    fun cycleVisualStyle() {
        hapticEngine.pulse(currentHapticStrength)
        val allStyles = StageVisualStyle.entries
        val nextIndex = (allStyles.indexOf(uiState.value.visualStyle) + 1) % allStyles.size
        viewModelScope.launch {
            preferencesRepository.updateVisualStyle(allStyles[nextIndex])
        }
    }

    /** Plays a pentatonic chime when the user taps the mandala's outer halo ring. */
    fun playRingChime(normalizedAngle: Float) {
        val scale = uiState.value.currentTrack.score.scaleFrequenciesHz
        if (scale.isEmpty()) return
        val index = (normalizedAngle * scale.size).toInt().coerceIn(0, scale.lastIndex)
        val pitchHz = scale[index]
        hapticEngine.pulse(currentHapticStrength)
        playbackController.playInstrumentNote(
            tone = InstrumentTone.JADE_CHIME,
            frequencyHz = pitchHz,
            velocity = 0.65f,
            pan = (normalizedAngle - 0.5f) * 1.4f
        )
    }

    /** Configures countdown or end-of-track sleep timer. */
    fun setSleepTimer(minutes: Int?, stopAtEndOfTrack: Boolean = false) {
        hapticEngine.pulse(currentHapticStrength)
        playbackController.setSleepTimer(minutes, stopAtEndOfTrack)
    }

    /** Updates an ambient layer volume in the soundscape mixer. */
    fun setAmbientLevel(layer: AmbientLayer, level: Float) {
        playbackController.setAmbientLevel(layer, level)
    }

    /** Applies a complete ambient preset mix. */
    fun applySoundscapeMix(levels: Map<AmbientLayer, Float>) {
        hapticEngine.pulse(currentHapticStrength)
        playbackController.applySoundscapeMix(levels)
    }
}
