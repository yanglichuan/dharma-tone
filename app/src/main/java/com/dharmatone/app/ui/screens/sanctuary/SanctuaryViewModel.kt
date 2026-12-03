package com.dharmatone.app.ui.screens.sanctuary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmatone.app.core.common.TimeProvider
import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.CultivationRealm
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.ReverbSpace
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.ThemeMode
import com.dharmatone.app.domain.model.TuningStandard
import com.dharmatone.app.domain.model.UserProgress
import com.dharmatone.app.domain.repository.PreferencesRepository
import com.dharmatone.app.domain.repository.UserProgressRepository
import com.dharmatone.app.domain.service.CultivationEngine
import com.dharmatone.app.domain.service.HapticEngine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel aggregating mindfulness journey telemetry and sanctuary preference updates.
 */
class SanctuaryViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val userProgressRepository: UserProgressRepository,
    private val hapticEngine: HapticEngine,
    private val timeProvider: TimeProvider
) : ViewModel() {

    private var currentHapticStrength: HapticStrength = HapticStrength.GENTLE

    val uiState: StateFlow<SanctuaryUiState> = combine(
        preferencesRepository.preferencesFlow,
        userProgressRepository.progressFlow
    ) { prefs: AppPreferences, progress: UserProgress ->
        currentHapticStrength = prefs.hapticStrength
        val todayKey = timeProvider.todayDateKey()
        val realm = CultivationEngine.resolveRealm(progress.totalListeningSeconds)
        val allRealms = CultivationRealm.entries
        val nextRealm = allRealms.getOrNull(allRealms.indexOf(realm) + 1)
        val todaySeconds = progress.dailyRecords
            .firstOrNull { it.dateKey == todayKey }
            ?.listeningSeconds ?: 0

        val todayMinutes = if (todaySeconds > 0) (todaySeconds + 59) / 60 else 0
        val totalMinutes = if (progress.totalListeningSeconds > 0L) {
            ((progress.totalListeningSeconds + 59L) / 60L).toInt()
        } else {
            0
        }

        SanctuaryUiState(
            currentRealm = realm,
            nextRealmTitle = nextRealm?.title,
            realmProgress = CultivationEngine.realmProgressFraction(progress.totalListeningSeconds),
            todayListeningMinutes = todayMinutes,
            totalListeningMinutes = totalMinutes,
            streakDays = CultivationEngine.computeStreakDays(progress.dailyRecords, todayKey),
            totalInstrumentHits = progress.totalInstrumentHits,
            weeklyMinutes = CultivationEngine.buildWeeklyListeningMinutes(progress.dailyRecords, todayKey),
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SanctuaryUiState()
    )

    /** Persists theme mode selection. */
    fun updateThemeMode(mode: ThemeMode) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch { preferencesRepository.updateThemeMode(mode) }
    }

    /** Persists mandala stage visual style. */
    fun updateVisualStyle(style: StageVisualStyle) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch { preferencesRepository.updateVisualStyle(style) }
    }

    /** Persists tuning frequency standard (`432 Hz` vs `440 Hz`). */
    fun updateTuningStandard(standard: TuningStandard) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch { preferencesRepository.updateTuningStandard(standard) }
    }

    /** Persists stereo spatial reverb space. */
    fun updateReverbSpace(space: ReverbSpace) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch { preferencesRepository.updateReverbSpace(space) }
    }

    /** Persists haptic feedback intensity. */
    fun updateHapticStrength(strength: HapticStrength) {
        hapticEngine.pulse(strength)
        viewModelScope.launch { preferencesRepository.updateHapticStrength(strength) }
    }

    /** Persists reduced-motion accessibility switch. */
    fun updateReducedMotion(isReduced: Boolean) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch { preferencesRepository.updateReducedMotion(isReduced) }
    }

    /** Persists lyric annotation/pinyin visibility switch. */
    fun updateLyricAnnotationVisible(isVisible: Boolean) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch { preferencesRepository.updateLyricAnnotationVisible(isVisible) }
    }

    /** Persists background foreground-service playback preference. */
    fun updateBackgroundPlaybackEnabled(isEnabled: Boolean) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch { preferencesRepository.updateBackgroundPlaybackEnabled(isEnabled) }
    }

    /** Resets all mindfulness progress, custom playlists, and sequencer state. */
    fun resetAllProgress() {
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = true)
        viewModelScope.launch { userProgressRepository.resetAllProgress() }
    }
}
