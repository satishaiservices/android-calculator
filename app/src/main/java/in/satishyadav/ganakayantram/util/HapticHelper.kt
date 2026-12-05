package `in`.satishyadav.ganakayantram.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Subtle keypress haptic feedback using Android's VIBRATE permission safely.
 */
class HapticHelper(context: Context) {

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    fun tick(isStrong: Boolean = false) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val effect = if (isStrong || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                VibrationEffect.createOneShot(if (isStrong) 18L else 8L, if (isStrong) 110 else 60)
            } else {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            }
            v.vibrate(effect)
        }
    }
}
