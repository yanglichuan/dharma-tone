package com.dharmatone.app.data.preferences

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.ReverbSpace
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.ThemeMode
import com.dharmatone.app.domain.model.TuningStandard
import com.dharmatone.app.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val PREFERENCES_STORE_NAME = "app_preferences"
private const val LOG_TAG = "PreferencesRepo"

private val Context.appPreferencesStore: DataStore<Preferences> by preferencesDataStore(
    name = PREFERENCES_STORE_NAME
)

/**
 * Jetpack DataStore implementation of [PreferencesRepository].
 */
class DataStorePreferencesRepository(
    private val context: Context
) : PreferencesRepository {

    override val preferencesFlow: Flow<AppPreferences> = context.appPreferencesStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(LOG_TAG, "Failed reading preferences; falling back to defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { stored ->
            val rawTheme = stored[KEY_THEME_MODE]
            AppPreferences(
                themeMode = if (rawTheme == null) ThemeMode.DARK else ThemeMode.fromStorageKey(rawTheme),
                hapticStrength = resolveHapticStrength(stored),
                tuningStandard = TuningStandard.fromStorageKey(stored[KEY_TUNING_STANDARD]),
                reverbSpace = ReverbSpace.fromStorageKey(stored[KEY_REVERB_SPACE]),
                visualStyle = StageVisualStyle.fromStorageKey(stored[KEY_VISUAL_STYLE]),
                isReducedMotion = stored[KEY_IS_REDUCED_MOTION] ?: false,
                isLyricAnnotationVisible = stored[KEY_IS_LYRIC_ANNOTATION] ?: true,
                isBackgroundPlaybackEnabled = stored[KEY_IS_BACKGROUND_PLAYBACK] ?: true
            )
        }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        writePreference { prefs -> prefs[KEY_THEME_MODE] = themeMode.storageKey }
    }

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) {
        val mapped = if (isEnabled) HapticStrength.GENTLE else HapticStrength.OFF
        updateHapticStrength(mapped)
    }

    override suspend fun updateHapticStrength(strength: HapticStrength) {
        writePreference { prefs ->
            prefs[KEY_HAPTIC_STRENGTH] = strength.storageKey
            prefs[KEY_IS_HAPTICS_ENABLED] = strength != HapticStrength.OFF
        }
    }

    override suspend fun updateTuningStandard(standard: TuningStandard) {
        writePreference { prefs -> prefs[KEY_TUNING_STANDARD] = standard.storageKey }
    }

    override suspend fun updateReverbSpace(reverbSpace: ReverbSpace) {
        writePreference { prefs -> prefs[KEY_REVERB_SPACE] = reverbSpace.storageKey }
    }

    override suspend fun updateVisualStyle(visualStyle: StageVisualStyle) {
        writePreference { prefs -> prefs[KEY_VISUAL_STYLE] = visualStyle.storageKey }
    }

    override suspend fun updateReducedMotion(isReduced: Boolean) {
        writePreference { prefs -> prefs[KEY_IS_REDUCED_MOTION] = isReduced }
    }

    override suspend fun updateLyricAnnotationVisible(isVisible: Boolean) {
        writePreference { prefs -> prefs[KEY_IS_LYRIC_ANNOTATION] = isVisible }
    }

    override suspend fun updateBackgroundPlaybackEnabled(isEnabled: Boolean) {
        writePreference { prefs -> prefs[KEY_IS_BACKGROUND_PLAYBACK] = isEnabled }
    }

    private fun resolveHapticStrength(stored: Preferences): HapticStrength {
        stored[KEY_HAPTIC_STRENGTH]?.let { return HapticStrength.fromStorageKey(it) }
        val legacyEnabled = stored[KEY_IS_HAPTICS_ENABLED] ?: true
        return if (legacyEnabled) HapticStrength.GENTLE else HapticStrength.OFF
    }

    private suspend fun writePreference(
        block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit
    ) {
        try {
            context.appPreferencesStore.edit(block)
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Failed persisting preference change", exception)
            throw exception
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_IS_HAPTICS_ENABLED = booleanPreferencesKey("is_haptics_enabled")
        val KEY_HAPTIC_STRENGTH = stringPreferencesKey("haptic_strength")
        val KEY_TUNING_STANDARD = stringPreferencesKey("tuning_standard")
        val KEY_REVERB_SPACE = stringPreferencesKey("reverb_space")
        val KEY_VISUAL_STYLE = stringPreferencesKey("visual_style")
        val KEY_IS_REDUCED_MOTION = booleanPreferencesKey("is_reduced_motion")
        val KEY_IS_LYRIC_ANNOTATION = booleanPreferencesKey("is_lyric_annotation")
        val KEY_IS_BACKGROUND_PLAYBACK = booleanPreferencesKey("is_background_playback")
    }
}
