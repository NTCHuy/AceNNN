package org.acennn.android.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

const val MAX_EVENTS = 1000

val AceJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    encodeDefaults = true
    prettyPrint = true
}

@Serializable
enum class PanicTriggerMode {
    VOLUME_COMBO,
    TRIPLE_VOLUME_DOWN,
}

@Serializable
data class Hobby(
    val id: String,
    val emoji: String = "🌱",
    val name: String,
    val microAction: String,
    val completions: Int = 0,
    val linkedAppPackage: String? = null,
    val linkedAppLabel: String? = null,
)

@Serializable
data class IfThenPlan(
    val triggerContext: String = "",
    val hobbyId: String = "hydration",
)

@Serializable
data class IfThenProfile(
    val id: String,
    val triggerKey: String = "any",
    val triggerContext: String = "",
    val hobbyId: String = "hydration",
)

@Serializable
data class MemeSourceConfig(
    val id: String,
    val name: String,
    val type: String = "meme-api",
    val url: String,
    val enabled: Boolean = true,
    val builtIn: Boolean = false,
)

@Serializable
data class MemeSyncSettings(
    val enabled: Boolean = false,
    val includeBuiltin: Boolean = true,
    val autoSyncHours: Int = 24,
    val sources: List<MemeSourceConfig> = DEFAULT_MEME_SOURCES,
)

@Serializable
data class StrictWindowSettings(
    val enabled: Boolean = false,
    val startHour: Int = 22,
    val endHour: Int = 6,
)

@Serializable
data class AceSettings(
    val memeSync: MemeSyncSettings = MemeSyncSettings(),
    val strictWindow: StrictWindowSettings = StrictWindowSettings(),
    val pauseCooldownSeconds: Int = 15,
    val pauseDurationMinutes: Int = 15,
)

@Serializable
data class AndroidSettings(
    val triggerMode: PanicTriggerMode = PanicTriggerMode.VOLUME_COMBO,
    val gentleCooldownEnabled: Boolean = false,
    val gentleCooldownSeconds: Int = 15,
    val muteMediaOnPanic: Boolean = true,
    val hapticOnPanic: Boolean = true,
    val goHomeOnExit: Boolean = true,
    val stealthIconEnabled: Boolean = false,
    val flagSecureEnabled: Boolean = false,
    val onlineMemesEnabled: Boolean = false,
    val widgetPromptDismissed: Boolean = false,
)

@Serializable
data class CustomMeme(
    val id: String,
    val tag: String = "",
    val headline: String,
    val punchline: String = "",
    val localImagePath: String? = null,
    val imageDataUrl: String? = null,
)

@Serializable
data class AceStats(
    val totalRedirects: Int = 0,
    val totalActionsDone: Int = 0,
    val totalUrgesSurfed: Int = 0,
    val activeDays: List<String> = emptyList(),
)

@Serializable
data class AceEvent(
    val id: String,
    val timestamp: Long,
    val dateKey: String,
    val hour: Int,
    val type: String,
    val hobbyId: String? = null,
    val trigger: String? = null,
    val source: String? = null,
)

@Serializable
data class AceState(
    val version: String = "0.4.4",
    val language: String = "en",
    val theme: String = "auto",
    val onboardingCompleted: Boolean = false,
    val hobbies: List<Hobby> = emptyList(),
    val ifThenPlan: IfThenPlan = IfThenPlan(),
    val ifThenProfiles: List<IfThenProfile> = emptyList(),
    val settings: AceSettings = AceSettings(),
    val customMemes: List<CustomMeme> = emptyList(),
    val stats: AceStats = AceStats(),
    val gamification: GamificationState = GamificationState(),
    val events: List<AceEvent> = emptyList(),
    val androidSettings: AndroidSettings = AndroidSettings(),
)

@Serializable
data class CachedMemeItem(
    val id: String,
    val sourceId: String,
    val kind: String = "image",
    val tag: String = "COMMUNITY",
    val headline: String,
    val punchline: String = "",
    val imageUrl: String? = null,
    val localImagePath: String? = null,
    val creditUrl: String? = null,
)

