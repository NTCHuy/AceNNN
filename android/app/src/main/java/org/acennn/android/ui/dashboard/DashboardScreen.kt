package org.acennn.android.ui.dashboard

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch
import org.acennn.android.data.AceRepository
import org.acennn.android.data.AceState
import org.acennn.android.data.CustomMeme
import org.acennn.android.data.Hobby
import org.acennn.android.data.MemeCacheState
import org.acennn.android.data.MemeSourceConfig
import org.acennn.android.data.PanicTriggerMode
import org.acennn.android.data.REWARD_CATALOG
import org.acennn.android.data.RewardKind
import org.acennn.android.data.TRIGGER_TAGS
import org.acennn.android.data.computeResilienceSummary
import org.acennn.android.data.encodeStateForExport
import org.acennn.android.data.getRankForXp
import org.acennn.android.data.getSanctuaryStage
import org.acennn.android.data.normalizeGamification
import org.acennn.android.data.refreshDailyQuests
import org.acennn.android.data.toDateKey
import org.acennn.android.data.validateAndParseImportJson
import org.acennn.android.panic.PanicCoordinator
import org.acennn.android.panic.PanicTestBus
import org.acennn.android.service.AccessibilityServiceHealth
import org.acennn.android.service.PanicAccessibilityService
import org.acennn.android.stealth.StealthIconManager
import org.acennn.android.ui.components.CuteRewardArt
import org.acennn.android.ui.components.HobbyAppPickerDialog
import org.acennn.android.ui.components.LivingSanctuaryArt
import org.acennn.android.ui.i18n.AceStrings
import org.acennn.android.ui.onboarding.isIgnoringBatteryOptimizations
import org.acennn.android.ui.onboarding.openAccessibilitySettings
import org.acennn.android.ui.onboarding.openAppInfoSettings
import org.acennn.android.ui.onboarding.openBatteryOptimizationSettings
import java.util.UUID

