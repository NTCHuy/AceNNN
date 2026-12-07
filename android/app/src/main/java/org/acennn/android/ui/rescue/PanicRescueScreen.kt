package org.acennn.android.ui.rescue

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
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
import org.acennn.android.data.TRIGGER_TAGS
import org.acennn.android.data.buildMemePool
import org.acennn.android.data.pickRandomMeme
import org.acennn.android.ui.components.BuiltInMemeArt
import org.acennn.android.ui.i18n.AceStrings
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PanicRescueScreen(
    state: AceState,
    cache: MemeCacheState,
    strings: AceStrings,
    onActionDone: (hobbyId: String?) -> Unit,
    onUrgeSurfed: () -> Unit,
    onTriggerLogged: (triggerKey: String) -> Unit,
    onOpenLinkedApp: (packageName: String) -> Unit,
    onCloseToHome: () -> Unit,
) {
    val memePool = remember(state, cache) { buildMemePool(state, cache) }
    var currentMeme by remember(memePool) { mutableStateOf(pickRandomMeme(memePool)) }

    val hobbies = state.hobbies
    val defaultHobbyIndex = remember(hobbies, state.ifThenPlan.hobbyId) {
        hobbies.indexOfFirst { it.id == state.ifThenPlan.hobbyId }.coerceAtLeast(0)
    }
    var hobbyIndex by remember { mutableIntStateOf(defaultHobbyIndex) }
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

    var toastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2800L)
            toastMessage = null
        }
    }

    var showBreatheDialog by remember { mutableStateOf(false) }
    var showSurfDialog by remember { mutableStateOf(false) }
    var showTriggerDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (holdSecondsLeft == 0) {
            onCloseToHome()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: source badge + Another meme shuffle button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = currentMeme.tag,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = { currentMeme = pickRandomMeme(memePool, excludeId = currentMeme.id) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    Text("🎲 ${strings.anotherMeme}", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Center Cinema Stage (Zero image cropping)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                val localFile = currentMeme.localImagePath?.let { File(it) }?.takeIf { it.exists() }
                when {
                    localFile != null -> {
                        AsyncImage(
                            model = localFile,
                            contentDescription = currentMeme.headline,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    !currentMeme.imageUrl.isNullOrBlank() -> {
                        AsyncImage(
                            model = currentMeme.imageUrl,
                            contentDescription = currentMeme.headline,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    !currentMeme.imageDataUrl.isNullOrBlank() -> {
                        AsyncImage(
                            model = currentMeme.imageDataUrl,
                            contentDescription = currentMeme.headline,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    else -> {
                        BuiltInMemeArt(
                            memeId = currentMeme.id,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Headline & Punchline
            Text(
                text = currentMeme.headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (currentMeme.punchline.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = currentMeme.punchline,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(10.dp))

            // Micro-Action Thumb Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = activeHobby?.emoji ?: "🌱",
                            fontSize = 24.sp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.microActionLabel} · ${activeHobby?.name.orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = activeHobby?.microAction ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    if (state.ifThenPlan.triggerContext.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${strings.rescueIfThenPrefix} ${state.ifThenPlan.triggerContext} → ${activeHobby?.name.orEmpty()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                onActionDone(activeHobby?.id)
                                toastMessage = strings.actionDoneToast
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = strings.iDidItBtn,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        val linkedPkg = activeHobby?.linkedAppPackage
                        val linkedLabel = activeHobby?.linkedAppLabel
                        if (!linkedPkg.isNullOrBlank()) {
                            FilledTonalButton(
                                onClick = {
                                    onActionDone(activeHobby.id)
                                    onOpenLinkedApp(linkedPkg)
                                },
                                modifier = Modifier.height(46.dp),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "🚀 ${strings.openHobbyAppPrefix} ${linkedLabel ?: "App"}",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Transient non-judgmental toast
            if (toastMessage != null) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = toastMessage.orEmpty(),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Secondary tool chips + Close & Go Home
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (hobbies.size > 1) {
                    OutlinedButton(
                        onClick = { hobbyIndex = (hobbyIndex + 1) % hobbies.size },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                    ) {
                        Text("🔀 ${strings.switchHobbyBtn}", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedButton(
                    onClick = { showBreatheDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp),
                ) {
                    Text("🌬️ ${strings.breatheBtn}", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { showSurfDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp),
                ) {
                    Text("🌊 ${strings.urgeSurfBtn}", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { showTriggerDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp),
                ) {
                    Text("💬 ${strings.logTriggerBtn}", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = onCloseToHome,
                    enabled = holdSecondsLeft == 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp),
                ) {
                    val label = if (holdSecondsLeft > 0) {
                        "⏳ ${strings.gentleHoldPrefix} ${holdSecondsLeft}${strings.gentleHoldSuffix}"
                    } else {
                        "✕ ${strings.closeHomeBtn}"
                    }
                    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showBreatheDialog) {
        BoxBreathingDialog(
            strings = strings,
            onDismiss = { showBreatheDialog = false },
        )
    }

    if (showSurfDialog) {
        UrgeSurfDialog(
            strings = strings,
            onClaimWin = {
                onUrgeSurfed()
                showSurfDialog = false
                toastMessage = strings.urgeSurfedToast
            },
            onDismiss = { showSurfDialog = false },
        )
    }

    if (showTriggerDialog) {
        TriggerCheckInDialog(
            strings = strings,
            lang = state.language,
            onPickTrigger = { key ->
                onTriggerLogged(key)
                showTriggerDialog = false
                toastMessage = strings.triggerSavedToast
            },
            onDismiss = { showTriggerDialog = false },
        )
    }
}

@Composable
private fun BoxBreathingDialog(
    strings: AceStrings,
    onDismiss: () -> Unit,
) {
    var secondsLeft by remember { mutableIntStateOf(60) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val elapsed = 60 - secondsLeft
    val phase = (elapsed % 16) / 4
    val phaseText = when {
        secondsLeft == 0 -> strings.breatheDoneTitle
        phase == 0 -> strings.breatheInhale
        phase == 1 || phase == 3 -> strings.breatheHold
        else -> strings.breatheExhale
    }
    val targetScale = when {
        secondsLeft == 0 -> 1.0f
        phase == 0 || phase == 1 -> 1.25f
        else -> 0.85f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 3600),
        label = "breath_scale",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.breatheTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    strings.breatheSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${secondsLeft}s",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = phaseText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text(strings.closeBtn) }
        },
    )
}

@Composable
private fun UrgeSurfDialog(
    strings: AceStrings,
    onClaimWin: () -> Unit,
    onDismiss: () -> Unit,
) {
    var secondsLeft by remember { mutableIntStateOf(600) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val formatted = "%02d:%02d".format(mins, secs)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.surfTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(strings.surfSubtitle, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.surfTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
        confirmButton = {
            Button(onClick = onClaimWin) { Text(strings.surfCompleteBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.closeBtn) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TriggerCheckInDialog(
    strings: AceStrings,
    lang: String,
    onPickTrigger: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.triggerTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(strings.triggerSubtitle, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (tag in TRIGGER_TAGS) {
                        FilledTonalButton(onClick = { onPickTrigger(tag.key) }) {
                            Text("${tag.emoji} ${tag.label.get(lang)}")
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        },
    )
}