@Serializable
data class MemeSourceStatus(
    val ok: Boolean = false,
    val count: Int = 0,
    val syncedAt: String? = null,
    val error: String? = null,
)

@Serializable
data class MemeCacheState(
    val version: String = "0.1.0",
    val items: List<CachedMemeItem> = emptyList(),
    val perSourceItems: Map<String, List<CachedMemeItem>> = emptyMap(),
    val sourceStatuses: Map<String, MemeSourceStatus> = emptyMap(),
    val totalCount: Int = 0,
    val syncedAt: String? = null,
)

data class TimeBuckets(
    val morning: Int = 0,
    val afternoon: Int = 0,
    val evening: Int = 0,
    val night: Int = 0,
)

data class ResilienceSummary(
    val totalRedirects: Int,
    val totalActionsDone: Int,
    val totalUrgesSurfed: Int,
    val activeResilientDays: Int,
    val todayWins: Int,
    val triggerCounts: Map<String, Int>,
    val timeBuckets: TimeBuckets,
)

data class ImportValidationResult(
    val valid: Boolean,
    val state: AceState? = null,
    val error: String? = null,
)

val DEFAULT_MEME_SOURCES: List<MemeSourceConfig> = listOf(
    MemeSourceConfig(
        id = "meme-api-wholesome",
        name = "Wholesome Memes (Community)",
        type = "meme-api",
        url = "https://meme-api.com/gimme/wholesomememes/15",
        enabled = true,
        builtIn = true,
    ),
    MemeSourceConfig(
        id = "meme-api-motivated",
        name = "GetMotivated (Community)",
        type = "meme-api",
        url = "https://meme-api.com/gimme/GetMotivated/10",
        enabled = true,
        builtIn = true,
    ),
    MemeSourceConfig(
        id = "meme-api-cats",
        name = "Cats With Jobs (Community)",
        type = "meme-api",
        url = "https://meme-api.com/gimme/Catswithjobs/10",
        enabled = false,
        builtIn = true,
    ),
)

private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

fun toDateKey(epochMillis: Long = System.currentTimeMillis(), zoneId: ZoneId = ZoneId.systemDefault()): String {
    val date: LocalDate = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
    return date.format(DATE_FORMATTER)
}

fun hourOf(epochMillis: Long = System.currentTimeMillis(), zoneId: ZoneId = ZoneId.systemDefault()): Int {
    return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), zoneId).hour
}

fun createDefaultState(lang: String = "en"): AceState {
    val isVi = lang == "vi"
    val normalizedLang = if (isVi) "vi" else "en"
    val defaultContext = if (isVi) {
        "mình thấy thôi thúc lúc khuya khi ngồi bấm điện thoại"
    } else {
        "I feel an urge late at night while scrolling"
    }
    val boredContext = if (isVi) {
        "mình lướt mạng trong vô thức vì chán"
    } else {
        "I catch myself doomscrolling out of boredom"
    }
    return AceState(
        version = "0.4.4",
        language = normalizedLang,
        theme = "auto",
        onboardingCompleted = false,
        hobbies = listOf(
            Hobby(
                id = "hydration",
                emoji = "💧",
                name = if (isVi) "Uống nước & Giãn cơ" else "Water & Stretch",
                microAction = if (isVi) {
                    "Uống một cốc nước đầy và xoay vai thư giãn 5 vòng"
                } else {
                    "Drink a full glass of water and roll your shoulders 5 times"
                },
                completions = 0,
            ),
            Hobby(
                id = "movement",
                emoji = "🏃",
                name = if (isVi) "Vận động nhanh" else "Quick Movement",
                microAction = if (isVi) {
                    "Làm 10 cái bật nhảy hoặc 5 cái chống đẩy ngay lúc này"
                } else {
                    "Do 10 jumping jacks or 5 pushups right now"
                },
                completions = 0,
            ),
        ),
        ifThenPlan = IfThenPlan(
            triggerContext = defaultContext,
            hobbyId = "hydration",
        ),
        ifThenProfiles = listOf(
            IfThenProfile(
                id = "ifthen_default",
                triggerKey = "any",
                triggerContext = defaultContext,
                hobbyId = "hydration",
            ),
            IfThenProfile(
                id = "ifthen_bored",
                triggerKey = "bored",
                triggerContext = boredContext,
                hobbyId = "movement",
            ),
        ),
        settings = AceSettings(
            memeSync = MemeSyncSettings(
                enabled = false,
                includeBuiltin = true,
                autoSyncHours = 24,
                sources = DEFAULT_MEME_SOURCES,
            ),
        ),
        androidSettings = AndroidSettings(
            onlineMemesEnabled = false,
        ),
        gamification = GamificationState(
            dailyQuests = DailyQuestsState(dateKey = toDateKey()),
        ),
    )
}

