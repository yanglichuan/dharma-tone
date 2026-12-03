package com.dharmatone.app.domain.model

/**
 * Classification tabs in the Buddhist music library.
 */
enum class TrackCategory(val displayName: String) {
    ALL("全部"),
    FAVORITES("收藏"),
    CHANTS("梵呗诵经"),
    SINGING_BOWLS("藏传颂钵"),
    INSTRUMENTAL("禅修器乐"),
    NATURE_ZEN("自然净心")
}

/**
 * Real-time DSP synthesized instruments supporting both sequencer tracks and live play.
 */
enum class InstrumentTone(val displayName: String) {
    GUQIN_PLUCK("古琴清弦"),
    BAMBOO_FLUTE("寒山竹箫"),
    SINGING_BOWL("雪域颂钵"),
    TEMPLE_BELL("古刹铜钟"),
    JADE_CHIME("琉璃编磬"),
    OM_CHOIR_PAD("深沉梵唱"),
    WOOD_CLAPPER("檀香木鱼"),
    TEMPLE_DRUM("大殿禅鼓")
}

/**
 * Single synchronized verse line displayed on the player mandala stage.
 */
data class LyricLine(
    val startRatio: Float,
    val text: String,
    val annotation: String
)

/**
 * One quantized step inside a track's procedural musical score.
 */
data class ScoreStep(
    val noteIndex: Int? = null,
    val durationSteps: Int = 1,
    val velocity: Float = 0.78f,
    val hasAccentBell: Boolean = false,
    val hasWoodPulse: Boolean = false
)

/**
 * Complete procedural score specification rendered in real time by the DSP synthesizer.
 */
data class MusicalScoreSpec(
    val baseBpm: Int,
    val stepsPerBeat: Int,
    val scaleFrequenciesHz: List<Float>,
    val leadInstrument: InstrumentTone,
    val padInstrument: InstrumentTone,
    val accentInstrument: InstrumentTone,
    val melodySteps: List<ScoreStep>,
    val droneNoteIndices: List<Int>
)

/**
 * Rich Buddhist music composition with synchronized lyrics, artwork palette, and DSP score.
 */
data class BuddhistTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val sanskritTag: String,
    val category: TrackCategory,
    val durationSeconds: Int,
    val emblemIndex: Int,
    val primaryHex: Long,
    val secondaryHex: Long,
    val zenVerse: String,
    val lyrics: List<LyricLine>,
    val score: MusicalScoreSpec,
    val suggestedAmbience: Map<AmbientLayer, Float>
)
