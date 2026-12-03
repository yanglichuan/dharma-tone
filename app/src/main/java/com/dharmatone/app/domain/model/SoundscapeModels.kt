package com.dharmatone.app.domain.model

/**
 * Independent real-time ambient sound layers mixable over Buddhist music.
 */
enum class AmbientLayer(
    val storageKey: String,
    val displayName: String,
    val subtitle: String
) {
    RAIN("rain", "古刹夜雨", "檐阶细雨沙沙"),
    PINE_WIND("pine_wind", "林间松风", "山岚穿林轻拂"),
    STREAM("stream", "山涧清泉", "潺潺溪涧滴水"),
    WIND_CHIME("wind_chime", "檐角风铃", "五音清脆余韵"),
    DEEP_OM("deep_om", "幽谷梵鸣", "低频共鸣禅定")
}

/**
 * One-tap soundscape mixer configuration.
 */
data class SoundscapePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val levels: Map<AmbientLayer, Float>
)

/**
 * Curated listening scene configuring track, ambience, tempo, timer, and breath guidance.
 */
data class SceneRadio(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val trackId: String,
    val tempoMultiplier: Float,
    val sleepTimerMinutes: Int?,
    val enableBreathGuide: Boolean,
    val ambientLevels: Map<AmbientLayer, Float>,
    val accentHex: Long
)