private fun appendEvent(events: List<AceEvent>, event: AceEvent): List<AceEvent> {
    val combined = events + event
    return if (combined.size > MAX_EVENTS) {
        combined.takeLast(MAX_EVENTS)
    } else {
        combined
    }
}

private fun markActiveDay(activeDays: List<String>, dateKey: String): List<String> {
    return if (activeDays.contains(dateKey)) activeDays else activeDays + dateKey
}

private fun newEventId(nowMillis: Long): String {
    val suffix = UUID.randomUUID().toString().take(6)
    return "ev_${nowMillis}_$suffix"
}

fun recordRedirect(
    state: AceState,
    source: String = "panic_button",
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): AceState {
    val dateKey = toDateKey(nowMillis, zoneId)
    val event = AceEvent(
        id = newEventId(nowMillis),
        timestamp = nowMillis,
        dateKey = dateKey,
        hour = hourOf(nowMillis, zoneId),
        type = "redirect",
        source = source,
    )
    return state.copy(
        stats = state.stats.copy(
            totalRedirects = state.stats.totalRedirects + 1,
            activeDays = markActiveDay(state.stats.activeDays, dateKey),
        ),
        events = appendEvent(state.events, event),
    )
}

fun recordActionCompleted(
    state: AceState,
    hobbyId: String?,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): AceState {
    val dateKey = toDateKey(nowMillis, zoneId)
    val updatedHobbies = state.hobbies.map { hobby ->
        if (hobby.id == hobbyId) hobby.copy(completions = hobby.completions + 1) else hobby
    }
    val event = AceEvent(
        id = newEventId(nowMillis),
        timestamp = nowMillis,
        dateKey = dateKey,
        hour = hourOf(nowMillis, zoneId),
        type = "action_done",
        hobbyId = hobbyId,
    )
    return state.copy(
        hobbies = updatedHobbies,
        stats = state.stats.copy(
            totalActionsDone = state.stats.totalActionsDone + 1,
            activeDays = markActiveDay(state.stats.activeDays, dateKey),
        ),
        events = appendEvent(state.events, event),
    )
}

fun recordUrgeSurfed(
    state: AceState,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): AceState {
    val dateKey = toDateKey(nowMillis, zoneId)
    val event = AceEvent(
        id = newEventId(nowMillis),
        timestamp = nowMillis,
        dateKey = dateKey,
        hour = hourOf(nowMillis, zoneId),
        type = "urge_surfed",
    )
    return state.copy(
        stats = state.stats.copy(
            totalUrgesSurfed = state.stats.totalUrgesSurfed + 1,
            activeDays = markActiveDay(state.stats.activeDays, dateKey),
        ),
        events = appendEvent(state.events, event),
    )
}

fun recordTrigger(
    state: AceState,
    triggerKey: String,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): AceState {
    val event = AceEvent(
        id = newEventId(nowMillis),
        timestamp = nowMillis,
        dateKey = toDateKey(nowMillis, zoneId),
        hour = hourOf(nowMillis, zoneId),
        type = "trigger_logged",
        trigger = triggerKey,
    )
    return state.copy(
        events = appendEvent(state.events, event),
    )
}

