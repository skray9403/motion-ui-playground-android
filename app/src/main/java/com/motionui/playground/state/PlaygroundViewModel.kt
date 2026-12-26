package com.motionui.playground.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.engine.CanvasSnapEngine
import com.motionui.playground.model.AppShell
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.PlaygroundSnapshot
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.model.SnapGuide
import com.motionui.playground.model.SpringConfig
import com.motionui.playground.model.StarterTemplate
import com.motionui.playground.model.TapActionType
import com.motionui.playground.model.TransitionPreset
import java.util.UUID

data class PlaygroundUiState(
    val shell: AppShell = AppShell.M3E,
    val screens: List<PlaygroundScreenModel> = emptyList(),
    val activeScreenId: String = "",
    val selectedNodeId: String? = null,
    val isPlayMode: Boolean = false,
    val speedMultiplier: Float = 1.0f,
    val replayTick: Int = 0,
    val snapToGrid: Boolean = true,
    val showDotGrid: Boolean = true,
    val canvasWidthDp: Float = 376f,
    val canvasHeightDp: Float = 720f,
    val activeGuides: List<SnapGuide> = emptyList(),
    val draggingNodeId: String? = null,
    val activeTemplate: StarterTemplate = StarterTemplate.MOBILE_CHAT
) {
    val activeScreen: PlaygroundScreenModel
        get() = screens.firstOrNull { it.id == activeScreenId } ?: screens.first()

    val selectedNode: CanvasNode?
        get() = activeScreen.nodes.firstOrNull { it.id == selectedNodeId }
}

class PlaygroundViewModel : ViewModel() {
    var uiState by mutableStateOf(buildInitialState(StarterTemplate.MOBILE_CHAT))
        private set

    private fun uid(): String = UUID.randomUUID().toString().take(8)

    fun setShell(shell: AppShell) {
        uiState = uiState.copy(shell = shell)
    }

    fun setSpeed(speed: Float) {
        uiState = uiState.copy(speedMultiplier = speed, replayTick = uiState.replayTick + 1)
    }

    fun toggleSnapToGrid() {
        uiState = uiState.copy(snapToGrid = !uiState.snapToGrid)
    }

    fun toggleDotGrid() {
        uiState = uiState.copy(showDotGrid = !uiState.showDotGrid)
    }

    fun setPlayMode(enabled: Boolean) {
        uiState = uiState.copy(
            isPlayMode = enabled,
            selectedNodeId = if (enabled) null else uiState.selectedNodeId,
            activeGuides = emptyList(),
            draggingNodeId = null,
            replayTick = uiState.replayTick + 1
        )
    }

    fun triggerReplay() {
        uiState = uiState.copy(replayTick = uiState.replayTick + 1)
    }

    fun selectScreen(screenId: String) {
        if (uiState.screens.none { it.id == screenId }) return
        uiState = uiState.copy(
            activeScreenId = screenId,
            selectedNodeId = null,
            activeGuides = emptyList(),
            replayTick = uiState.replayTick + 1
        )
    }

    fun selectNode(nodeId: String?) {
        uiState = uiState.copy(selectedNodeId = nodeId)
    }

    fun addScreen(name: String) {
        val id = "scr_${uid()}"
        val newScreen = PlaygroundScreenModel(
            id = id,
            name = name.ifBlank { "Screen ${uiState.screens.size + 1}" },
            screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
            nodes = listOf(
                CanvasNode(
                    id = "n_${uid()}",
                    type = ElementType.HEADER_BAR,
                    title = name.ifBlank { "New Screen" },
                    subtitle = "Tap to return",
                    xDp = 16f,
                    yDp = 16f,
                    widthDp = 344f,
                    heightDp = 64f,
                    zIndex = 1,
                    tapAction = TapActionType.NAVIGATE_SCREEN,
                    targetScreenId = uiState.screens.firstOrNull()?.id
                )
            )
        )
        uiState = uiState.copy(
            screens = uiState.screens + newScreen,
            activeScreenId = id,
            selectedNodeId = newScreen.nodes.first().id,
            replayTick = uiState.replayTick + 1
        )
    }

