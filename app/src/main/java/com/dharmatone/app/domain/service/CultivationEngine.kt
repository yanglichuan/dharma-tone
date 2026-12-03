package com.dharmatone.app.domain.service

import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.CultivationRealm
import com.dharmatone.app.domain.model.CustomPlaylist
import com.dharmatone.app.domain.model.DailyPracticeRecord
import com.dharmatone.app.domain.model.LyricLine
import com.dharmatone.app.domain.model.RepeatMode
import com.dharmatone.app.domain.model.TrackCategory
import com.dharmatone.app.domain.model.UserProgress
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Pure domain rules for cultivation realms, streaks, playlists, lyric sync, and track queuing.
 */
object CultivationEngine {

    private const val MAX_STORED_DAYS = 14
    private const val SECONDS_PER_MINUTE = 60L

    /** Resolves the highest [CultivationRealm] reached for [totalListeningSeconds]. */
    fun resolveRealm(totalListeningSeconds: Long): CultivationRealm {
        val totalMinutes = totalListeningSeconds / SECONDS_PER_MINUTE
        return CultivationRealm.entries
            .lastOrNull { realm -> totalMinutes >= realm.minMinutes }
            ?: CultivationRealm.INITIATE
    }

    /** Computes normalized progress `0f..1f` toward the next [CultivationRealm]. */
    fun realmProgressFraction(totalListeningSeconds: Long): Float {
        val currentRealm = resolveRealm(totalListeningSeconds)
        val allRealms = CultivationRealm.entries
        val nextIndex = allRealms.indexOf(currentRealm) + 1
        if (nextIndex >= allRealms.size) {
            return 1f
        }
        val nextRealm = allRealms[nextIndex]
        val currentMinSec = currentRealm.minMinutes * SECONDS_PER_MINUTE
        val nextMinSec = nextRealm.minMinutes * SECONDS_PER_MINUTE
        val span = (nextMinSec - currentMinSec).coerceAtLeast(1L)
        return ((totalListeningSeconds - currentMinSec).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    /** Counts consecutive practice days ending today or yesterday. */
    fun computeStreakDays(records: List<DailyPracticeRecord>, todayKey: String): Int {
        val activeDates = records
            .filter { record -> record.listeningSeconds > 0 || record.instrumentHits > 0 }
            .map { record -> record.dateKey }
            .toSet()
        if (activeDates.isEmpty()) {
            return 0
        }
        val today = parseDateOrNull(todayKey) ?: return 0
        val startOffset = when {
            activeDates.contains(todayKey) -> 0
            activeDates.contains(today.minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)) -> 1
            else -> return 0
        }
        var streak = 0
        var cursor = today.minusDays(startOffset.toLong())
        while (activeDates.contains(cursor.format(DateTimeFormatter.ISO_LOCAL_DATE))) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    /** Returns the last 7 days as `(MM-dd, listeningMinutes)` ordered oldest to newest. */
    fun buildWeeklyListeningMinutes(
        records: List<DailyPracticeRecord>,
        todayKey: String
    ): List<Pair<String, Int>> {
        val today = parseDateOrNull(todayKey) ?: LocalDate.now()
        val byDate = records.associateBy { record -> record.dateKey }
        return (6 downTo 0).map { daysAgo ->
            val targetDate = today.minusDays(daysAgo.toLong())
            val fullKey = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val shortLabel = targetDate.format(SHORT_LABEL_FORMATTER)
            val seconds = byDate[fullKey]?.listeningSeconds ?: 0
            val minutes = if (seconds > 0) ((seconds + 59) / 60) else 0
            shortLabel to minutes
        }
    }

    /** Resolves the active lyric index given current track playback progress. */
    fun resolveActiveLyricIndex(
        lyrics: List<LyricLine>,
        positionSeconds: Float,
        durationSeconds: Int
    ): Int {
        if (lyrics.isEmpty() || durationSeconds <= 0) {
            return 0
        }
        val progressRatio = (positionSeconds / durationSeconds.toFloat()).coerceIn(0f, 1f)
        val matchedIndex = lyrics.indexOfLast { line -> progressRatio >= line.startRatio }
        return matchedIndex.coerceAtLeast(0)
    }

    /** Filters catalog tracks by [category], [query], and [favoriteIds]. */
    fun filterTracks(
        tracks: List<BuddhistTrack>,
        category: TrackCategory,
        query: String,
        favoriteIds: Set<String>
    ): List<BuddhistTrack> {
        val trimmedQuery = query.trim().lowercase()
        return tracks.filter { track ->
            val matchesCategory = when (category) {
                TrackCategory.ALL -> true
                TrackCategory.FAVORITES -> favoriteIds.contains(track.id)
                else -> track.category == category
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                track.title.lowercase().contains(trimmedQuery) ||
                track.subtitle.lowercase().contains(trimmedQuery) ||
                track.sanskritTag.lowercase().contains(trimmedQuery)
            matchesCategory && matchesQuery
        }
    }

    /** Chooses the next track ID respecting [RepeatMode] and the active queue. */
    fun resolveNextTrackId(
        currentTrackId: String,
        queue: List<String>,
        repeatMode: RepeatMode,
        randomIndexProvider: (Int) -> Int
    ): String {
        if (queue.isEmpty()) {
            return currentTrackId
        }
        if (repeatMode == RepeatMode.SINGLE_LOOP) {
            return currentTrackId
        }
        if (repeatMode == RepeatMode.SHUFFLE && queue.size > 1) {
            val candidates = queue.filter { id -> id != currentTrackId }
            val chosenIndex = randomIndexProvider(candidates.size).coerceIn(0, candidates.lastIndex)
            return candidates[chosenIndex]
        }
        val currentIndex = queue.indexOf(currentTrackId)
        val nextIndex = if (currentIndex < 0) 0 else (currentIndex + 1) % queue.size
        return queue[nextIndex]
    }

    /** Chooses the previous track ID wrapping around the active queue. */
    fun resolvePreviousTrackId(currentTrackId: String, queue: List<String>): String {
        if (queue.isEmpty()) {
            return currentTrackId
        }
        val currentIndex = queue.indexOf(currentTrackId)
        val prevIndex = if (currentIndex <= 0) queue.lastIndex else currentIndex - 1
        return queue[prevIndex]
    }

    /** Accumulates listening seconds into total and today's [DailyPracticeRecord]. */
    fun recordListeningSeconds(
        progress: UserProgress,
        dateKey: String,
        addedSeconds: Int
    ): UserProgress {
        if (addedSeconds <= 0) {
            return progress
        }
        val updatedRecords = updateDailyRecord(progress.dailyRecords, dateKey) { current ->
            current.copy(listeningSeconds = current.listeningSeconds + addedSeconds)
        }
        return progress.copy(
            totalListeningSeconds = progress.totalListeningSeconds + addedSeconds,
            dailyRecords = updatedRecords
        )
    }

    /** Increments instrument strike counter in both lifetime and daily metrics. */
    fun recordInstrumentHit(
        progress: UserProgress,
        dateKey: String,
        hitCount: Int = 1
    ): UserProgress {
        if (hitCount <= 0) {
            return progress
        }
        val updatedRecords = updateDailyRecord(progress.dailyRecords, dateKey) { current ->
            current.copy(instrumentHits = current.instrumentHits + hitCount)
        }
        return progress.copy(
            totalInstrumentHits = progress.totalInstrumentHits + hitCount,
            dailyRecords = updatedRecords
        )
    }

    /** Toggles [trackId] inside the user's favorite track IDs. */
    fun toggleFavorite(progress: UserProgress, trackId: String): UserProgress {
        val nextFavorites = if (progress.favoriteTrackIds.contains(trackId)) {
            progress.favoriteTrackIds - trackId
        } else {
            progress.favoriteTrackIds + trackId
        }
        return progress.copy(favoriteTrackIds = nextFavorites)
    }

    /** Toggles a cell `(row, step)` inside the persisted 4x8 percussion sequencer pattern. */
    fun toggleSequencerCell(progress: UserProgress, row: Int, step: Int): UserProgress {
        if (row !in 0 until UserProgress.SEQUENCER_ROW_COUNT ||
            step !in 0 until UserProgress.SEQUENCER_STEP_COUNT
        ) {
            return progress
        }
        val normalizedRows = normalizeSequencerRows(progress.sequencerRows)
        val updatedRows = normalizedRows.mapIndexed { rowIndex, rowSteps ->
            if (rowIndex != row) {
                rowSteps
            } else {
                rowSteps.mapIndexed { stepIndex, isEnabled ->
                    if (stepIndex == step) !isEnabled else isEnabled
                }
            }
        }
        return progress.copy(sequencerRows = updatedRows)
    }

    /** Creates a new custom playlist when [rawName] is non-blank. */
    fun createPlaylist(
        progress: UserProgress,
        rawName: String,
        initialTrackId: String?,
        createdAtMs: Long
    ): UserProgress {
        val cleanName = rawName.trim()
        if (cleanName.isEmpty()) {
            return progress
        }
        val playlistId = "pl_${createdAtMs}"
        val initialTracks = if (initialTrackId != null) listOf(initialTrackId) else emptyList()
        val created = CustomPlaylist(
            id = playlistId,
            name = cleanName,
            trackIds = initialTracks,
            createdAtEpochMs = createdAtMs
        )
        return progress.copy(playlists = progress.playlists + created)
    }

    /** Toggles [trackId] inside playlist [playlistId]. */
    fun toggleTrackInPlaylist(
        progress: UserProgress,
        playlistId: String,
        trackId: String
    ): UserProgress {
        val updatedPlaylists = progress.playlists.map { playlist ->
            if (playlist.id != playlistId) {
                playlist
            } else {
                val updatedTrackIds = if (playlist.trackIds.contains(trackId)) {
                    playlist.trackIds - trackId
                } else {
                    playlist.trackIds + trackId
                }
                playlist.copy(trackIds = updatedTrackIds)
            }
        }
        return progress.copy(playlists = updatedPlaylists)
    }

    /** Deletes a custom playlist by [playlistId]. */
    fun deletePlaylist(progress: UserProgress, playlistId: String): UserProgress {
        return progress.copy(
            playlists = progress.playlists.filterNot { playlist -> playlist.id == playlistId }
        )
    }

    /** Normalizes persisted sequencer rows to guaranteed 4x8 dimensions. */
    fun normalizeSequencerRows(rows: List<List<Boolean>>): List<List<Boolean>> {
        val defaults = UserProgress.defaultSequencerRows()
        return List(UserProgress.SEQUENCER_ROW_COUNT) { rowIndex ->
            val existingRow = rows.getOrNull(rowIndex) ?: defaults[rowIndex]
            List(UserProgress.SEQUENCER_STEP_COUNT) { stepIndex ->
                existingRow.getOrNull(stepIndex) ?: defaults[rowIndex][stepIndex]
            }
        }
    }

    private fun updateDailyRecord(
        records: List<DailyPracticeRecord>,
        dateKey: String,
        transform: (DailyPracticeRecord) -> DailyPracticeRecord
    ): List<DailyPracticeRecord> {
        val existing = records.firstOrNull { record -> record.dateKey == dateKey }
            ?: DailyPracticeRecord(dateKey = dateKey)
        val updated = transform(existing)
        return (records.filterNot { record -> record.dateKey == dateKey } + updated)
            .sortedBy { record -> record.dateKey }
            .takeLast(MAX_STORED_DAYS)
    }

    private fun parseDateOrNull(dateKey: String): LocalDate? {
        return try {
            LocalDate.parse(dateKey, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    private val SHORT_LABEL_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd")
}
