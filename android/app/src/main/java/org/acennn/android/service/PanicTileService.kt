package org.acennn.android.service

import android.app.PendingIntent
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import org.acennn.android.PanicLauncherActivity
import org.acennn.android.R

class PanicTileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        markTileAdded(this, true)
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
        markTileAdded(this, false)
    }

    override fun onStartListening() {
        super.onStartListening()
        markTileAdded(this, true)
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, PanicLauncherActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    companion object {
        private const val PREFS_NAME = "acennn_tile_prefs"
        private const val KEY_TILE_ADDED = "qs_tile_added"

        fun markTileAdded(context: Context, added: Boolean) {
            runCatching {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_TILE_ADDED, added)
                    .apply()
            }
        }

        fun isTileKnownAdded(context: Context): Boolean {
            return runCatching {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getBoolean(KEY_TILE_ADDED, false)
            }.getOrDefault(false)
        }

        fun canRequestAddTile(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

        fun requestAddQuickSettingsTile(context: Context, onResult: (Boolean) -> Unit = {}): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
            return runCatching {
                val manager = context.getSystemService(StatusBarManager::class.java) ?: return@runCatching false
                manager.requestAddTileService(
                    ComponentName(context, PanicTileService::class.java),
                    context.getString(R.string.tile_panic_label),
                    Icon.createWithResource(context, R.drawable.ic_tile_reset),
                    context.mainExecutor,
                ) { resultCode ->
                    val added = resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                        resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                    if (added) {
                        markTileAdded(context, true)
                    }
                    onResult(added)
                }
                true
            }.getOrDefault(false)
        }
    }
}
