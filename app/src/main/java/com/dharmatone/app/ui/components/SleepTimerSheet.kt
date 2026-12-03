package com.dharmatone.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dharmatone.app.ui.theme.LocalAppColors

/**
 * Bottom sheet for selecting countdown sleep timers with smooth fade-out.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SleepTimerSheet(
    remainingSeconds: Int?,
    isEndOfTrack: Boolean,
    onSelectMinutes: (Int?) -> Unit,
    onSelectEndOfTrack: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    val options = listOf(10, 20, 30, 45, 60)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        contentColor = colors.inkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "定时止禅 · 安然入梦",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )
            Text(
                text = "倒计时最后 15 秒将自动平缓渐弱音量，避免惊扰清梦",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimerOptionPill(
                    label = "不开启",
                    isSelected = remainingSeconds == null && !isEndOfTrack,
                    onClick = {
                        onSelectMinutes(null)
                        onDismiss()
                    }
                )
                options.forEach { minutes ->
                    val approxSelected = remainingSeconds != null &&
                        remainingSeconds in ((minutes - 1) * 60 + 1)..(minutes * 60)
                    TimerOptionPill(
                        label = "$minutes 分钟",
                        isSelected = approxSelected,
                        onClick = {
                            onSelectMinutes(minutes)
                            onDismiss()
                        }
                    )
                }
                TimerOptionPill(
                    label = "播完本曲后停止",
                    isSelected = isEndOfTrack,
                    onClick = {
                        onSelectEndOfTrack()
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun TimerOptionPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) colors.accentSoft else colors.elevatedSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) colors.accent else colors.cardBorder
        ),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) colors.accent else colors.inkPrimary
            )
        }
    }
}