@Composable
fun DashboardScreen(
    state: AceState,
    cache: MemeCacheState,
    strings: AceStrings,
    onUpdateState: ((AceState) -> AceState) -> Unit,
    onReplaceState: (AceState) -> Unit,
    onResetAll: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(snackMessage) {
        if (snackMessage != null) {
            kotlinx.coroutines.delay(3000L)
            snackMessage = null
        }
    }

    val brandName = if (state.androidSettings.stealthIconEnabled) strings.stealthTitle else strings.appTitle

    Scaffold(
        topBar = {
            Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = brandName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalButton(
                            onClick = { PanicCoordinator.triggerPanic(context, source = "dashboard_test") },
                            modifier = Modifier.height(36.dp),
                        ) {
                            Text("⚡ Panic", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }

                        val nextLang = if (state.language == "vi") "en" else "vi"
                        OutlinedButton(
                            onClick = { onUpdateState { it.copy(language = nextLang) } },
                            modifier = Modifier.height(36.dp),
                        ) {
                            Text(if (state.language == "vi") "VI" else "EN", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(modifier = Modifier.navigationBarsPadding()) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = strings.tabOverview) },
                    label = { Text(strings.tabOverview, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Favorite, contentDescription = strings.tabHobbies) },
                    label = { Text(strings.tabHobbies, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Image, contentDescription = strings.tabMemes) },
                    label = { Text(strings.tabMemes, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Bolt, contentDescription = strings.tabPanic) },
                    label = { Text(strings.tabPanic, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Rounded.Shield, contentDescription = strings.tabBackup) },
                    label = { Text(strings.tabBackup, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (snackMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = snackMessage.orEmpty(),
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            when (selectedTab) {
                0 -> OverviewTab(state = state, strings = strings, onUpdateState = onUpdateState)
                1 -> HobbiesTab(state = state, strings = strings, onUpdateState = onUpdateState)
                2 -> MemesTab(
                    state = state,
                    cache = cache,
                    strings = strings,
                    onUpdateState = onUpdateState,
                    onShowMessage = { snackMessage = it },
                )
                3 -> PanicStealthTab(state = state, strings = strings, onUpdateState = onUpdateState)
                4 -> BackupPrivacyTab(
                    state = state,
                    strings = strings,
                    onUpdateState = onUpdateState,
                    onReplaceState = onReplaceState,
                    onResetAll = onResetAll,
                    onShowMessage = { snackMessage = it },
                )
            }
        }
    }
}

@Composable
private fun OverviewTab(
    state: AceState,
    strings: AceStrings,
    onUpdateState: ((AceState) -> AceState) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val runningFlow by PanicAccessibilityService.isRunning.collectAsState()
    var serviceHealth by remember { mutableStateOf(PanicAccessibilityService.getServiceHealth(context)) }
    var batteryOk by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }

    LaunchedEffect(runningFlow) {
        serviceHealth = PanicAccessibilityService.getServiceHealth(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                serviceHealth = PanicAccessibilityService.getServiceHealth(context)
                batteryOk = isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val summary = remember(state) { computeResilienceSummary(state) }
    val gami = remember(state.gamification) { normalizeGamification(state.gamification, toDateKey()) }
    val rank = remember(gami.xp) { getRankForXp(gami.xp) }
    val stage = remember(gami.xp) { getSanctuaryStage(gami.xp) }
    val quests = remember(gami.dailyQuests) { refreshDailyQuests(gami.dailyQuests, toDateKey()) }
    val owned = remember(gami.unlockedRewards) { gami.unlockedRewards.toSet() }

    // Living Sanctuary + Rank + Daily Quests Hero Card
    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LivingSanctuaryArt(stage = stage.stage, paletteId = gami.activePalette)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Lv.${rank.level} ${rank.name.get(state.language)} · ${gami.xp} XP",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = strings.sanctuaryStageTemplate
                        .replace("{stage}", (stage.stage + 1).toString())
                        .replace("{total}", stage.totalStages.toString())
                        .replace("{name}", stage.name.get(state.language)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "${strings.sanctuaryTitle} — ${strings.sanctuaryNeverWilts}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
                progress = { rank.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (quests.claimedBonus) strings.questsAllDoneBadge else strings.dailyQuestsTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("${if (quests.caughtWave) "✅" else "○"} ${strings.questCatchWave}", style = MaterialTheme.typography.bodySmall)
                    Text("${if (quests.clearedBlocks) "✅" else "○"} ${strings.questClearBlocks}", style = MaterialTheme.typography.bodySmall)
                    Text("${if (quests.completedRescue) "✅" else "○"} ${strings.questCompleteRescue}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = when (serviceHealth) {
                AccessibilityServiceHealth.ACTIVE -> MaterialTheme.colorScheme.primaryContainer
                AccessibilityServiceHealth.MALFUNCTIONING -> MaterialTheme.colorScheme.errorContainer
                AccessibilityServiceHealth.DISABLED -> MaterialTheme.colorScheme.secondaryContainer
            },
        ),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = when (serviceHealth) {
                    AccessibilityServiceHealth.ACTIVE -> "✅ ${strings.panicReadyTitle}"
                    AccessibilityServiceHealth.MALFUNCTIONING -> "⚠️ ${strings.panicMalfunctioningTitle}"
                    AccessibilityServiceHealth.DISABLED -> "⚠️ ${strings.panicNotReadyTitle}"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = when (serviceHealth) {
                    AccessibilityServiceHealth.ACTIVE -> strings.panicReadyDesc
                    AccessibilityServiceHealth.MALFUNCTIONING -> strings.panicMalfunctioningDesc
                    AccessibilityServiceHealth.DISABLED -> strings.panicNotReadyDesc
                },
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (serviceHealth) {
                    AccessibilityServiceHealth.DISABLED -> {
                        Button(onClick = { openAccessibilitySettings(context) }) {
                            Text(strings.enableNowBtn)
                        }
                        OutlinedButton(onClick = { openAppInfoSettings(context) }) {
                            Text(strings.obOpenAppInfoBtn)
                        }
                    }
                    AccessibilityServiceHealth.MALFUNCTIONING -> {
                        Button(onClick = { openBatteryOptimizationSettings(context) }) {
                            Text("🔋 ${strings.batteryUnrestrictedBtn}")
                        }
                        OutlinedButton(onClick = { openAccessibilitySettings(context) }) {
                            Text(strings.reopenAccessBtn)
                        }
                    }
                    AccessibilityServiceHealth.ACTIVE -> {
                        Button(onClick = { PanicCoordinator.triggerPanic(context, source = "overview_test") }) {
                            Text(strings.testRescueNowBtn)
                        }
                        if (!batteryOk) {
                            OutlinedButton(onClick = { openBatteryOptimizationSettings(context) }) {
                                Text("🔋 ${strings.batteryUnrestrictedBtn}")
                            }
                        }
                    }
                }
            }
        }
    }

    // Today badge
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Text(
            text = "🌟 ${strings.todayWinsBadge} ${summary.todayWins}",
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    // 2x2 Stats Grid
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(summary.totalRedirects, strings.statRescues, Modifier.weight(1f))
            StatCard(summary.totalActionsDone, strings.statActions, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(summary.totalUrgesSurfed, strings.statUrges, Modifier.weight(1f))
            StatCard(summary.activeResilientDays, strings.statDays, Modifier.weight(1f))
        }
    }

    // Time buckets
    Card(shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.timeBucketsTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            val b = summary.timeBuckets
            val total = (b.morning + b.afternoon + b.evening + b.night).coerceAtLeast(1)
            BucketBar(strings.bucketMorning, b.morning, total)
            BucketBar(strings.bucketAfternoon, b.afternoon, total)
            BucketBar(strings.bucketEvening, b.evening, total)
            BucketBar(strings.bucketNight, b.night, total)
        }
    }

    // Top triggers
    Card(shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.topTriggersTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (summary.triggerCounts.isEmpty()) {
                Text(strings.noTriggersYet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                summary.triggerCounts.entries
                    .sortedByDescending { it.value }
                    .forEach { (key, count) ->
                        val spec = TRIGGER_TAGS.firstOrNull { it.key == key }
                        val label = spec?.let { "${it.emoji} ${it.label.get(state.language)}" } ?: key
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                            Text("${count}x", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
            }
        }
    }

    // Sanctuary Vault: Cute Animals, Badges, Rare Memes & Palettes
    Card(shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(strings.vaultTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = strings.vaultSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            REWARD_CATALOG.forEach { item ->
                val unlocked = item.id in owned
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (unlocked) 1f else 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (unlocked && (item.kind == RewardKind.ANIMAL || item.kind == RewardKind.RARE_MEME)) {
                            CuteRewardArt(rewardId = item.id, modifier = Modifier.fillMaxWidth())
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (unlocked) "${item.emoji} ${item.title.get(state.language)}" else "🔒 ???",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = if (unlocked) item.subtitle.get(state.language) else strings.paletteLocked,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (item.kind == RewardKind.PALETTE && unlocked && item.paletteId != null) {
                                val equipped = gami.activePalette == item.paletteId
                                FilledTonalButton(
                                    onClick = {
                                        onUpdateState { curr ->
                                            curr.copy(gamification = curr.gamification.copy(activePalette = item.paletteId))
                                        }
                                    },
                                    enabled = !equipped,
                                ) {
                                    Text(if (equipped) strings.paletteEquipped else strings.paletteEquipBtn)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: Int, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BucketBar(label: String, count: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(count.toString(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { count.toFloat() / total.toFloat() },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun HobbiesTab(
    state: AceState,
    strings: AceStrings,
    onUpdateState: ((AceState) -> AceState) -> Unit,
) {
    var pickingAppForHobbyId by remember { mutableStateOf<String?>(null) }
    var emojiInput by remember { mutableStateOf("🎯") }
    var nameInput by remember { mutableStateOf("") }
    var actionInput by remember { mutableStateOf("") }

    Text(strings.yourHobbiesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    state.hobbies.forEach { hobby ->
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text(hobby.emoji, fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(hobby.name, fontWeight = FontWeight.Bold)
                            Text(hobby.microAction, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (state.hobbies.size > 1) {
                        IconButton(onClick = {
                            onUpdateState { cur ->
                                cur.copy(hobbies = cur.hobbies.filterNot { it.id == hobby.id })
                            }
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (!hobby.linkedAppLabel.isNullOrBlank()) {
                            "🚀 ${strings.linkedAppLabel} ${hobby.linkedAppLabel}"
                        } else {
                            "Wins: ${hobby.completions}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!hobby.linkedAppPackage.isNullOrBlank()) {
                            TextButton(onClick = {
                                onUpdateState { cur ->
                                    cur.copy(
                                        hobbies = cur.hobbies.map {
                                            if (it.id == hobby.id) it.copy(linkedAppPackage = null, linkedAppLabel = null) else it
                                        },
                                    )
                                }
                            }) {
                                Text(strings.unlinkAppBtn)
                            }
                        }
                        FilledTonalButton(onClick = { pickingAppForHobbyId = hobby.id }) {
                            Text(strings.linkAppBtn)
                        }
                    }
                }
            }
        }
    }

    // Add hobby card
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.obCustomHobbyToggle, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = emojiInput,
                    onValueChange = { if (it.length <= 4) emojiInput = it },
                    label = { Text(strings.obEmojiLabel) },
                    modifier = Modifier.width(84.dp),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(strings.obHobbyNameLabel) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }
            OutlinedTextField(
                value = actionInput,
                onValueChange = { actionInput = it },
                label = { Text(strings.obMicroActionLabel) },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                enabled = nameInput.isNotBlank() && actionInput.isNotBlank(),
                onClick = {
                    onUpdateState { cur ->
                        cur.copy(
                            hobbies = cur.hobbies + Hobby(
                                id = "hobby_${UUID.randomUUID().toString().take(6)}",
                                emoji = emojiInput.ifBlank { "✨" },
                                name = nameInput.trim(),
                                microAction = actionInput.trim(),
                            ),
                        )
                    }
                    nameInput = ""
                    actionInput = ""
                },
            ) {
                Text(strings.obAddHobbyBtn)
            }
        }
    }

    // Active If-Then card
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.ifThenCardTitle, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = state.ifThenPlan.triggerContext,
                onValueChange = { ctx ->
                    onUpdateState { cur -> cur.copy(ifThenPlan = cur.ifThenPlan.copy(triggerContext = ctx)) }
                },
                label = { Text(strings.obWhenLabel) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    val targetHobbyId = pickingAppForHobbyId
    if (targetHobbyId != null) {
        HobbyAppPickerDialog(
            strings = strings,
            onDismiss = { pickingAppForHobbyId = null },
            onSelectApp = { app ->
                onUpdateState { cur ->
                    cur.copy(
                        hobbies = cur.hobbies.map {
                            if (it.id == targetHobbyId) {
                                it.copy(linkedAppPackage = app.packageName, linkedAppLabel = app.label)
                            } else {
                                it
                            }
                        },
                    )
                }
                pickingAppForHobbyId = null
            },
        )
    }
}

@Composable
private fun MemesTab(
    state: AceState,
    cache: MemeCacheState,
    strings: AceStrings,
    onUpdateState: ((AceState) -> AceState) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var captionInput by remember { mutableStateOf("") }
    var customFeedUrl by remember { mutableStateOf("") }
    var syncing by remember { mutableStateOf(false) }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = AceRepository.get(context).importGalleryImage(uri)
                if (savedPath != null) {
                    val headline = captionInput.trim().ifBlank {
                        if (state.language == "vi") "Giữ vững phong độ nhé!" else "Stay locked in!"
                    }
                    onUpdateState { cur ->
                        cur.copy(
                            customMemes = cur.customMemes + CustomMeme(
                                id = "cm_${UUID.randomUUID().toString().take(6)}",
                                tag = if (cur.language == "vi") "ẢNH CỦA BẠN" else "YOUR PHOTO",
                                headline = headline,
                                localImagePath = savedPath,
                            ),
                        )
                    }
                    captionInput = ""
                    onShowMessage("✅ $headline")
                }
            }
        }
    }

    // Built-in toggle
    Card(shape = RoundedCornerShape(18.dp)) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.memeBuiltinTitle, fontWeight = FontWeight.Bold)
                Text(strings.memeBuiltinDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = state.settings.memeSync.includeBuiltin,
                onCheckedChange = { checked ->
                    onUpdateState { cur ->
                        cur.copy(settings = cur.settings.copy(memeSync = cur.settings.memeSync.copy(includeBuiltin = checked)))
                    }
                },
            )
        }
    }

    // Gallery custom meme card
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.memeGalleryTitle, fontWeight = FontWeight.Bold)
            Text(strings.memeGalleryDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = captionInput,
                onValueChange = { captionInput = it },
                label = { Text(strings.memeCaptionHint) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Button(
                onClick = {
                    pickPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            ) {
                Text("🖼️ ${strings.addPhotoBtn}")
            }

            state.customMemes.forEach { cm ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("• ${cm.headline}", modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = {
                        AceRepository.get(context).deleteCustomMemeFile(cm.localImagePath)
                        onUpdateState { cur ->
                            cur.copy(customMemes = cur.customMemes.filterNot { it.id == cm.id })
                        }
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete meme")
                    }
                }
            }
        }
    }

    // Online SFW meme feeds
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.memeOnlineTitle, fontWeight = FontWeight.Bold)
                    Text(strings.memeOnlineDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = state.androidSettings.onlineMemesEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateState { cur ->
                            cur.copy(
                                androidSettings = cur.androidSettings.copy(onlineMemesEnabled = enabled),
                                settings = cur.settings.copy(memeSync = cur.settings.memeSync.copy(enabled = enabled)),
                            )
                        }
                    },
                )
            }

            if (state.androidSettings.onlineMemesEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${strings.cachedCountLabel} ${cache.totalCount}", style = MaterialTheme.typography.labelLarge)
                    FilledTonalButton(
                        enabled = !syncing,
                        onClick = {
                            syncing = true
                            scope.launch {
                                try {
                                    val result = AceRepository.get(context).syncMemeFeedsNow()
                                    onShowMessage("${strings.cachedCountLabel} ${result.totalCount}")
                                } finally {
                                    syncing = false
                                }
                            }
                        },
                    ) {
                        Text(if (syncing) strings.syncingText else strings.syncNowBtn)
                    }
                }

                state.settings.memeSync.sources.forEach { src ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(src.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            val st = cache.sourceStatuses[src.id]
                            if (st != null) {
                                Text(
                                    text = if (st.ok) "✅ ${st.count} items" else "⚠️ ${st.error ?: "Error"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = src.enabled,
                            onCheckedChange = { checked ->
                                onUpdateState { cur ->
                                    cur.copy(
                                        settings = cur.settings.copy(
                                            memeSync = cur.settings.memeSync.copy(
                                                sources = cur.settings.memeSync.sources.map {
                                                    if (it.id == src.id) it.copy(enabled = checked) else it
                                                },
                                            ),
                                        ),
                                    )
                                }
                            },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customFeedUrl,
                        onValueChange = { customFeedUrl = it },
                        label = { Text(strings.customSourceHint) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    Button(
                        enabled = customFeedUrl.trim().startsWith("https://"),
                        onClick = {
                            val url = customFeedUrl.trim()
                            onUpdateState { cur ->
                                cur.copy(
                                    settings = cur.settings.copy(
                                        memeSync = cur.settings.memeSync.copy(
                                            sources = cur.settings.memeSync.sources + MemeSourceConfig(
                                                id = "src_${UUID.randomUUID().toString().take(6)}",
                                                name = url.removePrefix("https://").substringBefore('/'),
                                                url = url,
                                                enabled = true,
                                                builtIn = false,
                                            ),
                                        ),
                                    ),
                                )
                            }
                            customFeedUrl = ""
                        },
                    ) {
                        Text(strings.addSourceBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun PanicStealthTab(
    state: AceState,
    strings: AceStrings,
    onUpdateState: ((AceState) -> AceState) -> Unit,
) {
    val context = LocalContext.current
    var liveTestActive by remember { mutableStateOf(false) }
    var liveTestDetected by remember { mutableStateOf(false) }
    var showStealthConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(liveTestActive) {
        PanicTestBus.setTestMode(liveTestActive)
        if (liveTestActive) {
            liveTestDetected = false
            PanicTestBus.testHits.collect {
                liveTestDetected = true
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { PanicTestBus.setTestMode(false) }
    }

    val android = state.androidSettings

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.triggerModeTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onUpdateState { it.copy(androidSettings = it.androidSettings.copy(triggerMode = PanicTriggerMode.VOLUME_COMBO)) }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = android.triggerMode == PanicTriggerMode.VOLUME_COMBO,
                    onClick = {
                        onUpdateState { it.copy(androidSettings = it.androidSettings.copy(triggerMode = PanicTriggerMode.VOLUME_COMBO)) }
                    },
                )
                Column {
                    Text(strings.modeComboTitle, fontWeight = FontWeight.SemiBold)
                    Text(strings.modeComboDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onUpdateState { it.copy(androidSettings = it.androidSettings.copy(triggerMode = PanicTriggerMode.TRIPLE_VOLUME_DOWN)) }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = android.triggerMode == PanicTriggerMode.TRIPLE_VOLUME_DOWN,
                    onClick = {
                        onUpdateState { it.copy(androidSettings = it.androidSettings.copy(triggerMode = PanicTriggerMode.TRIPLE_VOLUME_DOWN)) }
                    },
                )
                Column {
                    Text(strings.modeTripleTitle, fontWeight = FontWeight.SemiBold)
                    Text(strings.modeTripleDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalButton(onClick = { liveTestActive = !liveTestActive }) {
                    Text(if (liveTestActive) strings.stopTestLiveKeyBtn else strings.testLiveKeyBtn)
                }
                if (liveTestActive) {
                    Text(
                        text = if (liveTestDetected) "✅ ${strings.obTestBoxSuccess}" else "⏳ ...",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(strings.rescueBehaviorTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            ToggleRow(strings.muteMediaTitle, strings.muteMediaDesc, android.muteMediaOnPanic) { v ->
                onUpdateState { it.copy(androidSettings = it.androidSettings.copy(muteMediaOnPanic = v)) }
            }
            ToggleRow(strings.hapticTitle, strings.hapticDesc, android.hapticOnPanic) { v ->
                onUpdateState { it.copy(androidSettings = it.androidSettings.copy(hapticOnPanic = v)) }
            }
            ToggleRow(strings.goHomeTitle, strings.goHomeDesc, android.goHomeOnExit) { v ->
                onUpdateState { it.copy(androidSettings = it.androidSettings.copy(goHomeOnExit = v)) }
            }
            ToggleRow(strings.gentleCooldownTitle, strings.gentleCooldownDesc, android.gentleCooldownEnabled) { v ->
                onUpdateState { it.copy(androidSettings = it.androidSettings.copy(gentleCooldownEnabled = v)) }
            }
        }
    }

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(strings.stealthSectionTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            ToggleRow(strings.stealthIconTitle, strings.stealthIconDesc, android.stealthIconEnabled) { _ ->
                showStealthConfirm = true
            }
            ToggleRow(strings.flagSecureTitle, strings.flagSecureDesc, android.flagSecureEnabled) { v ->
                onUpdateState { it.copy(androidSettings = it.androidSettings.copy(flagSecureEnabled = v)) }
            }
        }
    }

    Card(shape = RoundedCornerShape(18.dp)) {
        val lifecycleOwner = LocalLifecycleOwner.current
        var batteryOk by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    batteryOk = isIgnoringBatteryOptimizations(context)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🔋 ${strings.keepAliveTitle}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(strings.keepAliveDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (batteryOk) {
                    FilledTonalButton(onClick = { openBatteryOptimizationSettings(context) }) {
                        Text("✅ ${strings.batteryOkBadge}")
                    }
                } else {
                    Button(onClick = { openBatteryOptimizationSettings(context) }) {
                        Text("🔋 ${strings.batteryUnrestrictedBtn}")
                    }
                }
                OutlinedButton(onClick = { openAccessibilitySettings(context) }) {
                    Text(strings.obOpenAccessBtn)
                }
            }
        }
    }

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(strings.backupTriggersTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(strings.backupTriggersDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    if (showStealthConfirm) {
        val nextValue = !android.stealthIconEnabled
        AlertDialog(
            onDismissRequest = { showStealthConfirm = false },
            title = { Text(strings.stealthConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.stealthConfirmBody) },
            confirmButton = {
                Button(onClick = {
                    showStealthConfirm = false
                    onUpdateState { it.copy(androidSettings = it.androidSettings.copy(stealthIconEnabled = nextValue)) }
                    StealthIconManager.applyStealthIcon(context, nextValue)
                }) {
                    Text(strings.confirmBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStealthConfirm = false }) { Text(strings.cancelBtn) }
            },
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackupPrivacyTab(
    state: AceState,
    strings: AceStrings,
    onUpdateState: ((AceState) -> AceState) -> Unit,
    onReplaceState: (AceState) -> Unit,
    onResetAll: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                val payload = encodeStateForExport(state)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
                onShowMessage("✅ ${strings.exportSuccessToast}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.addFlagsForUriIfPossible(uri)
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("Empty file")
                val result = validateAndParseImportJson(raw)
                if (result.valid && result.state != null) {
                    onReplaceState(result.state)
                    onShowMessage("✅ ${strings.importSuccessToast}")
                } else {
                    onShowMessage("⚠️ ${strings.importErrorPrefix} ${result.error}")
                }
            }.onFailure { err ->
                onShowMessage("⚠️ ${strings.importErrorPrefix} ${err.message}")
            }
        }
    }

    // Theme & Language Card
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(strings.obThemeLabel, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "auto" to strings.themeAuto,
                    "light" to strings.themeLight,
                    "dark" to strings.themeDark,
                ).forEach { (mode, label) ->
                    val active = state.theme == mode
                    OutlinedButton(
                        onClick = { onUpdateState { it.copy(theme = mode) } },
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    ) {
                        Text(label)
                    }
                }
            }
        }
    }

    // Backup Card
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(strings.backupTitle, fontWeight = FontWeight.Bold)
            Text(strings.backupDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { exportLauncher.launch("acennn-backup.json") },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(strings.exportJsonBtn)
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(strings.importJsonBtn)
                }
            }
            TextButton(onClick = { showResetConfirm = true }) {
                Text(strings.resetDataBtn, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    // Privacy Card
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(strings.privacyTitle, fontWeight = FontWeight.Bold)
            }
            strings.privacyBullets.forEach { bullet ->
                Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(strings.resetConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.resetConfirmBody) },
            confirmButton = {
                Button(onClick = {
                    showResetConfirm = false
                    onResetAll()
                }) {
                    Text(strings.resetDataBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text(strings.cancelBtn) }
            },
        )
    }
}

private fun android.content.ContentResolver.addFlagsForUriIfPossible(uri: android.net.Uri) {
    runCatching {
        takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
