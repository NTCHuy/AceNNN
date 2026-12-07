package org.acennn.android

import android.app.Application
import org.acennn.android.data.AceRepository

class AceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Pre-warm repository so Panic triggers read state from memory in <5ms
        AceRepository.get(this)
    }
}
