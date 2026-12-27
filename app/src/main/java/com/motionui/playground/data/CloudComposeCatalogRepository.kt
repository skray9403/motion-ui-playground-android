package com.motionui.playground.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class CloudComposablesItem(
    val id: String,
    val name: String,
    val category: String,
    val previewKind: String,
    val elementType: String,
    val summary: String,
    val composeCode: String,
    val docsUrl: String
)

@Serializable
data class CloudComposablesCatalog(
    val schemaVersion: String = "forma-cloud-composables-ui-v1",
    val sourceRepo: String = "https://github.com/composablehorizons/composables-ui",
    val docsBaseUrl: String = "https://composables.com/ui/docs/components",
    val license: String = "MIT",
    val gradleDependency: String = "implementation(\"com.composables:ui:latest\")",
    val updatedAt: String = "",
    val items: List<CloudComposablesItem> = emptyList()
)

@Serializable
data class CloudAwesomeItem(
    val id: String,
    val name: String,
    val category: String,
    val previewKind: String,
    val elementType: String,
    val summary: String,
    val snippet: String,
    val repoUrl: String
)

@Serializable
data class CloudAwesomeCatalog(
    val schemaVersion: String = "forma-cloud-awesome-compose-v1",
    val sourceRepo: String = "https://github.com/jetpack-compose/jetpack-compose-awesome",
    val updatedAt: String = "",
    val items: List<CloudAwesomeItem> = emptyList()
)

data class CloudComposeSyncResult(
    val composablesItems: List<CloudComposablesItem>,
    val awesomeItems: List<CloudAwesomeItem>,
    val statusLabel: String,
    val fromCloud: Boolean
)

object CloudComposeCatalogRepository {

    private const val COMPOSABLES_PRIMARY_URL =
        "https://raw.githubusercontent.com/skray9403/motion-ui-playground-android/main/studio-kits/composables-ui-cloud.json"
    private const val COMPOSABLES_DRIVE_MIRROR_URL =
        "https://drive.google.com/uc?export=download&id=1wK-navgh1v7exnUbT5ES4RyEaLQV_ccn"

