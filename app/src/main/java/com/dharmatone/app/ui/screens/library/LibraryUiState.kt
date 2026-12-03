package com.dharmatone.app.ui.screens.library

import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.CustomPlaylist
import com.dharmatone.app.domain.model.DailyFortune
import com.dharmatone.app.domain.model.TrackCategory

/**
 * Immutable UI snapshot for the Buddhist Music Library, Scene Radios, Fortunes, and Playlists.
 */
data class LibraryUiState(
    val searchQuery: String = "",
    val selectedCategory: TrackCategory = TrackCategory.ALL,
    val filteredTracks: List<BuddhistTrack> = BuddhistMusicCatalog.tracks,
    val currentTrackId: String = BuddhistMusicCatalog.tracks.first().id,
    val isPlaying: Boolean = false,
    val favoriteTrackIds: Set<String> = emptySet(),
    val playlists: List<CustomPlaylist> = emptyList(),
    val dailyFortune: DailyFortune = BuddhistMusicCatalog.dailyFortunes.first(),
    val activeSceneLabel: String? = null
)
