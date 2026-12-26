package com.motionui.playground.model

import kotlinx.serialization.Serializable

@Serializable
data class DriveKitManifest(
    val schemaVersion: String = "motion-studio-kit-manifest-v1",
    val updatedAt: String = "",
    val driveFolderUrl: String = "",
    val kits: List<DriveKitManifestEntry> = emptyList()
)

@Serializable
data class DriveKitManifestEntry(
    val id: String,
    val name: String,
    val category: String = "Design System",
    val driveFileId: String = "",
    val driveUrl: String = "",
    val fallbackUrl: String = ""
)

@Serializable
data class DriveDesignKit(
    val id: String,
    val name: String,
    val version: String = "1.0.0",
    val author: String = "Google Drive Kit",
    val category: String = "Design System",
    val description: String = "",
    val theme: DriveKitThemeTokens = DriveKitThemeTokens(),
    val templates: List<DriveKitTemplate> = emptyList()
)

@Serializable
data class DriveKitThemeTokens(
    val surfaceHex: String = "#12151C",
    val cardHex: String = "#1B1F29",
    val accentHex: String = "#A8C7FA",
    val onAccentHex: String = "#062E6F",
    val borderHex: String = "#313847",
    val textPrimaryHex: String = "#E5E9F2",
    val textSecondaryHex: String = "#9AA3B5",
    val cornerRadiusDp: Int = 20,
    val borderWidthDp: Float = 1f,
    val defaultStiffness: Float = 380f,
    val defaultDampingRatio: Float = 0.78f
)

@Serializable
data class DriveKitTemplate(
    val id: String,
    val name: String,
    val type: String = "FEATURE_CARD",
    val title: String = "Component",
    val subtitle: String = "From Drive Kit",
    val wDp: Float = 312f,
    val hDp: Float = 88f,
    val cornerRadiusDp: Int = 18,
    val fillHex: String = "",
    val strokeHex: String = "",
    val strokeWidthDp: Float = 1f
)

object DriveUrlUtils {
    private val FILE_D_REGEX = Regex("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)")
    private val ID_PARAM_REGEX = Regex("[?&]id=([a-zA-Z0-9_-]+)")
    private val RAW_ID_REGEX = Regex("^[a-zA-Z0-9_-]{20,}$")

    fun normalizeDriveDownloadUrl(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        FILE_D_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { id ->
            return "https://drive.google.com/uc?export=download&id=$id"
        }
        if (trimmed.contains("drive.google.com")) {
            ID_PARAM_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { id ->
                return "https://drive.google.com/uc?export=download&id=$id"
            }
        }
        if (RAW_ID_REGEX.matches(trimmed)) {
            return "https://drive.google.com/uc?export=download&id=$trimmed"
        }
        return trimmed
    }

    fun resolveElementType(typeName: String): ElementType {
        val upper = typeName.trim().uppercase()
        ElementType.entries.firstOrNull { it.name == upper }?.let { return it }
        return when (upper) {
            "SEARCH_BAR", "SEARCH" -> ElementType.INPUT_FIELD
            "STAT_TILE", "KPI_TILE" -> ElementType.METRIC_TILE
            "PRIMARY_BUTTON", "BUTTON", "OUTLINED_BUTTON" -> ElementType.ACTION_BUTTON
            "LIST_ROW", "CARD" -> ElementType.FEATURE_CARD
            "TOAST", "SNACKBAR" -> ElementType.SONNER_TOAST
            "SHIMMER", "SKELETON" -> ElementType.SHIMMER_SKELETON
            "BLUR_CARD", "GLASS_CARD", "FROSTED_CARD" -> ElementType.FROSTED_GLASS_CARD
            "CHART", "GRAPH" -> ElementType.CHART_CARD
            "SCRUBBER", "SLIDER" -> ElementType.ELASTIC_SCRUBBER
            "SWIPE", "SWIPE_ITEM" -> ElementType.SWIPE_ROW
            "FLOATING_NAV", "MINI_PLAYER_BAR" -> ElementType.FLOATING_TAB_BAR
            else -> ElementType.FEATURE_CARD
        }
    }
}
