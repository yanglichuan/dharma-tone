package com.dharmatone.app.testutil

import com.dharmatone.app.core.common.TimeProvider
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.AudioTelemetry
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.PlaybackState
import com.dharmatone.app.domain.model.SceneRadio
import com.dharmatone.app.domain.model.UserProgress
import com.dharmatone.app.domain.repository.UserProgressRepository
import com.dharmatone.app.domain.service.CultivationEngine
import com.dharmatone.app.domain.service.DharmaPlaybackController
import com.dharmatone.app.domain.service.HapticEngine
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class FakeTimeProvider(
    private val fixedDate: LocalDate = LocalDate.of(2026, 12, 3),
    private val fixedMillis: Long = 1796280000000L
) : TimeProvider {
    override fun currentTimeMillis(): Long = fixedMillis

    override fun todayDateKey(): String = fixedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

    override fun dateKeyDaysAgo(daysAgo: Int): String =
        fixedDate.minusDays(daysAgo.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
}

class FakeHapticEngine : HapticEngine {
    val recordedPulses = mutableListOf<Pair<HapticStrength, Boolean>>()

    override fun pulse(strength: HapticStrength, isStrongAccent: Boolean) {
        recordedPulses.add(strength to isStrongAccent)
    }
}

class FakeUserProgressRepository(
    initialProgress: UserProgress = UserProgress(),
    private val todayKey: String = "2026-12-03"
) : UserProgressRepository {

    private val backingFlow = MutableStateFlow(initialProgress)
    override val progressFlow: Flow<UserProgress> = backingFlow

    override suspend fun addListeningSeconds(seconds: Int) {
        backingFlow.update { CultivationEngine.recordListeningSeconds(it, todayKey, seconds) }
    }

    override suspend fun recordInstrumentHit(hitCount: Int) {
        backingFlow.update { CultivationEngine.recordInstrumentHit(it, todayKey, hitCount) }
    }

    override suspend fun toggleFavorite(trackId: String) {
        backingFlow.update { CultivationEngine.toggleFavorite(it, trackId) }
    }

    override suspend fun createPlaylist(name: String, initialTrackId: String?) {
        backingFlow.update { CultivationEngine.createPlaylist(it, name, initialTrackId, 1000L) }
    }

    override suspend fun toggleTrackInPlaylist(playlistId: String, trackId: String) {
        backingFlow.update { CultivationEngine.toggleTrackInPlaylist(it, playlistId, trackId) }
    }

    override suspend fun deletePlaylist(playlistId: String) {
        backingFlow.update { CultivationEngine.deletePlaylist(it, playlistId) }
    }

    override suspend fun drawDailyFortune(forceRedraw: Boolean): Int {
        val nextId = if (backingFlow.value.lastFortuneId == 1) 2 else 1
        backingFlow.update { it.copy(lastFortuneDateKey = todayKey, lastFortuneId = nextId) }
        return nextId
    }

    override suspend fun toggleSequencerCell(row: Int, step: Int) {
        backingFlow.update { CultivationEngine.toggleSequencerCell(it, row, step) }
    }

    override suspend fun updateSequencerBpm(bpm: Int) {
        backingFlow.update { it.copy(sequencerBpm = bpm.coerceIn(50, 140)) }
    }

    override suspend fun resetAllProgress() {
        backingFlow.value = UserProgress()
    }
}

class FakePlaybackController : DharmaPlaybackController {
    private val _playbackState = MutableStateFlow(
        PlaybackState(
            currentTrackId = BuddhistMusicCatalog.tracks.first().id,
            queueTrackIds = BuddhistMusicCatalog.tracks.map { it.id }
        )
    )
    override val playbackState: StateFlow<PlaybackState> = _playbackState

    override val telemetry: StateFlow<AudioTelemetry> = MutableStateFlow(AudioTelemetry())

    private val _activeSequencerStep = MutableStateFlow(-1)
    override val activeSequencerStep: StateFlow<Int> = _activeSequencerStep

    private val _isSequencerPlaying = MutableStateFlow(false)
    override val isSequencerPlaying: StateFlow<Boolean> = _isSequencerPlaying

    val playedNotes = mutableListOf<Pair<InstrumentTone, Float>>()

    override fun togglePlayPause() {
        _playbackState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    override fun playTrack(trackId: String, queueTrackIds: List<String>?) {
        _playbackState.update {
            it.copy(
                currentTrackId = trackId,
                queueTrackIds = queueTrackIds ?: it.queueTrackIds,
                isPlaying = true,
                positionSeconds = 0f,
                activeSceneLabel = null
            )
        }
    }

    override fun skipNext() {
        val current = _playbackState.value
        val nextId = CultivationEngine.resolveNextTrackId(
            current.currentTrackId,
            current.queueTrackIds,
            current.repeatMode
        ) { 0 }
        _playbackState.update { it.copy(currentTrackId = nextId, positionSeconds = 0f) }
    }

    override fun skipPrevious() {
        val current = _playbackState.value
        val prevId = CultivationEngine.resolvePreviousTrackId(
            current.currentTrackId,
            current.queueTrackIds
        )
        _playbackState.update { it.copy(currentTrackId = prevId, positionSeconds = 0f) }
    }

    override fun seekTo(positionSeconds: Float) {
        _playbackState.update { it.copy(positionSeconds = positionSeconds) }
    }

    override fun cycleRepeatMode() {
        _playbackState.update { it.copy(repeatMode = it.repeatMode.nextMode()) }
    }

    override fun setTempoMultiplier(multiplier: Float) {
        _playbackState.update { it.copy(tempoMultiplier = multiplier) }
    }

    override fun setSleepTimer(minutes: Int?, stopAtEndOfTrack: Boolean) {
        _playbackState.update {
            it.copy(
                sleepTimerRemainingSeconds = minutes?.times(60),
                isSleepTimerEndOfTrack = stopAtEndOfTrack
            )
        }
    }

    override fun setAmbientLevel(layer: AmbientLayer, level: Float) {
        _playbackState.update { it.copy(ambientLevels = it.ambientLevels + (layer to level)) }
    }

    override fun applySoundscapeMix(levels: Map<AmbientLayer, Float>) {
        val full = AmbientLayer.entries.associateWith { levels[it] ?: 0f }
        _playbackState.update { it.copy(ambientLevels = full) }
    }

    override fun applySceneRadio(scene: SceneRadio) {
        val full = AmbientLayer.entries.associateWith { scene.ambientLevels[it] ?: 0f }
        _playbackState.update {
            it.copy(
                currentTrackId = scene.trackId,
                isPlaying = true,
                tempoMultiplier = scene.tempoMultiplier,
                sleepTimerRemainingSeconds = scene.sleepTimerMinutes?.times(60),
                isBreathGuideActive = scene.enableBreathGuide,
                activeSceneLabel = scene.title,
                ambientLevels = full
            )
        }
    }

    override fun toggleBreathGuide() {
        _playbackState.update { it.copy(isBreathGuideActive = !it.isBreathGuideActive) }
    }

    override fun playInstrumentNote(
        tone: InstrumentTone,
        frequencyHz: Float,
        velocity: Float,
        pan: Float,
        isSustainedFriction: Boolean
    ) {
        playedNotes.add(tone to frequencyHz)
    }

    override fun setSequencerPlaying(isPlaying: Boolean) {
        _isSequencerPlaying.value = isPlaying
        _activeSequencerStep.value = if (isPlaying) 0 else -1
    }

    override fun updateSequencerConfig(rows: List<List<Boolean>>, bpm: Int) = Unit

    override fun onAppBackgrounded(allowBackgroundPlayback: Boolean) {
        if (!allowBackgroundPlayback) {
            _playbackState.update { it.copy(isPlaying = false) }
        }
    }

    override fun release() = Unit
}
