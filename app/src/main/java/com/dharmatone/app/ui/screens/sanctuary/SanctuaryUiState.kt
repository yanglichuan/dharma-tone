package com.dharmatone.app.ui.screens.sanctuary

import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.CultivationRealm

/**
 * Immutable UI snapshot for the Sanctuary Journey & Preferences screen.
 */
data class SanctuaryUiState(
    val currentRealm: CultivationRealm = CultivationRealm.INITIATE,
    val nextRealmTitle: String? = CultivationRealm.SERENE_LISTENER.title,
    val realmProgress: Float = 0f,
    val todayListeningMinutes: Int = 0,
    val totalListeningMinutes: Int = 0,
    val streakDays: Int = 0,
    val totalInstrumentHits: Long = 0L,
    val weeklyMinutes: List<Pair<String, Int>> = emptyList(),
    val preferences: AppPreferences = AppPreferences()
)
