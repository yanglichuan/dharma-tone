package com.dharmatone.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.dharmatone.app.domain.model.AudioTelemetry
import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.ui.theme.LocalAppColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.delay

private data class TapRipple(
    val id: Long,
    val progress: Float,
    val isOuterChime: Boolean
)

/**
 * Interactive rotating Lotus Mandala stage with a 32-band real-time DSP spectrum halo,
 * breath guide ring, and tap-to-play / outer-ring chime ripples.
 */
@Composable
fun MandalaStageArtwork(
    track: BuddhistTrack,
    isPlaying: Boolean,
    telemetry: AudioTelemetry,
    visualStyle: StageVisualStyle,
    isBreathGuideActive: Boolean,
    isReducedMotion: Boolean,
    onCenterDiscTap: () -> Unit,
    onOuterRingChimeTap: (normalizedAngle: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "mandala_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 32000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_rotation"
    )
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_cycle"
    )
    val rmsScale by animateFloatAsState(
        targetValue = 1f + telemetry.rmsAmplitude * 0.14f,
        animationSpec = tween(durationMillis = 110),
        label = "rms_pulse"
    )

    var frozenAngle by remember { mutableFloatStateOf(0f) }
    val effectiveAngle = if (isPlaying && !isReducedMotion) {
        frozenAngle = spinAngle
        spinAngle
    } else {
        frozenAngle
    }

    val ripples = remember { mutableStateListOf<TapRipple>() }
    var rippleSeq by remember { mutableLongStateOf(0L) }

    LaunchedEffect(ripples.size) {
        while (ripples.isNotEmpty()) {
            delay(16L)
            for (i in ripples.indices.reversed()) {
                val updated = ripples[i].progress + 0.032f
                if (updated >= 1f) {
                    ripples.removeAt(i)
                } else {
                    ripples[i] = ripples[i].copy(progress = updated)
                }
            }
        }
    }

    val stylePalette = resolveStylePalette(track, visualStyle)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.66f)
                .aspectRatio(1f)
                .pointerInput(track.id) {
                    detectTapGestures { offset ->
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        val distance = hypot(offset.x - center.x, offset.y - center.y)
                        val innerRadius = minOf(size.width, size.height) * 0.27f
                        if (distance <= innerRadius) {
                            ripples.add(TapRipple(++rippleSeq, 0f, isOuterChime = false))
                            onCenterDiscTap()
                        } else {
                            val angle = kotlin.math.atan2(offset.y - center.y, offset.x - center.x)
                            val normalized = ((angle + PI.toFloat()) / (2f * PI.toFloat())).coerceIn(0f, 1f)
                            ripples.add(TapRipple(++rippleSeq, 0f, isOuterChime = true))
                            onOuterRingChimeTap(normalized)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val maxRadius = size.minDimension * 0.48f

                drawAuraGlow(
                    center = center,
                    radius = maxRadius * rmsScale,
                    primary = stylePalette.first,
                    secondary = stylePalette.second
                )

                if (!isReducedMotion) {
                    drawFloatingParticles(
                        center = center,
                        maxRadius = maxRadius,
                        angleOffset = spinAngle,
                        tint = stylePalette.first
                    )
                }

                if (isBreathGuideActive) {
                    drawBreathHalo(
                        center = center,
                        baseRadius = maxRadius * 0.72f,
                        breathPhase = breathPhase,
                        jadeColor = colors.jade
                    )
                }

                drawSpectrumHalo(
                    center = center,
                    innerRadius = maxRadius * 0.58f,
                    bands = telemetry.spectrumBands,
                    primary = stylePalette.first,
                    secondary = stylePalette.second
                )

                drawRipples(
                    center = center,
                    maxRadius = maxRadius,
                    ripples = ripples,
                    goldColor = stylePalette.first,
                    jadeColor = colors.jade
                )

                rotate(degrees = effectiveAngle, pivot = center) {
                    drawMandalaVinylDisc(
                        center = center,
                        discRadius = maxRadius * 0.54f,
                        track = track,
                        primary = stylePalette.first,
                        secondary = stylePalette.second
                    )
                }
            }
        }

        if (isBreathGuideActive) {
            Spacer(modifier = Modifier.height(4.dp))
            val breathLabel = resolveBreathCue(breathPhase)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.jade.copy(alpha = 0.14f)
            ) {
                Text(
                    text = breathLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.jade,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private fun resolveStylePalette(
    track: BuddhistTrack,
    visualStyle: StageVisualStyle
): Pair<Color, Color> {
    return when (visualStyle) {
        StageVisualStyle.GOLDEN_MANDALA -> Color(track.primaryHex) to Color(track.secondaryHex)
        StageVisualStyle.JADE_RIPPLE -> Color(0xFF34D399) to Color(0xFF38BDF8)
        StageVisualStyle.COSMIC_LOTUS -> Color(0xFFC084FC) to Color(0xFF60A5FA)
    }
}

private fun resolveBreathCue(breathPhase: Float): String {
    return when {
        breathPhase < 0.34f -> "深长吸气 · 观想金光入心"
        breathPhase < 0.50f -> "轻柔屏息 · 安住此刻"
        else -> "缓缓呼气 · 放下万缘"
    }
}

private fun DrawScope.drawAuraGlow(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                primary.copy(alpha = 0.30f),
                secondary.copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.08f
        ),
        radius = radius * 1.08f,
        center = center
    )
}

private fun DrawScope.drawFloatingParticles(
    center: Offset,
    maxRadius: Float,
    angleOffset: Float,
    tint: Color
) {
    val count = 14
    for (i in 0 until count) {
        val deg = angleOffset * 0.4f + i * (360f / count)
        val rad = Math.toRadians(deg.toDouble()).toFloat()
        val distFactor = 0.66f + 0.28f * sin((i * 1.7f + angleOffset * 0.04f)).let { (it + 1f) * 0.5f }
        val px = center.x + cos(rad) * maxRadius * distFactor
        val py = center.y + sin(rad) * maxRadius * distFactor
        drawCircle(
            color = tint.copy(alpha = 0.25f + (i % 3) * 0.14f),
            radius = (2.2f + (i % 3) * 1.1f).dp.toPx(),
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawBreathHalo(
    center: Offset,
    baseRadius: Float,
    breathPhase: Float,
    jadeColor: Color
) {
    val expansion = when {
        breathPhase < 0.34f -> breathPhase / 0.34f
        breathPhase < 0.50f -> 1f
        else -> 1f - ((breathPhase - 0.50f) / 0.50f)
    }
    val currentRadius = baseRadius + expansion * (baseRadius * 0.30f)
    drawCircle(
        color = jadeColor.copy(alpha = 0.28f + expansion * 0.32f),
        radius = currentRadius,
        center = center,
        style = Stroke(width = 3.dp.toPx())
    )
}

private fun DrawScope.drawSpectrumHalo(
    center: Offset,
    innerRadius: Float,
    bands: List<Float>,
    primary: Color,
    secondary: Color
) {
    val totalBars = bands.size.coerceAtLeast(1)
    val maxBarLength = innerRadius * 0.54f
    val halfCount = totalBars / 2
    for (i in 0 until totalBars) {
        val mirroredIdx = if (i < halfCount) i else (totalBars - 1 - i)
        val mappedBand = (mirroredIdx * 2).coerceIn(0, bands.lastIndex)
        val rawAmp = bands[mappedBand].coerceIn(0f, 1f)
        val highFreqCompensation = 1f + (mirroredIdx.toFloat() / halfCount.coerceAtLeast(1)) * 0.55f
        val amplitude = (rawAmp * highFreqCompensation).coerceIn(0f, 1f)

        val angleRad = (i * 2.0 * PI / totalBars - PI * 0.5).toFloat()
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        val barLen = 4.5.dp.toPx() + amplitude * maxBarLength
        val start = Offset(center.x + cosA * innerRadius, center.y + sinA * innerRadius)
        val end = Offset(center.x + cosA * (innerRadius + barLen), center.y + sinA * (innerRadius + barLen))
        val barColor = if (i % 2 == 0) primary else secondary
        drawLine(
            color = barColor.copy(alpha = 0.48f + amplitude * 0.52f),
            start = start,
            end = end,
            strokeWidth = 3.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRipples(
    center: Offset,
    maxRadius: Float,
    ripples: List<TapRipple>,
    goldColor: Color,
    jadeColor: Color
) {
    for (ripple in ripples) {
        val radius = maxRadius * (0.38f + ripple.progress * 0.62f)
        val alpha = (1f - ripple.progress) * 0.72f
        val color = if (ripple.isOuterChime) jadeColor else goldColor
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = radius,
            center = center,
            style = Stroke(width = (3.dp.toPx() * (1f - ripple.progress * 0.5f)))
        )
    }
}

private fun DrawScope.drawMandalaVinylDisc(
    center: Offset,
    discRadius: Float,
    track: BuddhistTrack,
    primary: Color,
    secondary: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF28201B), Color(0xFF14100D), Color(0xFF0A0807)),
            center = center,
            radius = discRadius
        ),
        radius = discRadius,
        center = center
    )
    listOf(0.95f, 0.84f, 0.72f).forEach { ringFactor ->
        drawCircle(
            color = primary.copy(alpha = 0.22f),
            radius = discRadius * ringFactor,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
    }
    drawCircle(
        color = primary.copy(alpha = 0.75f),
        radius = discRadius,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )
    drawSacredEmblemGeometry(
        emblemIndex = track.emblemIndex,
        primary = primary,
        secondary = secondary,
        center = center,
        radius = discRadius * 0.62f
    )
}
