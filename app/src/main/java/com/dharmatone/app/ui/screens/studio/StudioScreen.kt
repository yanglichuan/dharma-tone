package com.dharmatone.app.ui.screens.studio

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.ChakraBowlSpec
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.PlayableInstrumentKind
import com.dharmatone.app.domain.model.UserProgress
import com.dharmatone.app.ui.theme.LocalAppColors
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Interactive Buddhist Instrument Studio supporting 7-chakra bowls, glissando harp,
 * 4x8 percussion sequencer, and grand temple bell & jade chimes.
 */
@Composable
fun StudioScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StudioHeader(state = state)

        InstrumentSelectorRow(
            selected = state.selectedInstrument,
            onSelect = viewModel::selectInstrument
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.elevatedSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = state.selectedInstrument.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        when (state.selectedInstrument) {
            PlayableInstrumentKind.SINGING_BOWLS -> {
                ChakraBowlsStage(onPlayBowl = viewModel::playChakraBowl)
            }
            PlayableInstrumentKind.LOTUS_HARP -> {
                LotusHarpStage(onPluckString = viewModel::pluckHarpString)
            }
            PlayableInstrumentKind.TEMPLE_PERCUSSION -> {
                ZenSequencerStage(
                    rows = state.sequencerRows,
                    bpm = state.sequencerBpm,
                    isPlaying = state.isSequencerPlaying,
                    activeStep = state.activeSequencerStep,
                    onTogglePlay = viewModel::toggleSequencerPlayback,
                    onToggleCell = viewModel::toggleSequencerCell,
                    onBpmChange = viewModel::updateSequencerBpm
                )
            }
            PlayableInstrumentKind.JADE_CHIMES -> {
                TempleBellAndChimesStage(onPlayTone = viewModel::playBellOrChime)
            }
        }
    }
}

