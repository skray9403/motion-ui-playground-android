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
enum class StudioPaletteId(val displayName: String) {
    IRIS("Iris Pop"),
    TERRACOTTA("Terracotta Sun"),
    MATCHA("Matcha Berry"),
    COBALT("Cobalt Citrus")
}

@Serializable
enum class DeviceFramePreset(
    val label: String,
    val shortLabel: String,
    val widthDp: Float,
    val heightDp: Float,
    val isDesktopOrTablet: Boolean = false
) {
    COMPACT_PHONE("Compact Phone", "Phone", 360f, 740f, false),
    FLAGSHIP_PHONE("Flagship Phone", "Flagship", 412f, 860f, false),
    SMALL_COVER("Small / Cover", "Small", 320f, 620f, false),
    FOLDABLE("Foldable Unfolded", "Foldable", 673f, 841f, true),
    TABLET("Tablet Landscape", "Tablet", 900f, 600f, true),
    DESKTOP("Desktop Window", "Desktop", 1280f, 800f, true),
    WIDESCREEN("Widescreen 16:9", "Wide", 1440f, 900f, true)
}

@Serializable
enum class LayoutMode(val label: String) {
    FREEFORM("Freeform"),
    ADAPTIVE_COLUMN("Adaptive Stack"),
    ADAPTIVE_GRID("Adaptive Grid")
}

@Serializable
enum class AxisSizing(val label: String) {
    FIXED("Fixed"),
    FILL("Fill"),
    HUG("Hug")
}

@Serializable
enum class AnchorSlot(val label: String, val shortLabel: String) {
    NONE("Free", "Free"),
    TOP_BAR("Top Bar / Titlebar", "Top Bar"),
    BOTTOM_NAV("Bottom Nav Bar", "Bottom Nav"),
    BOTTOM_RIGHT_FAB("Bottom-Right FAB", "FAB"),
    LEFT_RAIL("Left Rail / Sidebar", "Left Rail"),
    FLOATING_BOTTOM("Floating Toolbar", "Float Bar")
}

@Serializable
enum class ElementType(
    val label: String,
    val category: String,
    val defaultW: Float,
    val defaultH: Float,
    val code: String
) {
    // Primitives (E-01 .. E-06)
    FRAME_CONTAINER("Frame", "Primitives", 320f, 180f, "E-01"),
    RECTANGLE("Rectangle", "Primitives", 140f, 100f, "E-02"),
    TEXT_BLOCK("Text", "Primitives", 220f, 44f, "E-03"),
    AVATAR_CIRCLE("Circle / Avatar", "Primitives", 56f, 56f, "E-04"),
    IMAGE_FRAME("Image Frame", "Primitives", 320f, 160f, "E-05"),
    DIVIDER_LINE("Divider", "Primitives", 320f, 16f, "E-06"),

    // Navigation (E-07 .. E-08)
    HEADER_BAR("Top Header", "Navigation", 328f, 60f, "E-07"),
    TAB_BAR("Bottom Tab Bar", "Navigation", 328f, 64f, "E-08"),

    // Surfaces (E-09 .. E-12)
    HERO_CARD("Hero Card", "Surfaces", 320f, 148f, "E-09"),
    FEATURE_CARD("Content Card", "Surfaces", 320f, 88f, "E-10"),
    METRIC_TILE("Metric Tile", "Surfaces", 156f, 104f, "E-11"),
    MODAL_SHEET("Floating Sheet", "Surfaces", 320f, 136f, "E-12"),

    // Controls (E-13 .. E-18)
    ACTION_BUTTON("Action Button", "Controls", 164f, 50f, "E-13"),
    FLOATING_FAB("Floating FAB", "Controls", 60f, 60f, "E-14"),
    TOGGLE_ROW("Toggle Row", "Controls", 320f, 64f, "E-15"),
    INPUT_FIELD("Text Input", "Controls", 320f, 56f, "E-16"),
    PILL_CHIP("Status Chip", "Controls", 128f, 38f, "E-17"),
    ICON_BADGE("Icon Badge", "Controls", 52f, 52f, "E-18"),

    // Media & Chat (E-19 .. E-20)
    CHAT_BUBBLE("Chat Bubble", "Media & Chat", 260f, 72f, "E-19"),
    MEDIA_PLAYER("Mini Player", "Media & Chat", 320f, 76f, "E-20"),

    // FX & Drive Kit Blocks (E-21 .. E-27)
    SHIMMER_SKELETON("Shimmer Skeleton", "FX & Kits", 312f, 96f, "E-21"),
    FROSTED_GLASS_CARD("Frosted Blur Card", "FX & Kits", 312f, 110f, "E-22"),
    SONNER_TOAST("Sonner Toast", "FX & Kits", 312f, 72f, "E-23"),
    ELASTIC_SCRUBBER("Elastic Scrubber", "FX & Kits", 312f, 64f, "E-24"),
    CHART_CARD("Live Chart Card", "FX & Kits", 312f, 148f, "E-25"),
    SWIPE_ROW("Swipe Action Row", "FX & Kits", 312f, 72f, "E-26"),
    FLOATING_TAB_BAR("Floating Tab Bar", "FX & Kits", 312f, 64f, "E-27")
}

