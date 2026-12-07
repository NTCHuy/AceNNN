package org.acennn.android.panic

import org.acennn.android.data.PanicTriggerMode

data class KeyProcessResult(
    val triggered: Boolean,
    val consumeEvent: Boolean,
)

/**
 * Pure state machine for hardware volume panic triggers.
 * Designed with zero Android dependencies so it can be unit-tested on JVM.
 */
class PanicKeyDetector(
    private val comboWindowMs: Long = 450L,
    private val tripleTapWindowMs: Long = 1100L,
    private val triggerCooldownMs: Long = 2000L,
) {
    private var volumeUpDown = false
    private var volumeDownDown = false
    private var lastVolUpPressAt = -10_000L
    private var lastVolDownPressAt = -10_000L
    private val volDownTimestamps = ArrayDeque<Long>()
    private var lastTriggeredAt = -10_000L

    @Synchronized
    fun reset() {
        volumeUpDown = false
        volumeDownDown = false
        lastVolUpPressAt = -10_000L
        lastVolDownPressAt = -10_000L
        volDownTimestamps.clear()
        lastTriggeredAt = -10_000L
    }

    @Synchronized
    fun onKeyEvent(
        keyCode: Int,
        isActionDown: Boolean,
        isActionUp: Boolean,
        repeatCount: Int,
        nowMs: Long,
        mode: PanicTriggerMode,
    ): KeyProcessResult {
        if (keyCode != KEYCODE_VOLUME_UP && keyCode != KEYCODE_VOLUME_DOWN) {
            return KeyProcessResult(triggered = false, consumeEvent = false)
        }

        if (isActionUp) {
            if (keyCode == KEYCODE_VOLUME_UP) volumeUpDown = false
            if (keyCode == KEYCODE_VOLUME_DOWN) volumeDownDown = false
            return KeyProcessResult(triggered = false, consumeEvent = false)
        }

        if (!isActionDown || repeatCount > 0) {
            return KeyProcessResult(triggered = false, consumeEvent = false)
        }

        // Track physical held states regardless of mode
        if (keyCode == KEYCODE_VOLUME_UP) {
            volumeUpDown = true
            lastVolUpPressAt = nowMs
        } else {
            volumeDownDown = true
            lastVolDownPressAt = nowMs
        }

        // Prevent duplicate fires while fingers are releasing
        if (nowMs - lastTriggeredAt < triggerCooldownMs) {
            return KeyProcessResult(triggered = false, consumeEvent = false)
        }

        return when (mode) {
            PanicTriggerMode.VOLUME_COMBO -> {
                val bothHeldSimultaneously = volumeUpDown && volumeDownDown
                val pressedWithinOverlapWindow =
                    kotlin.math.abs(lastVolUpPressAt - lastVolDownPressAt) <= comboWindowMs &&
                        ((keyCode == KEYCODE_VOLUME_UP && volumeDownDown) ||
                            (keyCode == KEYCODE_VOLUME_DOWN && volumeUpDown) ||
                            (nowMs - minOf(lastVolUpPressAt, lastVolDownPressAt) <= comboWindowMs))

                if (bothHeldSimultaneously || pressedWithinOverlapWindow) {
                    lastTriggeredAt = nowMs
                    lastVolUpPressAt = -10_000L
                    lastVolDownPressAt = -10_000L
                    KeyProcessResult(triggered = true, consumeEvent = true)
                } else {
                    KeyProcessResult(triggered = false, consumeEvent = false)
                }
            }

            PanicTriggerMode.TRIPLE_VOLUME_DOWN -> {
                if (keyCode != KEYCODE_VOLUME_DOWN) {
                    return KeyProcessResult(triggered = false, consumeEvent = false)
                }
                while (volDownTimestamps.isNotEmpty() && nowMs - volDownTimestamps.first() > tripleTapWindowMs) {
                    volDownTimestamps.removeFirst()
                }
                volDownTimestamps.addLast(nowMs)
                if (volDownTimestamps.size >= 3) {
                    volDownTimestamps.clear()
                    lastTriggeredAt = nowMs
                    KeyProcessResult(triggered = true, consumeEvent = true)
                } else {
                    KeyProcessResult(triggered = false, consumeEvent = false)
                }
            }
        }
    }

    companion object {
        const val KEYCODE_VOLUME_UP = 24
        const val KEYCODE_VOLUME_DOWN = 25
    }
}
