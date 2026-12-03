package com.dharmatone.app.domain.catalog

import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.ChakraBowlSpec
import com.dharmatone.app.domain.model.DailyFortune
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.LyricLine
import com.dharmatone.app.domain.model.MusicalScoreSpec
import com.dharmatone.app.domain.model.SceneRadio
import com.dharmatone.app.domain.model.ScoreStep
import com.dharmatone.app.domain.model.SequencerTrackSpec
import com.dharmatone.app.domain.model.SoundscapePreset
import com.dharmatone.app.domain.model.TrackCategory

/**
 * Curated offline Buddhist music catalog, sacred melodies, scene radios, and instruments.
 */
object BuddhistMusicCatalog {

    private val D_PENTATONIC = listOf(
        146.83f, 220.00f, 293.66f, 329.63f, 369.99f,
        440.00f, 493.88f, 587.33f, 659.25f, 739.99f
    )
    private val G_PENTATONIC = listOf(
        196.00f, 220.00f, 246.94f, 293.66f, 329.63f,
        392.00f, 440.00f, 493.88f, 587.33f, 659.25f
    )
    private val TIBETAN_OM_SCALE = listOf(
        65.41f, 98.00f, 130.81f, 146.83f, 164.81f,
        196.00f, 220.00f, 261.63f, 329.63f, 392.00f
    )
    private val A_MINOR_PENTATONIC = listOf(
        220.00f, 261.63f, 293.66f, 329.63f, 392.00f,
        440.00f, 523.25f, 587.33f, 659.25f, 783.99f
    )
    private val C_LYDIAN_ZEN = listOf(
        130.81f, 196.00f, 261.63f, 293.66f, 329.63f,
        369.99f, 392.00f, 440.00f, 523.25f, 587.33f
    )

    val tracks: List<BuddhistTrack> = listOf(
        createHeartSutraTrack(),
        createOmManiBowlsTrack(),
        createGreatCompassionTrack(),
        createMedicineBuddhaTrack(),
        createAmitabhaLotusTrack(),
        createColdMountainBellTrack(),
        createBambooZenTrack(),
        createCundiCosmicTrack()
    )

    val soundscapePresets: List<SoundscapePreset> = listOf(
        SoundscapePreset(
            id = "rain_sutra",
            title = "雨夜听经",
            subtitle = "夜雨打蕉与幽谷低鸣",
            levels = mapOf(
                AmbientLayer.RAIN to 0.55f,
                AmbientLayer.DEEP_OM to 0.28f
            )
        ),
        SoundscapePreset(
            id = "snow_bowls",
            title = "雪山颂钵",
            subtitle = "松风拂雪与微风风铃",
            levels = mapOf(
                AmbientLayer.PINE_WIND to 0.48f,
                AmbientLayer.WIND_CHIME to 0.35f,
                AmbientLayer.DEEP_OM to 0.32f
            )
        ),
        SoundscapePreset(
            id = "morning_bell",
            title = "晨钟松风",
            subtitle = "山风清冽伴檐角风铃",
            levels = mapOf(
                AmbientLayer.PINE_WIND to 0.40f,
                AmbientLayer.WIND_CHIME to 0.50f
            )
        ),
        SoundscapePreset(
            id = "tea_stream",
            title = "清泉煮茶",
            subtitle = "山涧清流伴竹林疏雨",
            levels = mapOf(
                AmbientLayer.STREAM to 0.56f,
                AmbientLayer.RAIN to 0.22f
            )
        )
    )

