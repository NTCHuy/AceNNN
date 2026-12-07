package org.acennn.android.panic

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

object RescueAudioCue {

    private fun getVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    fun vibrateBreathPhase(context: Context, enabled: Boolean, phase: String) {
        if (!enabled) return
        try {
            val vibrator = getVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return
            val pattern = when (phase) {
                "inhale1" -> longArrayOf(0L, 45L)
                "inhale2" -> longArrayOf(0L, 35L, 40L, 45L)
                "exhale" -> longArrayOf(0L, 70L)
                else -> longArrayOf(0L, 35L)
            }
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (_: Exception) {
            // Best-effort haptics
        }
    }

    fun vibrateBlockSnap(context: Context, enabled: Boolean, linesCleared: Int) {
        if (!enabled) return
        try {
            val vibrator = getVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return
            val pattern = if (linesCleared > 0) {
                longArrayOf(0L, 40L, 40L, 65L)
            } else {
                longArrayOf(0L, 30L)
            }
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (_: Exception) {
            // Best-effort haptics
        }
    }

    fun playBreathTone(enabled: Boolean, phase: String) {
        if (!enabled) return
        val freq = when (phase) {
            "inhale1" -> 329.63
            "inhale2" -> 440.0
            else -> 261.63
        }
        playSineAsync(freq, durationMs = if (phase == "exhale") 280 else 170, volume = 0.14)
    }

    fun playBlockSnapTone(enabled: Boolean, linesCleared: Int) {
        if (!enabled) return
        playSineAsync(523.25, durationMs = 95, volume = 0.16)
        if (linesCleared > 0) {
            playSineAsync(783.99, durationMs = 170, delayMs = 70, volume = 0.16)
        }
    }

    fun playTapChime(enabled: Boolean) {
        if (!enabled) return
        playSineAsync(587.33, durationMs = 110, volume = 0.14)
    }

    fun playVictoryChord(enabled: Boolean) {
        if (!enabled) return
        listOf(392.0, 493.88, 587.33, 739.99).forEachIndexed { idx, freq ->
            playSineAsync(freq, durationMs = 220, delayMs = idx * 75L, volume = 0.14)
        }
    }

    private fun playSineAsync(freqHz: Double, durationMs: Int, delayMs: Long = 0L, volume: Double = 0.15) {
        thread(isDaemon = true) {
            try {
                if (delayMs > 0L) Thread.sleep(delayMs)
                val sampleRate = 22050
                val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
                val samples = ShortArray(count)
                for (i in 0 until count) {
                    val env = when {
                        i < count / 10 -> i.toDouble() / (count / 10.0)
                        i > count * 0.65 -> ((count - i).toDouble() / (count * 0.35)).coerceAtLeast(0.0)
                        else -> 1.0
                    }
                    val angle = 2.0 * PI * i * freqHz / sampleRate
                    samples[i] = (sin(angle) * Short.MAX_VALUE * volume * env).toInt().toShort()
                }
                val bufSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 40L)
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Silent fallback if audio device is unavailable
            }
        }
    }
}
