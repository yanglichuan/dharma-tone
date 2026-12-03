package com.dharmatone.app.domain.catalog

import com.dharmatone.app.data.audio.SpectrumAnalyzer
import com.dharmatone.app.data.audio.StereoTempleReverb
import com.dharmatone.app.data.audio.SynthVoicePool
import com.dharmatone.app.domain.model.AudioTelemetry
import com.dharmatone.app.domain.model.InstrumentTone
import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogAndDspTest {

    @Test
    fun `catalog contains unique valid tracks with ascending lyrics and valid scores`() {
        val tracks = BuddhistMusicCatalog.tracks
        assertEquals(8, tracks.size)
        assertEquals(tracks.size, tracks.map { it.id }.toSet().size)

        tracks.forEach { track ->
            assertTrue(track.durationSeconds > 0)
            assertTrue(track.lyrics.isNotEmpty())
            assertTrue(track.score.scaleFrequenciesHz.isNotEmpty())
            assertTrue(track.score.melodySteps.isNotEmpty())
            val ratios = track.lyrics.map { it.startRatio }
            assertEquals(ratios.sorted(), ratios)
        }
    }

    @Test
    fun `synth voice pool renders finite non-zero samples for every instrument tone`() {
        val pool = SynthVoicePool()
        val stereo = FloatArray(2)
        InstrumentTone.entries.forEach { tone ->
            pool.silenceAll()
            pool.trigger(tone = tone, frequencyHz = 329.63f, velocity = 0.85f)
            assertTrue(pool.hasActiveVoices())
            var maxAbs = 0f
            repeat(12000) {
                pool.renderSample(44100f, stereo)
                assertFalse(stereo[0].isNaN() || stereo[1].isNaN())
                maxAbs = maxOf(maxAbs, kotlin.math.abs(stereo[0]))
            }
            assertTrue("Expected audible output for $tone (maxAbs=$maxAbs)", maxAbs > 0.02f)
        }
    }

    @Test
    fun `reverb and fft spectrum analyzer run cleanly without NaN and detect energy`() {
        val reverb = StereoTempleReverb()
        val analyzer = SpectrumAnalyzer()
        val stereo = FloatArray(2)
        val monoBuffer = FloatArray(256)

        for (i in monoBuffer.indices) {
            val dry = sin(2.0 * PI * 440.0 * i / 44100.0).toFloat() * 0.5f
            reverb.processFrame(dry, dry, 0.4f, stereo)
            assertFalse(stereo[0].isNaN() || stereo[1].isNaN())
            monoBuffer[i] = stereo[0]
        }

        val telemetry = analyzer.analyze(monoBuffer, monoBuffer.size)
        assertEquals(AudioTelemetry.BAND_COUNT, telemetry.spectrumBands.size)
        assertTrue(telemetry.rmsAmplitude > 0.1f)
        assertTrue(telemetry.spectrumBands.max() > 0.1f)

        val decayed = analyzer.decayToSilence()
        assertEquals(AudioTelemetry.BAND_COUNT, decayed.spectrumBands.size)
    }
}
