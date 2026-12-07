package org.acennn.android

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.acennn.android.data.AceRepository
import org.acennn.android.data.recordActionCompleted
import org.acennn.android.data.recordTrigger
import org.acennn.android.data.recordUrgeSurfed
import org.acennn.android.panic.PanicCoordinator
import org.acennn.android.stealth.StealthIconManager
import org.acennn.android.ui.i18n.stringsFor
import org.acennn.android.ui.rescue.PanicRescueScreen
import org.acennn.android.ui.theme.AceNNNTheme

class PanicRescueActivity : ComponentActivity() {

    private val repo by lazy { AceRepository.get(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val currentState = repo.state.value
        StealthIconManager.applyWindowPrivacy(this, currentState.androidSettings.flagSecureEnabled)

        setContent {
            val state by repo.state.collectAsState()
            val cache by repo.cache.collectAsState()
            val strings = stringsFor(state.language)

            StealthIconManager.applyWindowPrivacy(this, state.androidSettings.flagSecureEnabled)

            AceNNNTheme(themeMode = state.theme) {
                PanicRescueScreen(
                    state = state,
                    cache = cache,
                    strings = strings,
                    onActionDone = { hobbyId ->
                        lifecycleScope.launch {
                            repo.updateState { current -> recordActionCompleted(current, hobbyId) }
                        }
                    },
                    onUrgeSurfed = {
                        lifecycleScope.launch {
                            repo.updateState { current -> recordUrgeSurfed(current) }
                        }
                    },
                    onTriggerLogged = { triggerKey ->
                        lifecycleScope.launch {
                            repo.updateState { current -> recordTrigger(current, triggerKey) }
                        }
                    },
                    onOpenLinkedApp = { pkg ->
                        val ok = PanicCoordinator.launchHobbyApp(this, pkg)
                        if (!ok) {
                            Toast.makeText(this, strings.noAppLaunchToast, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCloseToHome = {
                        PanicCoordinator.goHomeAndFinish(this, state.androidSettings.goHomeOnExit)
                    },
                )
            }
        }
    }

    override fun onDestroy() {
        PanicCoordinator.abandonAudioFocus(this)
        super.onDestroy()
    }
}
