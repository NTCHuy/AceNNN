package org.acennn.android.stealth

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.view.WindowManager

object StealthIconManager {

    private const val DEFAULT_ALIAS = "org.acennn.android.LauncherDefaultAlias"
    private const val STEALTH_ALIAS = "org.acennn.android.LauncherStealthAlias"

    fun applyStealthIcon(context: Context, enabled: Boolean) {
        val pm = context.packageManager
        val pkg = context.packageName
        val enableTarget = ComponentName(pkg, if (enabled) STEALTH_ALIAS else DEFAULT_ALIAS)
        val disableTarget = ComponentName(pkg, if (enabled) DEFAULT_ALIAS else STEALTH_ALIAS)

        // Enable the target alias BEFORE disabling the old one so launcher never drops the icon
        pm.setComponentEnabledSetting(
            enableTarget,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        pm.setComponentEnabledSetting(
            disableTarget,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
    }

    fun applyWindowPrivacy(activity: Activity, flagSecureEnabled: Boolean) {
        if (flagSecureEnabled) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE,
            )
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