    val sceneRadios: List<SceneRadio> = listOf(
        SceneRadio(
            id = "focus_code",
            title = "净心专注 · 心流编码",
            subtitle = "古琴清弦 + 细雨白噪 · 屏除杂念",
            badge = "高效专注",
            trackId = "heart_sutra",
            tempoMultiplier = 1.0f,
            sleepTimerMinutes = null,
            enableBreathGuide = false,
            ambientLevels = mapOf(AmbientLayer.RAIN to 0.36f),
            accentHex = 0xFFE6B85C
        ),
        SceneRadio(
            id = "deep_sleep",
            title = "深夜助眠 · 渐弱入梦",
            subtitle = "雪域颂钵 + 夜雨 0.8x 舒缓 · 30 分钟定时",
            badge = "安神助眠",
            trackId = "om_mani_bowls",
            tempoMultiplier = 0.8f,
            sleepTimerMinutes = 30,
            enableBreathGuide = true,
            ambientLevels = mapOf(
                AmbientLayer.RAIN to 0.45f,
                AmbientLayer.DEEP_OM to 0.30f
            ),
            accentHex = 0xFF7DD3FC
        ),
        SceneRadio(
            id = "morning_meditation",
            title = "早课静坐 · 呼吸引导",
            subtitle = "琉璃净光 + 呼吸节奏光环 · 清晨唤醒",
            badge = "晨间正念",
            trackId = "medicine_buddha",
            tempoMultiplier = 1.0f,
            sleepTimerMinutes = 20,
            enableBreathGuide = true,
            ambientLevels = mapOf(
                AmbientLayer.PINE_WIND to 0.32f,
                AmbientLayer.WIND_CHIME to 0.38f
            ),
            accentHex = 0xFF34D399
        ),
        SceneRadio(
            id = "anxiety_relief",
            title = "舒缓焦虑 · 六字观照",
            subtitle = "清泉竹箫 + 温和呼吸引导 · 平复心绪",
            badge = "减压放松",
            trackId = "bamboo_zen",
            tempoMultiplier = 0.85f,
            sleepTimerMinutes = null,
            enableBreathGuide = true,
            ambientLevels = mapOf(
                AmbientLayer.STREAM to 0.42f,
                AmbientLayer.PINE_WIND to 0.24f
            ),
            accentHex = 0xFFF472B6
        )
    )

    val chakraBowls: List<ChakraBowlSpec> = listOf(
        ChakraBowlSpec(0, "海底轮 · 根固", "C4", 261.63f, 0xFFE05A47),
        ChakraBowlSpec(1, "脐轮 · 柔水", "D4", 293.66f, 0xFFF59E0B),
        ChakraBowlSpec(2, "太阳轮 · 明光", "E4", 329.63f, 0xFFE6B85C),
        ChakraBowlSpec(3, "心轮 · 慈悲", "G4", 392.00f, 0xFF34D399),
        ChakraBowlSpec(4, "喉轮 · 妙音", "A4", 440.00f, 0xFF38BDF8),
        ChakraBowlSpec(5, "眉心轮 · 澄明", "C5", 523.25f, 0xFF818CF8),
        ChakraBowlSpec(6, "顶轮 · 空寂", "D5", 587.33f, 0xFFC084FC)
    )

    val lotusHarpStrings: List<Pair<String, Float>> = listOf(
        "宫 D4" to 293.66f,
        "商 E4" to 329.63f,
        "角 F#4" to 369.99f,
        "徵 A4" to 440.00f,
        "羽 B4" to 493.88f,
        "清宫 D5" to 587.33f,
        "清商 E5" to 659.25f
    )

    val sequencerTracks: List<SequencerTrackSpec> = listOf(
        SequencerTrackSpec(0, "檀香木鱼", InstrumentTone.WOOD_CLAPPER, 392.0f, 0xFFE6B85C),
        SequencerTrackSpec(1, "古刹铜钟", InstrumentTone.TEMPLE_BELL, 220.0f, 0xFFC84B31),
        SequencerTrackSpec(2, "大殿禅鼓", InstrumentTone.TEMPLE_DRUM, 110.0f, 0xFFF59E0B),
        SequencerTrackSpec(3, "琉璃编磬", InstrumentTone.JADE_CHIME, 587.33f, 0xFF34D399)
    )

