package com.dharmatone.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dharmatone.app.domain.model.AppPreferences
import com.dharmatone.app.service.DharmaPlaybackService
import com.dharmatone.app.ui.navigation.AppNavHost
import com.dharmatone.app.ui.theme.DharmaToneTheme
import com.dharmatone.app.ui.theme.rememberIsDarkTheme

/**
 * Single-activity Compose host managing edge-to-edge theming, background media service,
 * and global haptic configuration.
 */
class MainActivity : ComponentActivity() {

    private var latestAllowBackgroundPlayback = true

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val appContainer = (application as MainApplication).container
        setContent {
            val preferences by appContainer.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = AppPreferences())
            val playbackState by appContainer.playbackController.playbackState
                .collectAsStateWithLifecycle()
            val isDarkTheme = rememberIsDarkTheme(preferences.themeMode)

            latestAllowBackgroundPlayback = preferences.isBackgroundPlaybackEnabled

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            LaunchedEffect(playbackState.isPlaying, preferences.isBackgroundPlaybackEnabled) {
                if (playbackState.isPlaying && preferences.isBackgroundPlaybackEnabled) {
                    DharmaPlaybackService.startServiceSafely(applicationContext)
                }
            }

            val systemHaptics = LocalHapticFeedback.current
            val effectiveHaptics = if (preferences.isHapticsEnabled) {
                systemHaptics
            } else {
                NoOpHapticFeedback
            }

            CompositionLocalProvider(LocalHapticFeedback provides effectiveHaptics) {
                DharmaToneTheme(themeMode = preferences.themeMode) {
                    AppNavHost(appContainer = appContainer)
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        val appContainer = (application as MainApplication).container
        appContainer.playbackController.onAppBackgrounded(latestAllowBackgroundPlayback)
    }
}

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}
