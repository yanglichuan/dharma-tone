package com.dharmatone.app.data.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import android.util.Log
import com.dharmatone.app.core.common.DispatcherProvider
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.AudioTelemetry
import com.dharmatone.app.domain.model.BuddhistTrack
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.PlaybackState
import com.dharmatone.app.domain.model.ReverbSpace
import com.dharmatone.app.domain.model.SceneRadio
import com.dharmatone.app.domain.model.TuningStandard
import com.dharmatone.app.domain.model.UserProgress
import com.dharmatone.app.domain.repository.PreferencesRepository
import com.dharmatone.app.domain.repository.UserProgressRepository
import com.dharmatone.app.domain.service.CultivationEngine
import com.dharmatone.app.domain.service.DharmaPlaybackController
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Low-latency single-AudioTrack DSP music player, ambient soundscape mixer, and instrument synth.
 */
class DharmaAudioEngine(
    private val preferencesRepository: PreferencesRepository,
    private val userProgressRepository: UserProgressRepository,
    dispatchers: DispatcherProvider
) : DharmaPlaybackController {

    private sealed interface AudioCommand {
        data class TriggerNote(
            val tone: InstrumentTone,
            val frequencyHz: Float,
            val velocity: Float,
            val pan: Float,
            val isSustainedFriction: Boolean
        ) : AudioCommand

        data class SetAmbient(val layer: AmbientLayer, val level: Float) : AudioCommand
        data object ResetScoreTiming : AudioCommand
    }

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val commandQueue = ConcurrentLinkedQueue<AudioCommand>()

    private val voicePool = SynthVoicePool()
    private val ambientGenerator = AmbientSoundGenerator()
    private val reverb = StereoTempleReverb()
    private val spectrumAnalyzer = SpectrumAnalyzer()

    private val _playbackState = MutableStateFlow(
        PlaybackState(
            currentTrackId = BuddhistMusicCatalog.tracks.first().id,
            queueTrackIds = BuddhistMusicCatalog.tracks.map { track -> track.id }
        )
    )
    override val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _telemetry = MutableStateFlow(AudioTelemetry())
    override val telemetry: StateFlow<AudioTelemetry> = _telemetry.asStateFlow()

    private val _activeSequencerStep = MutableStateFlow(-1)
    override val activeSequencerStep: StateFlow<Int> = _activeSequencerStep.asStateFlow()

    private val _isSequencerPlaying = MutableStateFlow(false)
    override val isSequencerPlaying: StateFlow<Boolean> = _isSequencerPlaying.asStateFlow()

    @Volatile
    private var currentTuning: TuningStandard = TuningStandard.SACRED_432

    @Volatile
    private var currentReverb: ReverbSpace = ReverbSpace.ZEN_ROOM

    @Volatile
    private var sequencerRows: List<List<Boolean>> = UserProgress.defaultSequencerRows()

    @Volatile
    private var sequencerBpm: Int = 72

    private val isRenderThreadRunning = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)
    private var renderThread: Thread? = null

    private var trackStepCursor = 0
    private var trackStepElapsedSec = 0f
    private var sequencerStepCursor = 0
    private var sequencerElapsedSec = 0f
    private var uiPositionSyncAccumSec = 0f
    private var sleepTimerTickAccumSec = 0f
    private var listenedSecondsBuffer = 0f
    private var silentIdleAccumSec = 0f
    private var chunkCounter = 0

    private val monoMixBuffer = FloatArray(CHUNK_FRAMES)
    private val pcmOutputBuffer = ShortArray(CHUNK_FRAMES * 2)
    private val voiceStereoScratch = FloatArray(2)
    private val ambientStereoScratch = FloatArray(2)
    private val reverbStereoScratch = FloatArray(2)

    init {
        observePreferences()
    }

    override fun togglePlayPause() {
        val wasPlaying = _playbackState.value.isPlaying
        if (!wasPlaying) {
            // Restart timer cleanly if user hits play after track ended
            _playbackState.update { state -> state.copy(isPlaying = true) }
            if (trackStepCursor == 0 && _playbackState.value.positionSeconds < 0.05f) {
                commandQueue.add(AudioCommand.ResetScoreTiming)
            }
            ensureRenderThreadActive()
        } else {
            flushListeningSeconds()
            _playbackState.update { state -> state.copy(isPlaying = false) }
        }
    }

    override fun playTrack(trackId: String, queueTrackIds: List<String>?) {
        val resolvedTrack = BuddhistMusicCatalog.findTrackById(trackId)
        flushListeningSeconds()
        _playbackState.update { current ->
            val updatedQueue = queueTrackIds?.takeIf { it.isNotEmpty() } ?: current.queueTrackIds
            current.copy(
                currentTrackId = resolvedTrack.id,
                queueTrackIds = updatedQueue,
                isPlaying = true,
                positionSeconds = 0f,
                activeSceneLabel = null
            )
        }
        commandQueue.add(AudioCommand.ResetScoreTiming)
        ensureRenderThreadActive()
    }

    override fun skipNext() {
        val current = _playbackState.value
        val nextId = CultivationEngine.resolveNextTrackId(
            currentTrackId = current.currentTrackId,
            queue = current.queueTrackIds,
            repeatMode = current.repeatMode,
            randomIndexProvider = { bound -> Random.nextInt(bound) }
        )
        switchTrackKeepingPlayIntent(nextId, forcePlay = true)
    }

    override fun skipPrevious() {
        val current = _playbackState.value
        if (current.positionSeconds > RESTART_THRESHOLD_SECONDS) {
            seekTo(0f)
            return
        }
        val prevId = CultivationEngine.resolvePreviousTrackId(
            currentTrackId = current.currentTrackId,
            queue = current.queueTrackIds
        )
        switchTrackKeepingPlayIntent(prevId, forcePlay = current.isPlaying)
    }

    override fun seekTo(positionSeconds: Float) {
        val current = _playbackState.value
        val track = BuddhistMusicCatalog.findTrackById(current.currentTrackId)
        val clamped = positionSeconds.coerceIn(0f, track.durationSeconds.toFloat())
        _playbackState.update { state -> state.copy(positionSeconds = clamped) }
        commandQueue.add(AudioCommand.ResetScoreTiming)
    }

    override fun cycleRepeatMode() {
        _playbackState.update { state -> state.copy(repeatMode = state.repeatMode.nextMode()) }
    }

    override fun setTempoMultiplier(multiplier: Float) {
        val clamped = multiplier.coerceIn(0.75f, 1.35f)
        _playbackState.update { state -> state.copy(tempoMultiplier = clamped) }
    }

    override fun setSleepTimer(minutes: Int?, stopAtEndOfTrack: Boolean) {
        _playbackState.update { state ->
            state.copy(
                sleepTimerRemainingSeconds = minutes?.times(60),
                isSleepTimerEndOfTrack = stopAtEndOfTrack
            )
        }
    }

    override fun setAmbientLevel(layer: AmbientLayer, level: Float) {
        val clamped = level.coerceIn(0f, 1f)
        _playbackState.update { state ->
            state.copy(ambientLevels = state.ambientLevels + (layer to clamped))
        }
        commandQueue.add(AudioCommand.SetAmbient(layer, clamped))
        if (clamped > 0.01f) {
            ensureRenderThreadActive()
        }
    }

    override fun applySoundscapeMix(levels: Map<AmbientLayer, Float>) {
        val fullMix = AmbientLayer.entries.associateWith { layer ->
            (levels[layer] ?: 0f).coerceIn(0f, 1f)
        }
        _playbackState.update { state -> state.copy(ambientLevels = fullMix) }
        fullMix.forEach { (layer, value) ->
            commandQueue.add(AudioCommand.SetAmbient(layer, value))
        }
        if (fullMix.values.any { it > 0.01f }) {
            ensureRenderThreadActive()
        }
    }

    override fun applySceneRadio(scene: SceneRadio) {
        val fullMix = AmbientLayer.entries.associateWith { layer ->
            (scene.ambientLevels[layer] ?: 0f).coerceIn(0f, 1f)
        }
        flushListeningSeconds()
        _playbackState.update { state ->
            state.copy(
                currentTrackId = BuddhistMusicCatalog.findTrackById(scene.trackId).id,
                isPlaying = true,
                positionSeconds = 0f,
                tempoMultiplier = scene.tempoMultiplier,
                sleepTimerRemainingSeconds = scene.sleepTimerMinutes?.times(60),
                isSleepTimerEndOfTrack = false,
                isBreathGuideActive = scene.enableBreathGuide,
                activeSceneLabel = scene.title,
                ambientLevels = fullMix
            )
        }
        fullMix.forEach { (layer, value) ->
            commandQueue.add(AudioCommand.SetAmbient(layer, value))
        }
        commandQueue.add(AudioCommand.ResetScoreTiming)
        ensureRenderThreadActive()
    }

    override fun toggleBreathGuide() {
        _playbackState.update { state ->
            state.copy(isBreathGuideActive = !state.isBreathGuideActive)
        }
    }

    override fun playInstrumentNote(
        tone: InstrumentTone,
        frequencyHz: Float,
        velocity: Float,
        pan: Float,
        isSustainedFriction: Boolean
    ) {
        val scaledFreq = frequencyHz * currentTuning.pitchMultiplier
        commandQueue.add(
            AudioCommand.TriggerNote(
                tone = tone,
                frequencyHz = scaledFreq,
                velocity = velocity,
                pan = pan,
                isSustainedFriction = isSustainedFriction
            )
        )
        ensureRenderThreadActive()
    }

    override fun setSequencerPlaying(isPlaying: Boolean) {
        _isSequencerPlaying.value = isPlaying
        if (isPlaying) {
            sequencerStepCursor = 0
            sequencerElapsedSec = 99f // trigger step 0 immediately
            ensureRenderThreadActive()
        } else {
            _activeSequencerStep.value = -1
        }
    }

    override fun updateSequencerConfig(rows: List<List<Boolean>>, bpm: Int) {
        sequencerRows = CultivationEngine.normalizeSequencerRows(rows)
        sequencerBpm = bpm.coerceIn(50, 140)
    }

    override fun onAppBackgrounded(allowBackgroundPlayback: Boolean) {
        if (!allowBackgroundPlayback && _playbackState.value.isPlaying) {
            flushListeningSeconds()
            _playbackState.update { state -> state.copy(isPlaying = false) }
        }
        if (!allowBackgroundPlayback && _isSequencerPlaying.value) {
            setSequencerPlaying(false)
        }
    }

    override fun release() {
        if (isReleased.compareAndSet(false, true)) {
            flushListeningSeconds()
            isRenderThreadRunning.set(false)
            renderThread?.interrupt()
            renderThread = null
            scope.cancel()
        }
    }

    private fun observePreferences() {
        scope.launch {
            preferencesRepository.preferencesFlow.collect { prefs: AppPreferences ->
                currentTuning = prefs.tuningStandard
                currentReverb = prefs.reverbSpace
            }
        }
    }

    private fun switchTrackKeepingPlayIntent(trackId: String, forcePlay: Boolean) {
        val resolved = BuddhistMusicCatalog.findTrackById(trackId)
        flushListeningSeconds()
        _playbackState.update { state ->
            state.copy(
                currentTrackId = resolved.id,
                isPlaying = forcePlay,
                positionSeconds = 0f,
                activeSceneLabel = null
            )
        }
        commandQueue.add(AudioCommand.ResetScoreTiming)
        if (forcePlay) {
            ensureRenderThreadActive()
        }
    }

    private fun ensureRenderThreadActive() {
        if (isReleased.get()) return
        if (isRenderThreadRunning.compareAndSet(false, true)) {
            val worker = Thread(::runAudioLoop, "DharmaAudioSynth")
            renderThread = worker
            worker.start()
        }
    }

    private fun runAudioLoop() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        val audioTrack = createAudioTrackOrNull()
        if (audioTrack == null) {
            isRenderThreadRunning.set(false)
            return
        }
        try {
            audioTrack.play()
            reverb.clear()
            silentIdleAccumSec = 0f

            while (isRenderThreadRunning.get() && !isReleased.get()) {
                drainCommandQueue()
                val chunkDurationSec = CHUNK_FRAMES / SAMPLE_RATE.toFloat()
                val snapshot = _playbackState.value
                val track = BuddhistMusicCatalog.findTrackById(snapshot.currentTrackId)

                advanceTrackSequencer(snapshot, track, chunkDurationSec)
                advanceCustomSequencer(chunkDurationSec)

                val sleepFadeGain = computeSleepTimerGain(snapshot, chunkDurationSec)
                renderAudioChunk(sleepFadeGain)

                val writeResult = audioTrack.write(pcmOutputBuffer, 0, pcmOutputBuffer.size)
                if (writeResult < 0) {
                    Log.w(LOG_TAG, "AudioTrack write error code: $writeResult")
                    break
                }

                updateTelemetryAndIdleState(snapshot.isPlaying, chunkDurationSec)
            }
        } catch (exception: IllegalStateException) {
            Log.e(LOG_TAG, "AudioTrack playback interrupted", exception)
        } finally {
            runCatching {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.release()
            }
            _telemetry.value = AudioTelemetry()
            isRenderThreadRunning.set(false)
            flushListeningSeconds()
        }
    }

    private fun createAudioTrackOrNull(): AudioTrack? {
        return try {
            val minBufferBytes = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val targetBytes = max(minBufferBytes, CHUNK_FRAMES * 4 * 4)
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(targetBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (exception: UnsupportedOperationException) {
            Log.e(LOG_TAG, "Failed creating AudioTrack", exception)
            null
        } catch (exception: IllegalArgumentException) {
            Log.e(LOG_TAG, "Invalid AudioTrack configuration", exception)
            null
        }
    }

    private fun drainCommandQueue() {
        while (true) {
            val command = commandQueue.poll() ?: break
            when (command) {
                is AudioCommand.TriggerNote -> {
                    voicePool.trigger(
                        tone = command.tone,
                        frequencyHz = command.frequencyHz,
                        velocity = command.velocity,
                        pan = command.pan,
                        isFrictionSustain = command.isSustainedFriction
                    )
                }
                is AudioCommand.SetAmbient -> {
                    ambientGenerator.setTargetLevel(command.layer, command.level)
                }
                AudioCommand.ResetScoreTiming -> {
                    trackStepCursor = 0
                    trackStepElapsedSec = 99f
                }
            }
        }
    }

    private fun advanceTrackSequencer(
        state: PlaybackState,
        track: BuddhistTrack,
        chunkSec: Float
    ) {
        if (!state.isPlaying) return

        val score = track.score
        val effectiveBpm = score.baseBpm * state.tempoMultiplier
        val stepIntervalSec = 60f / (effectiveBpm * score.stepsPerBeat.coerceAtLeast(1))
        trackStepElapsedSec += chunkSec

        if (trackStepElapsedSec >= stepIntervalSec) {
            trackStepElapsedSec -= stepIntervalSec
            triggerTrackScoreStep(track)
            trackStepCursor = (trackStepCursor + 1) % score.melodySteps.size
        }

        uiPositionSyncAccumSec += chunkSec
        listenedSecondsBuffer += chunkSec
        if (listenedSecondsBuffer >= LISTEN_FLUSH_INTERVAL_SEC) {
            flushListeningSeconds()
        }
        if (uiPositionSyncAccumSec >= UI_POSITION_SYNC_SEC) {
            val elapsed = uiPositionSyncAccumSec
            uiPositionSyncAccumSec = 0f
            advanceTrackPosition(track, elapsed)
        }
    }

    private fun triggerTrackScoreStep(track: BuddhistTrack) {
        val score = track.score
        val step = score.melodySteps[trackStepCursor]
        val tuningRatio = currentTuning.pitchMultiplier
        val stepDurationSec = (60f / (score.baseBpm * _playbackState.value.tempoMultiplier)) *
            step.durationSteps.toFloat()

        step.noteIndex?.let { idx ->
            val pitchHz = score.scaleFrequenciesHz.getOrNull(idx) ?: return@let
            voicePool.trigger(
                tone = score.leadInstrument,
                frequencyHz = pitchHz * tuningRatio,
                velocity = step.velocity * 0.78f,
                pan = ((trackStepCursor % 5) - 2) * 0.10f,
                durationSecOverride = max(stepDurationSec * 1.45f, 1.6f)
            )
        }

        if (trackStepCursor % 8 == 0 && score.droneNoteIndices.isNotEmpty()) {
            val droneCycle = (trackStepCursor / 8) % score.droneNoteIndices.size
            val droneIdx = score.droneNoteIndices[droneCycle]
            score.scaleFrequenciesHz.getOrNull(droneIdx)?.let { droneHz ->
                voicePool.trigger(
                    tone = score.padInstrument,
                    frequencyHz = droneHz * tuningRatio,
                    velocity = 0.50f,
                    pan = 0f,
                    durationSecOverride = 5.4f
                )
            }
        }

        if (step.hasAccentBell) {
            val bellHz = score.scaleFrequenciesHz.getOrElse(0) { 146.83f } * 2f * tuningRatio
            voicePool.trigger(
                tone = score.accentInstrument,
                frequencyHz = bellHz,
                velocity = 0.56f,
                pan = 0.22f
            )
        }

        if (step.hasWoodPulse) {
            voicePool.trigger(
                tone = InstrumentTone.WOOD_CLAPPER,
                frequencyHz = 392f * tuningRatio,
                velocity = 0.34f,
                pan = -0.18f
            )
        }
    }

    private fun advanceTrackPosition(track: BuddhistTrack, elapsedSec: Float) {
        val current = _playbackState.value
        val nextPos = current.positionSeconds + elapsedSec
        if (nextPos < track.durationSeconds.toFloat()) {
            _playbackState.update { state -> state.copy(positionSeconds = nextPos) }
            return
        }
        if (current.isSleepTimerEndOfTrack) {
            flushListeningSeconds()
            _playbackState.update { state ->
                state.copy(
                    isPlaying = false,
                    positionSeconds = 0f,
                    isSleepTimerEndOfTrack = false
                )
            }
            return
        }
        val nextId = CultivationEngine.resolveNextTrackId(
            currentTrackId = current.currentTrackId,
            queue = current.queueTrackIds,
            repeatMode = current.repeatMode,
            randomIndexProvider = { bound -> Random.nextInt(bound) }
        )
        val resolvedNext = BuddhistMusicCatalog.findTrackById(nextId)
        _playbackState.update { state ->
            state.copy(
                currentTrackId = resolvedNext.id,
                positionSeconds = 0f
            )
        }
        trackStepCursor = 0
        trackStepElapsedSec = 99f
    }

    private fun advanceCustomSequencer(chunkSec: Float) {
        if (!_isSequencerPlaying.value) return
        val stepIntervalSec = 60f / (sequencerBpm * 2f)
        sequencerElapsedSec += chunkSec
        if (sequencerElapsedSec < stepIntervalSec) return

        sequencerElapsedSec -= stepIntervalSec
        val currentStep = sequencerStepCursor
        _activeSequencerStep.value = currentStep
        val rows = sequencerRows
        val tuningRatio = currentTuning.pitchMultiplier

        BuddhistMusicCatalog.sequencerTracks.forEach { rowSpec ->
            val isTriggered = rows.getOrNull(rowSpec.rowIndex)?.getOrNull(currentStep) == true
            if (isTriggered) {
                voicePool.trigger(
                    tone = rowSpec.tone,
                    frequencyHz = rowSpec.pitchHz * tuningRatio,
                    velocity = 0.72f,
                    pan = (rowSpec.rowIndex - 1.5f) * 0.22f
                )
            }
        }
        sequencerStepCursor = (currentStep + 1) % UserProgress.SEQUENCER_STEP_COUNT
    }

    private fun computeSleepTimerGain(state: PlaybackState, chunkSec: Float): Float {
        val remaining = state.sleepTimerRemainingSeconds ?: return 1f
        if (!state.isPlaying && !ambientGenerator.isAnyLayerActive()) {
            return 1f
        }
        sleepTimerTickAccumSec += chunkSec
        if (sleepTimerTickAccumSec >= 1f) {
            val wholeSeconds = sleepTimerTickAccumSec.toInt()
            sleepTimerTickAccumSec -= wholeSeconds
            val updatedRemaining = (remaining - wholeSeconds).coerceAtLeast(0)
            if (updatedRemaining == 0) {
                applySleepTimerStop()
                return 0f
            }
            _playbackState.update { current ->
                current.copy(sleepTimerRemainingSeconds = updatedRemaining)
            }
        }
        return if (remaining <= SLEEP_FADE_WINDOW_SEC) {
            (remaining.toFloat() / SLEEP_FADE_WINDOW_SEC).coerceIn(0f, 1f)
        } else {
            1f
        }
    }

    private fun applySleepTimerStop() {
        flushListeningSeconds()
        _playbackState.update { current ->
            current.copy(
                isPlaying = false,
                sleepTimerRemainingSeconds = null,
                ambientLevels = AmbientLayer.entries.associateWith { 0f }
            )
        }
        AmbientLayer.entries.forEach { layer ->
            ambientGenerator.setTargetLevel(layer, 0f)
        }
        voicePool.silenceAll()
    }

    private fun renderAudioChunk(sleepFadeGain: Float) {
        val tuningRatio = currentTuning.pitchMultiplier
        val wetMix = currentReverb.wetMix
        val sampleRateFloat = SAMPLE_RATE.toFloat()

        for (frame in 0 until CHUNK_FRAMES) {
            voicePool.renderSample(sampleRateFloat, voiceStereoScratch)
            ambientGenerator.renderSample(sampleRateFloat, tuningRatio, voicePool, ambientStereoScratch)

            val dryLeft = (voiceStereoScratch[0] + ambientStereoScratch[0]) * sleepFadeGain
            val dryRight = (voiceStereoScratch[1] + ambientStereoScratch[1]) * sleepFadeGain

            reverb.processFrame(dryLeft, dryRight, wetMix, reverbStereoScratch)

            val outLeft = softLimit(reverbStereoScratch[0])
            val outRight = softLimit(reverbStereoScratch[1])

            monoMixBuffer[frame] = (outLeft + outRight) * 0.5f
            pcmOutputBuffer[frame * 2] = (outLeft * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
            pcmOutputBuffer[frame * 2 + 1] = (outRight * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private fun updateTelemetryAndIdleState(isTrackPlaying: Boolean, chunkSec: Float) {
        chunkCounter++
        val hasAudioActivity = isTrackPlaying ||
            _isSequencerPlaying.value ||
            ambientGenerator.isAnyLayerActive() ||
            voicePool.hasActiveVoices()

        if (chunkCounter % SPECTRUM_UPDATE_STRIDE == 0) {
            _telemetry.value = if (hasAudioActivity) {
                spectrumAnalyzer.analyze(monoMixBuffer, CHUNK_FRAMES)
            } else {
                spectrumAnalyzer.decayToSilence()
            }
        }

        if (hasAudioActivity) {
            silentIdleAccumSec = 0f
        } else {
            silentIdleAccumSec += chunkSec
            if (silentIdleAccumSec >= IDLE_STOP_TIMEOUT_SEC) {
                isRenderThreadRunning.set(false)
            }
        }
    }

    private fun flushListeningSeconds() {
        val wholeSeconds = listenedSecondsBuffer.toInt()
        if (wholeSeconds <= 0) return
        listenedSecondsBuffer -= wholeSeconds
        scope.launch {
            runCatching { userProgressRepository.addListeningSeconds(wholeSeconds) }
                .onFailure { error -> Log.w(LOG_TAG, "Failed persisting listening seconds", error) }
        }
    }

    private fun softLimit(sample: Float): Float {
        return sample / (1f + abs(sample) * 0.42f)
    }

    private companion object {
        const val LOG_TAG = "DharmaAudioEngine"
        const val SAMPLE_RATE = 44100
        const val CHUNK_FRAMES = 512
        const val SPECTRUM_UPDATE_STRIDE = 3
        const val UI_POSITION_SYNC_SEC = 0.25f
        const val LISTEN_FLUSH_INTERVAL_SEC = 5f
        const val RESTART_THRESHOLD_SECONDS = 4f
        const val SLEEP_FADE_WINDOW_SEC = 15
        const val IDLE_STOP_TIMEOUT_SEC = 2.5f
    }
}
