package org.acennn.android.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.time.Instant

private val IMAGE_EXT_REGEX = Regex("\\.(?:jpe?g|png|webp|gif)$", RegexOption.IGNORE_CASE)
private val TITLE_PREFIX_TAG_REGEX = Regex(
    "^(?:\\[(?:image|text|oc|meme|pic|photo|quote|video|gif)]\\s*)+",
    RegexOption.IGNORE_CASE,
)

fun cleanMemeTitle(raw: String): String {
    return raw.replace(TITLE_PREFIX_TAG_REGEX, "").trim()
}

fun isSafeImageUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val trimmed = url.trim()
    return try {
        val parsed = URL(trimmed)
        if (!parsed.protocol.equals("https", ignoreCase = true)) return false
        IMAGE_EXT_REGEX.containsMatchIn(parsed.path.orEmpty())
    } catch (_: Exception) {
        false
    }
}

private fun extractFieldText(element: JsonElement?): String {
    if (element == null) return ""
    return when (element) {
        is JsonPrimitive -> element.contentOrNull.orEmpty()
        is JsonObject -> {
            element["en"]?.jsonPrimitive?.contentOrNull
                ?: element["vi"]?.jsonPrimitive?.contentOrNull
                ?: ""
        }
        else -> ""
    }
}

fun parseMemeFeedPayload(rawJson: String, sourceId: String = "community"): List<CachedMemeItem> {
    val root = try {
        AceJson.parseToJsonElement(rawJson)
    } catch (_: Exception) {
        return emptyList()
    }

    val rawItems: List<JsonObject> = when (root) {
        is JsonArray -> root.mapNotNull { it as? JsonObject }
        is JsonObject -> {
            val memesArr = root["memes"] as? JsonArray
            when {
                memesArr != null -> memesArr.mapNotNull { it as? JsonObject }
                root["title"] != null || root["headline"] != null -> listOf(root)
                else -> emptyList()
            }
        }
        else -> emptyList()
    }

    val normalized = mutableListOf<CachedMemeItem>()
    val seenIds = hashSetOf<String>()

    rawItems.forEachIndexed { index, item ->
        val isNsfw = (item["nsfw"] as? JsonPrimitive)?.booleanOrNull == true
        val isSpoiler = (item["spoiler"] as? JsonPrimitive)?.booleanOrNull == true
        if (isNsfw || isSpoiler) return@forEachIndexed

        val rawUrl = (item["imageUrl"] as? JsonPrimitive)?.contentOrNull
            ?: (item["url"] as? JsonPrimitive)?.contentOrNull
            ?: ""
        val hasImage = rawUrl.isNotBlank()
        if (hasImage && !isSafeImageUrl(rawUrl)) return@forEachIndexed

        val rawHeadline = extractFieldText(item["headline"] ?: item["title"])
        val headline = cleanMemeTitle(rawHeadline)
        if (headline.isBlank()) return@forEachIndexed

        val explicitId = (item["id"] as? JsonPrimitive)?.contentOrNull
        val fallbackTail = (rawUrl.ifBlank { headline }).takeLast(12)
        val id = explicitId?.takeIf { it.isNotBlank() } ?: "${sourceId}_${index}_$fallbackTail"
        if (!seenIds.add(id)) return@forEachIndexed

        val subreddit = (item["subreddit"] as? JsonPrimitive)?.contentOrNull
        val explicitTag = extractFieldText(item["tag"])
        val tag = explicitTag.ifBlank {
            if (!subreddit.isNullOrBlank()) "r/$subreddit" else "COMMUNITY"
        }

        val author = (item["author"] as? JsonPrimitive)?.contentOrNull
        val punchline = extractFieldText(item["punchline"]).ifBlank {
            if (!author.isNullOrBlank()) "u/$author" else ""
        }

        val postLink = (item["postLink"] as? JsonPrimitive)?.contentOrNull
            ?.takeIf { it.startsWith("https://") }

        normalized.add(
            CachedMemeItem(
                id = id,
                sourceId = sourceId,
                kind = if (hasImage) "image" else "text",
                tag = tag,
                headline = headline,
                punchline = punchline,
                imageUrl = if (hasImage) rawUrl.trim() else null,
                creditUrl = postLink,
            ),
        )
    }

    return normalized
}

