package com.dharmatone.app.data.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.dharmatone.app.domain.model.HapticStrength
import com.dharmatone.app.domain.service.HapticEngine

/**
 * Android hardware vibrator implementation respecting API 26..35 vibrator services.
 */
class AndroidHapticEngine(context: Context) : HapticEngine {

    private val vibrator: Vibrator? = resolveVibrator(context.applicationContext)

    override fun pulse(strength: HapticStrength, isStrongAccent: Boolean) {
        if (strength == HapticStrength.OFF) return
        val hardware = vibrator ?: return
        if (!hardware.hasVibrator()) return

        val duration = if (isStrongAccent) strength.durationMs + 8L else strength.durationMs
        val amplitude = if (isStrongAccent) {
            (strength.amplitude + 40).coerceAtMost(255)
        } else {
            strength.amplitude
        }

        val effect = VibrationEffect.createOneShot(duration, amplitude)
        hardware.vibrate(effect)
    }

    @Suppress("DEPRECATION")
    private fun resolveVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
