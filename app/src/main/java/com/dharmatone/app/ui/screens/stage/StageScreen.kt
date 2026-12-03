package com.dharmatone.app.ui.screens.stage

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.RepeatMode
import com.dharmatone.app.ui.components.MandalaStageArtwork
import com.dharmatone.app.ui.components.SleepTimerSheet
import com.dharmatone.app.ui.components.SoundscapeMixerSheet
import com.dharmatone.app.ui.theme.LocalAppColors
import java.util.Locale

/**
 * Hero player stage hosting the rotating Lotus Mandala, live spectrum halo, synced verses,
 * transport controls, and ambient mixer / sleep timer sheets.
 */
@Composable
fun StageScreen(
    viewModel: StageViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showMixerSheet by remember { mutableStateOf(false) }
    var showTimerSheet by remember { mutableStateOf(false) }

    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(state.currentTrack.primaryHex).copy(alpha = 0.12f),
                        colors.canvasBackground,
                        colors.canvasBackground
                    )
                )
            )
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StageHeaderBar(
            state = state,
            onCycleVisualStyle = viewModel::cycleVisualStyle
        )

        Spacer(modifier = Modifier.height(6.dp))

        MandalaStageArtwork(
            track = state.currentTrack,
            isPlaying = state.isPlaying,
            telemetry = state.telemetry,
            visualStyle = state.visualStyle,
            isBreathGuideActive = state.isBreathGuideActive,
            isReducedMotion = state.isReducedMotion,
            onCenterDiscTap = viewModel::togglePlayPause,
            onOuterRingChimeTap = viewModel::playRingChime
        )

        Spacer(modifier = Modifier.height(6.dp))

        TrackHeadlineSection(track = state.currentTrack)

        Spacer(modifier = Modifier.height(8.dp))

        SynchronizedLyricCard(
            state = state,
            onLyricTap = viewModel::jumpToLyric
        )

        Spacer(modifier = Modifier.height(6.dp))

        PlaybackProgressRow(
            positionSeconds = state.positionSeconds,
            durationSeconds = state.currentTrack.durationSeconds,
            onSeek = viewModel::seekTo
        )

        Spacer(modifier = Modifier.height(4.dp))

        TransportControlsRow(
            state = state,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onPrevious = viewModel::skipPrevious,
            onTogglePlayPause = viewModel::togglePlayPause,
            onNext = viewModel::skipNext,
            onToggleFavorite = viewModel::toggleFavorite
        )

        Spacer(modifier = Modifier.height(8.dp))

        QuickActionDeck(
            state = state,
            onOpenMixer = { showMixerSheet = true },
            onCycleTempo = viewModel::cycleTempoMultiplier,
            onOpenTimer = { showTimerSheet = true },
            onToggleBreath = viewModel::toggleBreathGuide
        )

        Spacer(modifier = Modifier.height(6.dp))
    }

    if (showMixerSheet) {
        SoundscapeMixerSheet(
            ambientLevels = state.ambientLevels,
            onLevelChange = viewModel::setAmbientLevel,
            onApplyMix = viewModel::applySoundscapeMix,
            onDismiss = { showMixerSheet = false }
        )
    }

    if (showTimerSheet) {
        SleepTimerSheet(
            remainingSeconds = state.sleepTimerRemainingSeconds,
            isEndOfTrack = state.isSleepTimerEndOfTrack,
            onSelectMinutes = { minutes -> viewModel.setSleepTimer(minutes, false) },
            onSelectEndOfTrack = { viewModel.setSleepTimer(null, true) },
            onDismiss = { showTimerSheet = false }
        )
    }
}

@Composable
private fun StageHeaderBar(
    state: StageUiState,
    onCycleVisualStyle: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.elevatedSurface,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.GraphicEq,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = state.activeSceneLabel ?: state.tuningStandard.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.accentSoft,
            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
            modifier = Modifier.clickable(onClick = onCycleVisualStyle)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = "切换舞台光效",
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = state.visualStyle.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent
                )
            }
        }
    }
}

