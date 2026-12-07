package org.acennn.android.panic

import org.acennn.android.data.PanicTriggerMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PanicKeyDetectorTest {

    @Test
    fun `volume combo triggers when Vol Up and Vol Down pressed within overlap window`() {
        val detector = PanicKeyDetector(comboWindowMs = 450L, triggerCooldownMs = 2000L)

        val first = detector.onKeyEvent(
            keyCode = PanicKeyDetector.KEYCODE_VOLUME_UP,
            isActionDown = true,
            isActionUp = false,
            repeatCount = 0,
            nowMs = 1000L,
            mode = PanicTriggerMode.VOLUME_COMBO,
        )
        assertFalse(first.triggered)
        assertFalse(first.consumeEvent)

        val second = detector.onKeyEvent(
            keyCode = PanicKeyDetector.KEYCODE_VOLUME_DOWN,
            isActionDown = true,
            isActionUp = false,
            repeatCount = 0,
            nowMs = 1150L,
            mode = PanicTriggerMode.VOLUME_COMBO,
        )
        assertTrue(second.triggered)
        assertTrue(second.consumeEvent)
    }

    @Test
    fun `single volume taps outside overlap window pass through untouched`() {
        val detector = PanicKeyDetector(comboWindowMs = 450L, triggerCooldownMs = 2000L)

        val upDown = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_UP, true, false, 0, 1000L, PanicTriggerMode.VOLUME_COMBO)
        val upUp = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_UP, false, true, 0, 1080L, PanicTriggerMode.VOLUME_COMBO)
        val downLater = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 0, 2000L, PanicTriggerMode.VOLUME_COMBO)

        assertFalse(upDown.triggered)
        assertFalse(upUp.triggered)
        assertFalse(downLater.triggered)
        assertFalse(downLater.consumeEvent)
    }

    @Test
    fun `triple volume down triggers on third press inside window and respects cooldown`() {
        val detector = PanicKeyDetector(tripleTapWindowMs = 1100L, triggerCooldownMs = 2000L)

        val t1 = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 0, 1000L, PanicTriggerMode.TRIPLE_VOLUME_DOWN)
        val t2 = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 0, 1250L, PanicTriggerMode.TRIPLE_VOLUME_DOWN)
        val t3 = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 0, 1500L, PanicTriggerMode.TRIPLE_VOLUME_DOWN)

        assertFalse(t1.triggered)
        assertFalse(t2.triggered)
        assertTrue(t3.triggered)
        assertTrue(t3.consumeEvent)

        // Immediate extra press within 2000ms cooldown should not re-trigger
        val rapidExtra = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 0, 1700L, PanicTriggerMode.TRIPLE_VOLUME_DOWN)
        assertFalse(rapidExtra.triggered)
    }

    @Test
    fun `long press repeat events do not count as multiple taps`() {
        val detector = PanicKeyDetector(tripleTapWindowMs = 1100L, triggerCooldownMs = 2000L)

        detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 0, 1000L, PanicTriggerMode.TRIPLE_VOLUME_DOWN)
        val repeat1 = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 1, 1100L, PanicTriggerMode.TRIPLE_VOLUME_DOWN)
        val repeat2 = detector.onKeyEvent(PanicKeyDetector.KEYCODE_VOLUME_DOWN, true, false, 2, 1200L, PanicTriggerMode.TRIPLE_VOLUME_DOWN)

        assertFalse(repeat1.triggered)
        assertFalse(repeat2.triggered)
    }
}