fun computeResilienceSummary(
    state: AceState,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): ResilienceSummary {
    val todayKey = toDateKey(nowMillis, zoneId)
    var todayWins = 0
    val triggerCounts = linkedMapOf<String, Int>()
    var morning = 0
    var afternoon = 0
    var evening = 0
    var night = 0

    for (ev in state.events) {
        if (ev.dateKey == todayKey && (ev.type == "action_done" || ev.type == "urge_surfed")) {
            todayWins += 1
        }
        if (ev.type == "trigger_logged" && !ev.trigger.isNullOrBlank()) {
            triggerCounts[ev.trigger] = (triggerCounts[ev.trigger] ?: 0) + 1
        }
        if (ev.type == "redirect" || ev.type == "trigger_logged") {
            when (ev.hour) {
                in 6..11 -> morning += 1
                in 12..17 -> afternoon += 1
                in 18..21 -> evening += 1
                else -> night += 1
            }
        }
    }

    return ResilienceSummary(
        totalRedirects = state.stats.totalRedirects,
        totalActionsDone = state.stats.totalActionsDone,
        totalUrgesSurfed = state.stats.totalUrgesSurfed,
        activeResilientDays = state.stats.activeDays.size,
        todayWins = todayWins,
        triggerCounts = triggerCounts,
        timeBuckets = TimeBuckets(morning, afternoon, evening, night),
    )
}

private fun extractLocalizedString(element: JsonElement?, preferredLang: String): String {
    if (element == null) return ""
    return when (element) {
        is JsonPrimitive -> element.contentOrNull.orEmpty()
        is JsonObject -> {
            val preferred = element[preferredLang]?.jsonPrimitive?.contentOrNull
            val fallbackEn = element["en"]?.jsonPrimitive?.contentOrNull
            val fallbackVi = element["vi"]?.jsonPrimitive?.contentOrNull
            preferred ?: fallbackEn ?: fallbackVi ?: ""
        }
        else -> ""
    }
}

private fun normalizeCustomMemesForImport(root: JsonObject, lang: String): JsonObject {
    val rawMemes = root["customMemes"] as? JsonArray ?: return root
    val normalizedMemes = JsonArray(
        rawMemes.mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val headlineStr = extractLocalizedString(obj["headline"], lang)
            if (headlineStr.isBlank()) return@mapNotNull null
            buildJsonObject {
                obj.forEach { (k, v) ->
                    when (k) {
                        "tag" -> put("tag", JsonPrimitive(extractLocalizedString(v, lang)))
                        "headline" -> put("headline", JsonPrimitive(headlineStr))
                        "punchline" -> put("punchline", JsonPrimitive(extractLocalizedString(v, lang)))
                        else -> put(k, v)
                    }
                }
            }
        },
    )
    return buildJsonObject {
        root.forEach { (k, v) ->
            if (k == "customMemes") put(k, normalizedMemes) else put(k, v)
        }
    }
}

data class ResolvedIfThenProfile(
    val profile: IfThenProfile,
    val matchedByReason: Boolean,
)

fun normalizeIfThenProfiles(
    raw: List<IfThenProfile>,
    fallback: IfThenPlan,
): List<IfThenProfile> {
    if (raw.isNotEmpty()) {
        val cleaned = raw.mapIndexed { idx, p ->
            p.copy(
                id = p.id.ifBlank { "ifthen_${idx + 1}" },
                triggerKey = p.triggerKey.trim().lowercase().ifBlank { "any" },
                hobbyId = p.hobbyId.ifBlank { fallback.hobbyId.ifBlank { "hydration" } },
            )
        }
        if (cleaned.isNotEmpty()) return cleaned
    }
    return listOf(
        IfThenProfile(
            id = "ifthen_default",
            triggerKey = "any",
            triggerContext = fallback.triggerContext,
            hobbyId = fallback.hobbyId.ifBlank { "hydration" },
        ),
    )
}

