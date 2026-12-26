package com.motionui.playground.data

import android.content.Context
import com.motionui.playground.model.DriveDesignKit
import com.motionui.playground.model.DriveKitManifest
import com.motionui.playground.model.DriveUrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class DriveSyncReport(
    val kits: List<DriveDesignKit>,
    val statusMessage: String,
    val usedFallbackMirror: Boolean = false
)

object DriveKitRepository {
    const val DEFAULT_DRIVE_MANIFEST_URL =
        "https://drive.google.com/uc?export=download&id=1U8nGl1wrrgZUjCl6d_uK2-1l2xfcL95N"
    const val DEFAULT_FALLBACK_MANIFEST_URL =
        "https://raw.githubusercontent.com/skray9403/motion-ui-playground-android/main/studio-kits/manifest.json"
    const val DRIVE_FOLDER_URL =
        "https://drive.google.com/drive/folders/1YFQGmSXry4SapeExm6fFqQNRZoflZ8Ir"

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private fun kitsCacheDir(context: Context): File {
        val dir = File(context.filesDir, "drive_kits")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun loadCachedKits(context: Context): List<DriveDesignKit> {
        val dir = kitsCacheDir(context)
        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: return emptyList()
        return files.mapNotNull { file ->
            runCatching { json.decodeFromString<DriveDesignKit>(file.readText()) }.getOrNull()
        }.sortedBy { it.name }
    }

    fun saveKitToCache(context: Context, kit: DriveDesignKit) {
        val safeName = kit.id.replace(Regex("[^a-zA-Z0-9_-]"), "_") + ".json"
        val file = File(kitsCacheDir(context), safeName)
        file.writeText(json.encodeToString(kit))
    }

    fun deleteCachedKit(context: Context, kitId: String): List<DriveDesignKit> {
        val safeName = kitId.replace(Regex("[^a-zA-Z0-9_-]"), "_") + ".json"
        File(kitsCacheDir(context), safeName).delete()
        return loadCachedKits(context)
    }

    fun parseKitJson(rawJson: String): DriveDesignKit {
        return json.decodeFromString(rawJson.trim())
    }

    suspend fun syncFromManifest(
        context: Context,
        manifestUrl: String,
        fallbackManifestUrl: String = DEFAULT_FALLBACK_MANIFEST_URL
    ): DriveSyncReport = withContext(Dispatchers.IO) {
        val primaryUrl = DriveUrlUtils.normalizeDriveDownloadUrl(manifestUrl)
        var usedFallback = false

        val manifestText = runCatching { fetchText(primaryUrl) }
            .getOrNull()
            ?.takeIf { looksLikeJson(it) }
            ?: run {
                usedFallback = true
                runCatching { fetchText(fallbackManifestUrl) }
                    .getOrNull()
                    ?.takeIf { looksLikeJson(it) }
            }

        if (manifestText == null) {
            return@withContext DriveSyncReport(
                kits = loadCachedKits(context),
                statusMessage = "Could not reach Drive manifest (check link sharing or internet). Showing cached kits.",
                usedFallbackMirror = usedFallback
            )
        }

        val manifest = runCatching { json.decodeFromString<DriveKitManifest>(manifestText) }.getOrNull()
            ?: return@withContext DriveSyncReport(
                kits = loadCachedKits(context),
                statusMessage = "Manifest JSON format invalid. Showing cached kits."
            )

        val fetchedKits = mutableListOf<DriveDesignKit>()
        val activeIds = mutableSetOf<String>()

        for (entry in manifest.kits) {
            val primaryKitUrl = DriveUrlUtils.normalizeDriveDownloadUrl(
                entry.driveUrl.ifBlank { entry.driveFileId }
            )
            val kitBody = (if (primaryKitUrl.isNotBlank()) {
                runCatching { fetchText(primaryKitUrl) }.getOrNull()?.takeIf { looksLikeJson(it) }
            } else null) ?: (if (entry.fallbackUrl.isNotBlank()) {
                usedFallback = true
                runCatching { fetchText(entry.fallbackUrl) }.getOrNull()?.takeIf { looksLikeJson(it) }
            } else null)

            if (kitBody != null) {
                runCatching { json.decodeFromString<DriveDesignKit>(kitBody) }.getOrNull()?.let { kit ->
                    saveKitToCache(context, kit)
                    fetchedKits.add(kit)
                    activeIds.add(kit.id)
                }
            }
        }

        // Subtract kits removed from the manifest (keep custom_ manually imported kits untouched)
        if (fetchedKits.isNotEmpty()) {
            val dir = kitsCacheDir(context)
            dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }?.forEach { file ->
                val cached = runCatching { json.decodeFromString<DriveDesignKit>(file.readText()) }.getOrNull()
                if (cached != null && !cached.id.startsWith("custom_") && cached.id !in activeIds) {
                    file.delete()
                }
            }
        }

        val finalKits = loadCachedKits(context)
        val sourceLabel = if (usedFallback) "Drive/GitHub mirror" else "Google Drive"
        DriveSyncReport(
            kits = finalKits,
            statusMessage = "Synced ${fetchedKits.size} kit(s) from $sourceLabel.",
            usedFallbackMirror = usedFallback
        )
    }

    suspend fun importSingleKitUrl(
        context: Context,
        urlOrFileId: String
    ): Result<DriveDesignKit> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = DriveUrlUtils.normalizeDriveDownloadUrl(urlOrFileId)
            require(normalized.isNotBlank()) { "Enter a Google Drive file link or JSON URL." }
            val text = fetchText(normalized)
            require(looksLikeJson(text)) {
                "Drive returned HTML instead of JSON — make sure the file is shared as 'Anyone with the link'."
            }
            val parsed = json.decodeFromString<DriveDesignKit>(text)
            val kit = if (parsed.id.startsWith("custom_")) parsed else parsed.copy(id = "custom_${parsed.id}")
            saveKitToCache(context, kit)
            kit
        }
    }

    private fun looksLikeJson(body: String): Boolean {
        val trimmed = body.trimStart()
        return trimmed.startsWith("{") || trimmed.startsWith("[")
    }

    private fun fetchText(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json, text/plain, */*")
            setRequestProperty("User-Agent", "MotionUIStudioAndroid/3.0")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