@Composable
private fun TrackHeadlineSection(track: BuddhistTrack) {
    val colors = LocalAppColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = track.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.inkPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "${track.subtitle} · ${track.sanskritTag}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SynchronizedLyricCard(
    state: StageUiState,
    onLyricTap: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    val lyrics = state.currentTrack.lyrics
    val activeIdx = state.activeLyricIndex.coerceIn(0, (lyrics.size - 1).coerceAtLeast(0))
    val currentLine = lyrics.getOrNull(activeIdx)
    val nextLine = lyrics.getOrNull(activeIdx + 1)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = nextLine != null) {
                if (nextLine != null) onLyricTap(activeIdx + 1)
            },
        shape = RoundedCornerShape(18.dp),
        color = colors.cardSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = currentLine,
                label = "lyric_transition"
            ) { line ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = line?.text ?: state.currentTrack.zenVerse,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.accent,
                        textAlign = TextAlign.Center
                    )
                    if (state.isLyricAnnotationVisible && line != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = line.annotation,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            if (nextLine != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "下一句：${nextLine.text}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PlaybackProgressRow(
    positionSeconds: Float,
    durationSeconds: Int,
    onSeek: (Float) -> Unit
) {
    val colors = LocalAppColors.current
    val maxDuration = durationSeconds.coerceAtLeast(1).toFloat()
    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = positionSeconds.coerceIn(0f, maxDuration),
            onValueChange = onSeek,
            valueRange = 0f..maxDuration,
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.cardBorder
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatSeconds(positionSeconds.toInt()),
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary
            )
            Text(
                text = formatSeconds(durationSeconds),
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary
            )
        }
    }
}

@Composable
private fun TransportControlsRow(
    state: StageUiState,
    onCycleRepeat: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val colors = LocalAppColors.current
    val repeatIcon = when (state.repeatMode) {
        RepeatMode.LIST_LOOP -> Icons.Outlined.Repeat
        RepeatMode.SINGLE_LOOP -> Icons.Outlined.RepeatOne
        RepeatMode.SHUFFLE -> Icons.Outlined.Shuffle
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onCycleRepeat) {
            Icon(
                imageVector = repeatIcon,
                contentDescription = state.repeatMode.displayName,
                tint = colors.inkSecondary
            )
        }
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "上一曲",
                tint = colors.inkPrimary,
                modifier = Modifier.size(34.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(colors.accent, colors.vermilion)
                    )
                )
                .clickable(onClick = onTogglePlayPause),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (state.isPlaying) "暂停" else "播放",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(36.dp)
            )
        }
        IconButton(onClick = onNext) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "下一曲",
                tint = colors.inkPrimary,
                modifier = Modifier.size(34.dp)
            )
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "收藏",
                tint = if (state.isFavorite) colors.vermilion else colors.inkSecondary
            )
        }
    }
}

@Composable
private fun QuickActionDeck(
    state: StageUiState,
    onOpenMixer: () -> Unit,
    onCycleTempo: () -> Unit,
    onOpenTimer: () -> Unit,
    onToggleBreath: () -> Unit
) {
    val timerLabel = when {
        state.sleepTimerRemainingSeconds != null -> formatSeconds(state.sleepTimerRemainingSeconds)
        state.isSleepTimerEndOfTrack -> "本曲止"
        else -> "定时"
    }
    val mixerLabel = if (state.activeAmbientCount > 0) {
        "音景·${state.activeAmbientCount}"
    } else {
        "音景"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionChip(
            icon = Icons.Outlined.WaterDrop,
            label = mixerLabel,
            isActive = state.activeAmbientCount > 0,
            onClick = onOpenMixer,
            modifier = Modifier.weight(1f)
        )
        QuickActionChip(
            icon = Icons.Outlined.Speed,
            label = "${String.format(Locale.US, "%.1f", state.tempoMultiplier)}x",
            isActive = state.tempoMultiplier != 1.0f,
            onClick = onCycleTempo,
            modifier = Modifier.weight(1f)
        )
        QuickActionChip(
            icon = Icons.Outlined.Timer,
            label = timerLabel,
            isActive = state.sleepTimerRemainingSeconds != null || state.isSleepTimerEndOfTrack,
            onClick = onOpenTimer,
            modifier = Modifier.weight(1f)
        )
        QuickActionChip(
            icon = Icons.Outlined.Air,
            label = "呼吸",
            isActive = state.isBreathGuideActive,
            onClick = onToggleBreath,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) colors.accentSoft else colors.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) colors.accent else colors.cardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) colors.accent else colors.inkSecondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) colors.accent else colors.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatSeconds(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
