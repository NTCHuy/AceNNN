package org.acennn.android.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import java.io.File
import java.util.Locale
import java.util.UUID

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
)

class AceRepository private constructor(private val appContext: Context) {

    private val stateFile = File(appContext.filesDir, "acennn_state_v1.json")
    private val cacheFile = File(appContext.filesDir, "acennn_cache_v1.json")
    private val customMemeDir = File(appContext.filesDir, "custom_memes")
    private val feedCacheDir = File(appContext.filesDir, "memes_cache")

    private val mutex = Mutex()

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<AceState> = _state.asStateFlow()

    private val _cache = MutableStateFlow(loadInitialCache())
    val cache: StateFlow<MemeCacheState> = _cache.asStateFlow()

    private fun loadInitialState(): AceState {
        if (stateFile.exists()) {
            try {
                val raw = stateFile.readText(Charsets.UTF_8)
                val parsed = validateAndParseImportJson(raw)
                if (parsed.valid && parsed.state != null) {
                    return parsed.state
                }
            } catch (_: Exception) {
                // Fall back to fresh default state if corrupted
            }
        }
        val sysLang = if (Locale.getDefault().language == "vi") "vi" else "en"
        val fresh = createDefaultState(sysLang)
        writeFileAtomic(stateFile, AceJson.encodeToString(fresh))
        return fresh
    }

    private fun loadInitialCache(): MemeCacheState {
        if (cacheFile.exists()) {
            try {
                val raw = cacheFile.readText(Charsets.UTF_8)
                return AceJson.decodeFromString(MemeCacheState.serializer(), raw)
            } catch (_: Exception) {
                // Ignore corrupted cache
            }
        }
        return MemeCacheState()
    }

    private fun writeFileAtomic(target: File, content: String) {
        val parent = target.parentFile
        if (parent != null && !parent.exists()) parent.mkdirs()
        val tmp = File(parent, "${target.name}.tmp")
        tmp.writeText(content, Charsets.UTF_8)
        tmp.renameTo(target)
    }

    suspend fun updateState(transform: (AceState) -> AceState): AceState {
        return mutex.withLock {
            val next = transform(_state.value)
            _state.value = next
            withContext(Dispatchers.IO) {
                writeFileAtomic(stateFile, AceJson.encodeToString(next))
            }
            next
        }
    }

    suspend fun replaceState(nextState: AceState): AceState {
        return updateState { nextState }
    }

    suspend fun resetAllData(): AceState {
        return withContext(Dispatchers.IO) {
            customMemeDir.deleteRecursively()
            feedCacheDir.deleteRecursively()
            val lang = _state.value.language
            val fresh = createDefaultState(lang)
            mutex.withLock {
                _state.value = fresh
                _cache.value = MemeCacheState()
                writeFileAtomic(stateFile, AceJson.encodeToString(fresh))
                writeFileAtomic(cacheFile, AceJson.encodeToString(MemeCacheState()))
            }
            fresh
        }
    }

    suspend fun syncMemeFeedsNow(): MemeCacheState {
        val currentState = _state.value
        val nextCache = MemeFeedSyncer.syncAllSources(
            sources = currentState.settings.memeSync.sources,
            previousCache = _cache.value,
            imageCacheDir = feedCacheDir,
        )
        mutex.withLock {
            _cache.value = nextCache
            withContext(Dispatchers.IO) {
                writeFileAtomic(cacheFile, AceJson.encodeToString(nextCache))
            }
        }
        return nextCache
    }

    suspend fun importGalleryImage(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            if (!customMemeDir.exists()) customMemeDir.mkdirs()
            val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
            val maxDim = 1080
            val scale = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                bitmap
            }
            val dest = File(customMemeDir, "meme_${UUID.randomUUID().toString().take(8)}.jpg")
            dest.outputStream().use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            if (scaled !== bitmap) bitmap.recycle()
            bitmap.recycle()
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteCustomMemeFile(localPath: String?) {
        if (localPath.isNullOrBlank()) return
        try {
            val file = File(localPath)
            if (file.exists() && file.absolutePath.startsWith(customMemeDir.absolutePath)) {
                file.delete()
            }
        } catch (_: Exception) {
            // Best-effort cleanup
        }
    }

    suspend fun loadInstalledLauncherApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = appContext.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val selfPkg = appContext.packageName
        resolved
            .asSequence()
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == selfPkg) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isBlank()) return@mapNotNull null
                InstalledAppInfo(packageName = pkg, label = label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
            .toList()
    }

    companion object {
        @Volatile
        private var instance: AceRepository? = null

        fun get(context: Context): AceRepository {
            return instance ?: synchronized(this) {
                instance ?: AceRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
