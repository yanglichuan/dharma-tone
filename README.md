# 梵音禅境 · DharmaTone

<p align="center">
  <strong>一款基于 Jetpack Compose + Material 3 打造的交互式佛教音乐与禅境合成 Android 应用</strong><br/>
  100% 离线实时 DSP 多声部合成 · 360° FFT 曼陀罗频谱光环 · 5 层自然音景混音台 · 4 大可演奏法坛乐器 · 432 Hz 禅音调律 · 后台锁屏媒体控制
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white"/>
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white"/>
  <img alt="Min SDK" src="https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?logo=android&logoColor=white"/>
  <img alt="Target SDK" src="https://img.shields.io/badge/Target%20SDK-35-3DDC84?logo=android&logoColor=white"/>
  <img alt="Offline DSP" src="https://img.shields.io/badge/100%25%20Offline-Zero%20External%20Audio-E6B85C"/>
</p>

---

## ✨ 核心功能亮点

### 1. 听禅 · 妙音主舞台（360° 实时 FFT 曼陀罗视觉）
- **交互式曼陀罗黑胶唱盘**：基于 Compose `Canvas` 绘制旋转圣莲曼陀罗，外圈搭载 **256 点 Radix-2 FFT 实时提取的 32 频段对称声学频谱光环**，随音乐泛音同步起伏；轻触中心圆盘即可播放/暂停并迸发涟漪，轻触外环可实时弹奏五音琉璃编磬余韵。
- **三套舞台流光意境**：支持一键切换 **`金莲曼陀罗`**、**`琉璃水波`**、**`星海梵光`**。
- **同步经文/咒语伴读**：内置逐句时间轴同步显示（支持汉字 + 拼音/梵文/白话意译开关），点击下一句可快速跳转至对应段落。
- **呼吸共振光环 & 定时止禅**：内置 `4s 吸气 · 2s 屏息 · 6s 呼气` 呼吸引导光环；支持 `10 / 20 / 30 / 45 / 60 分钟` 与 `播完本曲后停止` 定时，最后 15 秒平滑渐弱不惊梦。
- **5 层自然音景实时混音台**：可在佛教音乐之上独立叠加 **`古刹夜雨`**、**`林间松风`**、**`山涧清泉`**、**`檐角风铃`**、**`幽谷梵鸣`**，并提供 `雨夜听经`、`雪山颂钵`、`晨钟松风`、`清泉煮茶` 四大一键预设。

### 2. 纯 Kotlin 实时多声部 DSP 合成引擎（零外部音频素材）
- 基于单路立体声低延迟 `AudioTrack`（44.1 kHz / 16-bit PCM `MODE_STREAM`）、**28 声部零 GC 复音池**（`SynthVoicePool`）、立体声交叉反馈大殿混响（`StereoTempleReverb`）与平滑软限幅器，极速交互与多重混音不破音、不断音。
- **8 大传统与空灵合成音色**：`古琴清弦`、`寒山竹箫`、`雪域颂钵`（含非谐波泛音拍频闪烁）、`古刹铜钟`、`琉璃编磬`、`深沉梵唱`、`檀香木鱼`、`大殿禅鼓`。
- **8 首离线实时演奏佛乐曲目**：涵盖《心经·般若净韵》《六字大明咒·雪域颂钵》《大悲净水·观音灵韵》《药师琉璃·净光禅乐》《净土莲池·阿弥陀佛》《寒山钟声·古刹暮鼓》《空谷幽兰·竹林听禅》《准提星海·空明梵光》。

### 3. 梵音 · 曲库、禅境电台、今日禅音签与自选歌单
- **今日禅音签**：每日一签诗意偈语、现代正念建议与随缘推荐曲目，支持随时换签试听。
- **一键禅境电台**：`净心专注 · 心流编码`、`深夜助眠 · 渐弱入梦`、`早课静坐 · 呼吸引导`、`舒缓焦虑 · 六字观照`，一键联动曲目、音景、倍速（`0.8x / 1.0x / 1.2x`）、定时与呼吸引导。
- **搜索分类 & 自选歌单**：支持关键词实时检索、分类筛选（全部 / 收藏 / 梵呗诵经 / 藏传颂钵 / 禅修器乐 / 自然净心）以及创建/管理本地持久化自选歌单。