    fun deleteScreen(screenId: String) {
        if (uiState.screens.size <= 1) return
        val remaining = uiState.screens.filterNot { it.id == screenId }
        val nextActive = if (uiState.activeScreenId == screenId) remaining.first().id else uiState.activeScreenId
        uiState = uiState.copy(
            screens = remaining,
            activeScreenId = nextActive,
            selectedNodeId = null
        )
    }

    fun updateScreenTransition(screenId: String, transition: ScreenTransitionType) {
        uiState = uiState.copy(
            screens = uiState.screens.map {
                if (it.id == screenId) it.copy(screenTransition = transition) else it
            }
        )
    }

    fun addNode(type: ElementType) {
        val currentNodes = uiState.activeScreen.nodes
        val nextZ = (currentNodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val lang = if (uiState.shell == AppShell.M3E) LanguageId.MATERIAL_3E else LanguageId.APPLE_HIG
        val tokens = DesignLanguages.get(lang)
        val staggerOffset = (currentNodes.size % 5) * 16f
        val startX = ((uiState.canvasWidthDp - type.defaultW) / 2f).coerceAtLeast(16f)
        val startY = (140f + staggerOffset).coerceAtMost((uiState.canvasHeightDp - type.defaultH - 16f).coerceAtLeast(16f))

        val node = CanvasNode(
            id = "n_${uid()}",
            type = type,
            title = when (type) {
                ElementType.HEADER_BAR -> "Studio Header"
                ElementType.TAB_BAR -> "Home · Search · Profile"
                ElementType.HERO_CARD -> "Featured Motion"
                ElementType.FEATURE_CARD -> "Interactive Card"
                ElementType.METRIC_TILE -> "120 Hz"
                ElementType.MODAL_SHEET -> "Quick Actions"
                ElementType.ACTION_BUTTON -> "Continue"
                ElementType.FLOATING_FAB -> "+"
                ElementType.TOGGLE_ROW -> "Haptic Springs"
                ElementType.PILL_CHIP -> "Active"
                ElementType.CHAT_BUBBLE -> "Smooth 120Hz spring!"
                ElementType.MEDIA_PLAYER -> "Midnight City"
            },
            subtitle = when (type) {
                ElementType.HEADER_BAR -> "Tap to navigate"
                ElementType.HERO_CARD -> "Drag anywhere on canvas"
                ElementType.FEATURE_CARD -> "Tap to inspect or animate"
                ElementType.METRIC_TILE -> "Frame budget"
                ElementType.MODAL_SHEET -> "Swipe or tap to dismiss"
                ElementType.TOGGLE_ROW -> "Interruptible physics"
                ElementType.CHAT_BUBBLE -> "11:24 AM · Read"
                ElementType.MEDIA_PLAYER -> "M83 · Hurry Up"
                else -> ""
            },
            languageId = lang,
            xDp = startX,
            yDp = startY,
            widthDp = type.defaultW,
            heightDp = type.defaultH,
            zIndex = nextZ,
            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
            spring = SpringConfig(
                stiffness = tokens.defaultStiffness,
                dampingRatio = tokens.defaultDampingRatio,
                delayMs = (currentNodes.size * 45).coerceAtMost(360)
            )
        )
        mutateActiveNodes { it + node }
        uiState = uiState.copy(selectedNodeId = node.id)
    }

    fun moveNode(nodeId: String, deltaXdp: Float, deltaYdp: Float) {
        val nodes = uiState.activeScreen.nodes
        val target = nodes.firstOrNull { it.id == nodeId } ?: return
        val siblings = nodes.filterNot { it.id == nodeId }
        val snap = CanvasSnapEngine.snapPosition(
            rawX = target.xDp + deltaXdp,
            rawY = target.yDp + deltaYdp,
            nodeWidth = target.widthDp,
            nodeHeight = target.heightDp,
            canvasWidth = uiState.canvasWidthDp,
            canvasHeight = uiState.canvasHeightDp,
            siblings = siblings,
            snapToGrid = uiState.snapToGrid
        )
        mutateActiveNodes { list ->
            list.map {
                if (it.id == nodeId) it.copy(xDp = snap.snappedX, yDp = snap.snappedY) else it
            }
        }
        uiState = uiState.copy(activeGuides = snap.guides, draggingNodeId = nodeId)
    }

    fun finishDrag() {
        uiState = uiState.copy(activeGuides = emptyList(), draggingNodeId = null)
    }

    fun resizeNode(nodeId: String, deltaWdp: Float, deltaHdp: Float) {
        val target = uiState.activeScreen.nodes.firstOrNull { it.id == nodeId } ?: return
        val (newW, newH) = CanvasSnapEngine.clampSize(
            rawW = target.widthDp + deltaWdp,
            rawH = target.heightDp + deltaHdp,
            nodeX = target.xDp,
            nodeY = target.yDp,
            canvasWidth = uiState.canvasWidthDp,
            canvasHeight = uiState.canvasHeightDp,
            snapToGrid = uiState.snapToGrid
        )
        mutateActiveNodes { list ->
            list.map {
                if (it.id == nodeId) it.copy(widthDp = newW, heightDp = newH) else it
            }
        }
    }

    fun bringToFront(nodeId: String) {
        val maxZ = uiState.activeScreen.nodes.maxOfOrNull { it.zIndex } ?: 0
        mutateActiveNodes { list ->
            list.map { if (it.id == nodeId) it.copy(zIndex = maxZ + 1) else it }
        }
    }

    fun duplicateNode(nodeId: String) {
        val target = uiState.activeScreen.nodes.firstOrNull { it.id == nodeId } ?: return
        val maxZ = uiState.activeScreen.nodes.maxOfOrNull { it.zIndex } ?: 0
        val copy = target.copy(
            id = "n_${uid()}",
            xDp = (target.xDp + 16f).coerceAtMost((uiState.canvasWidthDp - target.widthDp).coerceAtLeast(0f)),
            yDp = (target.yDp + 24f).coerceAtMost((uiState.canvasHeightDp - target.heightDp).coerceAtLeast(0f)),
            zIndex = maxZ + 1
        )
        mutateActiveNodes { it + copy }
        uiState = uiState.copy(selectedNodeId = copy.id)
    }

    fun deleteNode(nodeId: String) {
        mutateActiveNodes { it.filterNot { n -> n.id == nodeId } }
        if (uiState.selectedNodeId == nodeId) {
            uiState = uiState.copy(selectedNodeId = null)
        }
    }

    fun updateNode(nodeId: String, transform: (CanvasNode) -> CanvasNode) {
        mutateActiveNodes { list -> list.map { if (it.id == nodeId) transform(it) else it } }
    }

    fun applyLanguageToNode(nodeId: String, languageId: LanguageId) {
        val tokens = DesignLanguages.get(languageId)
        updateNode(nodeId) {
            it.copy(
                languageId = languageId,
                cornerRadiusOverrideDp = null,
                spring = it.spring.copy(
                    stiffness = tokens.defaultStiffness,
                    dampingRatio = tokens.defaultDampingRatio
                )
            )
        }
    }

    fun handlePlayTap(node: CanvasNode) {
        when (node.tapAction) {
            TapActionType.NAVIGATE_SCREEN -> {
                val target = node.targetScreenId
                if (target != null && uiState.screens.any { it.id == target }) {
                    selectScreen(target)
                }
            }
            TapActionType.TOGGLE_STATE -> {
                updateNode(node.id) { it.copy(isToggled = !it.isToggled) }
            }
            TapActionType.SPRING_BOUNCE, TapActionType.NONE -> Unit
        }
    }

    fun loadTemplate(template: StarterTemplate) {
        uiState = buildInitialState(template).copy(
            shell = uiState.shell,
            snapToGrid = uiState.snapToGrid,
            showDotGrid = uiState.showDotGrid
        )
    }

    fun exportSnapshot(): PlaygroundSnapshot = PlaygroundSnapshot(
        shell = uiState.shell,
        activeScreenId = uiState.activeScreenId,
        speedMultiplier = uiState.speedMultiplier,
        canvasWidthDp = uiState.canvasWidthDp,
        canvasHeightDp = uiState.canvasHeightDp,
        screens = uiState.screens
    )

    private fun mutateActiveNodes(transform: (List<CanvasNode>) -> List<CanvasNode>) {
        val activeId = uiState.activeScreenId
        uiState = uiState.copy(
            screens = uiState.screens.map { screen ->
                if (screen.id == activeId) screen.copy(nodes = transform(screen.nodes)) else screen
            }
        )
    }

    private fun buildInitialState(template: StarterTemplate): PlaygroundUiState {
        val screens = when (template) {
            StarterTemplate.MOBILE_CHAT -> listOf(
                PlaygroundScreenModel(
                    id = "inbox",
                    name = "Inbox",
                    screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
                    nodes = listOf(
                        CanvasNode(
                            id = "c1", type = ElementType.HEADER_BAR, title = "Messages",
                            subtitle = "3 unread · 120Hz", languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f, yDp = 16f, widthDp = 344f, heightDp = 64f, zIndex = 1,
                            enterTransition = TransitionPreset.FADE_THROUGH,
                            spring = SpringConfig(380f, 0.86f, 1f, 0)
                        ),
                        CanvasNode(
                            id = "c2", type = ElementType.PILL_CHIP, title = "All Chats",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f, yDp = 92f, widthDp = 104f, heightDp = 36f, zIndex = 2,
                            isToggled = true, tapAction = TapActionType.TOGGLE_STATE,
                            spring = SpringConfig(420f, 0.78f, 1f, 40)
                        ),
                        CanvasNode(
                            id = "c3", type = ElementType.PILL_CHIP, title = "Unread",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 128f, yDp = 92f, widthDp = 96f, heightDp = 36f, zIndex = 2,
                            tapAction = TapActionType.TOGGLE_STATE,
                            spring = SpringConfig(420f, 0.78f, 1f, 80)
                        ),
                        CanvasNode(
                            id = "c4", type = ElementType.FEATURE_CARD, title = "Alex Rivera",
                            subtitle = "Ship the freeform canvas build?",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f, yDp = 144f, widthDp = 344f, heightDp = 88f, zIndex = 3,
                            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                            tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "thread",
                            spring = SpringConfig(380f, 0.74f, 1f, 100)
                        ),
                        CanvasNode(
                            id = "c5", type = ElementType.FEATURE_CARD, title = "Design Systems",
                            subtitle = "M3E + Apple HIG tokens verified",
                            languageId = LanguageId.APPLE_HIG,
                            xDp = 16f, yDp = 244f, widthDp = 344f, heightDp = 88f, zIndex = 3,
                            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                            tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "thread",
                            spring = SpringConfig(460f, 0.82f, 1f, 150)
                        ),
                        CanvasNode(
                            id = "c6", type = ElementType.FLOATING_FAB, title = "+",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 296f, yDp = 560f, widthDp = 64f, heightDp = 64f, zIndex = 10,
                            enterTransition = TransitionPreset.ELASTIC_POP,
                            tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "thread",
                            spring = SpringConfig(360f, 0.65f, 1f, 220)
                        ),
                        CanvasNode(
                            id = "c7", type = ElementType.TAB_BAR, title = "Chats · Calls · Settings",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f, yDp = 640f, widthDp = 344f, heightDp = 64f, zIndex = 9,
                            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                            spring = SpringConfig(420f, 0.88f, 1f, 180)
                        )
                    )
                ),
                PlaygroundScreenModel(
                    id = "thread",
                    name = "Chat Thread",
                    screenTransition = ScreenTransitionType.SHARED_AXIS,
                    nodes = listOf(
                        CanvasNode(
                            id = "t1", type = ElementType.HEADER_BAR, title = "← Alex Rivera",
                            subtitle = "Tap header to return to Inbox",
                            languageId = LanguageId.APPLE_HIG,
                            xDp = 16f, yDp = 16f, widthDp = 344f, heightDp = 64f, zIndex = 1,
                            tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "inbox"
                        ),
                        CanvasNode(
                            id = "t2", type = ElementType.CHAT_BUBBLE, title = "Freeform canvas feels so much better!",
                            subtitle = "Alex · 11:18 AM",
                            languageId = LanguageId.APPLE_HIG,
                            xDp = 16f, yDp = 104f, widthDp = 264f, heightDp = 76f, zIndex = 2,
                            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                            spring = SpringConfig(460f, 0.78f, 1f, 80)
                        ),
                        CanvasNode(
                            id = "t3", type = ElementType.CHAT_BUBBLE, title = "Drag, resize, snap guides & Play mode.",
                            subtitle = "You · 11:19 AM",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 96f, yDp = 196f, widthDp = 264f, heightDp = 76f, zIndex = 3,
                            isToggled = true,
                            enterTransition = TransitionPreset.ELASTIC_POP,
                            spring = SpringConfig(400f, 0.70f, 1f, 160)
                        ),
                        CanvasNode(
                            id = "t4", type = ElementType.TOGGLE_ROW, title = "Velocity-Preserving Scroll",
                            subtitle = "Interruptible 120Hz springs",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f, yDp = 300f, widthDp = 344f, heightDp = 72f, zIndex = 4,
                            isToggled = true, tapAction = TapActionType.TOGGLE_STATE,
                            spring = SpringConfig(380f, 0.76f, 1f, 220)
                        ),
                        CanvasNode(
                            id = "t5", type = ElementType.ACTION_BUTTON, title = "Back to Inbox",
                            languageId = LanguageId.APPLE_HIG,
                            xDp = 16f, yDp = 628f, widthDp = 164f, heightDp = 52f, zIndex = 5,
                            tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "inbox"
                        ),
                        CanvasNode(
                            id = "t6", type = ElementType.ACTION_BUTTON, title = "Send Ping",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 196f, yDp = 628f, widthDp = 164f, heightDp = 52f, zIndex = 5,
                            isToggled = true, tapAction = TapActionType.SPRING_BOUNCE
                        )
                    )
                )
            )

            StarterTemplate.MUSIC_PLAYER -> listOf(
                PlaygroundScreenModel(
                    id = "player",
                    name = "Now Playing",
                    screenTransition = ScreenTransitionType.MORPH_ZOOM,
                    nodes = listOf(
                        CanvasNode(
                            id = "m1", type = ElementType.HEADER_BAR, title = "Now Playing",
                            subtitle = "Lossless Spatial Audio", languageId = LanguageId.APPLE_HIG,
                            xDp = 16f, yDp = 16f, widthDp = 344f, heightDp = 64f, zIndex = 1
                        ),
                        CanvasNode(
                            id = "m2", type = ElementType.HERO_CARD, title = "Midnight City",
                            subtitle = "M83 · Hurry Up, We're Dreaming", languageId = LanguageId.APPLE_HIG,
                            xDp = 16f, yDp = 96f, widthDp = 344f, heightDp = 220f, zIndex = 2,
                            enterTransition = TransitionPreset.MORPH_EXPAND,
                            spring = SpringConfig(340f, 0.80f, 1f, 60)
                        ),
                        CanvasNode(
                            id = "m3", type = ElementType.MEDIA_PLAYER, title = "02:14 / 04:03",
                            subtitle = "Tap play/pause spring", languageId = LanguageId.APPLE_HIG,
                            xDp = 16f, yDp = 336f, widthDp = 344f, heightDp = 80f, zIndex = 3,
                            isToggled = true, tapAction = TapActionType.TOGGLE_STATE,
                            spring = SpringConfig(440f, 0.82f, 1f, 120)
                        ),
                        CanvasNode(
                            id = "m4", type = ElementType.METRIC_TILE, title = "96 kHz",
                            subtitle = "Hi-Res ALAC", languageId = LanguageId.NOTHING_OS,
                            xDp = 16f, yDp = 432f, widthDp = 164f, heightDp = 104f, zIndex = 4,
                            spring = SpringConfig(500f, 0.86f, 1f, 180)
                        ),
                        CanvasNode(
                            id = "m5", type = ElementType.METRIC_TILE, title = "120 fps",
                            subtitle = "Fluid Lyrics", languageId = LanguageId.TEENAGE_ENG,
                            xDp = 196f, yDp = 432f, widthDp = 164f, heightDp = 104f, zIndex = 4,
                            spring = SpringConfig(720f, 0.90f, 1f, 220)
                        )
                    )
                )
            )

            StarterTemplate.FINTECH_CARD -> listOf(
                PlaygroundScreenModel(
                    id = "wallet",
                    name = "Wallet",
                    screenTransition = ScreenTransitionType.FADE_THROUGH,
                    nodes = listOf(
                        CanvasNode(
                            id = "f1", type = ElementType.HERO_CARD, title = "$24,890.50",
                            subtitle = "Total Balance · +4.2% this month",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f, yDp = 24f, widthDp = 344f, heightDp = 152f, zIndex = 1
                        ),
                        CanvasNode(
                            id = "f2", type = ElementType.METRIC_TILE, title = "$1,420",
                            subtitle = "Spent Today", languageId = LanguageId.IBM_CARBON,
                            xDp = 16f, yDp = 192f, widthDp = 164f, heightDp = 108f, zIndex = 2,
                            spring = SpringConfig(580f, 0.96f, 1f, 80)
                        ),
                        CanvasNode(
                            id = "f3", type = ElementType.METRIC_TILE, title = "4.85%",
                            subtitle = "Savings APY", languageId = LanguageId.NEOBRUTALISM,
                            xDp = 196f, yDp = 192f, widthDp = 164f, heightDp = 108f, zIndex = 2,
                            spring = SpringConfig(820f, 0.85f, 1f, 140)
                        ),
                        CanvasNode(
                            id = "f4", type = ElementType.ACTION_BUTTON, title = "Send Money",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f, yDp = 320f, widthDp = 164f, heightDp = 52f, zIndex = 3,
                            isToggled = true
                        ),
                        CanvasNode(
                            id = "f5", type = ElementType.ACTION_BUTTON, title = "Request",
                            languageId = LanguageId.APPLE_HIG,
                            xDp = 196f, yDp = 320f, widthDp = 164f, heightDp = 52f, zIndex = 3
                        ),
                        CanvasNode(
                            id = "f6", type = ElementType.MODAL_SHEET, title = "Recent Activity",
                            subtitle = "Apple Store · -$199.00", languageId = LanguageId.FLUENT,
                            xDp = 16f, yDp = 396f, widthDp = 344f, heightDp = 136f, zIndex = 4,
                            spring = SpringConfig(440f, 0.88f, 1f, 200)
                        )
                    )
                )
            )

            StarterTemplate.BLANK_CANVAS -> listOf(
                PlaygroundScreenModel(
                    id = "blank",
                    name = "Canvas 1",
                    screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
                    nodes = emptyList()
                )
            )
        }

        return PlaygroundUiState(
            shell = AppShell.M3E,
            screens = screens,
            activeScreenId = screens.first().id,
            selectedNodeId = null,
            activeTemplate = template
        )
    }
}
