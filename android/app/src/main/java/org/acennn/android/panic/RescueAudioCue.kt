package org.acennn.android.panic

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

object RescueAudioCue {

    private const val SAMPLE_RATE = 44100

    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "acennn-audio-cue").apply { isDaemon = true }
    }

    private data class NoteSpec(
        val freqHz: Double,
        val startMs: Int,
        val durationMs: Int,
        val volume: Double = 0.48,
    )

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

    private fun vibrateWaveform(
        context: Context,
        timings: LongArray,
        amplitudes: IntArray,
        useAlarmUsage: Boolean = false,
    ) {
        try {
            val vibrator = getVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return
            val effect = if (vibrator.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(timings, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(timings, -1)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // USAGE_MEDIA / USAGE_ALARM ensures haptic feedback works reliably even when keyboard touch vibration is off
                val usage = if (useAlarmUsage) VibrationAttributes.USAGE_ALARM else VibrationAttributes.USAGE_MEDIA
                val attrs = VibrationAttributes.Builder()
                    .setUsage(usage)
                    .build()
                vibrator.vibrate(effect, attrs)
            } else {
                val attrs = AudioAttributes.Builder()
                    .setUsage(if (useAlarmUsage) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect, attrs)
            }
        } catch (_: Exception) {
            // Best-effort haptics
        }
    }

    fun isMediaVolumeMuted(context: Context): Boolean {
        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
            am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        } catch (_: Exception) {
            false
        }
    }

    fun vibratePanicInterrupt(context: Context, enabled: Boolean) {
        if (!enabled) return
        vibrateWaveform(
            context = context,
            timings = longArrayOf(0L, 75L, 65L, 115L),
            amplitudes = intArrayOf(0, 220, 0, 255),
            useAlarmUsage = true,
        )
    }

    fun vibrateBreathPhase(context: Context, enabled: Boolean, phase: String) {
        if (!enabled) return
        when (phase) {
            "inhale1" -> vibrateWaveform(context, longArrayOf(0L, 65L), intArrayOf(0, 175))
            "inhale2" -> vibrateWaveform(context, longArrayOf(0L, 45L, 45L, 70L), intArrayOf(0, 195, 0, 235))
            "exhale" -> vibrateWaveform(
                context,
                longArrayOf(0L, 45L, 35L, 55L, 35L, 70L),
                intArrayOf(0, 175, 0, 130, 0, 85),
            )
            else -> vibrateWaveform(context, longArrayOf(0L, 45L), intArrayOf(0, 170))
        }
    }

    fun vibratePickup(context: Context, enabled: Boolean) {
        if (!enabled) return
        vibrateWaveform(context, longArrayOf(0L, 28L), intArrayOf(0, 180))
    }

    fun vibrateHoverTick(context: Context, enabled: Boolean) {
        if (!enabled) return
        vibrateWaveform(context, longArrayOf(0L, 16L), intArrayOf(0, 115))
    }

    fun vibrateBlockSnap(context: Context, enabled: Boolean, linesCleared: Int) {
        if (!enabled) return
        if (linesCleared > 0) {
            vibrateWaveform(
                context,
                longArrayOf(0L, 55L, 45L, 95L),
                intArrayOf(0, 225, 0, 255),
                useAlarmUsage = true,
            )
        } else {
            vibrateWaveform(context, longArrayOf(0L, 45L), intArrayOf(0, 215))
        }
    }

    fun vibrateTap(context: Context, enabled: Boolean) {
        if (!enabled) return
        vibrateWaveform(context, longArrayOf(0L, 38L), intArrayOf(0, 190))
    }

    fun vibrateVictory(context: Context, enabled: Boolean) {
        if (!enabled) return
        vibrateWaveform(
            context,
            longArrayOf(0L, 50L, 45L, 65L, 45L, 115L),
            intArrayOf(0, 190, 0, 220, 0, 255),
            useAlarmUsage = true,
        )
    }

    fun playBreathTone(enabled: Boolean, phase: String) {
        if (!enabled) return
        val notes = when (phase) {
            "inhale1" -> listOf(
                NoteSpec(329.63, startMs = 0, durationMs = 200, volume = 0.44),
                NoteSpec(392.00, startMs = 110, durationMs = 220, volume = 0.42),
            )
            "inhale2" -> listOf(
                NoteSpec(440.00, startMs = 0, durationMs = 190, volume = 0.46),
                NoteSpec(523.25, startMs = 70, durationMs = 190, volume = 0.40),
            )
            else -> listOf(
                NoteSpec(329.63, startMs = 0, durationMs = 220, volume = 0.40),
                NoteSpec(261.63, startMs = 130, durationMs = 340, volume = 0.42),
            )
        }
        playNotesAsync(notes)
    }

    fun playPickupTick(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(listOf(NoteSpec(659.25, startMs = 0, durationMs = 65, volume = 0.36)))
    }

    fun playBlockSnapTone(enabled: Boolean, linesCleared: Int) {
        if (!enabled) return
        val notes = if (linesCleared > 0) {
            listOf(
                NoteSpec(523.25, startMs = 0, durationMs = 100, volume = 0.48),
                NoteSpec(659.25, startMs = 65, durationMs = 120, volume = 0.48),
                NoteSpec(783.99, startMs = 130, durationMs = 140, volume = 0.50),
                NoteSpec(1046.50, startMs = 200, durationMs = 220, volume = 0.48),
            )
        } else {
            listOf(
                NoteSpec(523.25, startMs = 0, durationMs = 110, volume = 0.46),
            )
        }
        playNotesAsync(notes)
    }

    fun playTapChime(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(
            listOf(
                NoteSpec(587.33, startMs = 0, durationMs = 130, volume = 0.46),
            ),
        )
    }

    fun playVictoryChord(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(
            listOf(
                NoteSpec(392.00, startMs = 0, durationMs = 240, volume = 0.42),
                NoteSpec(493.88, startMs = 75, durationMs = 240, volume = 0.42),
                NoteSpec(587.33, startMs = 150, durationMs = 250, volume = 0.44),
                NoteSpec(739.99, startMs = 225, durationMs = 270, volume = 0.44),
                NoteSpec(783.99, startMs = 300, durationMs = 340, volume = 0.48),
            ),
        )
    }

    private fun playNotesAsync(notes: List<NoteSpec>) {
        if (notes.isEmpty()) return
        audioExecutor.execute {
            var track: AudioTrack? = null
            try {
                val totalMs = notes.maxOf { it.startMs + it.durationMs } + 30
                val totalSamples = ((SAMPLE_RATE * totalMs) / 1000).coerceAtLeast(SAMPLE_RATE / 10)
                val mix = DoubleArray(totalSamples)

                for (note in notes) {
                    val startSample = (SAMPLE_RATE * note.startMs) / 1000
                    val lengthSamples = ((SAMPLE_RATE * note.durationMs) / 1000).coerceAtLeast(1)
                    val attackSamples = (SAMPLE_RATE * 14) / 1000
                    for (i in 0 until lengthSamples) {
                        val idx = startSample + i
                        if (idx >= totalSamples) break
                        val env = when {
                            i < attackSamples -> i.toDouble() / attackSamples.coerceAtLeast(1)
                            else -> {
                                val decayPos = (i - attackSamples).toDouble() / (lengthSamples - attackSamples).coerceAtLeast(1)
                                (1.0 - decayPos) * (1.0 - decayPos * 0.45)
                            }
                        }
                        val phase = 2.0 * PI * i * note.freqHz / SAMPLE_RATE
                        // Fundamental + subtle 2nd harmonic for warm clarity on phone speakers
                        val wave = 0.78 * sin(phase) + 0.22 * sin(2.0 * phase)
                        mix[idx] += wave * note.volume * env.coerceIn(0.0, 1.0)
                    }
                }

                val samples = ShortArray(totalSamples) { i ->
                    (mix[i].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                }
                val minBufBytes = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(4096)
                val bufSize = maxOf(samples.size * 2, minBufBytes)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    throw IllegalStateException("AudioTrack not initialized")
                }

                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(totalMs.toLong() + 60L)
            } catch (_: Exception) {
                // OEM fallback via ToneGenerator on STREAM_MUSIC if static AudioTrack fails
                runCatching {
                    val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 75)
                    tg.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                    Thread.sleep(150L)
                    tg.release()
                }
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
            }
        }
    }
}
