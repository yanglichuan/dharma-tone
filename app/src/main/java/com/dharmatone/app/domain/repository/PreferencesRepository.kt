package com.dharmatone.app.domain.repository

import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.ReverbSpace
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.ThemeMode
import com.dharmatone.app.domain.model.TuningStandard
import kotlinx.coroutines.flow.Flow

/**
 * Contract for observing and persisting user-level application preferences.
 */
interface PreferencesRepository {
    val preferencesFlow: Flow<AppPreferences>

    /** Persists the selected [themeMode]. */
    suspend fun updateThemeMode(themeMode: ThemeMode)

    /** Persists whether tactile haptic feedback is active (maps to [HapticStrength]). */
    suspend fun updateHapticsEnabled(isEnabled: Boolean)

    /** Persists tactile haptic strength preset. */
    suspend fun updateHapticStrength(strength: HapticStrength)

    /** Persists tuning frequency standard (`432 Hz` vs `440 Hz`). */
    suspend fun updateTuningStandard(standard: TuningStandard)

    /** Persists spatial reverb depth preset. */
    suspend fun updateReverbSpace(reverbSpace: ReverbSpace)

    /** Persists mandala stage visual style. */
    suspend fun updateVisualStyle(visualStyle: StageVisualStyle)

    /** Persists reduced-motion accessibility preference. */
    suspend fun updateReducedMotion(isReduced: Boolean)

    /** Persists lyric pinyin/annotation visibility. */
    suspend fun updateLyricAnnotationVisible(isVisible: Boolean)

    /** Persists whether background foreground-service playback stays enabled. */
    suspend fun updateBackgroundPlaybackEnabled(isEnabled: Boolean)
}
