package org.acennn.android.panic

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.acennn.android.PanicRescueActivity
import org.acennn.android.data.AceRepository
import org.acennn.android.data.XpRules
import org.acennn.android.data.awardRescueXp
import org.acennn.android.data.hourOf
import org.acennn.android.data.isLateNightHour
import org.acennn.android.data.recordRedirect

object PanicCoordinator {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var activeAudioFocusRequest: AudioFocusRequest? = null

    fun triggerPanic(context: Context, source: String = "panic_button") {
        val appContext = context.applicationContext
        val repo = AceRepository.get(appContext)
        val settings = repo.state.value.androidSettings

        if (settings.muteMediaOnPanic) {
            requestTemporaryAudioMute(appContext)
        }
        if (settings.hapticOnPanic) {
            vibrateGentleInterrupt(appContext)
        }

        val rescueIntent = Intent(appContext, PanicRescueActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION,
            )
            putExtra(EXTRA_PANIC_SOURCE, source)
        }
        appContext.startActivity(rescueIntent)

        // Log redirect & wave-caught XP async so rescue screen appears without disk-I/O latency
        scope.launch {
            val now = System.currentTimeMillis()
            val waveXp = XpRules.WAVE_CAUGHT + if (isLateNightHour(hourOf(now))) XpRules.LATE_NIGHT_CLUTCH else 0
            repo.updateState { current ->
                val redirected = recordRedirect(current, source = source, nowMillis = now)
                awardRescueXp(
                    state = redirected,
                    amount = waveXp,
                    questFlag = "caughtWave",
                    nowMillis = now,
                ).nextState
            }
        }
    }

    fun vibrateGentleInterrupt(context: Context) {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                // Crisp double pattern-interrupt tap
                val effect = VibrationEffect.createWaveform(longArrayOf(0L, 60L, 55L, 85L), -1)
                vibrator.vibrate(effect)
            }
        } catch (_: Exception) {
            // Best-effort haptic
        }
    }

    private fun requestTemporaryAudioMute(context: Context) {
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .setAudioAttributes(attrs)
                .setOnAudioFocusChangeListener { }
                .build()
            activeAudioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            activeAudioFocusRequest = req
            audioManager.requestAudioFocus(req)

            // Release exclusive focus shortly after pausing background media so user's hobby music can play later
            mainHandler.postDelayed({ abandonAudioFocus(context) }, 1600L)
        } catch (_: Exception) {
            // Audio focus is best-effort
        }
    }

    fun abandonAudioFocus(context: Context) {
        try {
            val req = activeAudioFocusRequest ?: return
            activeAudioFocusRequest = null
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            audioManager.abandonAudioFocusRequest(req)
        } catch (_: Exception) {
            // Ignore
        }
    }

    fun goHomeAndFinish(activity: Activity, goHome: Boolean) {
        abandonAudioFocus(activity)
        if (goHome) {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            activity.startActivity(homeIntent)
        }
        activity.finishAndRemoveTask()
    }

    fun launchHobbyApp(activity: Activity, packageName: String): Boolean {
        abandonAudioFocus(activity)
        return try {
            val launchIntent = activity.packageManager.getLaunchIntentForPackage(packageName)
                ?: return false
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            activity.startActivity(launchIntent)
            activity.finishAndRemoveTask()
            true
        } catch (_: Exception) {
            false
        }
    }

    const val EXTRA_PANIC_SOURCE = "panic_source"
}
