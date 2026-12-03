package com.dharmatone.app.data.audio

import com.dharmatone.app.domain.model.AudioTelemetry
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Zero-allocation 256-point Radix-2 FFT computing 32 smoothed perceptual spectrum bands.
 */
class SpectrumAnalyzer {

    private val real = FloatArray(FFT_SIZE)
    private val imag = FloatArray(FFT_SIZE)
    private val window = FloatArray(FFT_SIZE) { index ->
        (0.5 * (1.0 - cos(2.0 * PI * index / (FFT_SIZE - 1)))).toFloat()
    }
    private val smoothedBands = FloatArray(AudioTelemetry.BAND_COUNT)
    private val bandBinRanges = buildLogBandRanges()

    /**
     * Analyzes [monoSamples] (first [FFT_SIZE] entries) and produces an immutable [AudioTelemetry].
     */
    fun analyze(monoSamples: FloatArray, sampleCount: Int): AudioTelemetry {
        val usableCount = minOf(sampleCount, FFT_SIZE)
        var energySum = 0f
        for (i in 0 until FFT_SIZE) {
            val sample = if (i < usableCount) monoSamples[i] else 0f
            energySum += sample * sample
            real[i] = sample * window[i]
            imag[i] = 0f
        }
        val rms = sqrt(energySum / FFT_SIZE.toFloat()).coerceIn(0f, 1f)

        performFftInPlace()

        val bands = List(AudioTelemetry.BAND_COUNT) { bandIndex ->
            val (startBin, endBin) = bandBinRanges[bandIndex]
            var peakMag = 0f
            for (bin in startBin..endBin) {
                val r = real[bin]
                val im = imag[bin]
                val mag = sqrt(r * r + im * im) / (FFT_SIZE * 0.25f)
                if (mag > peakMag) {
                    peakMag = mag
                }
            }
            val perceptual = (ln(1f + peakMag * 12f) / ln(13f)).coerceIn(0f, 1f)
            val updated = smoothedBands[bandIndex] * SMOOTH_DECAY + perceptual * (1f - SMOOTH_DECAY)
            smoothedBands[bandIndex] = updated
            updated
        }
        return AudioTelemetry(spectrumBands = bands, rmsAmplitude = rms)
    }

    /** Gradually decays bands toward zero when audio is paused or silent. */
    fun decayToSilence(): AudioTelemetry {
        var maxVal = 0f
        val bands = List(AudioTelemetry.BAND_COUNT) { index ->
            val decayed = (smoothedBands[index] * 0.78f).let { value ->
                if (value < 0.005f) 0f else value
            }
            smoothedBands[index] = decayed
            if (decayed > maxVal) maxVal = decayed
            decayed
        }
        return AudioTelemetry(spectrumBands = bands, rmsAmplitude = maxVal * 0.4f)
    }

    private fun performFftInPlace() {
        var j = 0
        for (i in 1 until FFT_SIZE) {
            var bit = FFT_SIZE shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tmpR = real[i]
                real[i] = real[j]
                real[j] = tmpR
                val tmpI = imag[i]
                imag[i] = imag[j]
                imag[j] = tmpI
            }
        }

        var len = 2
        while (len <= FFT_SIZE) {
            val halfLen = len shr 1
            val angle = -2.0 * PI / len
            val wLenR = cos(angle).toFloat()
            val wLenI = sin(angle).toFloat()
            var start = 0
            while (start < FFT_SIZE) {
                var wR = 1f
                var wI = 0f
                for (offset in 0 until halfLen) {
                    val evenIdx = start + offset
                    val oddIdx = evenIdx + halfLen
                    val tR = wR * real[oddIdx] - wI * imag[oddIdx]
                    val tI = wR * imag[oddIdx] + wI * real[oddIdx]
                    real[oddIdx] = real[evenIdx] - tR
                    imag[oddIdx] = imag[evenIdx] - tI
                    real[evenIdx] += tR
                    imag[evenIdx] += tI
                    val nextWR = wR * wLenR - wI * wLenI
                    wI = wR * wLenI + wI * wLenR
                    wR = nextWR
                }
                start += len
            }
            len = len shl 1
        }
    }

    private fun buildLogBandRanges(): List<Pair<Int, Int>> {
        val maxBin = (FFT_SIZE / 2) - 1
        return List(AudioTelemetry.BAND_COUNT) { band ->
            val lowFraction = band.toFloat() / AudioTelemetry.BAND_COUNT
            val highFraction = (band + 1).toFloat() / AudioTelemetry.BAND_COUNT
            val startBin = (1 + (lowFraction * lowFraction * (maxBin - 1)).toInt()).coerceIn(1, maxBin)
            val endBin = (1 + (highFraction * highFraction * (maxBin - 1)).toInt()).coerceIn(startBin, maxBin)
            startBin to endBin
        }
    }

    private companion object {
        const val FFT_SIZE = 256
        const val SMOOTH_DECAY = 0.62f
    }
}
