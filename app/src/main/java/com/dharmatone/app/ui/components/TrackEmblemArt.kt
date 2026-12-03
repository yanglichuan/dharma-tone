package com.dharmatone.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.dharmatone.app.domain.model.BuddhistTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Geometric sacred emblem rendered via Compose Canvas uniquely identifying each [BuddhistTrack].
 */
@Composable
fun TrackEmblemArt(
    track: BuddhistTrack,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Int = 14
) {
    val primary = Color(track.primaryHex)
    val secondary = Color(track.secondaryHex)

    Canvas(
        modifier = modifier.clip(RoundedCornerShape(cornerRadiusDp.dp))
    ) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    primary.copy(alpha = 0.28f),
                    secondary.copy(alpha = 0.22f),
                    Color(0xFF14100E)
                )
            )
        )
        drawSacredEmblemGeometry(
            emblemIndex = track.emblemIndex,
            primary = primary,
            secondary = secondary,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            radius = size.minDimension * 0.34f
        )
    }
}

/**
 * Shared sacred geometry renderer usable in both track cards and the large Mandala stage disc.
 */
fun DrawScope.drawSacredEmblemGeometry(
    emblemIndex: Int,
    primary: Color,
    secondary: Color,
    center: Offset,
    radius: Float
) {
    drawCircle(
        color = primary.copy(alpha = 0.22f),
        radius = radius * 1.15f,
        center = center,
        style = Stroke(width = radius * 0.08f)
    )
    val petalCount = when (emblemIndex % 4) {
        0 -> 8
        1 -> 6
        2 -> 12
        else -> 10
    }
    for (i in 0 until petalCount) {
        val angleDeg = i * (360f / petalCount)
        rotate(degrees = angleDeg, pivot = center) {
            val petalPath = Path().apply {
                moveTo(center.x, center.y)
                quadraticTo(
                    center.x - radius * 0.24f,
                    center.y - radius * 0.55f,
                    center.x,
                    center.y - radius * 0.98f
                )
                quadraticTo(
                    center.x + radius * 0.24f,
                    center.y - radius * 0.55f,
                    center.x,
                    center.y
                )
            }
            drawPath(
                path = petalPath,
                color = if (i % 2 == 0) primary.copy(alpha = 0.72f) else secondary.copy(alpha = 0.65f),
                style = Stroke(width = (radius * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            )
        }
    }
    val ringPoints = if (emblemIndex % 2 == 0) 8 else 6
    for (i in 0 until ringPoints) {
        val rad = (i * 2.0 * PI / ringPoints).toFloat()
        val px = center.x + cos(rad) * radius * 0.62f
        val py = center.y + sin(rad) * radius * 0.62f
        drawCircle(
            color = primary,
            radius = radius * 0.075f,
            center = Offset(px, py)
        )
    }
    drawCircle(
        color = secondary,
        radius = radius * 0.22f,
        center = center
    )
    drawCircle(
        color = Color(0xFFFFF8E8),
        radius = radius * 0.10f,
        center = center
    )
}
