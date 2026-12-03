package com.dharmatone.app.domain.repository

import com.dharmatone.app.domain.model.UserProgress
import kotlinx.coroutines.flow.Flow

/**
 * Contract for persisting mindfulness listening stats, favorites, playlists, fortunes, and sequencer state.
 */
interface UserProgressRepository {
    val progressFlow: Flow<UserProgress>

    /** Appends [seconds] of active mindfulness listening to today's record and lifetime total. */
    suspend fun addListeningSeconds(seconds: Int)

    /** Records [hitCount] interactive instrument plays. */
    suspend fun recordInstrumentHit(hitCount: Int = 1)

    /** Toggles favorite status for [trackId]. */
    suspend fun toggleFavorite(trackId: String)

    /** Creates a new custom playlist with optional [initialTrackId]. */
    suspend fun createPlaylist(name: String, initialTrackId: String? = null)

    /** Toggles membership of [trackId] inside [playlistId]. */
    suspend fun toggleTrackInPlaylist(playlistId: String, trackId: String)

    /** Removes a custom playlist. */
    suspend fun deletePlaylist(playlistId: String)

    /** Draws or refreshes today's daily Zen music fortune slip. */
    suspend fun drawDailyFortune(forceRedraw: Boolean = false): Int

    /** Toggles a cell inside the 4x8 interactive percussion sequencer. */
    suspend fun toggleSequencerCell(row: Int, step: Int)

    /** Updates sequencer BPM clamped to `50..140`. */
    suspend fun updateSequencerBpm(bpm: Int)

    /** Clears all persisted user progress back to initial defaults. */
    suspend fun resetAllProgress()
}
