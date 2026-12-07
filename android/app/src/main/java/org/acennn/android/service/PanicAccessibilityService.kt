package org.acennn.android.service

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.acennn.android.MainActivity
import org.acennn.android.R
import org.acennn.android.data.AceRepository
import org.acennn.android.panic.PanicCoordinator
import org.acennn.android.panic.PanicKeyDetector
import org.acennn.android.panic.PanicTestBus

enum class AccessibilityServiceHealth {
    ACTIVE,
    MALFUNCTIONING,
    DISABLED,
}

class PanicAccessibilityService : AccessibilityService() {

    private val detector = PanicKeyDetector()

    override fun onServiceConnected() {
        super.onServiceConnected()
        detector.reset()
        _isRunning.value = true
        promoteToForegroundSafely()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally unused: AceNNN does not read or inspect screen content.
    }

    override fun onInterrupt() {
        detector.reset()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        _isRunning.value = false
        stopForegroundSafely()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        _isRunning.value = false
        stopForegroundSafely()
        super.onDestroy()
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event == null) return false
        return try {
            val code = event.keyCode
            if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
                return super.onKeyEvent(event)
            }

            val mode = AceRepository.get(this).state.value.androidSettings.triggerMode
            val result = detector.onKeyEvent(
                keyCode = code,
                isActionDown = event.action == KeyEvent.ACTION_DOWN,
                isActionUp = event.action == KeyEvent.ACTION_UP,
                repeatCount = event.repeatCount,
                nowMs = SystemClock.uptimeMillis(),
                mode = mode,
            )

            if (result.triggered) {
                if (PanicTestBus.isTestMode()) {
                    PanicCoordinator.vibrateGentleInterrupt(this)
                    PanicTestBus.emitTestHit()
                } else {
                    // Push previous app to background cleanly before launching rescue screen
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    PanicCoordinator.triggerPanic(this, source = "hardware_key")
                }
            }

            if (result.consumeEvent) true else super.onKeyEvent(event)
        } catch (_: Throwable) {
            // Never let an uncaught exception crash the AccessibilityService into a "malfunctioning" state
            super.onKeyEvent(event)
        }
    }

    /**
     * Elevates the AccessibilityService process with a silent, discreet IMPORTANCE_MIN foreground
     * notification so Android / OEM task killers do not kill the service (causing "This service
     * is malfunctioning") when the user swipes MainActivity away from Recent Apps.
     */
    private fun promoteToForegroundSafely() {
        runCatching {
            val notification = buildSilentStatusNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    FOREGROUND_NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(FOREGROUND_NOTIFICATION_ID, notification)
            }
        }
    }

    private fun stopForegroundSafely() {
        runCatching {
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
    }

    private fun buildSilentStatusNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.fgs_channel_name),
                NotificationManager.IMPORTANCE_MIN,
            ).apply {
                setShowBadge(false)
                enableVibration(false)
                enableLights(false)
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_SECRET
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_reset)
            .setContentTitle(getString(R.string.fgs_notification_title))
            .setContentText(getString(R.string.fgs_notification_text))
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "acennn_focus_ready"
        private const val FOREGROUND_NOTIFICATION_ID = 4207

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun isListedInSystemSettings(context: Context): Boolean {
            return try {
                val expected = ComponentName(context, PanicAccessibilityService::class.java)
                val enabledServices = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                ) ?: return false
                enabledServices
                    .split(':')
                    .mapNotNull { ComponentName.unflattenFromString(it) }
                    .any { it == expected }
            } catch (_: Exception) {
                false
            }
        }

        fun getServiceHealth(context: Context): AccessibilityServiceHealth {
            if (_isRunning.value) return AccessibilityServiceHealth.ACTIVE
            return if (isListedInSystemSettings(context)) {
                AccessibilityServiceHealth.MALFUNCTIONING
            } else {
                AccessibilityServiceHealth.DISABLED
            }
        }

        fun isServiceEnabled(context: Context): Boolean {
            return getServiceHealth(context) == AccessibilityServiceHealth.ACTIVE
        }
    }
}
