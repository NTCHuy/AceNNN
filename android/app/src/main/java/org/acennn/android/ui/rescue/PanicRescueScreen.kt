package org.acennn.android.ui.rescue

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import org.acennn.android.data.AceState
import org.acennn.android.data.Hobby
import org.acennn.android.data.MemeCacheState
import org.acennn.android.data.MysteryDropResult
import org.acennn.android.data.RewardKind
import org.acennn.android.data.TRIGGER_TAGS
import org.acennn.android.data.XpRules
import org.acennn.android.data.buildMemePool
import org.acennn.android.data.getRankForXp
import org.acennn.android.data.getSanctuaryStage
import org.acennn.android.data.hourOf
import org.acennn.android.data.isLateNightHour
import org.acennn.android.data.normalizeIfThenProfiles
import org.acennn.android.data.pickRandomMeme
import org.acennn.android.data.resolveIfThenProfile
import org.acennn.android.panic.RescueAudioCue
import org.acennn.android.ui.components.BlockFitTutorialOverlayCard
import org.acennn.android.ui.components.BuiltInMemeArt
import org.acennn.android.ui.components.CuteRewardArt
import org.acennn.android.ui.components.LivingSanctuaryArt
import org.acennn.android.ui.components.MiniBlockFitBoard
import org.acennn.android.ui.i18n.AceStrings
import java.io.File
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PanicRescueScreen(
    state: AceState,
    cache: MemeCacheState,
    strings: AceStrings,
    onStepXpAwarded: (amount: Int, questFlag: String?, blockFitScore: Int, blockFitCleared: Boolean) -> Unit,
    onTriggerLogged: (triggerKey: String) -> Unit,
    onCompleteRescue: (hobbyId: String?, onDropReady: (MysteryDropResult?) -> Unit) -> Unit,
    onMarkBlockFitTutorialSeen: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onOpenLinkedApp: (packageName: String) -> Unit,
    onCloseToHome: () -> Unit,
) {
    val context = LocalContext.current
    val memePool = remember(state, cache) { buildMemePool(state, cache) }
    var currentMeme by remember(memePool) { mutableStateOf(pickRandomMeme(memePool)) }

    var currentStep by remember { mutableIntStateOf(1) } // 1: Sigh, 2: Block-Fit, 3: Affect, 4: Action, 5: Victory
    var maxReachedStep by remember { mutableIntStateOf(1) }
    var selectedTriggerKey by remember { mutableStateOf<String?>(null) }
    var userManuallySwitchedHobby by remember { mutableStateOf(false) }
    var dropResult by remember { mutableStateOf<MysteryDropResult?>(null) }
    var mysteryRevealed by remember { mutableStateOf(false) }

    val hobbies = state.hobbies
    val resolvedPlan = remember(state, selectedTriggerKey) {
        resolveIfThenProfile(state, selectedTriggerKey)
    }
    var hobbyIndex by remember(hobbies) {
        mutableIntStateOf(
            hobbies.indexOfFirst { it.id == resolvedPlan.profile.hobbyId }.coerceAtLeast(0),
        )
    }
    LaunchedEffect(currentStep, resolvedPlan.profile.id) {
        if (currentStep == 4 && !userManuallySwitchedHobby && hobbies.isNotEmpty()) {
            val matchedIdx = hobbies.indexOfFirst { it.id == resolvedPlan.profile.hobbyId }
            if (matchedIdx >= 0) {
                hobbyIndex = matchedIdx
            }
        }
    }
    val activeHobby: Hobby? = hobbies.getOrNull(hobbyIndex.coerceIn(0, (hobbies.size - 1).coerceAtLeast(0)))

    val cooldownEnabled = state.androidSettings.gentleCooldownEnabled
    val initialHold = if (cooldownEnabled) state.androidSettings.gentleCooldownSeconds.coerceIn(5, 30) else 0
    var holdSecondsLeft by remember(cooldownEnabled) { mutableIntStateOf(initialHold) }

    LaunchedEffect(cooldownEnabled) {
        while (holdSecondsLeft > 0) {
            delay(1000L)
            holdSecondsLeft -= 1
        }
    }

    val isClutch = remember { isLateNightHour(hourOf()) }
    var toastMessage by remember { mutableStateOf<String?>(if (isClutch) strings.lateNightClutchToast else strings.waveCaughtToast) }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3400L)
            toastMessage = null
        }
    }

    val rank = remember(state.gamification.xp) { getRankForXp(state.gamification.xp) }
    val stage = remember(state.gamification.xp) { getSanctuaryStage(state.gamification.xp) }
    val soundEnabled = state.gamification.soundEnabled
    val hapticEnabled = state.androidSettings.hapticOnPanic

    val navigateToStep: (Int) -> Unit = { target ->
        currentStep = target
        if (target > maxReachedStep) maxReachedStep = target
    }

    BackHandler {
        when {
            currentStep in 2..4 -> navigateToStep(currentStep - 1)
            currentStep == 5 && holdSecondsLeft == 0 -> onCloseToHome()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Clean Top HUD: Rank/XP + Sound Toggle (zero X close button to encourage calm completion)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "Lv.${rank.level} ${rank.name.get(state.language)} · ${state.gamification.xp} XP",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val next = !soundEnabled
                            onToggleSound(next)
                            if (next) RescueAudioCue.playTapChime(true)
                            RescueAudioCue.vibrateTap(context, hapticEnabled)
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics {
                                contentDescription = if (soundEnabled) "Sound on" else "Sound off"
                            },
                    ) {
                        Text(if (soundEnabled) "🔊" else "🔇", fontSize = 17.sp)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 4-Step Calm Progress Strip (completed pills can be tapped to revisit)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val steps = listOf(
                        1 to "🌬️ ${strings.step1Label}",
                        2 to "🧩 ${strings.step2Label}",
                        3 to "💭 ${strings.step3Label}",
                        4 to "⚡ ${strings.step4Label}",
                    )
                    steps.forEach { (num, title) ->
                        val done = currentStep > num
                        val active = currentStep == num
                        val canRevisit = currentStep < 5 && num <= maxReachedStep && num != currentStep
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clickable(enabled = canRevisit) { navigateToStep(num) },
                            shape = RoundedCornerShape(999.dp),
                            color = when {
                                done -> MaterialTheme.colorScheme.primary
                                active -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                1.5.dp,
                                if (active || done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)) {
                                Text(
                                    text = if (done) "✓" else title,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                if (toastMessage != null) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    ) {
                        Text(
                            text = toastMessage.orEmpty(),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Smooth animated pipeline transitions
                AnimatedContent(
                    targetState = currentStep,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { if (forward) it / 8 else -it / 8 }) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (forward) -it / 8 else it / 8 })
                    },
                    label = "rescue_step_transition",
                ) { step ->
                    when (step) {
                        1 -> Step1PhysiologicalSigh(
                            currentMemeTag = currentMeme.tag,
                            currentMemeHeadline = currentMeme.headline,
                            currentMemePunchline = currentMeme.punchline,
                            memeId = currentMeme.id,
                            localImagePath = currentMeme.localImagePath,
                            imageUrl = currentMeme.imageUrl,
                            imageDataUrl = currentMeme.imageDataUrl,
                            strings = strings,
                            soundEnabled = soundEnabled,
                            hapticEnabled = hapticEnabled,
                            onShuffleMeme = {
                                RescueAudioCue.vibrateTap(context, hapticEnabled)
                                currentMeme = pickRandomMeme(memePool, excludeId = currentMeme.id)
                            },
                            onFinish = { completed ->
                                if (completed) {
                                    onStepXpAwarded(XpRules.BREATHE_DONE, null, 0, false)
                                    toastMessage = strings.sighDoneToast
                                }
                                navigateToStep(2)
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        2 -> {
                            var blockFitPaused by remember { mutableStateOf(false) }
                            var isDraggingBlock by remember { mutableStateOf(false) }
                            var tutorialOpen by remember(state.gamification.blockFitTutorialSeen) {
                                mutableStateOf(!state.gamification.blockFitTutorialSeen)
                            }

                            Box(modifier = Modifier.fillMaxSize()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState(), enabled = !isDraggingBlock),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                text = strings.blockFitTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                            Text(
                                                text = strings.blockFitSubtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                OutlinedButton(
                                                    onClick = { tutorialOpen = true },
                                                    modifier = Modifier.heightIn(min = 44.dp),
                                                ) {
                                                    Text(strings.blockFitHelpBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                                                }
                                                OutlinedButton(
                                                    onClick = { blockFitPaused = !blockFitPaused },
                                                    enabled = !tutorialOpen,
                                                    modifier = Modifier.heightIn(min = 44.dp),
                                                ) {
                                                    Text(if (blockFitPaused) strings.resumeBtn else strings.pauseBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                                                }
                                                Spacer(Modifier.weight(1f))
                                                TextButton(
                                                    onClick = { navigateToStep(3) },
                                                    modifier = Modifier.heightIn(min = 44.dp),
                                                ) {
                                                    Text(strings.skipBtn, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                                }
                                            }

                                            MiniBlockFitBoard(
                                                strings = strings,
                                                paletteId = state.gamification.activePalette,
                                                soundEnabled = soundEnabled,
                                                hapticEnabled = hapticEnabled,
                                                tutorialOpen = tutorialOpen,
                                                paused = blockFitPaused,
                                                onDraggingChange = { isDraggingBlock = it },
                                                onContinueStep = { navigateToStep(3) },
                                                onCompleted = { score, lines, finishedAll ->
                                                    if (finishedAll || score > 0) {
                                                        val bonus = XpRules.BLOCK_FIT_DONE + if (lines > 0) XpRules.BLOCK_FIT_LINE_BONUS else 0
                                                        onStepXpAwarded(bonus, "clearedBlocks", score, lines > 0)
                                                        toastMessage = strings.blockFitDoneToast.replace("{xp}", bonus.toString())
                                                    }
                                                    navigateToStep(3)
                                                },
                                            )
                                        }
                                    }
                                }

                                if (tutorialOpen) {
                                    BlockFitTutorialOverlayCard(
                                        strings = strings,
                                        onDismiss = {
                                            tutorialOpen = false
                                            onMarkBlockFitTutorialSeen()
                                        },
                                    )
                                }
                            }
                        }

                        3 -> {
                            val configuredKeys = remember(state.ifThenProfiles, state.ifThenPlan) {
                                normalizeIfThenProfiles(state.ifThenProfiles, state.ifThenPlan)
                                    .map { it.triggerKey.lowercase() }
                                    .toSet()
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = strings.affectTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.weight(1f),
                                            )
                                            TextButton(
                                                onClick = { navigateToStep(4) },
                                                modifier = Modifier.heightIn(min = 44.dp),
                                            ) {
                                                Text(strings.skipBtn, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        Text(
                                            text = strings.affectSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            for (tag in TRIGGER_TAGS) {
                                                val hasProfile = tag.key.lowercase() in configuredKeys
                                                FilledTonalButton(
                                                    onClick = {
                                                        selectedTriggerKey = tag.key
                                                        userManuallySwitchedHobby = false
                                                        RescueAudioCue.vibrateTap(context, hapticEnabled)
                                                        RescueAudioCue.playTapChime(soundEnabled)
                                                        onTriggerLogged(tag.key)
                                                        toastMessage = strings.triggerSavedToast
                                                        navigateToStep(4)
                                                    },
                                                    shape = RoundedCornerShape(16.dp),
                                                    modifier = Modifier.heightIn(min = 54.dp),
                                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text(
                                                            text = "${tag.emoji} ${tag.label.get(state.language)}",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                        if (hasProfile) {
                                                            Text(
                                                                text = strings.ifThenHasPlanMark,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.primary,
                                                                fontWeight = FontWeight.Bold,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        4 -> {
                            var actionTimerRunning by remember { mutableStateOf(false) }
                            var actionSecondsLeft by remember { mutableIntStateOf(30) }
                            var actionTimerDone by remember { mutableStateOf(false) }

                            LaunchedEffect(actionTimerRunning) {
                                while (actionTimerRunning && actionSecondsLeft > 0) {
                                    delay(1000L)
                                    actionSecondsLeft -= 1
                                }
                                if (actionTimerRunning && actionSecondsLeft <= 0) {
                                    actionTimerRunning = false
                                    actionTimerDone = true
                                    RescueAudioCue.vibrateTap(context, hapticEnabled)
                                    RescueAudioCue.playTapChime(soundEnabled)
                                }
                            }

                            val matchedTag = TRIGGER_TAGS.firstOrNull { it.key == resolvedPlan.profile.triggerKey }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = strings.actionStepTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                            if (hobbies.size > 1) {
                                                OutlinedButton(
                                                    onClick = {
                                                        userManuallySwitchedHobby = true
                                                        hobbyIndex = (hobbyIndex + 1) % hobbies.size
                                                        RescueAudioCue.vibrateTap(context, hapticEnabled)
                                                    },
                                                    modifier = Modifier.heightIn(min = 44.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                ) {
                                                    Text("🔀 ${strings.switchHobbyBtn}", style = MaterialTheme.typography.labelLarge)
                                                }
                                            }
                                        }

                                        // Reason-matched If-Then badge
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (resolvedPlan.matchedByReason) {
                                                MaterialTheme.colorScheme.secondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                        ) {
                                            val badgeLabel = if (resolvedPlan.matchedByReason && matchedTag != null) {
                                                "🎯 ${strings.ifThenMatchedPrefix} ${matchedTag.emoji} ${matchedTag.label.get(state.language)}"
                                            } else {
                                                "📋 ${strings.ifThenDefaultBadge}"
                                            }
                                            Text(
                                                text = badgeLabel,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(text = activeHobby?.emoji ?: "🌱", fontSize = 36.sp)
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "${strings.microActionLabel} · ${activeHobby?.name.orEmpty()}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                    )
                                                    Text(
                                                        text = activeHobby?.microAction ?: "",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                    if (resolvedPlan.profile.triggerContext.isNotBlank()) {
                                                        Spacer(Modifier.height(4.dp))
                                                        Text(
                                                            text = "${strings.rescueIfThenPrefix} ${resolvedPlan.profile.triggerContext}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                RescueAudioCue.vibrateTap(context, hapticEnabled)
                                                if (actionTimerRunning) {
                                                    actionTimerRunning = false
                                                    actionSecondsLeft = 30
                                                    actionTimerDone = false
                                                } else {
                                                    actionSecondsLeft = 30
                                                    actionTimerDone = false
                                                    actionTimerRunning = true
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp),
                                            shape = RoundedCornerShape(999.dp),
                                        ) {
                                            val timerText = when {
                                                actionTimerDone -> strings.actionTimerDoneBtn
                                                actionTimerRunning -> strings.actionTimerRunningTemplate.replace("{sec}", actionSecondsLeft.toString())
                                                else -> strings.actionTimerStartBtn
                                            }
                                            Text(timerText, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                actionTimerRunning = false
                                                onCompleteRescue(activeHobby?.id) { drop ->
                                                    dropResult = drop
                                                    mysteryRevealed = false
                                                    RescueAudioCue.vibrateVictory(context, hapticEnabled)
                                                    RescueAudioCue.playVictoryChord(soundEnabled)
                                                    navigateToStep(5)
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp),
                                            shape = RoundedCornerShape(999.dp),
                                        ) {
                                            Text(strings.claimRewardBtn, fontWeight = FontWeight.ExtraBold)
                                        }

                                        val linkedPkg = activeHobby?.linkedAppPackage
                                        val linkedLabel = activeHobby?.linkedAppLabel
                                        if (!linkedPkg.isNullOrBlank()) {
                                            FilledTonalButton(
                                                onClick = {
                                                    actionTimerRunning = false
                                                    onCompleteRescue(activeHobby.id) {}
                                                    onOpenLinkedApp(linkedPkg)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(50.dp),
                                                shape = RoundedCornerShape(999.dp),
                                            ) {
                                                Text("🚀 ${strings.openHobbyAppPrefix} ${linkedLabel ?: "App"}", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> Step5VictoryScreen(
                            state = state,
                            strings = strings,
                            rank = rank,
                            stage = stage,
                            dropResult = dropResult,
                            mysteryRevealed = mysteryRevealed,
                            onRevealMystery = { mysteryRevealed = true },
                            onCloseToHome = onCloseToHome,
                            holdSecondsLeft = holdSecondsLeft,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            if (currentStep == 5) {
                VictoryConfettiOverlay()
            }
        }
    }
}

private const val SIGH_CYCLE_TENTHS = 120 // 12.0s cycle (3.5s + 1.5s + 7.0s)
private const val SIGH_TOTAL_TENTHS = 240 // 24.0s total (2 unhurried cycles)

@Composable
private fun Step1PhysiologicalSigh(
    currentMemeTag: String,
    currentMemeHeadline: String,
    currentMemePunchline: String,
    memeId: String,
    localImagePath: String?,
    imageUrl: String?,
    imageDataUrl: String?,
    strings: AceStrings,
    soundEnabled: Boolean,
    hapticEnabled: Boolean,
    onShuffleMeme: () -> Unit,
    onFinish: (completed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var tenthsElapsed by remember { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(paused) {
        // Brief window-attach settle delay so the opening breath cue plays cleanly
        if (tenthsElapsed == 0) delay(180L)
        var lastCueKey = ""
        while (tenthsElapsed < SIGH_TOTAL_TENTHS && !finished && !paused) {
            val cyclePos = (tenthsElapsed % SIGH_CYCLE_TENTHS) / 10f
            val cycle = (tenthsElapsed / SIGH_CYCLE_TENTHS) + 1
            val phase = when {
                cyclePos < 3.5f -> "inhale1"
                cyclePos < 5.0f -> "inhale2"
                else -> "exhale"
            }
            val key = "${cycle}_$phase"
            if (key != lastCueKey) {
                lastCueKey = key
                RescueAudioCue.vibrateBreathPhase(context, hapticEnabled, phase)
                RescueAudioCue.playBreathTone(soundEnabled, phase)
            }
            delay(500L)
            tenthsElapsed += 5
        }
        if (tenthsElapsed >= SIGH_TOTAL_TENTHS && !finished) {
            finished = true
            delay(900L)
            onFinish(true)
        }
    }

    val cyclePos = (tenthsElapsed % SIGH_CYCLE_TENTHS) / 10f
    val secsLeft = ((SIGH_TOTAL_TENTHS - tenthsElapsed) / 10).coerceAtLeast(0)
    val phase = when {
        cyclePos < 3.5f -> "inhale1"
        cyclePos < 5.0f -> "inhale2"
        else -> "exhale"
    }
    val cueText = when {
        paused -> strings.pausedBannerText
        phase == "inhale1" -> strings.sighInhale1
        phase == "inhale2" -> strings.sighInhale2
        else -> strings.sighExhale
    }
    val targetScale = when {
        paused -> 1.0f
        phase == "inhale1" -> 1.15f
        phase == "inhale2" -> 1.27f
        else -> 0.89f
    }
    val haloScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = if (phase == "exhale") 5400 else 900),
        label = "sigh_halo",
    )
    val ringColor by animateColorAsState(
        targetValue = when {
            paused -> MaterialTheme.colorScheme.outline
            phase == "inhale2" -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = 500),
        label = "sigh_ring_color",
    )
    val infiniteTransition = rememberInfiniteTransition(label = "sigh_ripple")
    val rippleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ripple_phase",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = currentMemeTag,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            FilledTonalButton(
                onClick = onShuffleMeme,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.heightIn(min = 44.dp),
            ) {
                Text("🎲 ${strings.anotherMeme}", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            val localFile = localImagePath?.let { File(it) }?.takeIf { it.exists() }
            when {
                localFile != null -> AsyncImage(model = localFile, contentDescription = currentMemeHeadline, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                !imageUrl.isNullOrBlank() -> AsyncImage(model = imageUrl, contentDescription = currentMemeHeadline, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                !imageDataUrl.isNullOrBlank() -> AsyncImage(model = imageDataUrl, contentDescription = currentMemeHeadline, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                else -> BuiltInMemeArt(memeId = memeId, modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp))
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = currentMemeHeadline,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (currentMemePunchline.isNotBlank()) {
            Text(
                text = currentMemePunchline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(8.dp))

        // Unhurried Physiological Sigh Card with Animated Concentric Ripple Orb
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(68.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!paused) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .scale(1f + rippleProgress * 0.42f)
                                    .alpha((1f - rippleProgress) * 0.48f)
                                    .clip(CircleShape)
                                    .border(2.dp, ringColor, CircleShape),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .scale(haloScale)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(2.5.dp, ringColor, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("${secsLeft}s", fontWeight = FontWeight.ExtraBold, color = ringColor)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                    ) {
                        Text(
                            text = strings.sighTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = cueText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = strings.sighSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { paused = !paused },
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) {
                        Text(if (paused) strings.resumeBtn else strings.pauseBtn, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = {
                            if (!finished) {
                                finished = true
                                onFinish(false)
                            }
                        },
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) {
                        Text(strings.skipBtn, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun Step5VictoryScreen(
    state: AceState,
    strings: AceStrings,
    rank: org.acennn.android.data.RankProgress,
    stage: org.acennn.android.data.SanctuaryProgress,
    dropResult: MysteryDropResult?,
    mysteryRevealed: Boolean,
    onRevealMystery: () -> Unit,
    onCloseToHome: () -> Unit,
    holdSecondsLeft: Int,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        delay(550L)
        if (!mysteryRevealed) onRevealMystery()
    }

    val revealScale by animateFloatAsState(
        targetValue = if (mysteryRevealed) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 320f),
        label = "mystery_reveal_scale",
    )
    var animatedXpTarget by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(rank.progressFraction) {
        animatedXpTarget = rank.progressFraction
    }
    val xpFraction by animateFloatAsState(
        targetValue = animatedXpTarget,
        animationSpec = tween(durationMillis = 700),
        label = "victory_xp_bar",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = strings.victoryTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = strings.victorySub,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        // Mystery Gift Reveal Card with spring pop
        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = revealScale
                    scaleY = revealScale
                }
                .clickable(onClick = onRevealMystery),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (dropResult?.isNew == false) strings.mysteryAllOwnedPrefix else strings.mysteryDropTitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary,
                )
                if (!mysteryRevealed) {
                    Text("🎁", fontSize = 52.sp)
                    Text(strings.mysteryTapReveal, fontWeight = FontWeight.Bold)
                } else if (dropResult != null) {
                    val reward = dropResult.reward
                    if (reward.kind == RewardKind.ANIMAL || reward.kind == RewardKind.RARE_MEME) {
                        CuteRewardArt(rewardId = reward.id, modifier = Modifier.fillMaxWidth())
                    } else {
                        Text(reward.emoji, fontSize = 48.sp)
                    }
                    Text(
                        text = "${reward.emoji} ${reward.title.get(state.language)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = if (reward.kind == RewardKind.ANIMAL) strings.cuteScienceNote else reward.subtitle.get(state.language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        // Living Sanctuary Preview
        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LivingSanctuaryArt(stage = stage.stage, paletteId = state.gamification.activePalette)
                Text(
                    text = strings.sanctuaryStageTemplate
                        .replace("{stage}", (stage.stage + 1).toString())
                        .replace("{total}", stage.totalStages.toString())
                        .replace("{name}", stage.name.get(state.language)),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                LinearProgressIndicator(
                    progress = { xpFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
                Text(
                    text = if (rank.nextLevelXp != null) "${rank.xp} / ${rank.nextLevelXp} XP" else "${rank.xp} XP (MAX)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Button(
            onClick = onCloseToHome,
            enabled = holdSecondsLeft == 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(999.dp),
        ) {
            val label = if (holdSecondsLeft > 0) {
                "⏳ ${strings.gentleHoldPrefix} ${holdSecondsLeft}${strings.gentleHoldSuffix}"
            } else {
                "✓ ${strings.closeHomeBtn}"
            }
            Text(label, fontWeight = FontWeight.Bold)
        }
    }
}

private data class ConfettiParticle(
    val startXFrac: Float,
    val startYFrac: Float,
    val vxPerSec: Float,
    val vyPerSec: Float,
    val sizeDp: Float,
    val rotDeg: Float,
    val vRot: Float,
    val color: Color,
)

@Composable
private fun VictoryConfettiOverlay() {
    var progress by remember { mutableFloatStateOf(0f) }
    val particles = remember {
        val colors = listOf(
            Color(0xFF5CC995),
            Color(0xFF217350),
            Color(0xFFF2B872),
            Color(0xFFD97757),
            Color(0xFF38BDF8),
            Color(0xFFF472B6),
        )
        val rng = Random(System.currentTimeMillis())
        List(46) {
            ConfettiParticle(
                startXFrac = 0.25f + rng.nextFloat() * 0.5f,
                startYFrac = 0.28f + rng.nextFloat() * 0.22f,
                vxPerSec = (rng.nextFloat() - 0.5f) * 0.65f,
                vyPerSec = -0.35f - rng.nextFloat() * 0.45f,
                sizeDp = 6f + rng.nextFloat() * 5f,
                rotDeg = rng.nextFloat() * 360f,
                vRot = (rng.nextFloat() - 0.5f) * 320f,
                color = colors[it % colors.size],
            )
        }
    }

    LaunchedEffect(Unit) {
        val totalMs = 2100L
        val stepMs = 16L
        var elapsed = 0L
        while (elapsed < totalMs) {
            progress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            delay(stepMs)
            elapsed += stepMs
        }
        progress = 1f
    }

    if (progress < 1f) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = progress * 2.1f
            val alpha = (1f - progress * 1.05f).coerceIn(0f, 1f)
            particles.forEach { p ->
                val x = (p.startXFrac + p.vxPerSec * t) * size.width
                val y = (p.startYFrac + p.vyPerSec * t + 0.48f * t * t) * size.height
                val w = p.sizeDp.dp.toPx()
                val h = w * 0.6f
                rotate(degrees = p.rotDeg + p.vRot * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - w / 2f, y - h / 2f),
                        size = Size(w, h),
                    )
                }
            }
        }
    }
}