### 4. 雅乐 · 四大互动禅意乐器法坛（支持与背景音乐实时合奏）
- **七轮颂钵（Tap + 绕钵摩擦起鸣）**：`C4 ~ D5` 七脉轮藏传颂钵，支持轻敲水波泛音与**长按滑动绕钵摩擦持续起鸣**。
- **七弦莲琴（五音滑弦扫奏）**：`宫 D4 ~ 清商 E5` 七弦古琴，支持单指点拨与**手指上下滑动扫弦涟漪（Glissando）**，伴随琴弦物理振动动画。
- **4×8 禅韵节奏编曲机**：自由编排 `檀香木鱼`、`古刹铜钟`、`大殿禅鼓`、`琉璃编磬` 八拍律动，`50 ~ 140 BPM` 实时调速并持久化保存。
- **大殿钟磬**：可摆动敲击的大雄宝殿青铜幽钟 + 五音琉璃编磬演奏区。

### 5. 禅堂 · 修行境界、数据统计与双套主题
- **6 阶修行境界与近 7 日走势图**：记录累计静听时长、连续修行天数、雅乐敲击声数与近 7 日听禅曲线（从 `Lv.1 初闻梵音` 进阶至 `Lv.6 万籁归心`）。
- **双套禅意主题**：默认 **`暗夜金莲`**（黑金朱砂沉浸舞台）与 **`宣纸禅茶`**（温润纸墨护眼浅色），并支持 `跟随系统`。
- **声学调律与后台媒体控制**：支持 **`432 Hz 禅音` / `440 Hz 标准`** 基准切换、3 档空间混响、3 档震动触感，以及基于原生 `MediaSession` 的 `DharmaPlaybackService` 前台锁屏控制。

---

## 📸 应用截图

### 听禅主舞台、视觉流光与音景混音

| 金莲曼陀罗 · 呼吸引导 | 音景混音台 · 雨夜听经 | 星海梵光 · 六字大明咒 | 宣纸禅茶 · 浅色主题 |
| :---: | :---: | :---: | :---: |
| ![金莲曼陀罗主舞台](docs/screenshots/01_stage_mandala_dark.png) | ![禅境音景混音台](docs/screenshots/02_soundscape_mixer_dark.png) | ![星海梵光舞台](docs/screenshots/03_stage_cosmic_dark.png) | ![宣纸禅茶浅色主题](docs/screenshots/11_stage_light_xuan.png) |

### 梵音曲库、禅音签与互动雅乐法坛

| 今日禅音签 & 禅境电台 | 梵音曲库列表 | 七轮颂钵 | 七弦莲琴（滑动扫弦） |
| :---: | :---: | :---: | :---: |
| ![今日禅音签与电台](docs/screenshots/04_library_fortune_dark.png) | ![梵音曲库列表](docs/screenshots/05_library_tracks_dark.png) | ![七轮颂钵](docs/screenshots/06_studio_bowls_dark.png) | ![七弦莲琴](docs/screenshots/07_studio_harp_dark.png) |

| 4×8 禅韵编曲机 | 大殿钟磬 | 禅堂修行与设置 |
| :---: | :---: | :---: |
| ![禅韵编曲机](docs/screenshots/08_studio_sequencer_dark.png) | ![大殿钟磬](docs/screenshots/09_studio_bell_dark.png) | ![禅堂修行统计](docs/screenshots/10_sanctuary_dark.png) |

---

## 🏗 架构与目录结构

项目采用 **Clean Architecture + MVVM + 单向数据流（UDF）+ 手动依赖注入（`AppContainer`）** 分层架构：

