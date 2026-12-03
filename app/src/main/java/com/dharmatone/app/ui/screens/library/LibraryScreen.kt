package com.dharmatone.app.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.CustomPlaylist
import com.dharmatone.app.domain.model.DailyFortune
import com.dharmatone.app.domain.model.SceneRadio
import com.dharmatone.app.domain.model.TrackCategory
import com.dharmatone.app.ui.components.AppEmptyState
import com.dharmatone.app.ui.components.TrackEmblemArt
import com.dharmatone.app.ui.theme.LocalAppColors

/**
 * Buddhist Music Library screen featuring daily Zen fortune slips, one-tap scene radios,
 * search/category filtering, and custom playlists.
 */
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onNavigateToStage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var playlistTargetTrack by remember { mutableStateOf<BuddhistTrack?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LibraryHeader(onCreatePlaylistClick = { showCreatePlaylistDialog = true })
        }

        item {
            SearchField(
                query = state.searchQuery,
                onQueryChange = viewModel::updateSearchQuery
            )
        }

        item {
            DailyFortuneCard(
                fortune = state.dailyFortune,
                onRedraw = viewModel::redrawDailyFortune,
                onPlayLuckyTrack = {
                    viewModel.playTrack(state.dailyFortune.luckyTrackId)
                    onNavigateToStage()
                }
            )
        }

        item {
            SectionTitleRow(title = "一键禅境电台", subtitle = "音律 · 声景 · 呼吸引导联动")
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(BuddhistMusicCatalog.sceneRadios, key = { it.id }) { scene ->
                    SceneRadioCard(
                        scene = scene,
                        isActive = state.activeSceneLabel == scene.title,
                        onClick = {
                            viewModel.activateSceneRadio(scene)
                            onNavigateToStage()
                        }
                    )
                }
            }
        }

        if (state.playlists.isNotEmpty()) {
            item {
                SectionTitleRow(title = "我的自选歌单", subtitle = "点击整单连播")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.playlists, key = { it.id }) { playlist ->
                        PlaylistPillCard(
                            playlist = playlist,
                            onPlay = {
                                viewModel.playPlaylist(playlist)
                                onNavigateToStage()
                            },
                            onDelete = { viewModel.deletePlaylist(playlist.id) }
                        )
                    }
                }
            }
        }

        item {
            CategoryFilterRow(
                selected = state.selectedCategory,
                onSelect = viewModel::selectCategory
            )
        }

        if (state.filteredTracks.isEmpty()) {
            item {
                Box(modifier = Modifier.height(220.dp)) {
                    AppEmptyState(
                        title = "未找到匹配梵音",
                        subtitle = "换个关键词或切换分类看看吧",
                        actionLabel = "查看全部",
                        onActionClick = {
                            viewModel.updateSearchQuery("")
                            viewModel.selectCategory(TrackCategory.ALL)
                        }
                    )
                }
            }
        } else {
            items(state.filteredTracks, key = { it.id }) { track ->
                TrackItemCard(
                    track = track,
                    isCurrent = track.id == state.currentTrackId,
                    isPlaying = track.id == state.currentTrackId && state.isPlaying,
                    isFavorite = state.favoriteTrackIds.contains(track.id),
                    onPlay = {
                        viewModel.playTrack(track.id)
                        onNavigateToStage()
                    },
                    onToggleFavorite = { viewModel.toggleFavorite(track.id) },
                    onAddToPlaylist = { playlistTargetTrack = track }
                )
            }
        }
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onCreate = { name ->
                viewModel.createPlaylist(name)
                showCreatePlaylistDialog = false
            },
            onDismiss = { showCreatePlaylistDialog = false }
        )
    }

    playlistTargetTrack?.let { targetTrack ->
        AssignToPlaylistSheet(
            track = targetTrack,
            playlists = state.playlists,
            onToggleMembership = { playlistId ->
                viewModel.toggleTrackInPlaylist(playlistId, targetTrack.id)
            },
            onCreateWithTrack = { name ->
                viewModel.createPlaylist(name, targetTrack.id)
            },
            onDismiss = { playlistTargetTrack = null }
        )
    }
}

