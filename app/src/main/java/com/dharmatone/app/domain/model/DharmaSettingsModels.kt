package com.dharmatone.app.domain.model

/**
 * Reference tuning frequency standard for synthesized Buddhist instruments.
 */
enum class TuningStandard(
    val storageKey: String,
    val baseA4Hz: Float,
    val displayName: String,
    val subtitle: String
) {
    SACRED_432(
        storageKey = "432hz",
        baseA4Hz = 432f,
        displayName = "432 Hz 禅音",
        subtitle = "柔和温润的冥想调律"
    ),
    CONCERT_440(
        storageKey = "440hz",
        baseA4Hz = 440f,
        displayName = "440 Hz 标准",
        subtitle = "通透明亮的传统音高"
    );

    /** Ratio applied to 440 Hz reference pitches. */
    val pitchMultiplier: Float
        get() = baseA4Hz / CONCERT_A4_HZ

    companion object {
        private const val CONCERT_A4_HZ = 440f

        /** Resolves a persisted key into [TuningStandard], defaulting to [SACRED_432]. */
        fun fromStorageKey(rawKey: String?): TuningStandard {
            return entries.firstOrNull { standard -> standard.storageKey == rawKey } ?: SACRED_432
        }
    }
}

/**
 * Spatial acoustic reverberation preset applied across the stereo mixer.
 */
enum class ReverbSpace(
    val storageKey: String,
    val wetMix: Float,
    val displayName: String
) {
    DRY("dry", 0f, "近景清音"),
    ZEN_ROOM("zen_room", 0.30f, "竹林禅房"),
    TEMPLE_HALL("temple_hall", 0.58f, "古刹大殿");

    companion object {
        /** Resolves a persisted key into [ReverbSpace], defaulting to [ZEN_ROOM]. */
        fun fromStorageKey(rawKey: String?): ReverbSpace {
            return entries.firstOrNull { space -> space.storageKey == rawKey } ?: ZEN_ROOM
        }
    }
}

/**
 * Tactile haptic feedback intensity for instrument hits and playback gestures.
 */
enum class HapticStrength(
    val storageKey: String,
    val displayName: String,
    val durationMs: Long,
    val amplitude: Int
) {
    OFF("off", "关闭", 0L, 0),
    GENTLE("gentle", "轻柔", 14L, 75),
    BALANCED("balanced", "适中", 24L, 145);

    companion object {
        /** Resolves a persisted key into [HapticStrength], defaulting to [GENTLE]. */
        fun fromStorageKey(rawKey: String?): HapticStrength {
            return entries.firstOrNull { strength -> strength.storageKey == rawKey } ?: GENTLE
        }
    }
}

/**
 * Visual shader-like mandala aura rendered on the player stage.
 */
enum class StageVisualStyle(
    val storageKey: String,
    val displayName: String,
    val description: String
) {
    GOLDEN_MANDALA("golden_mandala", "金莲曼陀罗", "庄严金色莲瓣与轮回圣光"),
    JADE_RIPPLE("jade_ripple", "琉璃水波", "澄明碧玉水纹与净心光晕"),
    COSMIC_LOTUS("cosmic_lotus", "星海梵光", "深邃星尘粒子与极光频谱");

    companion object {
        /** Resolves a persisted key into [StageVisualStyle], defaulting to [GOLDEN_MANDALA]. */
        fun fromStorageKey(rawKey: String?): StageVisualStyle {
            return entries.firstOrNull { style -> style.storageKey == rawKey } ?: GOLDEN_MANDALA
        }
    }
}

/**
 * Queue progression strategy during continuous music playback.
 */
enum class RepeatMode(
    val storageKey: String,
    val displayName: String
) {
    LIST_LOOP("list_loop", "列表循环"),
    SINGLE_LOOP("single_loop", "单曲循环"),
    SHUFFLE("shuffle", "随缘漫听");

    /** Cycles to the next [RepeatMode] in user-facing order. */
    fun nextMode(): RepeatMode {
        val allModes = entries
        return allModes[(ordinal + 1) % allModes.size]
    }

    companion object {
        /** Resolves a persisted key into [RepeatMode], defaulting to [LIST_LOOP]. */
        fun fromStorageKey(rawKey: String?): RepeatMode {
            return entries.firstOrNull { mode -> mode.storageKey == rawKey } ?: LIST_LOOP
        }
    }
}
