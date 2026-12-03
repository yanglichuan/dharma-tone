package com.dharmatone.app.data.audio

import com.dharmatone.app.domain.model.InstrumentTone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Fixed-capacity polyphonic synthesizer pool generating warm Buddhist instrument timbres
 * without runtime memory allocation.
 */
class SynthVoicePool {

    private class Voice {
        var isActive = false
        var tone = InstrumentTone.GUQIN_PLUCK
        var baseFreqHz = 220f
        var velocity = 0.8f
        var leftGain = 0.707f
        var rightGain = 0.707f
        var phase1 = 0.0
        var phase2 = 0.0
        var phase3 = 0.0
        var elapsedSec = 0f
        var durationSec = 2.5f
        var isFrictionSustain = false
        var noiseSeed = 13579
        var breathSmooth = 0f
    }

    private val voices = Array(MAX_VOICES) { Voice() }

    /**
     * Triggers a note on an available or oldest voice slot.
     */
    fun trigger(
        tone: InstrumentTone,
        frequencyHz: Float,
        velocity: Float,
        pan: Float = 0f,
        durationSecOverride: Float? = null,
        isFrictionSustain: Boolean = false
    ) {
        val targetVoice = acquireVoice(tone, frequencyHz, isFrictionSustain)
        val clampedPan = pan.coerceIn(-1f, 1f)
        val angle = (clampedPan + 1f) * (PI.toFloat() * 0.25f)

        targetVoice.isActive = true
        targetVoice.tone = tone
        targetVoice.baseFreqHz = frequencyHz.coerceIn(32f, 4200f)
        targetVoice.velocity = velocity.coerceIn(0.05f, 1.2f)
        targetVoice.leftGain = cos(angle)
        targetVoice.rightGain = sin(angle)
        targetVoice.isFrictionSustain = isFrictionSustain
        targetVoice.durationSec = durationSecOverride ?: defaultDurationFor(tone, isFrictionSustain)

        if (!isFrictionSustain || targetVoice.elapsedSec <= 0f) {
            targetVoice.phase1 = 0.0
            targetVoice.phase2 = 0.0
            targetVoice.phase3 = 0.0
            targetVoice.elapsedSec = 0f
            targetVoice.breathSmooth = 0f
        } else {
            // Re-excite sustained singing bowl friction smoothly without phase jump.
            targetVoice.elapsedSec = minOf(targetVoice.elapsedSec, 0.25f)
        }
    }

    /**
     * Renders one stereo sample accumulated across all active voices into [outStereo].
     */
    fun renderSample(sampleRateHz: Float, outStereo: FloatArray) {
        var leftSum = 0f
        var rightSum = 0f
        val dt = 1f / sampleRateHz

        for (index in voices.indices) {
            val voice = voices[index]
            if (!voice.isActive) continue

            val mono = synthesizeVoiceSample(voice, dt)
            leftSum += mono * voice.leftGain
            rightSum += mono * voice.rightGain

            voice.elapsedSec += dt
            if (voice.elapsedSec >= voice.durationSec) {
                voice.isActive = false
            }
        }
        outStereo[0] = leftSum
        outStereo[1] = rightSum
    }

    /** Returns true if any voice is currently ringing. */
    fun hasActiveVoices(): Boolean = voices.any { voice -> voice.isActive }

    /** Clears all ringing voices immediately. */
    fun silenceAll() {
        for (voice in voices) {
            voice.isActive = false
        }
    }

    private fun acquireVoice(
        tone: InstrumentTone,
        frequencyHz: Float,
        isFrictionSustain: Boolean
    ): Voice {
        if (isFrictionSustain) {
            voices.firstOrNull { voice ->
                voice.isActive && voice.isFrictionSustain &&
                    voice.tone == tone && kotlin.math.abs(voice.baseFreqHz - frequencyHz) < 2f
            }?.let { return it }
        }
        voices.firstOrNull { voice -> !voice.isActive }?.let { return it }
        return voices.maxBy { voice -> voice.elapsedSec / voice.durationSec.coerceAtLeast(0.1f) }
    }

