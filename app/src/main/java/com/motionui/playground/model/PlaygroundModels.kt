package com.motionui.playground.model

import kotlinx.serialization.Serializable

@Serializable
enum class ShellDesign(val displayName: String) {
    M3E("Google M3E"),
    APPLE("Apple HIG")
}

@Serializable
enum class LanguageId(val id: String, val displayName: String, val shortName: String) {
    MATERIAL_3E("material-3e", "Material 3 Expressive", "M3E"),
    APPLE_HIG("apple-hig", "Apple HIG", "Apple"),
    GNOME_GTK("gnome-gtk", "GNOME GTK4 / Libadwaita", "GNOME"),
    TEENAGE_ENG("teenage-eng", "Teenage Engineering", "TE"),
    IBM_CARBON("ibm-carbon", "IBM Carbon", "Carbon"),
    JETBRAINS("jetbrains", "JetBrains IntUI", "IntUI"),
    NEOBRUTALISM("neobrutalism", "Neo-Brutalism", "Brutal"),
    NOTHING_OS("nothing-os", "Nothing OS", "Nothing"),
    FLUENT("fluent", "Microsoft Fluent 2", "Fluent")
}

@Serializable
enum class TransitionId(val id: String, val label: String, val description: String) {
    FADE_SCALE("fade-scale", "Fade + Scale", "Clean opacity and subtle depth scale"),
    SLIDE_PUSH("slide-push", "Slide Push", "Horizontal navigation push"),
    SHEET_RISE("sheet-rise", "Bottom Sheet Rise", "Vertical rise from bottom edge"),
    CONTAINER_MORPH("container-morph", "Container Morph", "Expressive scale + corner morph"),
    CLIP_REVEAL("clip-reveal", "Clip Reveal", "Directional expand/shrink reveal"),
    STAGGER_CASCADE("stagger-cascade", "Stagger Cascade", "Layered vertical lift"),
    HARD_CUT("hard-cut", "Hard Cut", "Instant mechanical snap")
}

@Serializable
enum class BlockType(
    val id: String,
    val label: String,
    val defaultTitle: String,
    val defaultSubtitle: String? = null
) {
    TOP_BAR("top-bar", "Top App Bar", "TeleFluid", "Online · 120Hz"),
    SEARCH_BAR("search-bar", "Search Bar", "Search messages, channels…"),
    SEGMENTED_TABS("segmented-tabs", "Segmented Tabs", "Chats / Media / Saved"),
    HERO_CARD("hero-card", "Expandable Card", "Release v2.4 Notes", "Tap to expand or navigate"),
    TOGGLE_ROW("toggle-row", "Toggle Setting Row", "Fluid Spring Physics", "Continuous 1:1 gesture motion"),
    BUTTON_GROUP("button-group", "Action Buttons", "Apply Recipe", "Secondary"),
    SWIPE_ROW("swipe-row", "Swipeable List Row", "Design Review · Alex", "Swipe right to archive"),
    ACCORDION("accordion", "Accordion Section", "Advanced Motion Spec", "Inspect damping & curves"),
    POPOVER("popover", "Popover Menu", "Quick Actions"),
    BOTTOM_SHEET("bottom-sheet", "Bottom Sheet Trigger", "Open Action Sheet"),
    TOAST("toast", "Toast Banner", "Exported to Gemini"),
    FAB("fab", "Floating Action Button", "Compose")
}

@Serializable
enum class LayoutWidth {
    FULL,
    HALF
}

@Serializable
enum class TapActionType(val label: String) {
    NONE("None (Default Component)"),
    NAVIGATE("Navigate to Screen"),
    BACK("Go Back (Pop Stack)"),
    SHEET("Open Bottom Sheet"),
    TOAST("Show Toast Banner")
}

@Serializable
data class CustomSpringOverride(
    val stiffness: Float = 400f,
    val dampingRatio: Float = 0.72f,
    val mass: Float = 1.0f
)

@Serializable
data class TapAction(
    val type: TapActionType = TapActionType.NONE,
    val targetScreenId: String? = null,
    val transitionOverride: TransitionId? = null,
    val toastMessage: String? = null,
    val sheetTitle: String? = null
)

@Serializable
data class PlaygroundBlock(
    val uid: String,
    val type: BlockType,
    val label: String,
    val subtitle: String? = null,
    val visualId: LanguageId = LanguageId.MATERIAL_3E,
    val motionId: LanguageId? = null, // null = match visual
    val enterTransition: TransitionId = TransitionId.FADE_SCALE,
    val exitTransition: TransitionId? = null, // null = match enter
    val delayMs: Int = 0,
    val customSpring: CustomSpringOverride? = null,
    val tapAction: TapAction? = null,
    val layoutWidth: LayoutWidth = LayoutWidth.FULL
)

@Serializable
data class PlaygroundScreenModel(
    val id: String,
    val name: String,
    val blocks: List<PlaygroundBlock> = emptyList()
)

@Serializable
data class PlaygroundAppState(
    val schemaVersion: Int = 3,
    val shell: ShellDesign = ShellDesign.M3E,
    val speedFactor: Float = 1f,
    val screenTransition: TransitionId = TransitionId.SLIDE_PUSH,
    val activeScreenIndex: Int = 0,
    val screens: List<PlaygroundScreenModel> = emptyList()
)

enum class ExportFormat(val label: String, val ext: String) {
    GEMINI("GEMINI SPEC", "md"),
    JSON("JSON", "json"),
    COMPOSE("COMPOSE", "kt"),
    SWIFTUI("SWIFTUI", "swift")
}