```text
app/src/main/java/com/dharmatone/app/
├── MainActivity.kt                  # Edge-to-Edge 系统栏、主题同步、后台服务联动
├── MainApplication.kt               # Application 容器入口
├── core/
│   ├── common/                      # AppResult、DispatcherProvider、TimeProvider、AppViewModelFactory
│   └── di/AppContainer.kt           # 应用级单例依赖图
├── domain/
│   ├── catalog/BuddhistMusicCatalog.kt # 8 首佛乐总谱、歌词、电台、禅音签、颂钵与莲琴定义
│   ├── model/                       # 纯 Kotlin 领域模型（音色、调律、曲目、境界、播放状态等）
│   ├── repository/                  # PreferencesRepository、UserProgressRepository 接口
│   └── service/                     # CultivationEngine（纯领域规则）、DharmaPlaybackController、HapticEngine
├── data/
│   ├── audio/                       # SynthVoicePool、AmbientSoundGenerator、StereoTempleReverb、SpectrumAnalyzer、DharmaAudioEngine
│   ├── haptics/                     # AndroidHapticEngine（Vibrator / VibratorManager 兼容）
│   └── preferences/                 # Jetpack DataStore + kotlinx-serialization-json 原子持久化
├── service/
│   └── DharmaPlaybackService.kt     # ForegroundService (mediaPlayback) + 原生 MediaSession 锁屏通知控制
└── ui/
    ├── components/                  # MandalaStageArtwork、TrackEmblemArt、SoundscapeMixerSheet、SleepTimerSheet、MiniPlayerBar、WeeklyZenChart
    ├── navigation/                  # AppRoute、TopLevelDestination、AppNavHost
    ├── screens/
    │   ├── stage/                   # 听禅 · 妙音主舞台（StageScreen / StageViewModel / StageUiState）
    │   ├── library/                 # 梵音 · 曲库与电台（LibraryScreen / LibraryViewModel / LibraryUiState）
    │   ├── studio/                  # 雅乐 · 互动法坛（StudioScreen / StudioViewModel / StudioUiState）
    │   └── sanctuary/               # 禅堂 · 修行与设置（SanctuaryScreen / SanctuaryViewModel / SanctuaryUiState）
    └── theme/                       # 暗夜金莲 & 宣纸禅茶双套 Material 3 语义色板与排版
```

---

## 🚀 构建、测试与部署

### 环境要求
- **JDK**: 17
- **Android SDK**: `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`
- **Gradle**: 已内置 Gradle Wrapper (`8.11.1`)

### 本地开发与验证命令

```bash
# 1. 运行全量 JVM 单元测试（覆盖领域规则、曲库校验、DSP 合成器、FFT 与四大 ViewModel）
./gradlew testDebugUnitTest

# 2. 运行 Android Lint 静态检查与 Debug / Release (R8 混淆压缩) 构建
./gradlew lintDebug assembleDebug assembleRelease

# 3. 安装 Debug 包到已连接的 Android 真机或模拟器并启动
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.dharmatone.app.debug/com.dharmatone.app.MainActivity
```

### 测试覆盖范围
- `CultivationEngineTest`：修行境界晋升、连续修行天数统计、歌词时间轴匹配、曲目循环与随机逻辑、搜索过滤、歌单增删、编曲机边界保护。
- `CatalogAndDspTest`：8 首曲库唯一性与音阶合法性校验、8 种乐器 DSP 合成非 NaN/可听波形输出、立体声混响与 256 点 FFT 频谱分析检验。
- `DharmaViewModelsTest`：覆盖 `StageViewModel`、`LibraryViewModel`、`StudioViewModel`、`SanctuaryViewModel` 的完整响应式状态流转测试。

---

## 🛠 技术栈

- **UI & 动效**：Jetpack Compose (`BOM 2024.10.01`)、Material 3、Canvas 自定义矢量绘制、Navigation Compose (`2.8.5`)
- **音频引擎**：纯 Kotlin `AudioTrack` (`44100 Hz` Stereo PCM) + 自研多声部物理/泛音合成器 + Radix-2 FFT
- **本地存储**：Jetpack DataStore Preferences (`1.1.1`) + `kotlinx-serialization-json` (`1.7.3`)
- **媒体服务**：Android 原生 `MediaSession` + `Notification.MediaStyle`

---

## 📄 开源协议

本项目基于 [MIT License](LICENSE) 开源。