@Composable
private fun LibraryHeader(onCreatePlaylistClick: () -> Unit) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "梵音曲库",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.inkPrimary
            )
            Text(
                text = "八大禅乐法本 · 100% 离线实时合成",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
        }
        OutlinedButton(
            onClick = onCreatePlaylistClick,
            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.55f))
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "建歌单", color = colors.accent)
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = LocalAppColors.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        placeholder = { Text(text = "搜索经名、器乐或梵文标签…") },
        leadingIcon = {
            Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = colors.inkMuted)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(imageVector = Icons.Outlined.Close, contentDescription = "清除", tint = colors.inkMuted)
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.cardBorder,
            focusedContainerColor = colors.cardSurface,
            unfocusedContainerColor = colors.cardSurface,
            focusedTextColor = colors.inkPrimary,
            unfocusedTextColor = colors.inkPrimary
        )
    )
}

@Composable
private fun DailyFortuneCard(
    fortune: DailyFortune,
    onRedraw: () -> Unit,
    onPlayLuckyTrack: () -> Unit
) {
    val colors = LocalAppColors.current
    val luckyTrack = BuddhistMusicCatalog.findTrackById(fortune.luckyTrackId)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(colors.accent.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "今日禅音签 · ${fortune.signLevel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent
                    )
                }
                TextButton(onClick = onRedraw) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "再抽一签",
                        tint = colors.inkSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "换一签", color = colors.inkSecondary)
                }
            }
            Text(
                text = "「${fortune.title}」",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.inkPrimary
            )
            Text(
                text = fortune.verse,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary
            )
            Text(
                text = fortune.advice,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.accentSoft,
                modifier = Modifier.clickable(onClick = onPlayLuckyTrack)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "随缘共听：${luckyTrack.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitleRow(title: String, subtitle: String) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.inkPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkMuted
        )
    }
}

@Composable
private fun SceneRadioCard(
    scene: SceneRadio,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val accent = Color(scene.accentHex)
    Surface(
        modifier = Modifier
            .width(214.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) accent.copy(alpha = 0.16f) else colors.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) accent else colors.cardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent.copy(alpha = 0.18f)
            ) {
                Text(
                    text = scene.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = scene.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = scene.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PlaylistPillCard(
    playlist: CustomPlaylist,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.elevatedSurface,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.clickable(enabled = playlist.trackIds.isNotEmpty(), onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.QueueMusic,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkPrimary
                )
                Text(
                    text = "${playlist.trackIds.size} 首乐曲",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "删除歌单",
                    tint = colors.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selected: TrackCategory,
    onSelect: (TrackCategory) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TrackCategory.entries.forEach { category ->
            val isSelected = category == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(category) },
                label = { Text(text = category.displayName) },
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

@Composable
private fun TrackItemCard(
    track: BuddhistTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) colors.accentSoft else colors.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCurrent) colors.accent else colors.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackEmblemArt(
                track = track,
                modifier = Modifier.size(56.dp),
                cornerRadiusDp = 14
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPlaying) {
                        Icon(
                            imageVector = Icons.Outlined.GraphicEq,
                            contentDescription = "播放中",
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCurrent) colors.accent else colors.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${track.category.displayName} · ${track.durationSeconds / 60}分${track.durationSeconds % 60}秒",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkMuted
                )
            }
            IconButton(onClick = onAddToPlaylist) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.PlaylistAdd,
                    contentDescription = "加入歌单",
                    tint = colors.inkSecondary
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "收藏",
                    tint = if (isFavorite) colors.vermilion else colors.inkMuted
                )
            }
        }
    }
}

@Composable
private fun CreatePlaylistDialog(
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "新建自选歌单") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text(text = "如：早课静坐、睡前安眠") }
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name) },
                enabled = name.isNotBlank()
            ) {
                Text(text = "创建")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignToPlaylistSheet(
    track: BuddhistTrack,
    playlists: List<CustomPlaylist>,
    onToggleMembership: (String) -> Unit,
    onCreateWithTrack: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    var newName by remember { mutableStateOf("") }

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "将《${track.title}》加入歌单",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )

            playlists.forEach { playlist ->
                val isMember = playlist.trackIds.contains(track.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleMembership(playlist.id) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isMember,
                            onCheckedChange = { onToggleMembership(playlist.id) }
                        )
                        Text(
                            text = playlist.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary
                        )
                    }
                    if (isMember) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text(text = "快速创建新歌单…") }
                )
                TextButton(
                    onClick = {
                        onCreateWithTrack(newName)
                        newName = ""
                    },
                    enabled = newName.isNotBlank()
                ) {
                    Text(text = "创建并加入")
                }
            }
        }
    }
}
