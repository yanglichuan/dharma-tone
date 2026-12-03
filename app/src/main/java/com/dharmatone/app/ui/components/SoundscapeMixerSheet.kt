package com.dharmatone.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.ui.theme.LocalAppColors
import kotlin.math.roundToInt

/**
 * Interactive 5-layer procedural ambient soundscape mixer sheet with one-tap presets.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SoundscapeMixerSheet(
    ambientLevels: Map<AmbientLayer, Float>,
    onLevelChange: (AmbientLayer, Float) -> Unit,
    onApplyMix: (Map<AmbientLayer, Float>) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "禅境音景混音台",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "叠加实时自然白噪，调出专属冥想空间",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
                TextButton(onClick = { onApplyMix(emptyMap()) }) {
                    Text(text = "全部静音", color = colors.vermilion)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BuddhistMusicCatalog.soundscapePresets.forEach { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { onApplyMix(preset.levels) },
                        label = { Text(text = preset.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colors.elevatedSurface,
                            labelColor = colors.inkPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            AmbientLayer.entries.forEach { layer ->
                val value = ambientLevels[layer] ?: 0f
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.elevatedSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (value > 0.02f) colors.accent.copy(alpha = 0.55f) else colors.cardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = layer.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = layer.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkMuted
                                )
                            }
                            Text(
                                text = "${(value * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (value > 0.02f) colors.accent else colors.inkMuted
                            )
                        }
                        Slider(
                            value = value,
                            onValueChange = { next -> onLevelChange(layer, next) },
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accent,
                                activeTrackColor = colors.accent,
                                inactiveTrackColor = colors.cardBorder
                            )
                        )
                    }
                }
            }
        }
    }
}