    private const val AWESOME_PRIMARY_URL =
        "https://raw.githubusercontent.com/skray9403/motion-ui-playground-android/main/studio-kits/awesome-compose-cloud.json"
    private const val AWESOME_DRIVE_MIRROR_URL =
        "https://drive.google.com/uc?export=download&id=1OeC6LNM8SiYqS3U6AHyAH4jlCWul9LAk"

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
        encodeDefaults = true
    }

    private fun cacheDir(context: Context): File {
        val dir = File(context.filesDir, "cloud_compose_catalogs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun composablesCacheFile(context: Context): File =
        File(cacheDir(context), "composables-ui-cloud.json")

    private fun awesomeCacheFile(context: Context): File =
        File(cacheDir(context), "awesome-compose-cloud.json")

    fun loadCachedOrStarter(context: Context): CloudComposeSyncResult {
        val cachedComposables = runCatching {
            val file = composablesCacheFile(context)
            if (file.exists()) json.decodeFromString<CloudComposablesCatalog>(file.readText()).items else null
        }.getOrNull()

        val cachedAwesome = runCatching {
            val file = awesomeCacheFile(context)
            if (file.exists()) json.decodeFromString<CloudAwesomeCatalog>(file.readText()).items else null
        }.getOrNull()

        val hasCache = !cachedComposables.isNullOrEmpty() && !cachedAwesome.isNullOrEmpty()
        return CloudComposeSyncResult(
            composablesItems = cachedComposables?.takeIf { it.isNotEmpty() } ?: starterComposablesSeed,
            awesomeItems = cachedAwesome?.takeIf { it.isNotEmpty() } ?: starterAwesomeSeed,
            statusLabel = if (hasCache) "Cached · ${cachedComposables!!.size + cachedAwesome!!.size} cloud items" else "Tap Sync to stream 87 cloud items",
            fromCloud = hasCache
        )
    }

    suspend fun syncFromCloud(context: Context): CloudComposeSyncResult = withContext(Dispatchers.IO) {
        var composablesFromCloud = false
        var awesomeFromCloud = false

        val composablesRaw = fetchJsonWithMirror(COMPOSABLES_PRIMARY_URL, COMPOSABLES_DRIVE_MIRROR_URL)
        val composablesList = composablesRaw?.let { raw ->
            runCatching {
                val parsed = json.decodeFromString<CloudComposablesCatalog>(raw)
                if (parsed.items.isNotEmpty()) {
                    composablesCacheFile(context).writeText(json.encodeToString(parsed))
                    composablesFromCloud = true
                    parsed.items
                } else null
            }.getOrNull()
        } ?: loadCachedOrStarter(context).composablesItems

        val awesomeRaw = fetchJsonWithMirror(AWESOME_PRIMARY_URL, AWESOME_DRIVE_MIRROR_URL)
        val awesomeList = awesomeRaw?.let { raw ->
            runCatching {
                val parsed = json.decodeFromString<CloudAwesomeCatalog>(raw)
                if (parsed.items.isNotEmpty()) {
                    awesomeCacheFile(context).writeText(json.encodeToString(parsed))
                    awesomeFromCloud = true
                    parsed.items
                } else null
            }.getOrNull()
        } ?: loadCachedOrStarter(context).awesomeItems

        val total = composablesList.size + awesomeList.size
        val syncedBoth = composablesFromCloud && awesomeFromCloud
        val syncedPartial = composablesFromCloud || awesomeFromCloud
        val label = when {
            syncedBoth -> "Cloud Synced · $total Compose items"
            syncedPartial -> "Partial Cloud Sync · $total items"
            else -> "Offline Cache · $total items"
        }

        CloudComposeSyncResult(
            composablesItems = composablesList,
            awesomeItems = awesomeList,
            statusLabel = label,
            fromCloud = syncedPartial
        )
    }

    private fun fetchJsonWithMirror(primaryUrl: String, mirrorUrl: String): String? {
        return fetchText(primaryUrl)?.takeIf { looksLikeJson(it) }
            ?: fetchText(mirrorUrl)?.takeIf { looksLikeJson(it) }
    }

    private fun looksLikeJson(text: String): Boolean {
        val trimmed = text.trimStart()
        return trimmed.startsWith("{") && trimmed.contains("\"items\"")
    }

    private fun fetchText(urlString: String): String? {
        return runCatching {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 9000
                readTimeout = 12000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            conn.useDisconnect {
                if (responseCode in 200..299) {
                    inputStream.bufferedReader().use { it.readText() }
                } else null
            }
        }.getOrNull()
    }

    private inline fun <T> HttpURLConnection.useDisconnect(block: HttpURLConnection.() -> T): T {
        return try {
            block()
        } finally {
            disconnect()
        }
    }

    private val starterComposablesSeed = listOf(
        CloudComposablesItem(
            id = "cui-buttons",
            name = "Buttons",
            category = "Inputs",
            previewKind = "CUI_BUTTONS",
            elementType = "ACTION_BUTTON",
            summary = "Adaptive Primary, Secondary & Ghost buttons that scale for touch vs. pointer.",
            composeCode = "Button(onClick = {}, style = ButtonStyle.Primary) { Text(\"Continue\") }",
            docsUrl = "https://composables.com/ui/docs/buttons"
        ),
        CloudComposablesItem(
            id = "cui-disclosure",
            name = "Disclosure",
            category = "Layout",
            previewKind = "CUI_DISCLOSURE",
            elementType = "FEATURE_CARD",
            summary = "Expandable accordion section with animated chevron and accessible ARIA state.",
            composeCode = "Disclosure(expanded = expanded, onExpandedChange = { expanded = it }) { Text(\"Details\") }",
            docsUrl = "https://composables.com/ui/docs/disclosure"
        ),
        CloudComposablesItem(
            id = "cui-tristate-checkbox",
            name = "Tri-State Checkbox",
            category = "Inputs",
            previewKind = "CUI_TRISTATE_CHECKBOX",
            elementType = "TOGGLE_ROW",
            summary = "Parent selection checkbox supporting On, Indeterminate, and Off states.",
            composeCode = "TriStateCheckbox(state = toggleState, onClick = { /* cycle */ })",
            docsUrl = "https://composables.com/ui/docs/tri-state-checkbox"
        )
    )

    private val starterAwesomeSeed = listOf(
        CloudAwesomeItem(
            id = "aw-ratingbar",
            name = "Compose RatingBar",
            category = "UI Widgets",
            previewKind = "AW_RATINGBAR",
            elementType = "PILL_CHIP",
            summary = "Interactive star rating bar with half-step precision and custom drawables.",
            snippet = "RatingBar(value = rating, onValueChange = { rating = it }, numOfStars = 5)",
            repoUrl = "https://github.com/a914-gowtham/compose-ratingbar"
        ),
        CloudAwesomeItem(
            id = "aw-heart-switch",
            name = "Heart Switch",
            category = "UI Widgets",
            previewKind = "AW_HEART_SWITCH",
            elementType = "TOGGLE_ROW",
            summary = "Playful heart-shaped spring toggle switch for favorite/like micro-interactions.",
            snippet = "HeartSwitch(checked = liked, onCheckedChange = { liked = it })",
            repoUrl = "https://github.com/popovanton0/heart-switch"
        ),
        CloudAwesomeItem(
            id = "aw-blueprint",
            name = "Blueprint Overlay",
            category = "UI Widgets",
            previewKind = "AW_BLUEPRINT",
            elementType = "FRAME_CONTAINER",
            summary = "Draws live redline spacing, padding, and dp dimension annotations on composables.",
            snippet = "Blueprint(blueprintBuilder = { width of \"card\" }) { CardContent() }",
            repoUrl = "https://github.com/popovanton0/Blueprint"
        )
    )
}