@Serializable
enum class MotionPresetId(
    val code: String,
    val label: String,
    val category: String,
    val defaultStiffness: Float,
    val defaultDamping: Float,
    val defaultDurationMs: Int,
    val transitionPreset: TransitionPreset,
    val screenTransition: ScreenTransitionType
) {
    SPRING_POP("M-01", "Spring Pop", "Expressive", 460f, 0.52f, 520, TransitionPreset.ELASTIC_POP, ScreenTransitionType.SPRING_POP),
    SHAPE_MORPH("M-02", "Shape Morph", "Expressive", 380f, 0.62f, 680, TransitionPreset.MORPH_EXPAND, ScreenTransitionType.MORPH_ZOOM),
    CONTAINER_TRANSFORM("M-03", "Container Transform", "Transitions", 320f, 0.78f, 480, TransitionPreset.MORPH_EXPAND, ScreenTransitionType.MORPH_ZOOM),
    SHARED_AXIS("M-04", "Shared Axis", "Transitions", 340f, 0.82f, 400, TransitionPreset.SHARED_AXIS_X, ScreenTransitionType.SHARED_AXIS),
    STAGGER_CASCADE("M-05", "Staggered Cascade", "Micro", 400f, 0.68f, 540, TransitionPreset.SPRING_SLIDE_UP, ScreenTransitionType.FADE_THROUGH),
    PREDICTIVE_BACK("M-06", "Predictive Back", "Gestures", 360f, 0.76f, 460, TransitionPreset.SPRING_SCALE_FADE, ScreenTransitionType.DISSOLVE),
    SHEET_DETENT("M-07", "Bottom Sheet Detent", "Gestures", 440f, 0.60f, 500, TransitionPreset.SPRING_SLIDE_UP, ScreenTransitionType.MODAL_SHEET),
    MAGNETIC_PRESS("M-08", "Magnetic Press", "Micro", 620f, 0.56f, 360, TransitionPreset.ELASTIC_POP, ScreenTransitionType.DISSOLVE),
    PUSH_PARALLAX("M-09", "Push Parallax", "Transitions", 300f, 0.85f, 440, TransitionPreset.SLIDE_PUSH, ScreenTransitionType.PUSH_PARALLAX),
    WAVY_PULSE("M-10", "Wavy Pulse", "Expressive", 280f, 0.50f, 640, TransitionPreset.FADE_THROUGH, ScreenTransitionType.DISSOLVE)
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
enum class ScreenTransitionType(val label: String, val code: String) {
    SLIDE_HORIZONTAL("Push Left", "T-01"),
    SHARED_AXIS("Shared Axis", "T-02"),
    MODAL_SHEET("Slide Up Sheet", "T-03"),
    MORPH_ZOOM("Morph Zoom", "T-04"),
    FADE_THROUGH("Fade Through", "T-05"),
    PUSH_PARALLAX("Push Parallax", "T-06"),
    SPRING_POP("Spring Pop", "T-07"),
    DISSOLVE("Dissolve", "T-08")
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
    val widthSizing: AxisSizing = AxisSizing.FIXED,
    val heightSizing: AxisSizing = AxisSizing.FIXED,
    val anchorSlot: AnchorSlot = AnchorSlot.NONE,
    val motionPresetId: MotionPresetId? = null,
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
    val layoutMode: LayoutMode = LayoutMode.FREEFORM,
    val deviceFrame: DeviceFramePreset = DeviceFramePreset.COMPACT_PHONE,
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
data class StudioProjectRecord(
    val id: String,
    val name: String,
    val updatedAt: String = "Just now",
    val pages: List<DesignPage> = emptyList(),
    val activePageId: String = "",
    val activeScreenId: String = ""
)

@Serializable
data class PlaygroundSnapshot(
    val schemaVersion: String = "forma-m3e-studio-v4",
    val shell: String = "Google Material 3 Expressive",
    val projectName: String = "Forma Studio Project",
    val paletteId: StudioPaletteId = StudioPaletteId.IRIS,
    val isDarkMode: Boolean = true,
    val activePageId: String,
    val activeScreenId: String,
    val speedMultiplier: Float = 1.0f,
    val canvasWidthDp: Float = 360f,
    val canvasHeightDp: Float = 740f,
    val pages: List<DesignPage>
)

data class SnapGuide(
    val isVertical: Boolean,
    val positionDp: Float,
    val isCenterGuide: Boolean = false
)

data class SpacingGuide(
    val isVertical: Boolean,
    val startDp: Float,
    val endDp: Float,
    val crossAxisDp: Float,
    val gapDp: Int
)

data class SnapResult(
    val snappedX: Float,
    val snappedY: Float,
    val guides: List<SnapGuide>,
    val spacingGuides: List<SpacingGuide> = emptyList()
)

data class AnchorRect(
    val xDp: Float,
    val yDp: Float,
    val widthDp: Float,
    val heightDp: Float,
    val resolvedSlot: AnchorSlot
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
    MOBILE_CHAT("Pulse Fintech Flow", "3 linked screens · Home → Transfer → Success"),
    MUSIC_PLAYER("Nova Audio Player", "Now Playing + Up Next Queue with elastic scrubber"),
    FINTECH_CARD("Adaptive Dashboard", "Responsive multi-device M3E cards + anchored nav"),
    BLANK_CANVAS("Blank Studio", "Empty multi-page Forma workspace")
}
