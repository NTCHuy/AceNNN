package org.acennn.android.ui.onboarding

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.acennn.android.data.AceState
import org.acennn.android.data.HOBBY_PRESETS
import org.acennn.android.data.Hobby
import org.acennn.android.data.IF_THEN_CONTEXTS
import org.acennn.android.data.IfThenPlan
import org.acennn.android.panic.PanicTestBus
import org.acennn.android.service.AccessibilityServiceHealth
import org.acennn.android.service.PanicAccessibilityService
import org.acennn.android.ui.i18n.AceStrings
import java.util.UUID

fun openAppInfoSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
        .onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
        .onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

fun openOverlaySettings(context: Context) {
    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    return runCatching {
        val pm = context.getSystemService(PowerManager::class.java)
        pm?.isIgnoringBatteryOptimizations(context.packageName) == true
    }.getOrDefault(false)
}

fun openBatteryOptimizationSettings(context: Context) {
    val directIntent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val openedDirect = runCatching { context.startActivity(directIntent) }.isSuccess
    if (!openedDirect) {
        val listIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedList = runCatching { context.startActivity(listIntent) }.isSuccess
        if (!openedList) {
            openAppInfoSettings(context)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    state: AceState,
    strings: AceStrings,
    onUpdateState: ((AceState) -> AceState) -> Unit,
    onComplete: () -> Unit,
) {
    var step by remember { mutableIntStateOf(1) }
    val scroll = rememberScrollState()

    var showCustomForm by remember { mutableStateOf(false) }
    var customEmoji by remember { mutableStateOf("🎨") }
    var customName by remember { mutableStateOf("") }
    var customAction by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            // Top step indicator & language toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "AceNNN · ${strings.obStepLabel} $step / 4",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("en" to "EN", "vi" to "VI").forEach { (code, label) ->
                        val active = state.language == code
                        FilledTonalButton(
                            onClick = { onUpdateState { it.copy(language = code) } },
                            modifier = Modifier.height(34.dp),
                            shape = RoundedCornerShape(999.dp),
                            border = if (active) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        ) {
                            Text(label, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { step / 4f },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (step) {
                    1 -> {
                        Text(
                            text = strings.obWelcomeTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = strings.obWelcomeBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text(
                                text = "🔒 ${strings.obWelcomeNote}",
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }

                        Text(strings.obThemeLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "auto" to strings.themeAuto,
                                "light" to strings.themeLight,
                                "dark" to strings.themeDark,
                            ).forEach { (mode, label) ->
                                val selected = state.theme == mode
                                OutlinedButton(
                                    onClick = { onUpdateState { it.copy(theme = mode) } },
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }

                    2 -> {
                        Text(strings.obHobbiesTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(strings.obHobbiesBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        val lang = state.language
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (preset in HOBBY_PRESETS) {
                                val selected = state.hobbies.any { it.id == preset.id }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier.clickable {
                                        onUpdateState { cur ->
                                            val exists = cur.hobbies.any { it.id == preset.id }
                                            val updated = if (exists && cur.hobbies.size > 1) {
                                                cur.hobbies.filterNot { it.id == preset.id }
                                            } else if (!exists) {
                                                cur.hobbies + Hobby(
                                                    id = preset.id,
                                                    emoji = preset.emoji,
                                                    name = preset.name.get(lang),
                                                    microAction = preset.microAction.get(lang),
                                                )
                                            } else {
                                                cur.hobbies
                                            }
                                            cur.copy(hobbies = updated)
                                        }
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(preset.emoji, fontSize = 18.sp)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = preset.name.get(lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }

                        TextButton(onClick = { showCustomForm = !showCustomForm }) {
                            Text(strings.obCustomHobbyToggle, fontWeight = FontWeight.Bold)
                        }

                        if (showCustomForm) {
                            Card(shape = RoundedCornerShape(18.dp)) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = customEmoji,
                                            onValueChange = { if (it.length <= 4) customEmoji = it },
                                            label = { Text(strings.obEmojiLabel) },
                                            modifier = Modifier.width(88.dp),
                                            singleLine = true,
                                        )
                                        OutlinedTextField(
                                            value = customName,
                                            onValueChange = { customName = it },
                                            label = { Text(strings.obHobbyNameLabel) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                        )
                                    }
                                    OutlinedTextField(
                                        value = customAction,
                                        onValueChange = { customAction = it },
                                        label = { Text(strings.obMicroActionLabel) },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                    )
                                    Button(
                                        enabled = customName.isNotBlank() && customAction.isNotBlank(),
                                        onClick = {
                                            val id = "custom_${UUID.randomUUID().toString().take(6)}"
                                            onUpdateState { cur ->
                                                cur.copy(
                                                    hobbies = cur.hobbies + Hobby(
                                                        id = id,
                                                        emoji = customEmoji.ifBlank { "✨" },
                                                        name = customName.trim(),
                                                        microAction = customAction.trim(),
                                                    ),
                                                )
                                            }
                                            customName = ""
                                            customAction = ""
                                            showCustomForm = false
                                        },
                                    ) {
                                        Text(strings.obAddHobbyBtn)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        Text(strings.obIfThenTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(strings.obIfThenBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Text(strings.obWhenLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        IF_THEN_CONTEXTS.forEach { preset ->
                            val label = preset.label.get(state.language)
                            val selected = state.ifThenPlan.triggerContext == label
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateState { cur ->
                                            cur.copy(ifThenPlan = cur.ifThenPlan.copy(triggerContext = label))
                                        }
                                    },
                            ) {
                                Text(label, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        OutlinedTextField(
                            value = state.ifThenPlan.triggerContext,
                            onValueChange = { text ->
                                onUpdateState { cur ->
                                    cur.copy(ifThenPlan = IfThenPlan(triggerContext = text, hobbyId = cur.ifThenPlan.hobbyId))
                                }
                            },
                            label = { Text(strings.obCustomContextHint) },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Text(strings.obThenLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.hobbies.forEach { hobby ->
                                val selected = state.ifThenPlan.hobbyId == hobby.id
                                OutlinedButton(
                                    onClick = {
                                        onUpdateState { cur ->
                                            cur.copy(ifThenPlan = cur.ifThenPlan.copy(hobbyId = hobby.id))
                                        }
                                    },
                                    border = BorderStroke(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Text("${hobby.emoji} ${hobby.name}")
                                }
                            }
                        }
                    }

                    4 -> {
                        OnboardingStep4PanicSetup(strings = strings)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (step > 1) {
                    OutlinedButton(onClick = { step -= 1 }) {
                        Text(strings.obBackBtn)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                if (step < 4) {
                    Button(onClick = { step += 1 }) {
                        Text(strings.obNextBtn)
                    }
                } else {
                    Button(onClick = onComplete) {
                        Text(strings.obFinishBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStep4PanicSetup(strings: AceStrings) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val runningFlow by PanicAccessibilityService.isRunning.collectAsState()
    var serviceHealth by remember { mutableStateOf(PanicAccessibilityService.getServiceHealth(context)) }
    var batteryOk by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
    var testSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(runningFlow) {
        serviceHealth = PanicAccessibilityService.getServiceHealth(context)
    }

    LaunchedEffect(Unit) {
        PanicTestBus.setTestMode(true)
        PanicTestBus.testHits.collect {
            testSuccess = true
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                serviceHealth = PanicAccessibilityService.getServiceHealth(context)
                batteryOk = isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            PanicTestBus.setTestMode(false)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(strings.obPanicSetupTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text(strings.obPanicSetupBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(
            colors = CardDefaults.cardColors(
                containerColor = when (serviceHealth) {
                    AccessibilityServiceHealth.ACTIVE -> MaterialTheme.colorScheme.primaryContainer
                    AccessibilityServiceHealth.MALFUNCTIONING -> MaterialTheme.colorScheme.errorContainer
                    AccessibilityServiceHealth.DISABLED -> MaterialTheme.colorScheme.secondaryContainer
                },
            ),
            shape = RoundedCornerShape(18.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = when (serviceHealth) {
                        AccessibilityServiceHealth.ACTIVE -> "✅ ${strings.obAccessActive}"
                        AccessibilityServiceHealth.MALFUNCTIONING -> "⚠️ ${strings.panicMalfunctioningTitle}"
                        AccessibilityServiceHealth.DISABLED -> "⚠️ ${strings.obAccessMissing}"
                    },
                    fontWeight = FontWeight.Bold,
                )
                if (serviceHealth == AccessibilityServiceHealth.MALFUNCTIONING) {
                    Text(strings.panicMalfunctioningDesc, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(strings.obRestrictedGuideTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(strings.obRestrictedStep1, style = MaterialTheme.typography.bodySmall)
                Text(strings.obRestrictedStep2, style = MaterialTheme.typography.bodySmall)
                Text(strings.obRestrictedStep3, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { openAppInfoSettings(context) }, modifier = Modifier.weight(1f)) {
                        Text(strings.obOpenAppInfoBtn, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(onClick = { openAccessibilitySettings(context) }, modifier = Modifier.weight(1f)) {
                        Text(strings.obOpenAccessBtn, style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (!batteryOk) {
                    FilledTonalButton(
                        onClick = { openBatteryOptimizationSettings(context) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("🔋 ${strings.batteryUnrestrictedBtn}", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Text(
                        text = "✅ ${strings.batteryOkBadge}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TextButton(onClick = { openOverlaySettings(context) }) {
                    Text(strings.obOverlayBtn, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Card(
            border = BorderStroke(
                1.5.dp,
                if (testSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            ),
            shape = RoundedCornerShape(18.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("🧪 ${strings.obTestBoxTitle}", fontWeight = FontWeight.Bold)
                Text(
                    text = if (testSuccess) "🎉 ${strings.obTestBoxSuccess}" else strings.obTestBoxIdle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (testSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (testSuccess) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}
