package com.dharmatone.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Mindfulness progression realms unlocked through cumulative listening minutes.
 */
enum class CultivationRealm(
    val level: Int,
    val title: String,
    val minMinutes: Int,
    val description: String
) {
    INITIATE(1, "初闻梵音", 0, "一念清净，初入妙音禅门"),
    SERENE_LISTENER(2, "净心听禅", 15, "心随曲转，涤除尘嚣杂念"),
    LOTUS_MINDFUL(3, "莲台悟韵", 45, "呼吸相和，观照念念澄明"),
    DORMANT_SAGE(4, "妙音居士", 120, "音景自调，行住坐卧皆禅"),
    VALLEY_MASTER(5, "空谷禅师", 300, "静听松风，心印无生法音"),
    ONE_WITH_SOUND(6, "万籁归心", 600, "境随心转，处处皆是莲台")
}

/**
 * Poetic daily Zen music fortune slip drawn once per day or anytime on demand.
 */
data class DailyFortune(
    val id: Int,
    val signLevel: String,
    val title: String,
    val verse: String,
    val advice: String,
    val luckyTrackId: String
)

/**
 * User-created custom playlist persisted locally via DataStore JSON.
 */
@Serializable
data class CustomPlaylist(
    val id: String,
    val name: String,
    val trackIds: List<String> = emptyList(),
    val createdAtEpochMs: Long = 0L
)

/**
 * Daily aggregated mindfulness practice record.
 */
@Serializable
data class DailyPracticeRecord(
    val dateKey: String,
    val listeningSeconds: Int = 0,
    val instrumentHits: Int = 0,
    val mantraCycles: Int = 0
)

/**
 * Persisted cultivation journey, playlists, favorites, and sequencer pattern.
 */
@Serializable
data class UserProgress(
    val totalListeningSeconds: Long = 0L,
    val totalInstrumentHits: Long = 0L,
    val favoriteTrackIds: Set<String> = setOf("heart_sutra", "om_mani_bowls"),
    val playlists: List<CustomPlaylist> = emptyList(),
    val dailyRecords: List<DailyPracticeRecord> = emptyList(),
    val lastFortuneDateKey: String? = null,
    val lastFortuneId: Int? = null,
    val sequencerRows: List<List<Boolean>> = defaultSequencerRows(),
    val sequencerBpm: Int = 72
) {
    companion object {
        const val SEQUENCER_ROW_COUNT = 4
        const val SEQUENCER_STEP_COUNT = 8

        /** Default contemplative temple percussion pattern across 4 instruments x 8 steps. */
        fun defaultSequencerRows(): List<List<Boolean>> = listOf(
            listOf(true, false, true, false, true, false, true, false),   // Wood clapper
            listOf(true, false, false, false, false, false, false, false), // Temple bell
            listOf(false, false, false, false, true, false, false, false), // Temple drum
            listOf(false, false, true, false, false, false, true, false)   // Jade chime
        )
    }
}

/**
 * Playable instrument workspaces inside the interactive Dharma Studio tab.
 */
enum class PlayableInstrumentKind(
    val displayName: String,
    val subtitle: String
) {
    SINGING_BOWLS("七轮颂钵", "轻触敲击 · 长按画圆摩擦起鸣"),
    LOTUS_HARP("七弦莲琴", "单指点拨 · 滑动扫弦五音涟漪"),
    TEMPLE_PERCUSSION("禅韵编曲机", "木鱼铜磬禅鼓 · 自编节奏循环"),
    JADE_CHIMES("大殿钟磬", "五音琉璃编磬 · 古刹洪钟回响")
}

/**
 * Specification for a single Tibetan chakra singing bowl in the studio.
 */
data class ChakraBowlSpec(
    val index: Int,
    val chakraName: String,
    val noteLabel: String,
    val baseFrequencyHz: Float,
    val accentHex: Long
)

/**
 * Row metadata for the interactive 4x8 Zen rhythm sequencer.
 */
data class SequencerTrackSpec(
    val rowIndex: Int,
    val label: String,
    val tone: InstrumentTone,
    val pitchHz: Float,
    val accentHex: Long
)
