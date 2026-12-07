package org.acennn.android

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.acennn.android.data.AceRepository
import org.acennn.android.data.MysteryDropResult
import org.acennn.android.data.XpRules
import org.acennn.android.data.awardRescueXp
import org.acennn.android.data.recordActionCompleted
import org.acennn.android.data.recordTrigger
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
                    onStepXpAwarded = { amount, questFlag, blockScore, blockCleared ->
                        lifecycleScope.launch {
                            repo.updateState { current ->
                                awardRescueXp(
                                    state = current,
                                    amount = amount,
                                    questFlag = questFlag,
                                    blockFitScore = blockScore,
                                    blockFitCleared = blockCleared,
                                ).nextState
                            }
                        }
                    },
                    onTriggerLogged = { triggerKey ->
                        lifecycleScope.launch {
                            repo.updateState { current ->
                                val logged = recordTrigger(current, triggerKey)
                                awardRescueXp(logged, amount = XpRules.TRIGGER_LABELED).nextState
                            }
                        }
                    },
                    onCompleteRescue = { hobbyId, onDropReady ->
                        lifecycleScope.launch {
                            var dropResult: MysteryDropResult? = null
                            repo.updateState { current ->
                                val withAction = recordActionCompleted(current, hobbyId)
                                val awarded = awardRescueXp(
                                    state = withAction,
                                    amount = XpRules.MICRO_ACTION_DONE,
                                    questFlag = "completedRescue",
                                    isRescueComplete = true,
                                )
                                dropResult = awarded.drop
                                awarded.nextState
                            }
                            withContext(Dispatchers.Main) {
                                onDropReady(dropResult)
                            }
                        }
                    },
                    onMarkBlockFitTutorialSeen = {
                        lifecycleScope.launch {
                            repo.updateState { current ->
                                if (current.gamification.blockFitTutorialSeen) {
                                    current
                                } else {
                                    current.copy(gamification = current.gamification.copy(blockFitTutorialSeen = true))
                                }
                            }
                        }
                    },
                    onToggleSound = { enabled ->
                        lifecycleScope.launch {
                            repo.updateState { current ->
                                current.copy(gamification = current.gamification.copy(soundEnabled = enabled))
                            }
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
