package com.dharmatone.app.ui.screens.studio

import com.dharmatone.app.domain.model.PlayableInstrumentKind
import com.dharmatone.app.domain.model.UserProgress

/**
 * Immutable UI snapshot for the Interactive Buddhist Instrument Studio screen.
 */
data class StudioUiState(
    val selectedInstrument: PlayableInstrumentKind = PlayableInstrumentKind.SINGING_BOWLS,
    val totalInstrumentHits: Long = 0L,
    val todayInstrumentHits: Int = 0,
    val sequencerRows: List<List<Boolean>> = UserProgress.defaultSequencerRows(),
    val sequencerBpm: Int = 72,
    val isSequencerPlaying: Boolean = false,
    val activeSequencerStep: Int = -1
)