@Composable
private fun StudioHeader(state: StudioUiState) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "雅乐法坛",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.inkPrimary
            )
            Text(
                text = "可与背景梵音实时共鸣合奏",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.accentSoft,
            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "今日敲击 ${state.todayInstrumentHits}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent
                )
                Text(
                    text = "累计 ${state.totalInstrumentHits} 声",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun InstrumentSelectorRow(
    selected: PlayableInstrumentKind,
    onSelect: (PlayableInstrumentKind) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PlayableInstrumentKind.entries.forEach { kind ->
            val isSelected = kind == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(kind) },
                label = { Text(text = kind.displayName) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.accentSoft,
                    selectedLabelColor = colors.accent,
                    containerColor = colors.cardSurface,
                    labelColor = colors.inkSecondary
                )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChakraBowlsStage(
    onPlayBowl: (Int, Boolean) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        maxItemsInEachRow = 2
    ) {
        BuddhistMusicCatalog.chakraBowls.forEach { bowl ->
            ChakraBowlPad(
                spec = bowl,
                onStrike = { onPlayBowl(bowl.index, false) },
                onFrictionRub = { onPlayBowl(bowl.index, true) },
                modifier = Modifier.width(164.dp)
            )
        }
    }
}

@Composable
private fun ChakraBowlPad(
    spec: ChakraBowlSpec,
    onStrike: () -> Unit,
    onFrictionRub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val accent = Color(spec.accentHex)
    val rippleProgress = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    var lastFrictionMs by remember { mutableLongStateOf(0L) }

    Surface(
        modifier = modifier.aspectRatio(1.14f),
        shape = RoundedCornerShape(22.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(spec.index) {
                    detectTapGestures(
                        onPress = {
                            onStrike()
                            scope.launch {
                                rippleProgress.snapTo(0f)
                                rippleProgress.animateTo(1f, tween(900))
                            }
                        }
                    )
                }
                .pointerInput(spec.index) {
                    detectDragGestures { _, _ ->
                        val now = System.currentTimeMillis()
                        if (now - lastFrictionMs > 260L) {
                            lastFrictionMs = now
                            onFrictionRub()
                            scope.launch {
                                rippleProgress.snapTo(0.15f)
                                rippleProgress.animateTo(1f, tween(800))
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.46f)
                val baseRadius = size.minDimension * 0.30f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.36f), Color(0xFF1F1813)),
                        center = center,
                        radius = baseRadius
                    ),
                    radius = baseRadius,
                    center = center
                )
                drawCircle(
                    color = accent,
                    radius = baseRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = accent.copy(alpha = 0.5f),
                    radius = baseRadius * 0.70f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )

                val ripple = rippleProgress.value
                if (ripple < 0.99f) {
                    drawCircle(
                        color = accent.copy(alpha = (1f - ripple) * 0.85f),
                        radius = baseRadius * (0.9f + ripple * 0.65f),
                        center = center,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Text(
                    text = "${spec.noteLabel} · ${spec.chakraName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LotusHarpStage(
    onPluckString: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    val strings = BuddhistMusicCatalog.lotusHarpStrings
    val stringEnergies = remember {
        mutableStateListOf<Float>().apply { repeat(strings.size) { add(0f) } }
    }
    var lastStrummedIndex by remember { mutableIntStateOf(-1) }
    var vibrationPhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            vibrationPhase += 0.55f
            for (i in stringEnergies.indices) {
                if (stringEnergies[i] > 0.01f) {
                    stringEnergies[i] = (stringEnergies[i] * 0.91f).let { if (it < 0.01f) 0f else it }
                }
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(strings.size) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val rowHeight = size.height.toFloat() / strings.size
                        val initialIdx = (down.position.y / rowHeight).toInt().coerceIn(0, strings.lastIndex)
                        lastStrummedIndex = initialIdx
                        stringEnergies[initialIdx] = 1f
                        onPluckString(initialIdx)

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                lastStrummedIndex = -1
                                break
                            }
                            val currentIdx = (change.position.y / rowHeight).toInt().coerceIn(0, strings.lastIndex)
                            if (currentIdx != lastStrummedIndex) {
                                lastStrummedIndex = currentIdx
                                stringEnergies[currentIdx] = 1f
                                onPluckString(currentIdx)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rowHeight = size.height / strings.size
                val leftPad = 24.dp.toPx()
                val rightPad = size.width - 24.dp.toPx()

                // Carved rosewood bridges
                drawLine(
                    color = colors.vermilion.copy(alpha = 0.7f),
                    start = Offset(leftPad, 16.dp.toPx()),
                    end = Offset(leftPad, size.height - 16.dp.toPx()),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = colors.accent.copy(alpha = 0.7f),
                    start = Offset(rightPad, 16.dp.toPx()),
                    end = Offset(rightPad, size.height - 16.dp.toPx()),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                strings.forEachIndexed { index, _ ->
                    val yBase = rowHeight * index + rowHeight * 0.64f
                    val energy = stringEnergies[index]
                    val path = Path()
                    val segments = 24
                    for (seg in 0..segments) {
                        val t = seg.toFloat() / segments
                        val x = leftPad + (rightPad - leftPad) * t
                        val envelope = sin(PI * t).toFloat()
                        val disp = envelope * energy * 11.dp.toPx() * sin(vibrationPhase + index * 1.4f)
                        if (seg == 0) path.moveTo(x, yBase + disp) else path.lineTo(x, yBase + disp)
                    }
                    drawPath(
                        path = path,
                        color = if (energy > 0.05f) colors.accent else colors.inkSecondary.copy(alpha = 0.65f),
                        style = Stroke(width = (2.dp + 0.25.dp * (strings.size - index)).toPx())
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 36.dp)
            ) {
                strings.forEach { (label, _) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkMuted,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZenSequencerStage(
    rows: List<List<Boolean>>,
    bpm: Int,
    isPlaying: Boolean,
    activeStep: Int,
    onTogglePlay: () -> Unit,
    onToggleCell: (Int, Int) -> Unit,
    onBpmChange: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onTogglePlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) colors.vermilion else colors.accent,
                        contentColor = Color(0xFF140E0A)
                    )
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isPlaying) "停止节奏" else "启动节奏")
                }
                Text(
                    text = "$bpm BPM",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.accent
                )
            }

            Slider(
                value = bpm.toFloat(),
                onValueChange = { onBpmChange(it.toInt()) },
                valueRange = 50f..140f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.accent,
                    activeTrackColor = colors.accent
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (step in 0 until UserProgress.SEQUENCER_STEP_COUNT) {
                    val isCurrentPlayhead = isPlaying && activeStep == step
                    Text(
                        text = "${step + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrentPlayhead) colors.accent else colors.inkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            BuddhistMusicCatalog.sequencerTracks.forEach { rowSpec ->
                val rowSteps = rows.getOrNull(rowSpec.rowIndex)
                    ?: List(UserProgress.SEQUENCER_STEP_COUNT) { false }
                val rowAccent = Color(rowSpec.accentHex)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = rowSpec.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (step in 0 until UserProgress.SEQUENCER_STEP_COUNT) {
                            val isEnabled = rowSteps.getOrNull(step) == true
                            val isCurrentPlayhead = isPlaying && activeStep == step
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        when {
                                            isEnabled && isCurrentPlayhead -> rowAccent
                                            isEnabled -> rowAccent.copy(alpha = 0.65f)
                                            isCurrentPlayhead -> colors.accentSoft
                                            else -> colors.elevatedSurface
                                        }
                                    )
                                    .clickable { onToggleCell(rowSpec.rowIndex, step) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TempleBellAndChimesStage(
    onPlayTone: (InstrumentTone, Float, Float) -> Unit
) {
    val colors = LocalAppColors.current
    var bellHitCount by remember { mutableIntStateOf(0) }
    val swingAngle by animateFloatAsState(
        targetValue = if (bellHitCount % 2 == 1) 7f else -7f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = 140f),
        label = "bell_swing"
    )
    val rippleAnim = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clickable {
                    bellHitCount++
                    onPlayTone(InstrumentTone.TEMPLE_BELL, 164.81f, 0f)
                    scope.launch {
                        rippleAnim.snapTo(0f)
                        rippleAnim.animateTo(1f, tween(1100))
                    }
                },
            shape = RoundedCornerShape(22.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.45f)
                    val r = rippleAnim.value
                    if (r < 0.99f) {
                        drawCircle(
                            color = colors.accent.copy(alpha = (1f - r) * 0.7f),
                            radius = size.minDimension * (0.28f + r * 0.48f),
                            center = center,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                    rotate(degrees = if (bellHitCount == 0) 0f else swingAngle, pivot = Offset(center.x, 18.dp.toPx())) {
                        val bellPath = Path().apply {
                            moveTo(center.x - 18.dp.toPx(), 42.dp.toPx())
                            quadraticTo(center.x, 26.dp.toPx(), center.x + 18.dp.toPx(), 42.dp.toPx())
                            lineTo(center.x + 48.dp.toPx(), 132.dp.toPx())
                            quadraticTo(center.x, 148.dp.toPx(), center.x - 48.dp.toPx(), 132.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = bellPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(colors.accent, Color(0xFF78350F))
                            )
                        )
                        drawPath(
                            path = bellPath,
                            color = colors.accent.copy(alpha = 0.9f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                Text(
                    text = "轻敲 · 大雄宝殿幽钟",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accent,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                )
            }
        }

        val jadeNotes = listOf(
            "宫 · D5" to 587.33f,
            "商 · E5" to 659.25f,
            "角 · F#5" to 739.99f,
            "徵 · A5" to 880.00f,
            "羽 · B5" to 987.77f
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            jadeNotes.forEachIndexed { index, (label, freq) ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(92.dp)
                        .clickable {
                            val pan = (index - 2) * 0.25f
                            onPlayTone(InstrumentTone.JADE_CHIME, freq, pan)
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.elevatedSurface,
                    border = BorderStroke(1.dp, colors.jade.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(colors.jade)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
