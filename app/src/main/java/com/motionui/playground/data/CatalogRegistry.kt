package com.motionui.playground.data

import com.motionui.playground.model.ElementType
import com.motionui.playground.model.MotionPresetId
import com.motionui.playground.model.ScreenTransitionType

data class KitCatalogEntry(
    val code: String,
    val kitId: String,
    val name: String,
    val category: String
)

sealed interface CatalogLookupResult {
    data class Element(val type: ElementType) : CatalogLookupResult
    data class Kit(val entry: KitCatalogEntry) : CatalogLookupResult
    data class Motion(val preset: MotionPresetId) : CatalogLookupResult
    data class Transition(val transition: ScreenTransitionType) : CatalogLookupResult
}

object CatalogRegistry {
    val builtInKits: List<KitCatalogEntry> = listOf(
        KitCatalogEntry("K-01", "kit_m3_expressive", "Material 3 Expressive", "Design System"),
        KitCatalogEntry("K-02", "kit_mochi_compose", "Mochi Compose 0.5", "Design System"),
        KitCatalogEntry("K-03", "kit_shadcn_ui", "shadcn/ui Kit", "Design System"),
        KitCatalogEntry("K-04", "kit_carbon_v11", "IBM Carbon v11 Kit", "Enterprise System"),
        KitCatalogEntry("K-05", "kit_backpack", "Skyscanner Backpack Kit", "Consumer Travel"),
        KitCatalogEntry("K-06", "kit_motion_fx", "Motion & Visual FX Pack", "Visual Effects"),
        KitCatalogEntry("K-07", "kit_compose_cupertino", "Compose Cupertino (Canvas)", "Platform Canvas Kit"),
        KitCatalogEntry("K-08", "kit_compose_unstyled", "Compose Unstyled 2.11", "Headless Primitives"),
        KitCatalogEntry("K-09", "kit_fluent_2", "Microsoft Fluent 2", "Design System"),
        KitCatalogEntry("K-10", "kit_jetbrains_jewel", "JetBrains Jewel (IntUI)", "Developer UI"),
        KitCatalogEntry("K-11", "kit_kiwi_orbit", "Kiwi.com Orbit", "Consumer Travel"),
        KitCatalogEntry("K-12", "kit_jetco_kmp", "JetCo Animated KMP", "Visual Effects"),
        KitCatalogEntry("K-13", "kit_teenage_eng", "Teenage Engineering", "Industrial Hardware"),
        KitCatalogEntry("K-14", "kit_nothing_os", "Nothing OS Dot Kit", "Minimalist Hardware"),
        KitCatalogEntry("K-15", "kit_gnome_libadwaita", "GNOME Libadwaita", "Desktop & Adaptive"),
        KitCatalogEntry("K-16", "kit_neo_brutalism", "Neo-Brutalism Bold", "Editorial & Brand"),
        KitCatalogEntry("K-17", "kit_pro_charts_media", "Pro Charts, Audio & Gestures", "Interaction Pack")
    )

    private val kitIdToCode: Map<String, String> = builtInKits.associate { it.kitId to it.code }

    fun kitCodeForId(kitId: String, fallbackIndex: Int = 18): String {
        return kitIdToCode[kitId] ?: "K-${fallbackIndex.toString().padStart(2, '0')}"
    }

    fun allCodes(): List<String> = buildList {
        ElementType.entries.forEach { add(it.code) }
        builtInKits.forEach { add(it.code) }
        MotionPresetId.entries.forEach { add(it.code) }
        ScreenTransitionType.entries.forEach { add(it.code) }
    }

    fun findByCode(rawCode: String): CatalogLookupResult? {
        val code = rawCode.trim().uppercase()
        ElementType.entries.firstOrNull { it.code == code }?.let { return CatalogLookupResult.Element(it) }
        builtInKits.firstOrNull { it.code == code }?.let { return CatalogLookupResult.Kit(it) }
        MotionPresetId.entries.firstOrNull { it.code == code }?.let { return CatalogLookupResult.Motion(it) }
        ScreenTransitionType.entries.firstOrNull { it.code == code }?.let { return CatalogLookupResult.Transition(it) }
        return null
    }
}
