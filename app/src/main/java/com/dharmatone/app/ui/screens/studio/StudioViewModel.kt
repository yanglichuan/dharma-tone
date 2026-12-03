package com.dharmatone.app.ui.screens.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dharmatone.app.core.common.TimeProvider
import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.PlayableInstrumentKind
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
 * ViewModel coordinating the 7 Chakra Singing Bowls, Lotus Harp glissando, Temple Bells,
 * and 4x8 Zen Percussion Sequencer.
 */
class StudioViewModel(
    private val playbackController: DharmaPlaybackController,
    private val userProgressRepository: UserProgressRepository,
    private val preferencesRepository: PreferencesRepository,
    private val hapticEngine: HapticEngine,
    private val timeProvider: TimeProvider
) : ViewModel() {

    private val selectedInstrumentFlow = MutableStateFlow(PlayableInstrumentKind.SINGING_BOWLS)
    private var currentHapticStrength: HapticStrength = HapticStrength.GENTLE

    val uiState: StateFlow<StudioUiState> = combine(
        selectedInstrumentFlow,
        userProgressRepository.progressFlow,
        preferencesRepository.preferencesFlow,
        playbackController.isSequencerPlaying,
        playbackController.activeSequencerStep
    ) { instrument: PlayableInstrumentKind,
        progress: UserProgress,
        prefs: AppPreferences,
        isSeqPlaying: Boolean,
        activeStep: Int ->
        currentHapticStrength = prefs.hapticStrength
        val normalizedRows = CultivationEngine.normalizeSequencerRows(progress.sequencerRows)
        playbackController.updateSequencerConfig(normalizedRows, progress.sequencerBpm)
        val todayKey = timeProvider.todayDateKey()
        val todayHits = progress.dailyRecords.firstOrNull { it.dateKey == todayKey }?.instrumentHits ?: 0
        StudioUiState(
            selectedInstrument = instrument,
            totalInstrumentHits = progress.totalInstrumentHits,
            todayInstrumentHits = todayHits,
            sequencerRows = normalizedRows,
            sequencerBpm = progress.sequencerBpm,
            isSequencerPlaying = isSeqPlaying,
            activeSequencerStep = activeStep
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StudioUiState()
    )

    /** Switches the active playable instrument workspace. */
    fun selectInstrument(kind: PlayableInstrumentKind) {
        hapticEngine.pulse(currentHapticStrength)
        selectedInstrumentFlow.value = kind
    }

    /** Strikes or rubs one of the 7 chakra Tibetan singing bowls. */
    fun playChakraBowl(bowlIndex: Int, isRimFriction: Boolean = false) {
        val spec = BuddhistMusicCatalog.chakraBowls.getOrNull(bowlIndex) ?: return
        val pan = ((bowlIndex - 3) / 3f) * 0.55f
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = !isRimFriction)
        playbackController.playInstrumentNote(
            tone = InstrumentTone.SINGING_BOWL,
            frequencyHz = spec.baseFrequencyHz,
            velocity = if (isRimFriction) 0.55f else 0.90f,
            pan = pan,
            isSustainedFriction = isRimFriction
        )
        recordHit()
    }

    /** Plucks one of the 7 pentatonic Lotus Harp strings. */
    fun pluckHarpString(stringIndex: Int) {
        val spec = BuddhistMusicCatalog.lotusHarpStrings.getOrNull(stringIndex) ?: return
        val pan = ((stringIndex - 3) / 3f) * 0.65f
        hapticEngine.pulse(currentHapticStrength)
        playbackController.playInstrumentNote(
            tone = InstrumentTone.GUQIN_PLUCK,
            frequencyHz = spec.second,
            velocity = 0.88f,
            pan = pan
        )
        recordHit()
    }

    /** Plays the grand temple bronze bell or a jade chime pad. */
    fun playBellOrChime(tone: InstrumentTone, frequencyHz: Float, pan: Float = 0f) {
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = tone == InstrumentTone.TEMPLE_BELL)
        playbackController.playInstrumentNote(
            tone = tone,
            frequencyHz = frequencyHz,
            velocity = 0.92f,
            pan = pan
        )
        recordHit()
    }

    /** Starts or pauses the 4x8 percussion sequencer. */
    fun toggleSequencerPlayback() {
        hapticEngine.pulse(currentHapticStrength, isStrongAccent = true)
        playbackController.setSequencerPlaying(!uiState.value.isSequencerPlaying)
    }

    /** Toggles step activation inside the 4x8 sequencer grid. */
    fun toggleSequencerCell(row: Int, step: Int) {
        hapticEngine.pulse(currentHapticStrength)
        viewModelScope.launch {
            userProgressRepository.toggleSequencerCell(row, step)
        }
    }

    /** Adjusts the interactive sequencer BPM (`50..140`). */
    fun updateSequencerBpm(bpm: Int) {
        viewModelScope.launch {
            userProgressRepository.updateSequencerBpm(bpm)
        }
    }

    private fun recordHit() {
        viewModelScope.launch {
            userProgressRepository.recordInstrumentHit(1)
        }
    }
}
