package org.acennn.android.panic

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Allows Onboarding & Settings to safely test the live hardware key combo
 * inline without navigating away into PanicRescueActivity.
 */
object PanicTestBus {
    private val testMode = AtomicBoolean(false)

    private val _testHits = MutableSharedFlow<Long>(extraBufferCapacity = 4)
    val testHits = _testHits.asSharedFlow()

    fun setTestMode(active: Boolean) {
        testMode.set(active)
    }

    fun isTestMode(): Boolean = testMode.get()

    fun emitTestHit(timestampMs: Long = System.currentTimeMillis()) {
        _testHits.tryEmit(timestampMs)
    }
}
