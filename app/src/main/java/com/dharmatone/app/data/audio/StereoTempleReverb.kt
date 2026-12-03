package com.dharmatone.app.data.audio

/**
 * Lightweight stereo temple reverberation processor using damped cross-feedback delay lines.
 * Pre-allocates all delay buffers so sample processing causes zero GC allocations.
 */
class StereoTempleReverb {

    private val leftDelayA = FloatArray(DELAY_LEFT_A)
    private val rightDelayA = FloatArray(DELAY_RIGHT_A)
    private val leftDelayB = FloatArray(DELAY_LEFT_B)
    private val rightDelayB = FloatArray(DELAY_RIGHT_B)

    private var indexLA = 0
    private var indexRA = 0
    private var indexLB = 0
    private var indexRB = 0

    private var dampLeft = 0f
    private var dampRight = 0f

    /**
     * Processes one stereo frame in-place into [outStereo] (`[left, right]`).
     */
    fun processFrame(
        dryLeft: Float,
        dryRight: Float,
        wetMix: Float,
        outStereo: FloatArray
    ) {
        if (wetMix <= 0.001f) {
            outStereo[0] = dryLeft
            outStereo[1] = dryRight
            return
        }

        val tapLA = leftDelayA[indexLA]
        val tapRA = rightDelayA[indexRA]
        val tapLB = leftDelayB[indexLB]
        val tapRB = rightDelayB[indexRB]

        dampLeft = dampLeft * DAMPING + (tapLA + tapLB) * 0.5f * (1f - DAMPING)
        dampRight = dampRight * DAMPING + (tapRA + tapRB) * 0.5f * (1f - DAMPING)

        val feedback = FEEDBACK_BASE + wetMix * 0.22f
        leftDelayA[indexLA] = dryLeft + dampRight * feedback
        rightDelayA[indexRA] = dryRight + dampLeft * feedback
        leftDelayB[indexLB] = dryLeft * 0.7f + dampLeft * feedback * 0.85f
        rightDelayB[indexRB] = dryRight * 0.7f + dampRight * feedback * 0.85f

        indexLA = (indexLA + 1) % DELAY_LEFT_A
        indexRA = (indexRA + 1) % DELAY_RIGHT_A
        indexLB = (indexLB + 1) % DELAY_LEFT_B
        indexRB = (indexRB + 1) % DELAY_RIGHT_B

        val wetLeft = (tapLA + tapLB) * 0.5f
        val wetRight = (tapRA + tapRB) * 0.5f
        val dryGain = 1f - wetMix * 0.25f

        outStereo[0] = dryLeft * dryGain + wetLeft * wetMix
        outStereo[1] = dryRight * dryGain + wetRight * wetMix
    }

    /** Clears delay buffers when resetting audio state. */
    fun clear() {
        leftDelayA.fill(0f)
        rightDelayA.fill(0f)
        leftDelayB.fill(0f)
        rightDelayB.fill(0f)
        dampLeft = 0f
        dampRight = 0f
    }

    private companion object {
        const val DELAY_LEFT_A = 1789
        const val DELAY_RIGHT_A = 2017
        const val DELAY_LEFT_B = 2647
        const val DELAY_RIGHT_B = 3109
        const val FEEDBACK_BASE = 0.34f
        const val DAMPING = 0.45f
    }
}
