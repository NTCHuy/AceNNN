package org.acennn.android.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.acennn.android.data.AceRepository
import org.acennn.android.panic.PanicCoordinator
import org.acennn.android.panic.PanicKeyDetector
import org.acennn.android.panic.PanicTestBus

class PanicAccessibilityService : AccessibilityService() {

    private val detector = PanicKeyDetector()

    override fun onServiceConnected() {
        super.onServiceConnected()
        detector.reset()
        _isRunning.value = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally unused: AceNNN does not read or inspect screen content.
    }

    override fun onInterrupt() {
        detector.reset()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        _isRunning.value = false
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        _isRunning.value = false
        super.onDestroy()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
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

        return if (result.consumeEvent) true else super.onKeyEvent(event)
    }

    companion object {
        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun isServiceEnabled(context: Context): Boolean {
            if (_isRunning.value) return true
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
    }
}
