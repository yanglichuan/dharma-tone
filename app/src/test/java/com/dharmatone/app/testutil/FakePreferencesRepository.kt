package com.dharmatone.app.testutil

import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.ReverbSpace
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.ThemeMode
import com.dharmatone.app.domain.model.TuningStandard
import com.dharmatone.app.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory [PreferencesRepository] test double with configurable write-failure injection.
 */
class FakePreferencesRepository(
    initialPreferences: AppPreferences = AppPreferences()
) : PreferencesRepository {

    private val backingFlow = MutableStateFlow(initialPreferences)
    var shouldThrowOnWrite: Boolean = false

    override val preferencesFlow: Flow<AppPreferences> = backingFlow

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        updateOrThrow { current -> current.copy(themeMode = themeMode) }
    }

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) {
        val strength = if (isEnabled) HapticStrength.GENTLE else HapticStrength.OFF
        updateHapticStrength(strength)
    }

    override suspend fun updateHapticStrength(strength: HapticStrength) {
        updateOrThrow { current -> current.copy(hapticStrength = strength) }
    }

    override suspend fun updateTuningStandard(standard: TuningStandard) {
        updateOrThrow { current -> current.copy(tuningStandard = standard) }
    }

    override suspend fun updateReverbSpace(reverbSpace: ReverbSpace) {
        updateOrThrow { current -> current.copy(reverbSpace = reverbSpace) }
    }

    override suspend fun updateVisualStyle(visualStyle: StageVisualStyle) {
        updateOrThrow { current -> current.copy(visualStyle = visualStyle) }
    }

    override suspend fun updateReducedMotion(isReduced: Boolean) {
        updateOrThrow { current -> current.copy(isReducedMotion = isReduced) }
    }

    override suspend fun updateLyricAnnotationVisible(isVisible: Boolean) {
        updateOrThrow { current -> current.copy(isLyricAnnotationVisible = isVisible) }
    }

    override suspend fun updateBackgroundPlaybackEnabled(isEnabled: Boolean) {
        updateOrThrow { current -> current.copy(isBackgroundPlaybackEnabled = isEnabled) }
    }

    private fun updateOrThrow(transform: (AppPreferences) -> AppPreferences) {
        if (shouldThrowOnWrite) {
            throw IOException("Simulated write failure")
        }
        backingFlow.update(transform)
    }
}
