package com.dharmatone.app.ui.screens

import com.dharmatone.app.domain.catalog.BuddhistMusicCatalog
import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.model.InstrumentTone
import com.dharmatone.app.domain.model.PlayableInstrumentKind
import com.dharmatone.app.domain.model.RepeatMode
import com.dharmatone.app.domain.model.ReverbSpace
import com.dharmatone.app.domain.model.StageVisualStyle
import com.dharmatone.app.domain.model.ThemeMode
import com.dharmatone.app.domain.model.TrackCategory
import com.dharmatone.app.domain.model.TuningStandard
import com.dharmatone.app.testutil.FakeHapticEngine
import com.dharmatone.app.testutil.FakePlaybackController
import com.dharmatone.app.testutil.FakePreferencesRepository
import com.dharmatone.app.testutil.FakeTimeProvider
import com.dharmatone.app.testutil.FakeUserProgressRepository
import com.dharmatone.app.testutil.MainDispatcherRule
import com.dharmatone.app.ui.screens.library.LibraryViewModel
import com.dharmatone.app.ui.screens.sanctuary.SanctuaryViewModel
import com.dharmatone.app.ui.screens.stage.StageViewModel
import com.dharmatone.app.ui.screens.studio.StudioViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DharmaViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `stageViewModel controls playback, visual style, soundscape, and ring chimes`() = runTest {
        val playback = FakePlaybackController()
        val prefs = FakePreferencesRepository()
        val progress = FakeUserProgressRepository()
        val haptics = FakeHapticEngine()
        val vm = StageViewModel(playback, prefs, progress, haptics)

        val job = launch(UnconfinedTestDispatcher()) { vm.uiState.collect() }

        vm.togglePlayPause()
        assertTrue(vm.uiState.value.isPlaying)

        vm.cycleRepeatMode()
        assertEquals(RepeatMode.SINGLE_LOOP, vm.uiState.value.repeatMode)

        vm.cycleTempoMultiplier()
        assertEquals(1.2f, vm.uiState.value.tempoMultiplier, 0.01f)

        vm.cycleVisualStyle()
        advanceUntilIdle()
        assertEquals(StageVisualStyle.JADE_RIPPLE, vm.uiState.value.visualStyle)

        vm.setAmbientLevel(AmbientLayer.RAIN, 0.6f)
        assertEquals(1, vm.uiState.value.activeAmbientCount)

        vm.playRingChime(0.4f)
        assertTrue(playback.playedNotes.any { it.first == InstrumentTone.JADE_CHIME })

        job.cancel()
    }

    @Test
    fun `libraryViewModel filters tracks, activates scene radio, and manages playlists`() = runTest {
        val playback = FakePlaybackController()
        val progress = FakeUserProgressRepository()
        val prefs = FakePreferencesRepository()
        val haptics = FakeHapticEngine()
        val time = FakeTimeProvider()
        val vm = LibraryViewModel(playback, progress, prefs, haptics, time)

        val job = launch(UnconfinedTestDispatcher()) { vm.uiState.collect() }

        vm.updateSearchQuery("大悲")
        advanceUntilIdle()
        assertEquals(listOf("great_compassion"), vm.uiState.value.filteredTracks.map { it.id })

        vm.updateSearchQuery("")
        vm.selectCategory(TrackCategory.SINGING_BOWLS)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.filteredTracks.all { it.category == TrackCategory.SINGING_BOWLS })

        val sleepScene = BuddhistMusicCatalog.sceneRadios.first { it.id == "deep_sleep" }
        vm.activateSceneRadio(sleepScene)
        assertEquals(sleepScene.trackId, playback.playbackState.value.currentTrackId)
        assertTrue(playback.playbackState.value.isBreathGuideActive)

        vm.createPlaylist("早课专听", "heart_sutra")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.playlists.size)

        job.cancel()
    }

    @Test
    fun `studioViewModel plays chakra bowls, lotus harp, and toggles sequencer`() = runTest {
        val playback = FakePlaybackController()
        val progress = FakeUserProgressRepository()
        val prefs = FakePreferencesRepository()
        val haptics = FakeHapticEngine()
        val time = FakeTimeProvider()
        val vm = StudioViewModel(playback, progress, prefs, haptics, time)

        val job = launch(UnconfinedTestDispatcher()) { vm.uiState.collect() }

        vm.selectInstrument(PlayableInstrumentKind.LOTUS_HARP)
        vm.pluckHarpString(2)
        advanceUntilIdle()
        assertEquals(1L, vm.uiState.value.totalInstrumentHits)
        assertEquals(InstrumentTone.GUQIN_PLUCK, playback.playedNotes.last().first)

        vm.playChakraBowl(0, isRimFriction = true)
        advanceUntilIdle()
        assertEquals(2L, vm.uiState.value.totalInstrumentHits)
        assertEquals(InstrumentTone.SINGING_BOWL, playback.playedNotes.last().first)

        vm.toggleSequencerPlayback()
        assertTrue(vm.uiState.value.isSequencerPlaying)

        val prevCell = vm.uiState.value.sequencerRows[1][2]
        vm.toggleSequencerCell(1, 2)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.sequencerRows[1][2] == prevCell)

        job.cancel()
    }

    @Test
    fun `sanctuaryViewModel updates acoustic settings and computes realm metrics`() = runTest {
        val prefs = FakePreferencesRepository()
        val progress = FakeUserProgressRepository()
        val haptics = FakeHapticEngine()
        val time = FakeTimeProvider()
        val vm = SanctuaryViewModel(prefs, progress, haptics, time)

        val job = launch(UnconfinedTestDispatcher()) { vm.uiState.collect() }

        progress.addListeningSeconds(1800)
        vm.updateThemeMode(ThemeMode.LIGHT)
        vm.updateTuningStandard(TuningStandard.CONCERT_440)
        vm.updateReverbSpace(ReverbSpace.TEMPLE_HALL)
        vm.updateHapticStrength(HapticStrength.BALANCED)
        advanceUntilIdle()

        assertEquals(30, vm.uiState.value.totalListeningMinutes)
        assertEquals(1, vm.uiState.value.streakDays)
        assertEquals(ThemeMode.LIGHT, vm.uiState.value.preferences.themeMode)
        assertEquals(TuningStandard.CONCERT_440, vm.uiState.value.preferences.tuningStandard)
        assertEquals(ReverbSpace.TEMPLE_HALL, vm.uiState.value.preferences.reverbSpace)
        assertEquals(HapticStrength.BALANCED, vm.uiState.value.preferences.hapticStrength)

        job.cancel()
    }
}
