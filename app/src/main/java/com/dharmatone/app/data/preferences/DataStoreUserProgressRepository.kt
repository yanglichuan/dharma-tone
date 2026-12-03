package com.dharmatone.app.data.preferences

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dharmatone.app.core.common.TimeProvider
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.UserProgress
import com.dharmatone.app.domain.repository.UserProgressRepository
import com.dharmatone.app.domain.service.CultivationEngine
import java.io.IOException
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val PROGRESS_STORE_NAME = "dharma_user_progress"
private const val PROGRESS_LOG_TAG = "UserProgressRepo"

private val Context.userProgressStore: DataStore<Preferences> by preferencesDataStore(
    name = PROGRESS_STORE_NAME
)

/**
 * DataStore + JSON implementation of [UserProgressRepository].
 */
class DataStoreUserProgressRepository(
    private val context: Context,
    private val timeProvider: TimeProvider
) : UserProgressRepository {

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val progressFlow: Flow<UserProgress> = context.userProgressStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(PROGRESS_LOG_TAG, "Failed reading user progress; using defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> decodeProgress(prefs[KEY_PROGRESS_JSON]) }

    override suspend fun addListeningSeconds(seconds: Int) {
        updateProgress { current ->
            CultivationEngine.recordListeningSeconds(current, timeProvider.todayDateKey(), seconds)
        }
    }

    override suspend fun recordInstrumentHit(hitCount: Int) {
        updateProgress { current ->
            CultivationEngine.recordInstrumentHit(current, timeProvider.todayDateKey(), hitCount)
        }
    }

    override suspend fun toggleFavorite(trackId: String) {
        updateProgress { current -> CultivationEngine.toggleFavorite(current, trackId) }
    }

    override suspend fun createPlaylist(name: String, initialTrackId: String?) {
        updateProgress { current ->
            CultivationEngine.createPlaylist(
                progress = current,
                rawName = name,
                initialTrackId = initialTrackId,
                createdAtMs = timeProvider.currentTimeMillis()
            )
        }
    }

    override suspend fun toggleTrackInPlaylist(playlistId: String, trackId: String) {
        updateProgress { current ->
            CultivationEngine.toggleTrackInPlaylist(current, playlistId, trackId)
        }
    }

    override suspend fun deletePlaylist(playlistId: String) {
        updateProgress { current -> CultivationEngine.deletePlaylist(current, playlistId) }
    }

    override suspend fun drawDailyFortune(forceRedraw: Boolean): Int {
        var resolvedId = 1
        val today = timeProvider.todayDateKey()
        updateProgress { current ->
            if (!forceRedraw && current.lastFortuneDateKey == today && current.lastFortuneId != null) {
                resolvedId = current.lastFortuneId
                current
            } else {
                val allFortunes = BuddhistMusicCatalog.dailyFortunes
                val chosen = if (!forceRedraw) {
                    BuddhistMusicCatalog.resolveDailyFortune(today, null)
                } else {
                    val candidates = allFortunes.filter { it.id != current.lastFortuneId }
                    candidates[Random.nextInt(candidates.size)]
                }
                resolvedId = chosen.id
                current.copy(lastFortuneDateKey = today, lastFortuneId = chosen.id)
            }
        }
        return resolvedId
    }

    override suspend fun toggleSequencerCell(row: Int, step: Int) {
        updateProgress { current -> CultivationEngine.toggleSequencerCell(current, row, step) }
    }

    override suspend fun updateSequencerBpm(bpm: Int) {
        val clamped = bpm.coerceIn(50, 140)
        updateProgress { current -> current.copy(sequencerBpm = clamped) }
    }

    override suspend fun resetAllProgress() {
        updateProgress { UserProgress() }
    }

    private suspend fun updateProgress(transform: (UserProgress) -> UserProgress) {
        try {
            context.userProgressStore.edit { mutablePrefs ->
                val current = decodeProgress(mutablePrefs[KEY_PROGRESS_JSON])
                val updated = transform(current)
                mutablePrefs[KEY_PROGRESS_JSON] = jsonCodec.encodeToString(updated)
            }
        } catch (exception: IOException) {
            Log.e(PROGRESS_LOG_TAG, "Failed writing user progress", exception)
            throw exception
        }
    }

    private fun decodeProgress(rawJson: String?): UserProgress {
        if (rawJson.isNullOrBlank()) return UserProgress()
        return try {
            jsonCodec.decodeFromString<UserProgress>(rawJson)
        } catch (exception: SerializationException) {
            Log.w(PROGRESS_LOG_TAG, "Corrupted user progress JSON; resetting.", exception)
            UserProgress()
        }
    }

    private companion object {
        val KEY_PROGRESS_JSON = stringPreferencesKey("progress_json")
    }
}
