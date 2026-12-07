package org.acennn.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.acennn.android.data.AceRepository
import org.acennn.android.data.AceState
import org.acennn.android.stealth.StealthIconManager
import org.acennn.android.ui.dashboard.DashboardScreen
import org.acennn.android.ui.i18n.stringsFor
import org.acennn.android.ui.onboarding.OnboardingScreen
import org.acennn.android.ui.theme.AceNNNTheme

class MainActivity : ComponentActivity() {

    private val repo by lazy { AceRepository.get(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val state by repo.state.collectAsState()
            val cache by repo.cache.collectAsState()
            val strings = stringsFor(state.language)

            StealthIconManager.applyWindowPrivacy(this, state.androidSettings.flagSecureEnabled)

            AceNNNTheme(themeMode = state.theme) {
                val updateFn: ((AceState) -> AceState) -> Unit = { transform ->
                    lifecycleScope.launch {
                        repo.updateState(transform)
                    }
                }

                if (!state.onboardingCompleted) {
                    OnboardingScreen(
                        state = state,
                        strings = strings,
                        onUpdateState = updateFn,
                        onComplete = {
                            updateFn { it.copy(onboardingCompleted = true) }
                        },
                    )
                } else {
                    DashboardScreen(
                        state = state,
                        cache = cache,
                        strings = strings,
                        onUpdateState = updateFn,
                        onReplaceState = { next ->
                            lifecycleScope.launch {
                                repo.replaceState(next)
                            }
                        },
                        onResetAll = {
                            lifecycleScope.launch {
                                repo.resetAllData()
                            }
                        },
                    )
                }
            }
        }
    }
}