    val dailyFortunes: List<DailyFortune> = listOf(
        DailyFortune(1, "上上莲签", "水穷云起", "行到水穷处，坐看云起时", "今日宜静听一曲《心经》，于纷繁事务中留白三刻。", "heart_sutra"),
        DailyFortune(2, "清净妙签", "一音菩提", "一花一世界，一音一菩提", "遇事不急不躁，深呼长吸之间自有答案浮现。", "bamboo_zen"),
        DailyFortune(3, "圆融吉签", "心无挂碍", "心无挂碍，无有恐怖", "放下多余比较与内耗，专注于当下正在做的一件事。", "om_mani_bowls"),
        DailyFortune(4, "琉璃瑞签", "内外明澈", "身如琉璃，内外明澈", "适合整理桌面与思绪，给身心一次温润的重启。", "medicine_buddha"),
        DailyFortune(5, "自在禅签", "竹影无尘", "竹影扫阶尘不动，月穿潭底水无痕", "外境虽忙而心可静，试着调入「雨夜听经」声景。", "cold_mountain_bell"),
        DailyFortune(6, "慈心福签", "柔声生光", "柔声一念，万物生光", "今天对身边人与自己都多一份包容与柔和。", "great_compassion"),
        DailyFortune(7, "净土安签", "八功德水", "八功德水，莲开见佛", "晚间宜早休，开启 30 分钟定时伴眠让思绪归零。", "amitabha_lotus"),
        DailyFortune(8, "星海悟签", "一念澄清", "万法归宗，一念澄清", "宜敲击颂钵三声再启日程，心定则事事顺遂。", "cundi_cosmic"),
        DailyFortune(9, "松风慧签", "仁者心动", "风动幡动，仁者心动", "面对复杂难题时，不妨先起身喝杯热茶听风两分钟。", "bamboo_zen"),
        DailyFortune(10, "金莲和签", "人间好时", "春有百花秋有月，夏有凉风冬有雪", "若无闲事挂心头，便是人间好时节。", "heart_sutra"),
        DailyFortune(11, "晨钟明签", "闻钟慧生", "闻钟声，烦恼轻，智慧长", "清晨静坐十呼吸，让清亮钟声唤醒一整天的专注。", "cold_mountain_bell"),
        DailyFortune(12, "圆满吉签", "千江印月", "千江有水千江月，万里无云万里天", "愿你所求皆化作从容与欢喜，所行皆坦途。", "om_mani_bowls")
    )

    /** Resolves a track by [trackId], falling back to the primary default track. */
    fun findTrackById(trackId: String): BuddhistTrack {
        return tracks.firstOrNull { track -> track.id == trackId } ?: tracks.first()
    }

    /** Resolves a fortune slip by [fortuneId], or picks deterministically from [dateKey]. */
    fun resolveDailyFortune(dateKey: String, fortuneId: Int?): DailyFortune {
        if (fortuneId != null) {
            dailyFortunes.firstOrNull { fortune -> fortune.id == fortuneId }?.let { return it }
        }
        val index = (dateKey.hashCode() and Int.MAX_VALUE) % dailyFortunes.size
        return dailyFortunes[index]
    }

