package com.dharmatone.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dharmatone.app.ui.theme.LocalAppColors

/**
 * 7-day mindfulness listening chart rendered with capsule bars and a trend curve.
 */
@Composable
fun WeeklyZenChart(
    dailyMinutes: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val maxMinutes = (dailyMinutes.maxOfOrNull { it.second } ?: 0).coerceAtLeast(10)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            val count = dailyMinutes.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.42f).coerceAtMost(24.dp.toPx())
            val chartBottom = size.height - 10.dp.toPx()
            val chartTop = 14.dp.toPx()
            val usableHeight = (chartBottom - chartTop).coerceAtLeast(16f)

            val trendPath = Path()
            dailyMinutes.forEachIndexed { index, (_, minutes) ->
                val ratio = (minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                val barHeight = (usableHeight * ratio).coerceAtLeast(6.dp.toPx())
                val centerX = slotWidth * index + slotWidth * 0.5f
                val topY = chartBottom - barHeight

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(colors.accent, colors.vermilion.copy(alpha = 0.72f))
                    ),
                    topLeft = Offset(centerX - barWidth * 0.5f, topY),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth * 0.5f, barWidth * 0.5f)
                )

                if (index == 0) {
                    trendPath.moveTo(centerX, topY)
                } else {
                    trendPath.lineTo(centerX, topY)
                }
            }

            drawPath(
                path = trendPath,
                color = colors.jade.copy(alpha = 0.85f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            dailyMinutes.forEachIndexed { index, (_, minutes) ->
                val ratio = (minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                val barHeight = (usableHeight * ratio).coerceAtLeast(6.dp.toPx())
                val centerX = slotWidth * index + slotWidth * 0.5f
                val topY = chartBottom - barHeight
                drawCircle(
                    color = colors.jade,
                    radius = 3.5.dp.toPx(),
                    center = Offset(centerX, topY)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dailyMinutes.forEach { (label, minutes) ->
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${minutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (minutes > 0) colors.accent else colors.inkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
