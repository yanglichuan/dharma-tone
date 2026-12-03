package com.dharmatone.app.ui.screens.sanctuary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.ReverbSpace
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.ThemeMode
import com.dharmatone.app.domain.model.TuningStandard
import com.dharmatone.app.ui.components.AppSectionCard
import com.dharmatone.app.ui.components.WeeklyZenChart
import com.dharmatone.app.ui.theme.LocalAppColors

/**
 * Mindfulness journey summary, 7-day chart, acoustic tuning, and theme settings screen.
 */
@Composable
fun SanctuaryScreen(
    viewModel: SanctuaryViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "禅堂修行",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.inkPrimary
        )

        RealmOverviewCard(state = state)

        AppSectionCard {
            Text(
                text = "近 7 日听禅时长",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            WeeklyZenChart(dailyMinutes = state.weeklyMinutes)
        }

        AppearanceSettingsCard(
            state = state,
            onThemeChange = viewModel::updateThemeMode,
            onVisualStyleChange = viewModel::updateVisualStyle
        )

        AcousticSettingsCard(
            state = state,
            onTuningChange = viewModel::updateTuningStandard,
            onReverbChange = viewModel::updateReverbSpace,
            onHapticChange = viewModel::updateHapticStrength
        )

        PreferenceSwitchesCard(
            state = state,
            onToggleAnnotation = viewModel::updateLyricAnnotationVisible,
            onToggleBackgroundPlayback = viewModel::updateBackgroundPlaybackEnabled,
            onToggleReducedMotion = viewModel::updateReducedMotion
        )

        OutlinedButton(
            onClick = { showResetConfirm = true },
            border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "重置修行记录与自定义歌单", color = colors.danger)
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(text = "确认重置修行记录？") },
            text = { Text(text = "将清空听禅时长统计、连续天数、收藏及自选歌单。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAllProgress()
                        showResetConfirm = false
                    }
                ) {
                    Text(text = "确认重置", color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(text = "取消")
                }
            }
        )
    }
}

@Composable
private fun RealmOverviewCard(state: SanctuaryUiState) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lv.${state.currentRealm.level} · ${state.currentRealm.title}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.accent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = state.currentRealm.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }
            if (state.nextRealmTitle != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.accentSoft
                ) {
                    Text(
                        text = "下一境：${state.nextRealmTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { state.realmProgress },
            modifier = Modifier.fillMaxWidth(),
            color = colors.accent,
            trackColor = colors.elevatedSurface
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatPill(label = "今日静听", value = "${state.todayListeningMinutes} 分", modifier = Modifier.weight(1f))
            StatPill(label = "连续修行", value = "${state.streakDays} 天", modifier = Modifier.weight(1f))
            StatPill(label = "累计时长", value = "${state.totalListeningMinutes} 分", modifier = Modifier.weight(1f))
            StatPill(label = "雅乐敲击", value = "${state.totalInstrumentHits} 声", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.elevatedSurface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.inkPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkMuted
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsCard(
    state: SanctuaryUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onVisualStyleChange: (StageVisualStyle) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "禅堂意境与舞台流光",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "主题配色", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                ThemeMode.DARK to "暗夜金莲",
                ThemeMode.LIGHT to "宣纸禅茶",
                ThemeMode.SYSTEM to "跟随系统"
            ).forEach { (mode, label) ->
                SelectableChip(
                    label = label,
                    isSelected = state.preferences.themeMode == mode,
                    onClick = { onThemeChange(mode) }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "曼陀罗视觉主题", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StageVisualStyle.entries.forEach { style ->
                SelectableChip(
                    label = style.displayName,
                    isSelected = state.preferences.visualStyle == style,
                    onClick = { onVisualStyleChange(style) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AcousticSettingsCard(
    state: SanctuaryUiState,
    onTuningChange: (TuningStandard) -> Unit,
    onReverbChange: (ReverbSpace) -> Unit,
    onHapticChange: (HapticStrength) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "声学调律与触感反馈",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "音准频率基准", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TuningStandard.entries.forEach { standard ->
                SelectableChip(
                    label = standard.displayName,
                    isSelected = state.preferences.tuningStandard == standard,
                    onClick = { onTuningChange(standard) }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "空间混响声场", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReverbSpace.entries.forEach { space ->
                SelectableChip(
                    label = space.displayName,
                    isSelected = state.preferences.reverbSpace == space,
                    onClick = { onReverbChange(space) }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "敲击震动触感", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HapticStrength.entries.forEach { strength ->
                SelectableChip(
                    label = strength.displayName,
                    isSelected = state.preferences.hapticStrength == strength,
                    onClick = { onHapticChange(strength) }
                )
            }
        }
    }
}

@Composable
private fun PreferenceSwitchesCard(
    state: SanctuaryUiState,
    onToggleAnnotation: (Boolean) -> Unit,
    onToggleBackgroundPlayback: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "阅读与播放偏好",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        SwitchSettingRow(
            title = "显示经文注音与白话意译",
            subtitle = "播放时辅助理解咒语与偈语涵义",
            checked = state.preferences.isLyricAnnotationVisible,
            onCheckedChange = onToggleAnnotation
        )
        SwitchSettingRow(
            title = "允许后台播放与锁屏控制",
            subtitle = "息屏或切换应用后继续静听梵音",
            checked = state.preferences.isBackgroundPlaybackEnabled,
            onCheckedChange = onToggleBackgroundPlayback
        )
        SwitchSettingRow(
            title = "减弱舞台动画粒子",
            subtitle = "适合夜间护眼或极致省电场景",
            checked = state.preferences.isReducedMotion,
            onCheckedChange = onToggleReducedMotion
        )
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SelectableChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(text = label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.accentSoft,
            selectedLabelColor = colors.accent,
            containerColor = colors.elevatedSurface,
            labelColor = colors.inkSecondary
        )
    )
}
