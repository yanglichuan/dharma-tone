package com.dharmatone.app.domain.service

import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.CultivationRealm
import com.dharmatone.app.domain.model.DailyPracticeRecord
import com.dharmatone.app.domain.model.RepeatMode
import com.dharmatone.app.domain.model.TrackCategory
import com.dharmatone.app.domain.model.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CultivationEngineTest {

    @Test
    fun `resolveRealm maps cumulative listening seconds accurately`() {
        assertEquals(CultivationRealm.INITIATE, CultivationEngine.resolveRealm(0L))
        assertEquals(CultivationRealm.SERENE_LISTENER, CultivationEngine.resolveRealm(15 * 60L))
        assertEquals(CultivationRealm.LOTUS_MINDFUL, CultivationEngine.resolveRealm(45 * 60L))
        assertEquals(CultivationRealm.ONE_WITH_SOUND, CultivationEngine.resolveRealm(600 * 60L))
        assertEquals(1f, CultivationEngine.realmProgressFraction(700 * 60L), 0.001f)
    }

    @Test
    fun `computeStreakDays handles consecutive days ending today or yesterday`() {
        val records = listOf(
            DailyPracticeRecord("2026-12-01", listeningSeconds = 120),
            DailyPracticeRecord("2026-12-02", listeningSeconds = 60),
            DailyPracticeRecord("2026-12-03", instrumentHits = 5)
        )
        assertEquals(3, CultivationEngine.computeStreakDays(records, "2026-12-03"))
        assertEquals(2, CultivationEngine.computeStreakDays(records.dropLast(1), "2026-12-03"))
        assertEquals(0, CultivationEngine.computeStreakDays(records.dropLast(1), "2026-12-05"))
    }

    @Test
    fun `resolveActiveLyricIndex tracks playback progress accurately`() {
        val track = BuddhistMusicCatalog.findTrackById("heart_sutra")
        assertEquals(0, CultivationEngine.resolveActiveLyricIndex(track.lyrics, 0f, track.durationSeconds))
        val midIndex = CultivationEngine.resolveActiveLyricIndex(
            track.lyrics,
            track.durationSeconds * 0.60f,
            track.durationSeconds
        )
        assertEquals(4, midIndex)
        assertEquals(
            track.lyrics.lastIndex,
            CultivationEngine.resolveActiveLyricIndex(track.lyrics, track.durationSeconds.toFloat(), track.durationSeconds)
        )
    }

    @Test
    fun `resolveNextTrackId handles list loop, single loop, and shuffle`() {
        val queue = listOf("t1", "t2", "t3")
        assertEquals("t2", CultivationEngine.resolveNextTrackId("t1", queue, RepeatMode.LIST_LOOP) { 0 })
        assertEquals("t1", CultivationEngine.resolveNextTrackId("t3", queue, RepeatMode.LIST_LOOP) { 0 })
        assertEquals("t2", CultivationEngine.resolveNextTrackId("t2", queue, RepeatMode.SINGLE_LOOP) { 0 })

        val shuffled = CultivationEngine.resolveNextTrackId("t1", queue, RepeatMode.SHUFFLE) { 1 }
        assertEquals("t3", shuffled)
    }

    @Test
    fun `filterTracks filters by category, query, and favorites`() {
        val all = BuddhistMusicCatalog.tracks
        val favorites = setOf("om_mani_bowls")

        val favTracks = CultivationEngine.filterTracks(all, TrackCategory.FAVORITES, "", favorites)
        assertEquals(listOf("om_mani_bowls"), favTracks.map { it.id })

        val queryTracks = CultivationEngine.filterTracks(all, TrackCategory.ALL, "心经", emptySet())
        assertEquals(listOf("heart_sutra"), queryTracks.map { it.id })
    }

    @Test
    fun `playlist lifecycle creates, toggles track membership, and deletes cleanly`() {
        var progress = UserProgress()
        progress = CultivationEngine.createPlaylist(progress, "  睡前静心  ", "heart_sutra", 123L)
        assertEquals(1, progress.playlists.size)
        val playlistId = progress.playlists.first().id
        assertEquals("睡前静心", progress.playlists.first().name)
        assertEquals(listOf("heart_sutra"), progress.playlists.first().trackIds)

        progress = CultivationEngine.toggleTrackInPlaylist(progress, playlistId, "om_mani_bowls")
        assertTrue(progress.playlists.first().trackIds.contains("om_mani_bowls"))

        progress = CultivationEngine.toggleTrackInPlaylist(progress, playlistId, "heart_sutra")
        assertFalse(progress.playlists.first().trackIds.contains("heart_sutra"))

        progress = CultivationEngine.deletePlaylist(progress, playlistId)
        assertTrue(progress.playlists.isEmpty())
    }

    @Test
    fun `toggleSequencerCell toggles single cell safely and preserves 4x8 bounds`() {
        val initial = UserProgress()
        val wasActive = initial.sequencerRows[0][0]
        val toggled = CultivationEngine.toggleSequencerCell(initial, 0, 0)
        assertEquals(!wasActive, toggled.sequencerRows[0][0])

        val outOfBounds = CultivationEngine.toggleSequencerCell(toggled, 9, 9)
        assertEquals(toggled, outOfBounds)
    }
}