fun syncIfThenState(state: AceState, profiles: List<IfThenProfile>): AceState {
    val normalized = normalizeIfThenProfiles(profiles, state.ifThenPlan)
    val primary = normalized.firstOrNull { it.triggerKey.equals("any", ignoreCase = true) } ?: normalized.first()
    return state.copy(
        ifThenProfiles = normalized,
        ifThenPlan = IfThenPlan(
            triggerContext = primary.triggerContext,
            hobbyId = primary.hobbyId,
        ),
    )
}

fun resolveIfThenProfile(state: AceState, triggerKey: String?): ResolvedIfThenProfile {
    val profiles = normalizeIfThenProfiles(state.ifThenProfiles, state.ifThenPlan)
    val key = triggerKey.orEmpty().trim().lowercase()
    if (key.isNotEmpty() && key != "any") {
        val exact = profiles.firstOrNull { it.triggerKey.equals(key, ignoreCase = true) }
        if (exact != null) {
            return ResolvedIfThenProfile(profile = exact, matchedByReason = true)
        }
    }
    val fallbackAny = profiles.firstOrNull { it.triggerKey.equals("any", ignoreCase = true) || it.triggerKey.isBlank() }
        ?: profiles.first()
    return ResolvedIfThenProfile(profile = fallbackAny, matchedByReason = false)
}

/**
 * Validates and imports a backup JSON exported by either AceNNN Browser Extension or AceNNN Android.
 */
fun validateAndParseImportJson(rawJson: String): ImportValidationResult {
    return try {
        val element = AceJson.parseToJsonElement(rawJson)
        val obj = element as? JsonObject
            ?: return ImportValidationResult(valid = false, error = "Invalid JSON object.")

        if (obj["hobbies"] !is JsonArray) {
            return ImportValidationResult(valid = false, error = "Backup is missing hobbies array.")
        }
        if (obj["stats"] !is JsonObject) {
            return ImportValidationResult(valid = false, error = "Backup is missing stats object.")
        }

        val lang = (obj["language"] as? JsonPrimitive)?.contentOrNull?.let {
            if (it == "vi") "vi" else "en"
        } ?: "en"

        val normalizedObj = normalizeCustomMemesForImport(obj, lang)
        val parsed = AceJson.decodeFromJsonElement(AceState.serializer(), normalizedObj)

        val validTheme = if (parsed.theme in setOf("light", "dark", "auto")) parsed.theme else "auto"
        val defaults = createDefaultState(lang)
        val mergedSources = if (parsed.settings.memeSync.sources.isNotEmpty()) {
            parsed.settings.memeSync.sources
        } else {
            defaults.settings.memeSync.sources
        }

        val normalizedProfiles = normalizeIfThenProfiles(parsed.ifThenProfiles, parsed.ifThenPlan)
        val primaryProfile = normalizedProfiles.firstOrNull { it.triggerKey.equals("any", ignoreCase = true) }
            ?: normalizedProfiles.first()

        val sanitized = parsed.copy(
            version = "0.4.4",
            language = lang,
            theme = validTheme,
            hobbies = if (parsed.hobbies.isNotEmpty()) parsed.hobbies else defaults.hobbies,
            ifThenProfiles = normalizedProfiles,
            ifThenPlan = IfThenPlan(
                triggerContext = primaryProfile.triggerContext,
                hobbyId = primaryProfile.hobbyId,
            ),
            events = parsed.events.takeLast(MAX_EVENTS),
            gamification = normalizeGamification(parsed.gamification, toDateKey()),
            settings = parsed.settings.copy(
                memeSync = parsed.settings.memeSync.copy(
                    sources = mergedSources,
                ),
            ),
        )

        ImportValidationResult(valid = true, state = sanitized)
    } catch (ex: Exception) {
        ImportValidationResult(valid = false, error = ex.message ?: "Failed to parse JSON.")
    }
}

fun encodeStateForExport(state: AceState): String {
    return AceJson.encodeToString(state.copy(version = "0.4.4"))
}