    private fun createHeartSutraTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "heart_sutra",
            title = "心经·般若净韵",
            subtitle = "古琴清弦 · 梵呗心经",
            sanskritTag = "Prajñāpāramitā",
            category = TrackCategory.CHANTS,
            durationSeconds = 240,
            emblemIndex = 0,
            primaryHex = 0xFFE6B85C,
            secondaryHex = 0xFFC84B31,
            zenVerse = "照见五蕴皆空，度一切苦厄",
            lyrics = listOf(
                LyricLine(0.00f, "观自在菩萨，行深般若波罗蜜多时", "Guān zì zài pú sà · 深观自在，照见真实"),
                LyricLine(0.14f, "照见五蕴皆空，度一切苦厄", "Zhào jiàn wǔ yùn jiē kōng · 识破执念，心境澄明"),
                LyricLine(0.28f, "色不异空，空不异色，色即是空，空即是色", "Sè bù yì kōng · 万象流转，本自圆融"),
                LyricLine(0.42f, "是诸法空相，不生不灭，不垢不净，不增不减", "Bù shēng bù miè · 本心清净，不为外境动摇"),
                LyricLine(0.58f, "心无挂碍，无挂碍故，无有恐怖", "Xīn wú guà ài · 放下焦虑，安住当下"),
                LyricLine(0.74f, "远离颠倒梦想，究竟涅槃", "Yuǎn lí diān dǎo · 静定明澈，无忧无怖"),
                LyricLine(0.88f, "揭谛揭谛，波罗揭谛，波罗僧揭谛，菩提萨婆诃", "Gate Gate Pāragate · 愿渡彼岸，圆满自在")
            ),
            score = MusicalScoreSpec(
                baseBpm = 64,
                stepsPerBeat = 2,
                scaleFrequenciesHz = D_PENTATONIC,
                leadInstrument = InstrumentTone.GUQIN_PLUCK,
                padInstrument = InstrumentTone.OM_CHOIR_PAD,
                accentInstrument = InstrumentTone.TEMPLE_BELL,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(2, null, 3, 5, 7, null, 5, 3, 5, null, 6, 5, 3, null, 2, null,
                        5, null, 7, 8, 7, null, 5, 3, 2, null, 3, 5, 3, null, 2, null),
                    bellEvery = 16,
                    woodEvery = 4
                ),
                droneNoteIndices = listOf(0, 1, 0, 2)
            ),
            suggestedAmbience = mapOf(AmbientLayer.RAIN to 0.32f, AmbientLayer.DEEP_OM to 0.20f)
        )
    }

    private fun createOmManiBowlsTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "om_mani_bowls",
            title = "六字大明咒·雪域颂钵",
            subtitle = "西藏颂钵 · 嗡嘛呢呗咪吽",
            sanskritTag = "ॐ मणि पद्मे हूँ",
            category = TrackCategory.SINGING_BOWLS,
            durationSeconds = 300,
            emblemIndex = 1,
            primaryHex = 0xFF38BDF8,
            secondaryHex = 0xFFE6B85C,
            zenVerse = "唵嘛呢叭咪吽 · 六字真言共振身心",
            lyrics = listOf(
                LyricLine(0.00f, "唵 (Oṃ) · 礼敬法报化三身", "净化傲慢 · 如晨曦破晓"),
                LyricLine(0.17f, "嘛 (Ma) · 悲悯慈怀", "净化嫉妒 · 心水澄澈如镜"),
                LyricLine(0.34f, "呢 (Ni) · 自在明觉", "净化执著 · 断除纷繁躁动"),
                LyricLine(0.51f, "叭 (Pad) · 莲华清净", "净化愚痴 · 慧光朗照十方"),
                LyricLine(0.68f, "咪 (Me) · 大舍无我", "净化吝啬 · 心量宽广如海"),
                LyricLine(0.84f, "吽 (Hūṃ) · 一心安住", "净化嗔恚 · 万籁归于寂静")
            ),
            score = MusicalScoreSpec(
                baseBpm = 52,
                stepsPerBeat = 2,
                scaleFrequenciesHz = TIBETAN_OM_SCALE,
                leadInstrument = InstrumentTone.SINGING_BOWL,
                padInstrument = InstrumentTone.OM_CHOIR_PAD,
                accentInstrument = InstrumentTone.TEMPLE_BELL,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(2, null, null, 5, null, null, 7, null, 5, null, 4, null, 2, null, null, null,
                        5, null, null, 8, null, null, 7, null, 6, null, 5, null, 2, null, null, null),
                    bellEvery = 8,
                    woodEvery = 0
                ),
                droneNoteIndices = listOf(0, 1, 0, 2)
            ),
            suggestedAmbience = mapOf(AmbientLayer.PINE_WIND to 0.35f, AmbientLayer.DEEP_OM to 0.40f)
        )
    }

    private fun createGreatCompassionTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "great_compassion",
            title = "大悲净水·观音灵韵",
            subtitle = "寒山竹箫 · 甘露遍洒",
            sanskritTag = "Mahākaruṇā Dhāraṇī",
            category = TrackCategory.CHANTS,
            durationSeconds = 260,
            emblemIndex = 2,
            primaryHex = 0xFF34D399,
            secondaryHex = 0xFF0EA5E9,
            zenVerse = "千处祈求千处应，苦海常作度人舟",
            lyrics = listOf(
                LyricLine(0.00f, "南无喝啰怛那哆啰夜耶", "Namo ratna-trayāya · 礼敬三宝清净源头"),
                LyricLine(0.18f, "南无阿唎耶，婆卢羯帝烁钵啰耶", "Avalokiteśvarāya · 观音大士垂怜"),
                LyricLine(0.36f, "菩提萨埵婆耶，摩诃萨埵婆耶", "Bodhisattvāya · 慈悲大勇之心"),
                LyricLine(0.54f, "摩诃迦卢尼迦耶，唵萨皤啰罚曳", "Mahākāruṇikāya · 杨枝净水遍洒十方"),
                LyricLine(0.72f, "南无悉吉栗埵伊蒙阿唎耶", "礼敬圣观自在 · 抚平一切忧惧"),
                LyricLine(0.86f, "娑婆诃 · 圆满成就，安乐吉祥", "Svāhā · 一念慈柔，处处平安")
            ),
            score = MusicalScoreSpec(
                baseBpm = 68,
                stepsPerBeat = 2,
                scaleFrequenciesHz = G_PENTATONIC,
                leadInstrument = InstrumentTone.BAMBOO_FLUTE,
                padInstrument = InstrumentTone.OM_CHOIR_PAD,
                accentInstrument = InstrumentTone.JADE_CHIME,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(5, null, 6, 7, 5, null, 3, null, 4, 5, 3, null, 1, null, null, null,
                        3, null, 5, 7, 8, null, 7, 6, 5, null, 3, 4, 5, null, null, null),
                    bellEvery = 16,
                    woodEvery = 4
                ),
                droneNoteIndices = listOf(0, 3, 0, 1)
            ),
            suggestedAmbience = mapOf(AmbientLayer.STREAM to 0.42f, AmbientLayer.WIND_CHIME to 0.25f)
        )
    }

    private fun createMedicineBuddhaTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "medicine_buddha",
            title = "药师琉璃·净光禅乐",
            subtitle = "琉璃编磬 · 涤尘愈心",
            sanskritTag = "Bhaiṣajyaguru",
            category = TrackCategory.SINGING_BOWLS,
            durationSeconds = 220,
            emblemIndex = 3,
            primaryHex = 0xFF2DD4BF,
            secondaryHex = 0xFF818CF8,
            zenVerse = "愿我来世得菩提时，身如琉璃，内外明澈",
            lyrics = listOf(
                LyricLine(0.00f, "南无薄伽伐帝，鞞杀社窭噜", "礼敬东方净琉璃世界药师琉璃光如来"),
                LyricLine(0.24f, "薛琉璃钵喇婆喝啰阇也", "身如清净琉璃，光耀无垢无瑕"),
                LyricLine(0.48f, "怛他揭多耶，阿啰喝帝，三藐三勃陀耶", "如来正等正觉 · 疗愈身心疲惫"),
                LyricLine(0.72f, "怛侄他，唵鞞杀逝，鞞杀逝", "Oṃ bhaiṣajye · 愿一切疾苦焦虑悉皆消融"),
                LyricLine(0.88f, "鞞杀社，三没揭帝，莎诃", "药师光明圆满 · 身心康宁喜乐")
            ),
            score = MusicalScoreSpec(
                baseBpm = 60,
                stepsPerBeat = 2,
                scaleFrequenciesHz = C_LYDIAN_ZEN,
                leadInstrument = InstrumentTone.JADE_CHIME,
                padInstrument = InstrumentTone.OM_CHOIR_PAD,
                accentInstrument = InstrumentTone.SINGING_BOWL,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(2, null, 4, 5, 6, null, 8, null, 6, 5, 4, null, 2, null, null, null,
                        4, null, 6, 8, 9, null, 8, 6, 5, null, 4, 3, 2, null, null, null),
                    bellEvery = 8,
                    woodEvery = 0
                ),
                droneNoteIndices = listOf(0, 1, 2, 1)
            ),
            suggestedAmbience = mapOf(AmbientLayer.WIND_CHIME to 0.36f, AmbientLayer.PINE_WIND to 0.25f)
        )
    }

    private fun createAmitabhaLotusTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "amitabha_lotus",
            title = "净土莲池·阿弥陀佛",
            subtitle = "古琴木鱼 · 七宝莲台",
            sanskritTag = "Amitābha · 無量光",
            category = TrackCategory.CHANTS,
            durationSeconds = 250,
            emblemIndex = 4,
            primaryHex = 0xFFF472B6,
            secondaryHex = 0xFFE6B85C,
            zenVerse = "一句弥陀无量光，千朵莲华次第开",
            lyrics = listOf(
                LyricLine(0.00f, "南无阿弥陀佛 · 无量光，无量寿", "Namo Amitābhāya · 心怀光明与温暖"),
                LyricLine(0.25f, "七宝池中，八功德水充满其中", "水波轻柔荡漾，微风吹动宝树"),
                LyricLine(0.50f, "青色青光，黄色黄光，赤色赤光，白色白光", "微妙香洁，各安其位，不争不乱"),
                LyricLine(0.75f, "南无阿弥陀佛 · 念念相续，归心安处", "一念清净，当下便是极乐莲池")
            ),
            score = MusicalScoreSpec(
                baseBpm = 66,
                stepsPerBeat = 2,
                scaleFrequenciesHz = A_MINOR_PENTATONIC,
                leadInstrument = InstrumentTone.GUQIN_PLUCK,
                padInstrument = InstrumentTone.OM_CHOIR_PAD,
                accentInstrument = InstrumentTone.WOOD_CLAPPER,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(5, null, 4, 3, 2, null, 3, 4, 5, null, 7, 6, 5, null, null, null,
                        6, null, 7, 8, 7, null, 5, 4, 3, null, 2, 1, 0, null, null, null),
                    bellEvery = 16,
                    woodEvery = 2
                ),
                droneNoteIndices = listOf(0, 3, 2, 0)
            ),
            suggestedAmbience = mapOf(AmbientLayer.STREAM to 0.35f, AmbientLayer.RAIN to 0.20f)
        )
    }

    private fun createColdMountainBellTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "cold_mountain_bell",
            title = "寒山钟声·古刹暮鼓",
            subtitle = "青铜古钟 · 松涛禅意",
            sanskritTag = "Temple Bell · 暮鼓晨钟",
            category = TrackCategory.INSTRUMENTAL,
            durationSeconds = 280,
            emblemIndex = 5,
            primaryHex = 0xFFD97706,
            secondaryHex = 0xFF78350F,
            zenVerse = "姑苏城外寒山寺，夜半钟声到客船",
            lyrics = listOf(
                LyricLine(0.00f, "暮云收尽溢清寒，古刹铜钟第一声", "钟声沉稳浑厚，穿透层林山雾"),
                LyricLine(0.28f, "闻钟声，烦恼轻，智慧长，菩提生", "每一声余韵散开，带走心头尘劳"),
                LyricLine(0.56f, "松风吹解带，山月照弹琴", "独坐幽篁或静卧床榻，心域豁然开朗"),
                LyricLine(0.80f, "万里无云万里天，独留余韵绕寒山", "钟止而意未尽，归于万籁俱寂")
            ),
            score = MusicalScoreSpec(
                baseBpm = 50,
                stepsPerBeat = 2,
                scaleFrequenciesHz = D_PENTATONIC,
                leadInstrument = InstrumentTone.TEMPLE_BELL,
                padInstrument = InstrumentTone.OM_CHOIR_PAD,
                accentInstrument = InstrumentTone.TEMPLE_DRUM,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(2, null, null, null, 5, null, null, null, 3, null, null, 2, 1, null, null, null,
                        5, null, null, null, 7, null, null, 5, 3, null, null, 2, 0, null, null, null),
                    bellEvery = 16,
                    woodEvery = 8
                ),
                droneNoteIndices = listOf(0, 1, 0, 1)
            ),
            suggestedAmbience = mapOf(AmbientLayer.PINE_WIND to 0.45f, AmbientLayer.RAIN to 0.25f)
        )
    }

    private fun createBambooZenTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "bamboo_zen",
            title = "空谷幽兰·竹林听禅",
            subtitle = "紫竹洞箫 · 晨露山涧",
            sanskritTag = "Śūnyatā · 空灵幽境",
            category = TrackCategory.INSTRUMENTAL,
            durationSeconds = 210,
            emblemIndex = 6,
            primaryHex = 0xFF10B981,
            secondaryHex = 0xFFA7F3D0,
            zenVerse = "空山新雨后，天气晚来秋；竹喧归浣女，莲动下渔舟",
            lyrics = listOf(
                LyricLine(0.00f, "深林人不知，明月来相照", "竹影摇曳，山间清风徐徐"),
                LyricLine(0.26f, "掬水月在手，弄花香满衣", "箫声随溪水起伏，清丽而不张扬"),
                LyricLine(0.54f, "溪声便是广长舌，山色岂非清净身", "自然万籁本身即是无声说法"),
                LyricLine(0.80f, "坐看云卷云舒，心与竹林同呼吸", "卸下紧绷肩颈，轻吸一口山林清气")
            ),
            score = MusicalScoreSpec(
                baseBpm = 74,
                stepsPerBeat = 2,
                scaleFrequenciesHz = G_PENTATONIC,
                leadInstrument = InstrumentTone.BAMBOO_FLUTE,
                padInstrument = InstrumentTone.GUQIN_PLUCK,
                accentInstrument = InstrumentTone.JADE_CHIME,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(3, 5, 6, null, 8, null, 7, 5, 3, null, 2, 3, 5, null, null, null,
                        5, 6, 8, null, 9, null, 8, 6, 5, 3, 2, null, 3, null, null, null),
                    bellEvery = 16,
                    woodEvery = 0
                ),
                droneNoteIndices = listOf(0, 3, 4, 0)
            ),
            suggestedAmbience = mapOf(AmbientLayer.STREAM to 0.48f, AmbientLayer.PINE_WIND to 0.30f)
        )
    }

    private fun createCundiCosmicTrack(): BuddhistTrack {
        return BuddhistTrack(
            id = "cundi_cosmic",
            title = "准提星海·空明梵光",
            subtitle = "空灵天籁 · 432Hz 颂钵",
            sanskritTag = "Cundī · 星尘观照",
            category = TrackCategory.NATURE_ZEN,
            durationSeconds = 270,
            emblemIndex = 7,
            primaryHex = 0xFFA78BFA,
            secondaryHex = 0xFF38BDF8,
            zenVerse = "稽首皈依苏悉帝，头面顶礼七俱胝",
            lyrics = listOf(
                LyricLine(0.00f, "稽首皈依苏悉帝，头面顶礼七俱胝", "收摄散乱目光，观想星海微光"),
                LyricLine(0.25f, "我今称赞大准提，惟愿慈悲垂加护", "如置身无垠穹顶之下，轻盈漂浮"),
                LyricLine(0.50f, "南无飒哆喃，三藐三勃陀俱胝喃", "声波化作金色星环，环绕静谧心轮"),
                LyricLine(0.75f, "怛侄他，唵折戾主戾准提娑婆诃", "一切纷扰归于宇宙长风，安然入定")
            ),
            score = MusicalScoreSpec(
                baseBpm = 56,
                stepsPerBeat = 2,
                scaleFrequenciesHz = TIBETAN_OM_SCALE,
                leadInstrument = InstrumentTone.SINGING_BOWL,
                padInstrument = InstrumentTone.OM_CHOIR_PAD,
                accentInstrument = InstrumentTone.JADE_CHIME,
                melodySteps = buildContemplativePhrase(
                    indices = listOf(4, null, 6, null, 8, null, 7, null, 5, null, 4, null, 2, null, null, null,
                        5, null, 7, null, 9, null, 8, null, 6, null, 5, null, 4, null, null, null),
                    bellEvery = 8,
                    woodEvery = 0
                ),
                droneNoteIndices = listOf(0, 2, 1, 0)
            ),
            suggestedAmbience = mapOf(AmbientLayer.DEEP_OM to 0.42f, AmbientLayer.WIND_CHIME to 0.34f)
        )
    }

    private fun buildContemplativePhrase(
        indices: List<Int?>,
        bellEvery: Int,
        woodEvery: Int
    ): List<ScoreStep> {
        return indices.mapIndexed { stepIndex, noteIndex ->
            val duration = if (noteIndex != null) {
                var restCount = 1
                var cursor = stepIndex + 1
                while (cursor < indices.size && indices[cursor] == null && restCount < 3) {
                    restCount++
                    cursor++
                }
                restCount
            } else {
                1
            }
            ScoreStep(
                noteIndex = noteIndex,
                durationSteps = duration,
                velocity = if (stepIndex % 8 == 0) 0.88f else 0.72f,
                hasAccentBell = bellEvery > 0 && stepIndex % bellEvery == 0,
                hasWoodPulse = woodEvery > 0 && stepIndex % woodEvery == 0
            )
        }
    }
}
