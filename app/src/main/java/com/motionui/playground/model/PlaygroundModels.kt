package com.motionui.playground.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppShell(val label: String, val shortLabel: String) {
    M3E("Google Material 3 Expressive", "M3E"),
    APPLE_HIG("Apple Human Interface Guidelines", "Apple HIG")
}

@Serializable
enum class LanguageId(val displayName: String, val shortName: String) {
    MATERIAL_3E("Material 3 Expressive", "M3E"),
    APPLE_HIG("Apple HIG", "Apple HIG"),
    GNOME_GTK("GNOME GTK4 / Libadwaita", "GNOME"),
    TEENAGE_ENG("Teenage Engineering", "Teenage Eng"),
    IBM_CARBON("IBM Carbon", "Carbon"),
    JETBRAINS("JetBrains IntUI", "IntUI"),
    NEOBRUTALISM("Neo-Brutalism", "Brutalist"),
    NOTHING_OS("Nothing OS", "Nothing"),
    FLUENT("Microsoft Fluent 2", "Fluent 2")
}

@Serializable
enum class ElementType(val label: String, val category: String, val defaultW: Float, val defaultH: Float) {
    HEADER_BAR("Top Header", "Navigation", 344f, 64f),
    TAB_BAR("Bottom Tab Bar", "Navigation", 344f, 64f),
    HERO_CARD("Hero Card", "Surfaces", 344f, 152f),
    FEATURE_CARD("Content Card", "Surfaces", 344f, 88f),
    METRIC_TILE("Metric Tile", "Surfaces", 164f, 108f),
    MODAL_SHEET("Floating Sheet", "Surfaces", 344f, 136f),
    ACTION_BUTTON("Action Button", "Controls", 164f, 50f),
    FLOATING_FAB("Floating FAB", "Controls", 60f, 60f),
    TOGGLE_ROW("Toggle Row", "Controls", 344f, 68f),
    PILL_CHIP("Status Chip", "Controls", 128f, 36f),
    CHAT_BUBBLE("Chat Bubble", "Media & Chat", 260f, 72f),
    MEDIA_PLAYER("Mini Player", "Media & Chat", 344f, 76f)
}

@Serializable
enum class TransitionPreset(val label: String, val description: String) {
    SPRING_SLIDE_UP("Slide Up", "Vertical entrance with spring settle"),
    SPRING_SCALE_FADE("Fade + Scale", "Subtle 0.90 to 1.00 scale with opacity"),
    SLIDE_PUSH("Slide Push", "Horizontal navigation push"),
    SHARED_AXIS_X("Shared Axis X", "Directional slide + fade"),
    MORPH_EXPAND("Morph Expand", "Snappy container transform"),
    ELASTIC_POP("Elastic Pop", "Expressive overshoot pop"),
    FADE_THROUGH("Fade Through", "Clean cross-dissolve")
}

@Serializable
enum class ScreenTransitionType(val label: String) {
    SLIDE_HORIZONTAL("Slide Push"),
    SHARED_AXIS("Shared Axis"),
    FADE_THROUGH("Fade Through"),
    MODAL_SHEET("Modal Rise"),
    MORPH_ZOOM("Morph Zoom")
}

@Serializable
enum class TapActionType(val label: String) {
    NONE("None"),
    NAVIGATE_SCREEN("Navigate Screen"),
    TOGGLE_STATE("Toggle Active"),
    SPRING_BOUNCE("Spring Pulse")
}

@Serializable
data class SpringConfig(
    val stiffness: Float = 380f,
    val dampingRatio: Float = 0.78f,
    val mass: Float = 1.0f,
    val delayMs: Int = 0
)

@Serializable
data class CanvasNode(
    val id: String,
    val type: ElementType,
    val title: String,
    val subtitle: String = "",
    val languageId: LanguageId = LanguageId.MATERIAL_3E,
    val xDp: Float = 16f,
    val yDp: Float = 16f,
    val widthDp: Float = type.defaultW,
    val heightDp: Float = type.defaultH,
    val zIndex: Int = 0,
    val enterTransition: TransitionPreset = TransitionPreset.SPRING_SCALE_FADE,
    val exitTransition: TransitionPreset = TransitionPreset.FADE_THROUGH,
    val spring: SpringConfig = SpringConfig(),
    val pressScale: Float = 0.96f,
    val cornerRadiusOverrideDp: Float? = null,
    val tapAction: TapActionType = TapActionType.SPRING_BOUNCE,
    val targetScreenId: String? = null,
    val isToggled: Boolean = false
)

@Serializable
data class PlaygroundScreenModel(
    val id: String,
    val name: String,
    val screenTransition: ScreenTransitionType = ScreenTransitionType.SLIDE_HORIZONTAL,
    val nodes: List<CanvasNode> = emptyList()
)

@Serializable
data class PlaygroundSnapshot(
    val schemaVersion: String = "motion-ui-playground-android-v2",
    val shell: AppShell,
    val activeScreenId: String,
    val speedMultiplier: Float,
    val canvasWidthDp: Float = 376f,
    val canvasHeightDp: Float = 720f,
    val screens: List<PlaygroundScreenModel>
)

data class SnapGuide(
    val isVertical: Boolean,
    val positionDp: Float,
    val isCenterGuide: Boolean = false
)

data class SnapResult(
    val snappedX: Float,
    val snappedY: Float,
    val guides: List<SnapGuide>
)

enum class StarterTemplate(val label: String, val subtitle: String) {
    MOBILE_CHAT("Mobile Chat", "Inbox + Thread with spring bubbles & FAB"),
    MUSIC_PLAYER("Audio Player", "Now Playing hero + transport + queue"),
    FINTECH_CARD("Fintech Home", "Balance hero + 2x2 metric tiles + transfer"),
    BLANK_CANVAS("Blank Canvas", "Clean empty 2D artboard")
}
