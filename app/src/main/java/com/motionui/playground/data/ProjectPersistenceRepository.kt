package com.motionui.playground.data

import android.content.Context
import com.motionui.playground.model.DriveUrlUtils
import com.motionui.playground.model.PlaygroundSnapshot
import com.motionui.playground.model.StudioProjectRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object ProjectPersistenceRepository {
    private const val PROJECTS_FILE = "forma_projects_v4.json"
    private const val PREFS_NAME = "forma_studio_prefs"
    private const val KEY_GEMINI_API = "optional_gemini_api_key"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun saveProjects(context: Context, projects: List<StudioProjectRecord>) {
        runCatching {
            val file = File(context.filesDir, PROJECTS_FILE)
            val tmp = File(context.filesDir, "$PROJECTS_FILE.tmp")
            tmp.writeText(json.encodeToString(projects))
            tmp.renameTo(file)
        }
    }

    fun loadProjects(context: Context): List<StudioProjectRecord> {
        val file = File(context.filesDir, PROJECTS_FILE)
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<List<StudioProjectRecord>>(file.readText())
        }.getOrDefault(emptyList())
    }

    fun parseMockupJson(rawJson: String): Result<PlaygroundSnapshot> = runCatching {
        val cleaned = rawJson
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        json.decodeFromString<PlaygroundSnapshot>(cleaned)
    }

    suspend fun fetchMockupFromDriveUrl(urlOrFileId: String): Result<PlaygroundSnapshot> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = DriveUrlUtils.normalizeDriveDownloadUrl(urlOrFileId)
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "FormaM3EStudio/4.0")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                parseMockupJson(body).getOrThrow()
            }
        }

    fun saveOptionalGeminiApiKey(context: Context, key: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GEMINI_API, key.trim())
            .apply()
    }

    fun loadOptionalGeminiApiKey(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GEMINI_API, "") ?: ""
    }
}
