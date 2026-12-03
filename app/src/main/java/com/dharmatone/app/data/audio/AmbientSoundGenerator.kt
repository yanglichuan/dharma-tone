package com.dharmatone.app.data.audio

import com.dharmatone.app.domain.model.AmbientLayer
import com.dharmatone.app.domain.model.InstrumentTone
import kotlin.math.PI
import kotlin.math.sin

/**
 * Procedural real-time generator for 5 meditative environmental soundscapes.
 */
class AmbientSoundGenerator {

    private val targetLevels = FloatArray(AmbientLayer.entries.size)
    private val smoothLevels = FloatArray(AmbientLayer.entries.size)

    // Voss-McCartney pink noise state
    private var b0 = 0f
    private var b1 = 0f
    private var b2 = 0f
    private var b3 = 0f
    private var prng = 246353424

    // Wind & Stream filters
    private var windFilterState = 0f
    private var windLfoPhase = 0.0
    private var streamBedState = 0f
    private var dropletElapsed = 0f
    private var dropletPhase = 0.0
    private var dropletFreq = 900f
    private var dropletAmp = 0f

    // Wind chime stochastic timer
    private var chimeCountdownSec = 1.4f

    // Deep Om phase
    private var omPhase1 = 0.0
    private var omPhase2 = 0.0
    private var omPhase3 = 0.0
    private var omLfoPhase = 0.0

    /** Updates target gain (`0f..1f`) for [layer]. */
    fun setTargetLevel(layer: AmbientLayer, level: Float) {
        targetLevels[layer.ordinal] = level.coerceIn(0f, 1f)
    }

    /** Returns true if any ambient layer has audible target or current gain. */
    fun isAnyLayerActive(): Boolean {
        for (i in targetLevels.indices) {
            if (targetLevels[i] > 0.01f || smoothLevels[i] > 0.01f) {
                return true
            }
        }
        return false
    }

    /**
     * Renders one stereo frame of active ambient layers into [outStereo], occasionally triggering
     * pentatonic wind chimes into [voicePool].
     */
    fun renderSample(
        sampleRateHz: Float,
        pitchMultiplier: Float,
        voicePool: SynthVoicePool,
        outStereo: FloatArray
    ) {
        val dt = 1f / sampleRateHz
        for (i in targetLevels.indices) {
            smoothLevels[i] += (targetLevels[i] - smoothLevels[i]) * GAIN_SLEW
        }

        val pink = nextPinkNoise()
        var left = 0f
        var right = 0f

        val rainGain = smoothLevels[AmbientLayer.RAIN.ordinal]
        if (rainGain > 0.004f) {
            val rainTone = pink * 0.16f
            left += rainTone * rainGain * 0.95f
            right += rainTone * rainGain * 1.05f
        }

        val windGain = smoothLevels[AmbientLayer.PINE_WIND.ordinal]
        if (windGain > 0.004f) {
            windLfoPhase = (windLfoPhase + 2.0 * PI * 0.11 * dt) % (2.0 * PI)
            val cutoff = 0.03f + 0.045f * (0.5f + 0.5f * sin(windLfoPhase).toFloat())
            windFilterState += (pink - windFilterState) * cutoff
            val windSample = windFilterState * 0.42f * windGain
            val panMod = 0.85f + 0.15f * sin(windLfoPhase * 0.7).toFloat()
            left += windSample * panMod
            right += windSample * (2f - panMod)
        }

        val streamGain = smoothLevels[AmbientLayer.STREAM.ordinal]
        if (streamGain > 0.004f) {
            streamBedState = streamBedState * 0.78f + pink * 0.22f
            val droplet = renderDroplet(dt)
            val streamLeft = (streamBedState * 0.22f + droplet * 0.14f) * streamGain
            val streamRight = (streamBedState * 0.20f + droplet * 0.18f) * streamGain
            left += streamLeft
            right += streamRight
        }

        val chimeGain = smoothLevels[AmbientLayer.WIND_CHIME.ordinal]
        if (chimeGain > 0.03f) {
            chimeCountdownSec -= dt
            if (chimeCountdownSec <= 0f) {
                val noteHz = CHIME_PENTATONIC_HZ[nextInt(CHIME_PENTATONIC_HZ.size)] * pitchMultiplier
                val pan = nextFloatSigned() * 0.65f
                voicePool.trigger(
                    tone = InstrumentTone.JADE_CHIME,
                    frequencyHz = noteHz,
                    velocity = chimeGain * 0.42f,
                    pan = pan
                )
                chimeCountdownSec = 1.6f + nextFloatUnsigned() * 2.4f
            }
        }

        val omGain = smoothLevels[AmbientLayer.DEEP_OM.ordinal]
        if (omGain > 0.004f) {
            val baseHz = 54.0 * pitchMultiplier
            omPhase1 = (omPhase1 + 2.0 * PI * baseHz * dt) % (2.0 * PI)
            omPhase2 = (omPhase2 + 2.0 * PI * baseHz * 2.0 * dt) % (2.0 * PI)
            omPhase3 = (omPhase3 + 2.0 * PI * baseHz * 3.0 * dt) % (2.0 * PI)
            omLfoPhase = (omLfoPhase + 2.0 * PI * 0.14 * dt) % (2.0 * PI)
            val swell = 0.75f + 0.25f * sin(omLfoPhase).toFloat()
            val omWave = (sin(omPhase1) * 0.55 + sin(omPhase2) * 0.30 + sin(omPhase3) * 0.15).toFloat()
            val omSample = omWave * swell * omGain * 0.24f
            left += omSample
            right += omSample
        }

        outStereo[0] = left
        outStereo[1] = right
    }

    private fun renderDroplet(dt: Float): Float {
        if (dropletAmp <= 0.001f) {
            if (nextFloatUnsigned() < 0.00018f) {
                dropletElapsed = 0f
                dropletPhase = 0.0
                dropletFreq = 620f + nextFloatUnsigned() * 780f
                dropletAmp = 0.55f + nextFloatUnsigned() * 0.45f
            }
            return 0f
        }
        dropletElapsed += dt
        val currentFreq = dropletFreq * (1f + dropletElapsed * 6.5f)
        dropletPhase = (dropletPhase + 2.0 * PI * currentFreq * dt) % (2.0 * PI)
        dropletAmp *= 0.9965f
        return sin(dropletPhase).toFloat() * dropletAmp
    }

    private fun nextPinkNoise(): Float {
        val white = nextFloatSigned()
        b0 = 0.99765f * b0 + white * 0.0990460f
        b1 = 0.96300f * b1 + white * 0.2965164f
        b2 = 0.57000f * b2 + white * 1.0526913f
        val pink = (b0 + b1 + b2 + b3 + white * 0.1848f) * 0.18f
        b3 = white * 0.115926f
        return pink.coerceIn(-1f, 1f)
    }

    private fun nextInt(bound: Int): Int {
        prng = prng * 1664525 + 1013904223
        return ((prng ushr 1) % bound)
    }

    private fun nextFloatUnsigned(): Float {
        prng = prng * 1664525 + 1013904223
        return ((prng ushr 8) and 0xFFFFFF) / 16777216f
    }

    private fun nextFloatSigned(): Float = nextFloatUnsigned() * 2f - 1f

    private companion object {
        const val GAIN_SLEW = 0.0025f
        val CHIME_PENTATONIC_HZ = floatArrayOf(587.33f, 659.25f, 783.99f, 880.00f, 1046.50f, 1174.66f)
    }
}
