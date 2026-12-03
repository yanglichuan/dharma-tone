package com.dharmatone.app.domain.model

/**
 * Immutable user preferences controlling appearance, acoustics, and playback behavior.
 */
data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val hapticStrength: HapticStrength = HapticStrength.GENTLE,
    val tuningStandard: TuningStandard = TuningStandard.SACRED_432,
    val reverbSpace: ReverbSpace = ReverbSpace.ZEN_ROOM,
    val visualStyle: StageVisualStyle = StageVisualStyle.GOLDEN_MANDALA,
    val isReducedMotion: Boolean = false,
    val isLyricAnnotationVisible: Boolean = true,
    val isBackgroundPlaybackEnabled: Boolean = true
) {
    /** Convenience flag reflecting whether tactile haptics are enabled. */
    val isHapticsEnabled: Boolean
        get() = hapticStrength != HapticStrength.OFF
}
