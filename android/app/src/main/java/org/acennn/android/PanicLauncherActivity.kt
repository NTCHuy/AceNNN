package org.acennn.android

import android.app.Activity
import android.os.Bundle
import org.acennn.android.panic.PanicCoordinator

/**
 * Zero-UI launcher entry for Side Key / Power double-tap / Quick Tap / Widget.
 * Immediately triggers PanicRescueActivity and closes without leaving any back-stack history.
 */
class PanicLauncherActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PanicCoordinator.triggerPanic(this, source = "shortcut")
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
