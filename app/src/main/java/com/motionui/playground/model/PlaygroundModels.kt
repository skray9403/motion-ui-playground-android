package com.motionui.playground.model

import kotlinx.serialization.Serializable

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
    // Primitives (Figma core building blocks)
    FRAME_CONTAINER("Frame", "Primitives", 320f, 180f),
    RECTANGLE("Rectangle", "Primitives", 140f, 100f),
    TEXT_BLOCK("Text", "Primitives", 220f, 44f),
    AVATAR_CIRCLE("Circle / Avatar", "Primitives", 56f, 56f),
    IMAGE_FRAME("Image Frame", "Primitives", 344f, 160f),
    DIVIDER_LINE("Divider", "Primitives", 344f, 16f),

    // Navigation
    HEADER_BAR("Top Header", "Navigation", 344f, 64f),
    TAB_BAR("Bottom Tab Bar", "Navigation", 344f, 64f),

    // Surfaces
    HERO_CARD("Hero Card", "Surfaces", 344f, 152f),
    FEATURE_CARD("Content Card", "Surfaces", 344f, 88f),
    METRIC_TILE("Metric Tile", "Surfaces", 164f, 108f),
    MODAL_SHEET("Floating Sheet", "Surfaces", 344f, 136f),

    // Controls
    ACTION_BUTTON("Action Button", "Controls", 164f, 50f),
    FLOATING_FAB("Floating FAB", "Controls", 60f, 60f),
    TOGGLE_ROW("Toggle Row", "Controls", 344f, 68f),
    INPUT_FIELD("Text Input", "Controls", 344f, 56f),
    PILL_CHIP("Status Chip", "Controls", 128f, 36f),
    ICON_BADGE("Icon Badge", "Controls", 52f, 52f),

    // Media & Chat
    CHAT_BUBBLE("Chat Bubble", "Media & Chat", 260f, 72f),
    MEDIA_PLAYER("Mini Player", "Media & Chat", 344f, 76f),

    // FX & Drive Kit Blocks
    SHIMMER_SKELETON("Shimmer Skeleton", "FX & Kits", 312f, 96f),
    FROSTED_GLASS_CARD("Frosted Blur Card", "FX & Kits", 312f, 110f),
    SONNER_TOAST("Sonner Toast", "FX & Kits", 312f, 72f),
    ELASTIC_SCRUBBER("Elastic Scrubber", "FX & Kits", 312f, 64f),
    CHART_CARD("Live Chart Card", "FX & Kits", 312f, 148f),
    SWIPE_ROW("Swipe Action Row", "FX & Kits", 312f, 72f),
    FLOATING_TAB_BAR("Floating Tab Bar", "FX & Kits", 312f, 68f)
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
    NAVIGATE_SCREEN("Navigate Artboard"),
    TOGGLE_STATE("Toggle Active"),
    SPRING_BOUNCE("Spring Pulse")
}

@Serializable
enum class NodeTextAlign(val label: String) {
    START("Left"),
    CENTER("Center"),
    END("Right")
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
    val layerName: String = type.label,
    val title: String,
    val subtitle: String = "",
    val languageId: LanguageId = LanguageId.MATERIAL_3E,
    val xDp: Float = 16f,
    val yDp: Float = 16f,
    val widthDp: Float = type.defaultW,
    val heightDp: Float = type.defaultH,
    val rotationDeg: Float = 0f,
    val opacity: Float = 1f,
    val zIndex: Int = 0,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false,
    val fillHex: String? = null,
    val strokeHex: String? = null,
    val strokeWidthDp: Float = 0f,
    val cornerRadiusOverrideDp: Float? = null,
    val fontSizeSp: Float? = null,
    val isBold: Boolean = true,
    val textAlign: NodeTextAlign = NodeTextAlign.START,
    val enterTransition: TransitionPreset = TransitionPreset.SPRING_SCALE_FADE,
    val exitTransition: TransitionPreset = TransitionPreset.FADE_THROUGH,
    val spring: SpringConfig = SpringConfig(),
    val pressScale: Float = 0.96f,
    val tapAction: TapActionType = TapActionType.SPRING_BOUNCE,
    val targetScreenId: String? = null,
    val isToggled: Boolean = false
)

@Serializable
data class PlaygroundScreenModel(
    val id: String,
    val name: String,
    val screenTransition: ScreenTransitionType = ScreenTransitionType.SLIDE_HORIZONTAL,
    val bgHex: String? = null,
    val nodes: List<CanvasNode> = emptyList()
)

@Serializable
data class DesignPage(
    val id: String,
    val name: String,
    val screens: List<PlaygroundScreenModel> = emptyList()
)

@Serializable
data class PlaygroundSnapshot(
    val schemaVersion: String = "motion-ui-studio-android-v3-m3e",
    val shell: String = "Google Material 3 Expressive",
    val activePageId: String,
    val activeScreenId: String,
    val speedMultiplier: Float,
    val canvasWidthDp: Float = 376f,
    val canvasHeightDp: Float = 720f,
    val pages: List<DesignPage>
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

enum class AlignMode(val label: String) {
    LEFT("Left"),
    CENTER_H("Center H"),
    RIGHT("Right"),
    TOP("Top"),
    CENTER_V("Center V"),
    BOTTOM("Bottom"),
    FILL_W("Fill W")
}

enum class StarterTemplate(val label: String, val subtitle: String) {
    MOBILE_CHAT("Mobile Chat Suite", "2 pages · App Flows (Inbox + Thread) & Components"),
    MUSIC_PLAYER("Audio Player Studio", "Now Playing + Queue flow with spring controls"),
    FINTECH_CARD("Fintech Home", "Balance hero + metric tiles + transfer modal"),
    BLANK_CANVAS("Blank Studio", "Empty multi-page Figma workspace")
}
