package com.eyeq.app.core.utils

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.runtime.staticCompositionLocalOf
import com.eyeq.app.core.datastore.UserSettings

/**
 * Lightweight, lifecycle-safe helper for respecting user sound and vibration preferences.
 */
object FeedbackHelper {
    fun performClickFeedback(context: Context, view: View?, settings: UserSettings) {
        if (settings.soundEnabled) {
            runCatching {
                if (view != null) {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                } else {
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    audio?.playSoundEffect(SoundEffectConstants.CLICK)
                }
            }
        }
        if (settings.vibrationEnabled) {
            vibrate(context, durationMs = 18L)
        }
    }

    fun vibrate(context: Context, durationMs: Long = 20L) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(
                            durationMs.coerceIn(5L, 200L),
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs.coerceIn(5L, 200L))
                }
            }
        }
    }
}

val LocalEyeQSettings = staticCompositionLocalOf { UserSettings() }
val LocalEyeQHighContrast = staticCompositionLocalOf { false }