    private fun synthesizeVoiceSample(voice: Voice, dt: Float): Float {
        val t = voice.elapsedSec
        return when (voice.tone) {
            InstrumentTone.GUQIN_PLUCK -> renderGuqinPluck(voice, t, dt)
            InstrumentTone.BAMBOO_FLUTE -> renderBambooFlute(voice, t, dt)
            InstrumentTone.SINGING_BOWL -> renderSingingBowl(voice, t, dt)
            InstrumentTone.TEMPLE_BELL -> renderTempleBell(voice, t, dt)
            InstrumentTone.JADE_CHIME -> renderJadeChime(voice, t, dt)
            InstrumentTone.OM_CHOIR_PAD -> renderOmChoirPad(voice, t, dt)
            InstrumentTone.WOOD_CLAPPER -> renderWoodClapper(voice, t, dt)
            InstrumentTone.TEMPLE_DRUM -> renderTempleDrum(voice, t, dt)
        } * voice.velocity
    }

    private fun renderGuqinPluck(voice: Voice, t: Float, dt: Float): Float {
        val attack = (t / 0.005f).coerceIn(0f, 1f)
        val pitchGlide = 1f + 0.014f * exp(-t * 36f)
        val freq = voice.baseFreqHz * pitchGlide
        advancePhase(voice, freq, freq * 2.0, freq * 3.0, dt)

        val fundamental = sin(voice.phase1).toFloat() * exp(-t * 1.45f)
        val second = sin(voice.phase2).toFloat() * 0.42f * exp(-t * 3.1f)
        val third = sin(voice.phase3).toFloat() * 0.16f * exp(-t * 5.6f)
        return (fundamental + second + third) * attack * 0.34f
    }

    private fun renderBambooFlute(voice: Voice, t: Float, dt: Float): Float {
        val attack = (t / 0.09f).coerceIn(0f, 1f)
        val release = ((voice.durationSec - t) / 0.25f).coerceIn(0f, 1f)
        val vibratoDepth = ((t - 0.14f) / 0.25f).coerceIn(0f, 1f) * 0.0055f
        val vibrato = 1f + vibratoDepth * sin(2.0 * PI * 5.2 * t).toFloat()
        val freq = voice.baseFreqHz * vibrato
        advancePhase(voice, freq, freq * 2.0, freq * 3.0, dt)

        val white = nextNoise(voice)
        voice.breathSmooth = voice.breathSmooth * 0.85f + white * 0.15f
        val breathEnv = exp(-t * 4.5f) * 0.14f + 0.03f
        val fluteBody = sin(voice.phase1).toFloat() * 0.78f +
            sin(voice.phase2).toFloat() * 0.16f +
            sin(voice.phase3).toFloat() * 0.05f
        return (fluteBody + voice.breathSmooth * breathEnv) * attack * release * 0.30f
    }

    private fun renderSingingBowl(voice: Voice, t: Float, dt: Float): Float {
        val attackWindow = if (voice.isFrictionSustain) 0.16f else 0.012f
        val attack = (t / attackWindow).coerceIn(0f, 1f)
        val decayRate = if (voice.isFrictionSustain) 0.55f else 0.72f
        val f1 = voice.baseFreqHz
        advancePhase(voice, f1, f1 * 1.0038, f1 * 2.756, dt)

        val primary = sin(voice.phase1).toFloat() * 0.56f
        val shimmerBeat = sin(voice.phase2).toFloat() * 0.44f
        val overtone = sin(voice.phase3).toFloat() * 0.22f * exp(-t * 1.4f)
        val tailFade = ((voice.durationSec - t) / 0.45f).coerceIn(0f, 1f)
        return (primary + shimmerBeat) * exp(-t * decayRate) * attack * tailFade * 0.32f +
            overtone * attack * tailFade * 0.25f
    }

    private fun renderTempleBell(voice: Voice, t: Float, dt: Float): Float {
        val attack = (t / 0.004f).coerceIn(0f, 1f)
        val f1 = voice.baseFreqHz
        advancePhase(voice, f1, f1 * 2.0, f1 * 2.42, dt)

        val subHum = sin(voice.phase1 * 0.5).toFloat() * 0.35f * exp(-t * 0.65f)
        val fundamental = sin(voice.phase1).toFloat() * 0.58f * exp(-t * 0.95f)
        val second = sin(voice.phase2).toFloat() * 0.26f * exp(-t * 1.9f)
        val metallic = sin(voice.phase3).toFloat() * 0.16f * exp(-t * 3.4f)
        val tailFade = ((voice.durationSec - t) / 0.35f).coerceIn(0f, 1f)
        return (subHum + fundamental + second + metallic) * attack * tailFade * 0.32f
    }

