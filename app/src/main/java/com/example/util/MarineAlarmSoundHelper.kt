package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * High-priority marine audio and haptic alert system for Anchor Watch drift and Man Overboard (MOB).
 */
object MarineAlarmSoundHelper {

    private var alarmJob: Job? = null
    private var toneGenerator: ToneGenerator? = null

    @Synchronized
    private fun getToneGenerator(): ToneGenerator? {
        if (toneGenerator == null) {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            } catch (e: Throwable) {
                try {
                    toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 90)
                } catch (t: Throwable) {}
            }
        }
        return toneGenerator
    }

    /**
     * Loud anchor drift alert (urgent double beep every 2 seconds + vibration).
     */
    fun startAnchorAlarm(context: Context, scope: CoroutineScope) {
        stopAlarm()
        alarmJob = scope.launch(Dispatchers.Default) {
            val vibrator = getVibrator(context)
            while (isActive) {
                try {
                    getToneGenerator()?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 450)
                } catch (e: Throwable) {}

                triggerVibrationPattern(vibrator, longArrayOf(0, 400, 200, 400))
                delay(2200)
            }
        }
    }

    /**
     * Extreme priority Man Overboard (MOB) siren alert (continuous rapid high tone + heavy vibration).
     */
    fun startMobAlarm(context: Context, scope: CoroutineScope) {
        stopAlarm()
        alarmJob = scope.launch(Dispatchers.Default) {
            val vibrator = getVibrator(context)
            while (isActive) {
                try {
                    getToneGenerator()?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 600)
                } catch (e: Throwable) {}

                triggerVibrationPattern(vibrator, longArrayOf(0, 500, 150, 500, 150, 500))
                delay(1800)
            }
        }
    }

    /**
     * Stops any active alarm sound and vibration.
     */
    fun stopAlarm() {
        alarmJob?.cancel()
        alarmJob = null
        try {
            toneGenerator?.stopTone()
            toneGenerator?.release()
        } catch (e: Throwable) {}
        toneGenerator = null
    }

    /**
     * Short haptic click / notification feedback.
     */
    fun vibrateClick(context: Context) {
        try {
            val vibrator = getVibrator(context) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(40)
            }
        } catch (e: Throwable) {}
    }

    /**
     * Warning beep & vibration when boat speed exceeds speed alarm threshold.
     */
    fun triggerSpeedLimitWarning(context: Context) {
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
            val vibrator = getVibrator(context)
            triggerVibrationPattern(vibrator, longArrayOf(0, 250, 100, 250))
        } catch (e: Throwable) {}
    }

    private fun getVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Throwable) {
            null
        }
    }

    private fun triggerVibrationPattern(vibrator: Vibrator?, pattern: LongArray) {
        if (vibrator == null || !vibrator.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        } catch (e: Throwable) {}
    }
}
