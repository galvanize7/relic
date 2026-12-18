package com.relicgrid.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

interface HapticsController {
    var enabled: Boolean
    fun onPiecePickup()
    fun onSnapHover()
    fun onPiecePlaced()
    fun onLineCleared(lines: Int)
    fun onCityCleared()
    fun onError()
}

class AndroidHapticsController(context: Context) : HapticsController {
    override var enabled: Boolean = true

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    override fun onPiecePickup() = pulse(14L, 90)

    override fun onSnapHover() = pulse(8L, 45)

    override fun onPiecePlaced() = pulse(24L, 160)

    override fun onLineCleared(lines: Int) {
        val duration = (30L + lines.coerceAtMost(4) * 14L)
        val amp = (150 + lines.coerceAtMost(4) * 25).coerceAtMost(255)
        pulse(duration, amp)
    }

    override fun onCityCleared() {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val timings = longArrayOf(0L, 40L, 60L, 60L, 60L, 90L)
        val amplitudes = intArrayOf(0, 140, 0, 190, 0, 255)
        v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }

    override fun onError() = pulse(18L, 110)

    private fun pulse(durationMs: Long, amplitude: Int) {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val safeAmplitude = if (v.hasAmplitudeControl()) amplitude.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
        v.vibrate(VibrationEffect.createOneShot(durationMs, safeAmplitude))
    }
}