    private fun renderJadeChime(voice: Voice, t: Float, dt: Float): Float {
        val attack = (t / 0.003f).coerceIn(0f, 1f)
        val f1 = voice.baseFreqHz
        advancePhase(voice, f1, f1 * 2.0, f1 * 3.17, dt)

        val pure = sin(voice.phase1).toFloat() * 0.70f * exp(-t * 1.85f)
        val sparkle = sin(voice.phase2).toFloat() * 0.24f * exp(-t * 3.2f)
        val ping = sin(voice.phase3).toFloat() * 0.12f * exp(-t * 5.8f)
        return (pure + sparkle + ping) * attack * 0.30f
    }

    private fun renderOmChoirPad(voice: Voice, t: Float, dt: Float): Float {
        val attack = (t / 0.45f).coerceIn(0f, 1f)
        val release = ((voice.durationSec - t) / 0.70f).coerceIn(0f, 1f)
        val f1 = voice.baseFreqHz
        advancePhase(voice, f1 * 0.997f, f1.toDouble(), f1 * 1.5, dt)

        val swell = 0.85f + 0.15f * sin(2.0 * PI * 0.18 * t).toFloat()
        val body = (sin(voice.phase1) * 0.40 + sin(voice.phase2) * 0.46 + sin(voice.phase3) * 0.24).toFloat()
        val harmonicSecond = sin(voice.phase2 * 2.0).toFloat() * 0.12f
        return (body + harmonicSecond) * attack * release * swell * 0.24f
    }

    private fun renderWoodClapper(voice: Voice, t: Float, dt: Float): Float {
        val attack = (t / 0.0015f).coerceIn(0f, 1f)
        val sweepFreq = voice.baseFreqHz * (1f + 0.42f * exp(-t * 120f))
        advancePhase(voice, sweepFreq, sweepFreq * 2.58, sweepFreq * 1.5, dt)

        val body = sin(voice.phase1).toFloat() * exp(-t * 28f)
        val knock = sin(voice.phase2).toFloat() * 0.35f * exp(-t * 52f)
        return (body + knock) * attack * 0.38f
    }

    private fun renderTempleDrum(voice: Voice, t: Float, dt: Float): Float {
        val attack = (t / 0.003f).coerceIn(0f, 1f)
        val sweepFreq = voice.baseFreqHz * (0.55f + 0.85f * exp(-t * 22f))
        advancePhase(voice, sweepFreq, sweepFreq * 1.59, 0.0, dt)

        val membrane = sin(voice.phase1).toFloat() * exp(-t * 6.8f)
        val overtone = sin(voice.phase2).toFloat() * 0.22f * exp(-t * 16f)
        return (membrane + overtone) * attack * 0.44f
    }

    private fun advancePhase(
        voice: Voice,
        freq1: Float,
        freq2: Double,
        freq3: Double,
        dt: Float
    ) {
        val twoPiDt = 2.0 * PI * dt
        voice.phase1 = (voice.phase1 + twoPiDt * freq1) % (2.0 * PI)
        voice.phase2 = (voice.phase2 + twoPiDt * freq2) % (2.0 * PI)
        voice.phase3 = (voice.phase3 + twoPiDt * freq3) % (2.0 * PI)
    }

    private fun nextNoise(voice: Voice): Float {
        voice.noiseSeed = voice.noiseSeed * 1664525 + 1013904223
        val unsigned = (voice.noiseSeed ushr 8) and 0xFFFFFF
        return (unsigned / 8388608f) - 1f
    }

    private fun defaultDurationFor(tone: InstrumentTone, isFrictionSustain: Boolean): Float {
        if (isFrictionSustain) return 2.8f
        return when (tone) {
            InstrumentTone.GUQIN_PLUCK -> 2.8f
            InstrumentTone.BAMBOO_FLUTE -> 2.2f
            InstrumentTone.SINGING_BOWL -> 4.6f
            InstrumentTone.TEMPLE_BELL -> 4.8f
            InstrumentTone.JADE_CHIME -> 2.6f
            InstrumentTone.OM_CHOIR_PAD -> 4.5f
            InstrumentTone.WOOD_CLAPPER -> 0.25f
            InstrumentTone.TEMPLE_DRUM -> 0.65f
        }
    }

    private companion object {
        const val MAX_VOICES = 28
    }
}