fun interleaveSourceItems(
    enabledSourceIds: List<String>,
    perSourceItems: Map<String, List<CachedMemeItem>>,
    maxItems: Int = 60,
): List<CachedMemeItem> {
    val combined = mutableListOf<CachedMemeItem>()
    val seen = hashSetOf<String>()
    val queues = enabledSourceIds.map { perSourceItems[it].orEmpty() }
    var idx = 0
    var added = true

    while (combined.size < maxItems && added) {
        added = false
        for (q in queues) {
            if (idx < q.size) {
                val item = q[idx]
                if (seen.add(item.id)) {
                    combined.add(item)
                    if (combined.size >= maxItems) break
                }
                added = true
            }
        }
        idx += 1
    }
    return combined
}

object MemeFeedSyncer {
    private const val TIMEOUT_MS = 12_000
    private const val MAX_IMAGE_BYTES = 3 * 1024 * 1024 // 3 MB cap per meme image

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(16)
    }

    private fun fetchString(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "AceNNN-Android/0.1.0")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadImageToCache(imageUrl: String, cacheDir: File): String? {
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val ext = imageUrl.substringAfterLast('.', "jpg")
            .substringBefore('?')
            .lowercase()
            .takeIf { it in setOf("jpg", "jpeg", "png", "webp", "gif") } ?: "jpg"
        val target = File(cacheDir, "${sha256Short(imageUrl)}.$ext")
        if (target.exists() && target.length() > 512L) {
            return target.absolutePath
        }

        val conn = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("User-Agent", "AceNNN-Android/0.1.0")
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            val tmp = File(cacheDir, "${target.name}.tmp")
            var total = 0
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(8192)
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_IMAGE_BYTES) {
                            tmp.delete()
                            return null
                        }
                        out.write(buf, 0, read)
                    }
                }
            }
            if (total < 128) {
                tmp.delete()
                null
            } else {
                tmp.renameTo(target)
                target.absolutePath
            }
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    suspend fun syncAllSources(
        sources: List<MemeSourceConfig>,
        previousCache: MemeCacheState,
        imageCacheDir: File,
        maxItems: Int = 45,
    ): MemeCacheState = withContext(Dispatchers.IO) {
        val enabled = sources.filter { it.enabled && it.url.isNotBlank() }
        val perSourceItems = linkedMapOf<String, List<CachedMemeItem>>()
        val statuses = linkedMapOf<String, MemeSourceStatus>()
        val nowIso = Instant.now().toString()

        for (src in enabled) {
            try {
                val raw = fetchString(src.url)
                val parsed = parseMemeFeedPayload(raw, src.id)
                if (parsed.isEmpty()) {
                    throw IllegalStateException("No safe SFW meme items found")
                }
                val cachedWithFiles = parsed.take(20).map { item ->
                    val localPath = item.imageUrl?.let { downloadImageToCache(it, imageCacheDir) }
                    item.copy(localImagePath = localPath)
                }
                perSourceItems[src.id] = cachedWithFiles
                statuses[src.id] = MemeSourceStatus(
                    ok = true,
                    count = cachedWithFiles.size,
                    syncedAt = nowIso,
                    error = null,
                )
            } catch (ex: Exception) {
                val fallback = previousCache.perSourceItems[src.id].orEmpty()
                perSourceItems[src.id] = fallback
                statuses[src.id] = MemeSourceStatus(
                    ok = false,
                    count = fallback.size,
                    syncedAt = previousCache.sourceStatuses[src.id]?.syncedAt,
                    error = ex.message ?: "Sync failed",
                )
            }
        }

        val combined = interleaveSourceItems(
            enabledSourceIds = enabled.map { it.id },
            perSourceItems = perSourceItems,
            maxItems = maxItems,
        )

        MemeCacheState(
            version = "0.1.0",
            items = combined,
            perSourceItems = perSourceItems,
            sourceStatuses = statuses,
            totalCount = combined.size,
            syncedAt = nowIso,
        )
    }
}
