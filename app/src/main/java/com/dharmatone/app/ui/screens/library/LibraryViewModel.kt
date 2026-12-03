package com.dharmatone.app.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmatone.app.core.common.TimeProvider
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.CustomPlaylist
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.PlaybackState
import com.dharmatone.app.domain.model.SceneRadio
import com.dharmatone.app.domain.model.TrackCategory
import com.dharmatone.app.domain.model.UserProgress
import com.dharmatone.app.domain.repository.PreferencesRepository
import com.dharmatone.app.domain.repository.UserProgressRepository
import com.dharmatone.app.domain.service.CultivationEngine
import com.dharmatone.app.domain.service.DharmaPlaybackController
import com.dharmatone.app.domain.service.HapticEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel powering music search, filtering, custom playlists, scene radios, and daily fortune slips.
 */
class LibraryViewModel(
    private val playbackController: DharmaPlaybackController,
    private val userProgressRepository: UserProgressRepository,
    private val preferencesRepository: PreferencesRepository,
    private val hapticEngine: HapticEngine,
    private val timeProvider: TimeProvider
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow(TrackCategory.ALL)
    private var currentHapticStrength: HapticStrength = HapticStrength.GENTLE

    val uiState: StateFlow<LibraryUiState> = combine(
        searchQueryFlow,
        categoryFlow,
        playbackController.playbackState,
        userProgressRepository.progressFlow,
        preferencesRepository.preferencesFlow
    ) { query: String, category: TrackCategory, playback: PlaybackState, progress: UserProgress, prefs: AppPreferences ->
        currentHapticStrength = prefs.hapticStrength
        val filtered = CultivationEngine.filterTracks(
            tracks = BuddhistMusicCatalog.tracks,
            category = category,
            query = query,
            favoriteIds = progress.favoriteTrackIds
        )
        val fortune = BuddhistMusicCatalog.resolveDailyFortune(
            dateKey = timeProvider.todayDateKey(),
            fortuneId = progress.lastFortuneId
        )
        LibraryUiState(
            searchQuery = query,
            selectedCategory = category,
            filteredTracks = filtered,
            currentTrackId = playback.currentTrackId,
            isPlaying = playback.isPlaying,
            favoriteTrackIds = progress.favoriteTrackIds,
            playlists = progress.playlists,
            dailyFortune = fortune,
            activeSceneLabel = playback.activeSceneLabel
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = LibraryUiState()
    )

    /** Updates live search filter query. */
    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    /** Switches active category filter tab. */
    fun selectCategory(category: TrackCategory) {
        hapticEngine.pulse(currentHapticStrength)
        categoryFlow.value = category
    }

    /** Plays [trackId] and queues the currently filtered track list. */
    fun playTrack(trackId: String) {
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = true)
        val queue = uiState.value.filteredTracks.map { track -> track.id }
            .ifEmpty { BuddhistMusicCatalog.tracks.map { track -> track.id } }
        playbackController.playTrack(trackId, queue)
    }

    /** Applies a curated [SceneRadio] preset across music, soundscape, and sleep timer. */
    fun activateSceneRadio(scene: SceneRadio) {
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = true)
        playbackController.applySceneRadio(scene)
    }

    /** Toggles favorite status of [trackId]. */
    fun toggleFavorite(trackId: String) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch {
            userProgressRepository.toggleFavorite(trackId)
        }
    }

    /** Draws a fresh daily Zen music fortune slip. */
    fun redrawDailyFortune() {
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = true)
        viewModelScope.launch {
            userProgressRepository.drawDailyFortune(forceRedraw = true)
        }
    }

    /** Creates a custom playlist and optionally seeds it with [initialTrackId]. */
    fun createPlaylist(name: String, initialTrackId: String? = null) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch {
            userProgressRepository.createPlaylist(name, initialTrackId)
        }
    }

    /** Toggles membership of [trackId] inside [playlistId]. */
    fun toggleTrackInPlaylist(playlistId: String, trackId: String) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch {
            userProgressRepository.toggleTrackInPlaylist(playlistId, trackId)
        }
    }

    /** Plays all tracks in [playlist]. */
    fun playPlaylist(playlist: CustomPlaylist) {
        if (playlist.trackIds.isEmpty()) return
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = true)
        playbackController.playTrack(playlist.trackIds.first(), playlist.trackIds)
    }

    /** Deletes a custom playlist. */
    fun deletePlaylist(playlistId: String) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch {
            userProgressRepository.deletePlaylist(playlistId)
        }
    }
}
