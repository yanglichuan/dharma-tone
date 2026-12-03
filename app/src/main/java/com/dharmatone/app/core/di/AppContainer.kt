package com.dharmatone.app.core.di

import android.content.Context
import com.dharmatone.app.core.common.DefaultDispatcherProvider
import com.dharmatone.app.core.common.DispatcherProvider
import com.dharmatone.app.core.common.SystemTimeProvider
import com.dharmatone.app.core.common.TimeProvider
import com.dharmatone.app.data.audio.DharmaAudioEngine
import com.dharmatone.app.data.haptics.AndroidHapticEngine
import com.dharmatone.app.data.preferences.DataStorePreferencesRepository
import com.dharmatone.app.data.preferences.DataStoreUserProgressRepository
import com.dharmatone.app.domain.repository.PreferencesRepository
import com.dharmatone.app.domain.repository.UserProgressRepository
import com.dharmatone.app.domain.service.DharmaPlaybackController
import com.dharmatone.app.domain.service.HapticEngine

/**
 * Application-scoped dependency graph contract for manual dependency injection.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val timeProvider: TimeProvider
    val preferencesRepository: PreferencesRepository
    val userProgressRepository: UserProgressRepository
    val playbackController: DharmaPlaybackController
    val hapticEngine: HapticEngine
}

/**
 * Default production [AppContainer] instantiating application-scoped singletons lazily.
 */
class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext: Context = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
    }

    override val timeProvider: TimeProvider by lazy {
        SystemTimeProvider()
    }

    override val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(appContext)
    }

    override val userProgressRepository: UserProgressRepository by lazy {
        DataStoreUserProgressRepository(appContext, timeProvider)
    }

    override val playbackController: DharmaPlaybackController by lazy {
        DharmaAudioEngine(
            preferencesRepository = preferencesRepository,
            userProgressRepository = userProgressRepository,
            dispatchers = dispatchers
        )
    }

    override val hapticEngine: HapticEngine by lazy {
        AndroidHapticEngine(appContext)
    }
}
