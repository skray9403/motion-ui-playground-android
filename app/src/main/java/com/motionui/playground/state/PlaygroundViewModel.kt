package com.motionui.playground.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionui.playground.data.DriveKitRepository
import com.motionui.playground.data.ProjectPersistenceRepository
import com.motionui.playground.model.AnchorSlot
import com.motionui.playground.model.AxisSizing
import com.motionui.playground.model.DeviceFramePreset
import com.motionui.playground.model.LayoutMode
import com.motionui.playground.model.MotionPresetId
import com.motionui.playground.model.SpacingGuide
import com.motionui.playground.model.StudioPaletteId
import com.motionui.playground.model.StudioProjectRecord
import com.motionui.playground.model.DriveDesignKit
import com.motionui.playground.model.DriveKitTemplate
import com.motionui.playground.model.DriveUrlUtils
import kotlinx.coroutines.launch
import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.engine.CanvasSnapEngine
import com.motionui.playground.model.AlignMode
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.DesignPage
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.NodeTextAlign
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
    val pages: List<DesignPage> = emptyList(),
    val activePageId: String = "",
    val activeScreenId: String = "",
    val selectedNodeId: String? = null,
    val isPlayMode: Boolean = false,
    val isFlowBoardMode: Boolean = false,
    val speedMultiplier: Float = 1.0f,
    val replayTick: Int = 0,
    val snapToGrid: Boolean = true,
    val showDotGrid: Boolean = true,
    val canvasWidthDp: Float = 376f,
    val canvasHeightDp: Float = 720f,
    val activeGuides: List<SnapGuide> = emptyList(),
    val draggingNodeId: String? = null,
    val activeTemplate: StarterTemplate = StarterTemplate.MOBILE_CHAT,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val syncedDriveKits: List<DriveDesignKit> = emptyList(),
    val disabledDriveKitIds: Set<String> = emptySet(),
    val driveManifestUrl: String = DriveKitRepository.DEFAULT_DRIVE_MANIFEST_URL,
    val isSyncingDriveKits: Boolean = false,
    val driveSyncStatus: String = "",
    val projectName: String = "Pulse Fintech Flow",
    val projects: List<StudioProjectRecord> = emptyList(),
    val activeProjectId: String = "proj_default",
    val paletteId: StudioPaletteId = StudioPaletteId.IRIS,
    val isDarkMode: Boolean = true,
    val activeSpacingGuides: List<SpacingGuide> = emptyList(),
    val statusToast: String = "",
    val optionalGeminiApiKey: String = ""
) {
    val activePage: DesignPage
        get() = pages.firstOrNull { it.id == activePageId } ?: pages.first()

    val activeScreen: PlaygroundScreenModel
        get() = activePage.screens.firstOrNull { it.id == activeScreenId } ?: activePage.screens.first()

    val selectedNode: CanvasNode?
        get() = activeScreen.nodes.firstOrNull { it.id == selectedNodeId }

    val allScreensInActivePage: List<PlaygroundScreenModel>
        get() = activePage.screens
}

class PlaygroundViewModel : ViewModel() {
    var uiState by mutableStateOf(buildInitialState(StarterTemplate.MOBILE_CHAT))
        private set

    private val undoStack = ArrayDeque<List<DesignPage>>()
    private val redoStack = ArrayDeque<List<DesignPage>>()
    private var dragSnapshotTaken = false

    private fun uid(): String = UUID.randomUUID().toString().take(8)

    private fun pushHistory() {
        undoStack.addLast(uiState.pages)
        if (undoStack.size > 40) undoStack.removeFirst()
        redoStack.clear()
        syncHistoryFlags()
    }

    private fun syncHistoryFlags() {
        uiState = uiState.copy(
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty()
        )
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.addLast(uiState.pages)
        val previous = undoStack.removeLast()
        val safePage = previous.firstOrNull { it.id == uiState.activePageId } ?: previous.first()
        val safeScreen = safePage.screens.firstOrNull { it.id == uiState.activeScreenId } ?: safePage.screens.first()
        uiState = uiState.copy(
            pages = previous,
            activePageId = safePage.id,
            activeScreenId = safeScreen.id,
            selectedNodeId = safeScreen.nodes.firstOrNull { it.id == uiState.selectedNodeId }?.id,
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty()
        )
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.addLast(uiState.pages)
        val next = redoStack.removeLast()
        val safePage = next.firstOrNull { it.id == uiState.activePageId } ?: next.first()
        val safeScreen = safePage.screens.firstOrNull { it.id == uiState.activeScreenId } ?: safePage.screens.first()
        uiState = uiState.copy(
            pages = next,
            activePageId = safePage.id,
            activeScreenId = safeScreen.id,
            selectedNodeId = safeScreen.nodes.firstOrNull { it.id == uiState.selectedNodeId }?.id,
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty()
        )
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

    fun toggleFlowBoardMode() {
        uiState = uiState.copy(
            isFlowBoardMode = !uiState.isFlowBoardMode,
            isPlayMode = false,
            selectedNodeId = null,
            activeGuides = emptyList(),
            draggingNodeId = null
        )
    }

    fun setPlayMode(enabled: Boolean) {
        uiState = uiState.copy(
            isPlayMode = enabled,
            isFlowBoardMode = if (enabled) false else uiState.isFlowBoardMode,
            selectedNodeId = if (enabled) null else uiState.selectedNodeId,
            activeGuides = emptyList(),
            draggingNodeId = null,
            replayTick = uiState.replayTick + 1
        )
    }

    fun triggerReplay() {
        uiState = uiState.copy(replayTick = uiState.replayTick + 1)
    }

    // ---- Pages ----

    fun selectPage(pageId: String) {
        val page = uiState.pages.firstOrNull { it.id == pageId } ?: return
        uiState = uiState.copy(
            activePageId = page.id,
            activeScreenId = page.screens.first().id,
            selectedNodeId = null,
            activeGuides = emptyList(),
            replayTick = uiState.replayTick + 1
        )
    }

    fun addPage(name: String) {
        pushHistory()
        val pageId = "pg_${uid()}"
        val screenId = "scr_${uid()}"
        val newPage = DesignPage(
            id = pageId,
            name = name.ifBlank { "Page ${uiState.pages.size + 1}" },
            screens = listOf(
                PlaygroundScreenModel(
                    id = screenId,
                    name = "Artboard 1",
                    screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
                    nodes = listOf(
                        CanvasNode(
                            id = "n_${uid()}",
                            type = ElementType.HEADER_BAR,
                            layerName = "Header",
                            title = name.ifBlank { "New Page" },
                            subtitle = "Material 3 Expressive",
                            xDp = 16f,
                            yDp = 16f,
                            widthDp = 344f,
                            heightDp = 64f,
                            zIndex = 1
                        )
                    )
                )
            )
        )
        uiState = uiState.copy(
            pages = uiState.pages + newPage,
            activePageId = pageId,
            activeScreenId = screenId,
            selectedNodeId = null,
            isFlowBoardMode = false,
            replayTick = uiState.replayTick + 1
        )
    }

    fun deletePage(pageId: String) {
        if (uiState.pages.size <= 1) return
        pushHistory()
        val remaining = uiState.pages.filterNot { it.id == pageId }
        val nextPage = if (uiState.activePageId == pageId) remaining.first() else uiState.activePage
        uiState = uiState.copy(
            pages = remaining,
            activePageId = nextPage.id,
            activeScreenId = nextPage.screens.first().id,
            selectedNodeId = null
        )
    }

    // ---- Artboards (Screens) ----

    fun selectScreen(screenId: String, exitFlowBoard: Boolean = false) {
        val pageContaining = uiState.pages.firstOrNull { p -> p.screens.any { it.id == screenId } } ?: return
        uiState = uiState.copy(
            activePageId = pageContaining.id,
            activeScreenId = screenId,
            selectedNodeId = null,
            isFlowBoardMode = if (exitFlowBoard) false else uiState.isFlowBoardMode,
            activeGuides = emptyList(),
            replayTick = uiState.replayTick + 1
        )
    }

    fun addScreen(name: String) {
        pushHistory()
        val id = "scr_${uid()}"
        val newScreen = PlaygroundScreenModel(
            id = id,
            name = name.ifBlank { "Artboard ${uiState.activePage.screens.size + 1}" },
            screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
            nodes = listOf(
                CanvasNode(
                    id = "n_${uid()}",
                    type = ElementType.HEADER_BAR,
                    layerName = "Top Bar",
                    title = name.ifBlank { "New Artboard" },
                    subtitle = "Tap to return",
                    xDp = 16f,
                    yDp = 16f,
                    widthDp = 344f,
                    heightDp = 64f,
                    zIndex = 1,
                    tapAction = TapActionType.NAVIGATE_SCREEN,
                    targetScreenId = uiState.activePage.screens.firstOrNull()?.id
                )
            )
        )
        mutateActivePage { it.copy(screens = it.screens + newScreen) }
        uiState = uiState.copy(
            activeScreenId = id,
            selectedNodeId = newScreen.nodes.first().id,
            isFlowBoardMode = false,
            replayTick = uiState.replayTick + 1
        )
    }

    fun deleteScreen(screenId: String) {
        if (uiState.activePage.screens.size <= 1) return
        pushHistory()
        val remaining = uiState.activePage.screens.filterNot { it.id == screenId }
        mutateActivePage { it.copy(screens = remaining) }
        if (uiState.activeScreenId == screenId) {
            uiState = uiState.copy(activeScreenId = remaining.first().id, selectedNodeId = null)
        }
    }

    fun updateScreenTransition(screenId: String, transition: ScreenTransitionType) {
        pushHistory()
        mutateActivePage { page ->
            page.copy(
                screens = page.screens.map {
                    if (it.id == screenId) it.copy(screenTransition = transition) else it
                }
            )
        }
    }

    // ---- Layers / Nodes ----

    fun selectNode(nodeId: String?) {
        uiState = uiState.copy(selectedNodeId = nodeId)
    }

    fun addNode(type: ElementType) {
        pushHistory()
        val currentNodes = uiState.activeScreen.nodes
        val nextZ = (currentNodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val tokens = DesignLanguages.get(LanguageId.MATERIAL_3E)
        val staggerOffset = (currentNodes.size % 5) * 16f
        val startX = ((uiState.canvasWidthDp - type.defaultW) / 2f).coerceAtLeast(16f)
        val startY = (128f + staggerOffset).coerceAtMost((uiState.canvasHeightDp - type.defaultH - 16f).coerceAtLeast(16f))

        val node = CanvasNode(
            id = "n_${uid()}",
            type = type,
            layerName = "${type.label} ${currentNodes.size + 1}",
            title = when (type) {
                ElementType.FRAME_CONTAINER -> "Section Frame"
                ElementType.RECTANGLE -> ""
                ElementType.TEXT_BLOCK -> "Expressive Headline"
                ElementType.AVATAR_CIRCLE -> "SK"
                ElementType.IMAGE_FRAME -> "Cover Media"
                ElementType.DIVIDER_LINE -> ""
                ElementType.HEADER_BAR -> "Studio Header"
                ElementType.TAB_BAR -> "Home · Explore · Profile"
                ElementType.HERO_CARD -> "Featured Motion"
                ElementType.FEATURE_CARD -> "Interactive Card"
                ElementType.METRIC_TILE -> "120 Hz"
                ElementType.MODAL_SHEET -> "Quick Actions"
                ElementType.ACTION_BUTTON -> "Continue"
                ElementType.FLOATING_FAB -> "+"
                ElementType.TOGGLE_ROW -> "Haptic Springs"
                ElementType.INPUT_FIELD -> "Search components..."
                ElementType.PILL_CHIP -> "Expressive"
                ElementType.ICON_BADGE -> "★"
                ElementType.CHAT_BUBBLE -> "Smooth 120Hz spring!"
                ElementType.MEDIA_PLAYER -> "Midnight City"
                ElementType.SHIMMER_SKELETON -> "Loading Skeleton"
                ElementType.FROSTED_GLASS_CARD -> "Frosted Surface"
                ElementType.SONNER_TOAST -> "Saved to Cloud"
                ElementType.ELASTIC_SCRUBBER -> "Playback Scrubber"
                ElementType.CHART_CARD -> "Frame Metrics"
                ElementType.SWIPE_ROW -> "Swipe Action Row"
                ElementType.FLOATING_TAB_BAR -> "Home · Explore · Library"
            },
            subtitle = when (type) {
                ElementType.FRAME_CONTAINER -> "Auto-grouped surface"
                ElementType.IMAGE_FRAME -> "16:9 Placeholder"
                ElementType.HEADER_BAR -> "Tap to navigate"
                ElementType.HERO_CARD -> "Drag, resize & style freely"
                ElementType.FEATURE_CARD -> "Tap to inspect or animate"
                ElementType.METRIC_TILE -> "Frame budget"
                ElementType.MODAL_SHEET -> "Swipe or tap to dismiss"
                ElementType.TOGGLE_ROW -> "Interruptible physics"
                ElementType.CHAT_BUBBLE -> "11:24 AM · Read"
                ElementType.MEDIA_PLAYER -> "M83 · Hurry Up"
                else -> ""
            },
            languageId = LanguageId.MATERIAL_3E,
            xDp = startX,
            yDp = startY,
            widthDp = type.defaultW,
            heightDp = type.defaultH,
            zIndex = nextZ,
            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
            spring = SpringConfig(
                stiffness = tokens.defaultStiffness,
                dampingRatio = tokens.defaultDampingRatio,
                delayMs = (currentNodes.size * 40).coerceAtMost(320)
            )
        )
        mutateActiveNodes { it + node }
        uiState = uiState.copy(selectedNodeId = node.id)
    }

    fun moveNode(nodeId: String, deltaXdp: Float, deltaYdp: Float) {
        val nodes = uiState.activeScreen.nodes
        val target = nodes.firstOrNull { it.id == nodeId } ?: return
        if (target.isLocked) return
        if (!dragSnapshotTaken) {
            pushHistory()
            dragSnapshotTaken = true
        }
        val siblings = nodes.filter { it.id != nodeId && it.isVisible }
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
        uiState = uiState.copy(activeGuides = snap.guides, activeSpacingGuides = snap.spacingGuides, draggingNodeId = nodeId)
    }

    fun finishDrag() {
        dragSnapshotTaken = false
        uiState = uiState.copy(activeGuides = emptyList(), activeSpacingGuides = emptyList(), draggingNodeId = null)
        autoSaveIfReady()
    }

    fun resizeNode(nodeId: String, deltaWdp: Float, deltaHdp: Float) {
        val target = uiState.activeScreen.nodes.firstOrNull { it.id == nodeId } ?: return
        if (target.isLocked) return
        if (!dragSnapshotTaken) {
            pushHistory()
            dragSnapshotTaken = true
        }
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

    fun alignNode(nodeId: String, mode: AlignMode) {
        val target = uiState.activeScreen.nodes.firstOrNull { it.id == nodeId } ?: return
        if (target.isLocked) return
        pushHistory()
        val cw = uiState.canvasWidthDp
        val ch = uiState.canvasHeightDp
        val pad = 16f
        mutateActiveNodes { list ->
            list.map { node ->
                if (node.id != nodeId) node else when (mode) {
                    AlignMode.LEFT -> node.copy(xDp = pad)
                    AlignMode.CENTER_H -> node.copy(xDp = ((cw - node.widthDp) / 2f).coerceAtLeast(0f))
                    AlignMode.RIGHT -> node.copy(xDp = (cw - node.widthDp - pad).coerceAtLeast(0f))
                    AlignMode.TOP -> node.copy(yDp = pad)
                    AlignMode.CENTER_V -> node.copy(yDp = ((ch - node.heightDp) / 2f).coerceAtLeast(0f))
                    AlignMode.BOTTOM -> node.copy(yDp = (ch - node.heightDp - pad).coerceAtLeast(0f))
                    AlignMode.FILL_W -> node.copy(xDp = pad, widthDp = (cw - pad * 2f).coerceAtLeast(CanvasSnapEngine.MIN_NODE_WIDTH_DP))
                }
            }
        }
    }

    fun toggleVisibility(nodeId: String) {
        pushHistory()
        mutateActiveNodes { list ->
            list.map { if (it.id == nodeId) it.copy(isVisible = !it.isVisible) else it }
        }
    }

    fun toggleLock(nodeId: String) {
        pushHistory()
        mutateActiveNodes { list ->
            list.map { if (it.id == nodeId) it.copy(isLocked = !it.isLocked) else it }
        }
    }

    fun moveLayerZ(nodeId: String, forward: Boolean) {
        val sorted = uiState.activeScreen.nodes.sortedBy { it.zIndex }.toMutableList()
        val idx = sorted.indexOfFirst { it.id == nodeId }
        if (idx == -1) return
        val targetIdx = if (forward) (idx + 1).coerceAtMost(sorted.lastIndex) else (idx - 1).coerceAtLeast(0)
        if (targetIdx == idx) return
        pushHistory()
        val item = sorted.removeAt(idx)
        sorted.add(targetIdx, item)
        val reindexed = sorted.mapIndexed { i, n -> n.copy(zIndex = i + 1) }
        mutateActiveNodes { reindexed }
    }

    fun bringToFront(nodeId: String) {
        pushHistory()
        val maxZ = uiState.activeScreen.nodes.maxOfOrNull { it.zIndex } ?: 0
        mutateActiveNodes { list ->
            list.map { if (it.id == nodeId) it.copy(zIndex = maxZ + 1) else it }
        }
    }

    fun duplicateNode(nodeId: String) {
        val target = uiState.activeScreen.nodes.firstOrNull { it.id == nodeId } ?: return
        pushHistory()
        val maxZ = uiState.activeScreen.nodes.maxOfOrNull { it.zIndex } ?: 0
        val copy = target.copy(
            id = "n_${uid()}",
            layerName = "${target.layerName} Copy",
            xDp = (target.xDp + 16f).coerceAtMost((uiState.canvasWidthDp - target.widthDp).coerceAtLeast(0f)),
            yDp = (target.yDp + 24f).coerceAtMost((uiState.canvasHeightDp - target.heightDp).coerceAtLeast(0f)),
            zIndex = maxZ + 1,
            isLocked = false
        )
        mutateActiveNodes { it + copy }
        uiState = uiState.copy(selectedNodeId = copy.id)
    }

    fun deleteNode(nodeId: String) {
        pushHistory()
        mutateActiveNodes { it.filterNot { n -> n.id == nodeId } }
        if (uiState.selectedNodeId == nodeId) {
            uiState = uiState.copy(selectedNodeId = null)
        }
    }

    fun updateNode(nodeId: String, recordHistory: Boolean = false, transform: (CanvasNode) -> CanvasNode) {
        if (recordHistory) pushHistory()
        mutateActiveNodes { list -> list.map { if (it.id == nodeId) transform(it) else it } }
    }

    fun applyLanguageToNode(nodeId: String, languageId: LanguageId) {
        val tokens = DesignLanguages.get(languageId)
        updateNode(nodeId, recordHistory = true) {
            it.copy(
                languageId = languageId,
                fillHex = null,
                strokeHex = null,
                strokeWidthDp = tokens.borderWidthDp,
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
                if (target != null) selectScreen(target)
            }
            TapActionType.TOGGLE_STATE -> {
                updateNode(node.id) { it.copy(isToggled = !it.isToggled) }
            }
            TapActionType.SPRING_BOUNCE, TapActionType.NONE -> Unit
        }
    }

    fun loadTemplate(template: StarterTemplate) {
        undoStack.clear()
        redoStack.clear()
        uiState = buildInitialState(template).copy(
            snapToGrid = uiState.snapToGrid,
            showDotGrid = uiState.showDotGrid
        )
    }


    // --- Google Drive Live Kit Sync ---

    private var driveCacheLoaded = false

    fun initDriveKits(context: Context) {
        if (driveCacheLoaded) return
        driveCacheLoaded = true
        val cached = DriveKitRepository.loadCachedKits(context)
        if (cached.isNotEmpty()) {
            uiState = uiState.copy(
                syncedDriveKits = cached,
                driveSyncStatus = "Loaded ${cached.size} cached Drive kit(s)."
            )
        }
    }

    fun updateDriveManifestUrl(url: String) {
        uiState = uiState.copy(driveManifestUrl = url)
    }

    fun syncDriveKits(context: Context) {
        if (uiState.isSyncingDriveKits) return
        uiState = uiState.copy(isSyncingDriveKits = true, driveSyncStatus = "Syncing from Google Drive...")
        viewModelScope.launch {
            val report = DriveKitRepository.syncFromManifest(
                context = context,
                manifestUrl = uiState.driveManifestUrl
            )
            uiState = uiState.copy(
                syncedDriveKits = report.kits,
                isSyncingDriveKits = false,
                driveSyncStatus = report.statusMessage
            )
        }
    }

    fun importDriveKitUrl(context: Context, urlOrId: String) {
        if (uiState.isSyncingDriveKits) return
        uiState = uiState.copy(isSyncingDriveKits = true, driveSyncStatus = "Importing kit from Drive link...")
        viewModelScope.launch {
            val result = DriveKitRepository.importSingleKitUrl(context, urlOrId)
            result.onSuccess { kit ->
                val updated = DriveKitRepository.loadCachedKits(context)
                uiState = uiState.copy(
                    syncedDriveKits = updated,
                    isSyncingDriveKits = false,
                    driveSyncStatus = "Added '${kit.name}' from Drive."
                )
            }.onFailure { err ->
                uiState = uiState.copy(
                    isSyncingDriveKits = false,
                    driveSyncStatus = "Import failed: ${err.message ?: "unknown error"}"
                )
            }
        }
    }

    fun toggleDriveKitEnabled(kitId: String) {
        val next = uiState.disabledDriveKitIds.toMutableSet()
        if (kitId in next) next.remove(kitId) else next.add(kitId)
        uiState = uiState.copy(disabledDriveKitIds = next)
    }

    fun deleteDriveKit(context: Context, kitId: String) {
        val remaining = DriveKitRepository.deleteCachedKit(context, kitId)
        uiState = uiState.copy(
            syncedDriveKits = remaining,
            disabledDriveKitIds = uiState.disabledDriveKitIds - kitId,
            driveSyncStatus = "Removed kit from device cache."
        )
    }

    fun addNodeFromDriveTemplate(kit: DriveDesignKit, template: DriveKitTemplate) {
        pushHistory()
        val screen = uiState.activeScreen
        val type = DriveUrlUtils.resolveElementType(template.type)
        val topZ = (screen.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        val count = screen.nodes.size
        val startX = ((uiState.canvasWidthDp - template.wDp) / 2f).coerceAtLeast(12f)
        val startY = (76f + (count % 5) * 44f).coerceAtMost((uiState.canvasHeightDp - template.hDp - 16f).coerceAtLeast(24f))
        val newNode = CanvasNode(
            id = "node_${uid()}",
            type = type,
            layerName = template.name,
            title = template.title,
            subtitle = template.subtitle,
            languageId = LanguageId.MATERIAL_3E,
            xDp = startX,
            yDp = startY,
            widthDp = template.wDp.coerceIn(48f, uiState.canvasWidthDp - 16f),
            heightDp = template.hDp.coerceIn(36f, uiState.canvasHeightDp - 32f),
            zIndex = topZ,
            cornerRadiusOverrideDp = template.cornerRadiusDp.toFloat(),
            fillHex = template.fillHex.ifBlank { kit.theme.cardHex },
            strokeHex = template.strokeHex.ifBlank { kit.theme.borderHex },
            strokeWidthDp = template.strokeWidthDp,
            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
            spring = SpringConfig(
                stiffness = kit.theme.defaultStiffness,
                dampingRatio = kit.theme.defaultDampingRatio,
                mass = 1f,
                delayMs = (count % 4) * 35
            )
        )
        mutateActiveNodes { nodes -> nodes + newNode }
        uiState = uiState.copy(selectedNodeId = newNode.id)
    }

    fun applyDriveKitThemeToActiveArtboard(kit: DriveDesignKit) {
        pushHistory()
        mutateActiveNodes { nodes ->
            nodes.map { node ->
                node.copy(
                    fillHex = kit.theme.cardHex,
                    strokeHex = kit.theme.borderHex,
                    strokeWidthDp = kit.theme.borderWidthDp,
                    cornerRadiusOverrideDp = kit.theme.cornerRadiusDp.toFloat(),
                    spring = node.spring.copy(
                        stiffness = kit.theme.defaultStiffness,
                        dampingRatio = kit.theme.defaultDampingRatio
                    )
                )
            }
        }
        uiState = uiState.copy(
            driveSyncStatus = "Applied '${kit.name}' tokens to ${uiState.activeScreen.name}.",
            replayTick = uiState.replayTick + 1
        )
    }

    private var appContextRef: Context? = null

    private fun autoSaveIfReady() {
        val ctx = appContextRef ?: return
        val currentRecord = StudioProjectRecord(
            id = uiState.activeProjectId,
            name = uiState.projectName,
            updatedAt = "Just now",
            pages = uiState.pages,
            activePageId = uiState.activePageId,
            activeScreenId = uiState.activeScreenId
        )
        val updatedList = if (uiState.projects.any { it.id == currentRecord.id }) {
            uiState.projects.map { if (it.id == currentRecord.id) currentRecord else it }
        } else {
            listOf(currentRecord) + uiState.projects
        }
        uiState = uiState.copy(projects = updatedList)
        ProjectPersistenceRepository.saveProjects(ctx, updatedList)
    }

    fun initStudioStorage(context: Context) {
        if (appContextRef == null) {
            appContextRef = context.applicationContext
            val saved = ProjectPersistenceRepository.loadProjects(context)
            val savedKey = ProjectPersistenceRepository.loadOptionalGeminiApiKey(context)
            if (saved.isNotEmpty()) {
                val first = saved.first()
                val firstPage = first.pages.firstOrNull()
                val firstScreen = firstPage?.screens?.firstOrNull()
                if (firstPage != null && firstScreen != null) {
                    val frame = firstScreen.deviceFrame
                    uiState = uiState.copy(
                        projects = saved,
                        activeProjectId = first.id,
                        projectName = first.name,
                        pages = first.pages,
                        activePageId = first.activePageId.ifBlank { firstPage.id },
                        activeScreenId = first.activeScreenId.ifBlank { firstScreen.id },
                        canvasWidthDp = frame.widthDp,
                        canvasHeightDp = frame.heightDp,
                        optionalGeminiApiKey = savedKey
                    )
                } else {
                    uiState = uiState.copy(projects = saved, optionalGeminiApiKey = savedKey)
                }
            } else {
                val starterA = buildInitialState(StarterTemplate.MOBILE_CHAT)
                val starterB = buildInitialState(StarterTemplate.MUSIC_PLAYER)
                val initialProjects = listOf(
                    StudioProjectRecord(
                        id = "proj_pulse",
                        name = "Pulse Fintech Flow",
                        updatedAt = "Just now",
                        pages = starterA.pages,
                        activePageId = starterA.activePageId,
                        activeScreenId = starterA.activeScreenId
                    ),
                    StudioProjectRecord(
                        id = "proj_nova",
                        name = "Nova Audio Player",
                        updatedAt = "2h ago",
                        pages = starterB.pages,
                        activePageId = starterB.activePageId,
                        activeScreenId = starterB.activeScreenId
                    )
                )
                uiState = uiState.copy(
                    projects = initialProjects,
                    activeProjectId = "proj_pulse",
                    projectName = "Pulse Fintech Flow",
                    optionalGeminiApiKey = savedKey
                )
                ProjectPersistenceRepository.saveProjects(context, initialProjects)
            }
        }
        initDriveKits(context)
    }

    fun clearStatusToast() {
        uiState = uiState.copy(statusToast = "")
    }

    fun cyclePalette() {
        val entries = StudioPaletteId.entries
        val next = entries[(entries.indexOf(uiState.paletteId) + 1) % entries.size]
        uiState = uiState.copy(paletteId = next, statusToast = "Palette: ${next.displayName}")
    }

    fun toggleDarkMode() {
        val next = !uiState.isDarkMode
        uiState = uiState.copy(isDarkMode = next, statusToast = if (next) "Dark mode" else "Light mode")
    }

    fun openProject(projectId: String) {
        val rec = uiState.projects.firstOrNull { it.id == projectId } ?: return
        val page = rec.pages.firstOrNull { it.id == rec.activePageId } ?: rec.pages.firstOrNull() ?: return
        val screen = page.screens.firstOrNull { it.id == rec.activeScreenId } ?: page.screens.firstOrNull() ?: return
        undoStack.clear()
        redoStack.clear()
        uiState = uiState.copy(
            activeProjectId = rec.id,
            projectName = rec.name,
            pages = rec.pages,
            activePageId = page.id,
            activeScreenId = screen.id,
            selectedNodeId = null,
            canvasWidthDp = screen.deviceFrame.widthDp,
            canvasHeightDp = screen.deviceFrame.heightDp,
            canUndo = false,
            canRedo = false
        )
    }

    fun createNewProject(name: String = "Untitled Design", template: StarterTemplate = StarterTemplate.BLANK_CANVAS): String {
        val built = buildInitialState(template)
        val newId = "proj_${uid()}"
        val rec = StudioProjectRecord(
            id = newId,
            name = name,
            updatedAt = "Just now",
            pages = built.pages,
            activePageId = built.activePageId,
            activeScreenId = built.activeScreenId
        )
        uiState = uiState.copy(
            projects = listOf(rec) + uiState.projects,
            activeProjectId = newId,
            projectName = name,
            pages = built.pages,
            activePageId = built.activePageId,
            activeScreenId = built.activeScreenId,
            selectedNodeId = null,
            canvasWidthDp = built.canvasWidthDp,
            canvasHeightDp = built.canvasHeightDp,
            statusToast = "Created $name"
        )
        autoSaveIfReady()
        return newId
    }

    fun renameActiveProject(newName: String) {
        uiState = uiState.copy(projectName = newName)
        autoSaveIfReady()
    }

    fun setActiveDeviceFrame(frame: DeviceFramePreset) {
        pushHistory()
        mutateActiveScreen { screen ->
            val updatedNodes = screen.nodes.map { node ->
                if (node.anchorSlot != AnchorSlot.NONE) {
                    val rect = CanvasSnapEngine.resolveAnchorRect(
                        slot = node.anchorSlot,
                        canvasW = frame.widthDp,
                        canvasH = frame.heightDp,
                        nodeW = node.widthDp,
                        nodeH = node.heightDp,
                        existingNodes = screen.nodes.filter { it.id != node.id },
                        isDesktopOrTablet = frame.isDesktopOrTablet
                    )
                    node.copy(xDp = rect.xDp, yDp = rect.yDp, widthDp = rect.widthDp, heightDp = rect.heightDp)
                } else node
            }
            screen.copy(deviceFrame = frame, nodes = updatedNodes)
        }
        uiState = uiState.copy(
            canvasWidthDp = frame.widthDp,
            canvasHeightDp = frame.heightDp,
            statusToast = "${frame.label} (${frame.widthDp.toInt()}×${frame.heightDp.toInt()}dp)"
        )
        autoSaveIfReady()
    }

    fun setActiveLayoutMode(mode: LayoutMode) {
        pushHistory()
        mutateActiveScreen { it.copy(layoutMode = mode) }
        uiState = uiState.copy(statusToast = "Layout: ${mode.label}")
        autoSaveIfReady()
    }

    fun addAnchoredNode(slot: AnchorSlot) {
        pushHistory()
        val screen = uiState.activeScreen
        val type = when (slot) {
            AnchorSlot.TOP_BAR -> ElementType.HEADER_BAR
            AnchorSlot.BOTTOM_NAV -> ElementType.TAB_BAR
            AnchorSlot.BOTTOM_RIGHT_FAB -> ElementType.FLOATING_FAB
            AnchorSlot.LEFT_RAIL -> ElementType.TAB_BAR
            AnchorSlot.FLOATING_BOTTOM -> ElementType.FLOATING_TAB_BAR
            AnchorSlot.NONE -> ElementType.FEATURE_CARD
        }
        val title = when (slot) {
            AnchorSlot.TOP_BAR -> screen.name
            AnchorSlot.BOTTOM_NAV -> "Home · Search · Library"
            AnchorSlot.BOTTOM_RIGHT_FAB -> "+"
            AnchorSlot.LEFT_RAIL -> "Nav Rail"
            AnchorSlot.FLOATING_BOTTOM -> "Design · Motion · Preview"
            AnchorSlot.NONE -> type.label
        }
        val rect = CanvasSnapEngine.resolveAnchorRect(
            slot = slot,
            canvasW = uiState.canvasWidthDp,
            canvasH = uiState.canvasHeightDp,
            nodeW = type.defaultW,
            nodeH = type.defaultH,
            existingNodes = screen.nodes,
            isDesktopOrTablet = screen.deviceFrame.isDesktopOrTablet
        )
        val node = CanvasNode(
            id = "n_${uid()}",
            type = type,
            layerName = "${slot.shortLabel} (${type.code})",
            title = title,
            subtitle = if (slot == AnchorSlot.TOP_BAR) "Anchored Top Bar" else "",
            xDp = rect.xDp,
            yDp = rect.yDp,
            widthDp = rect.widthDp,
            heightDp = rect.heightDp,
            widthSizing = if (slot == AnchorSlot.TOP_BAR || slot == AnchorSlot.BOTTOM_NAV) AxisSizing.FILL else AxisSizing.FIXED,
            anchorSlot = slot,
            zIndex = (screen.nodes.maxOfOrNull { it.zIndex } ?: 0) + 1
        )
        mutateActiveNodes { it + node }
        uiState = uiState.copy(selectedNodeId = node.id, statusToast = "Anchored ${slot.shortLabel}")
        autoSaveIfReady()
    }

    fun setNodeAnchorSlot(nodeId: String, slot: AnchorSlot) {
        val screen = uiState.activeScreen
        val target = screen.nodes.firstOrNull { it.id == nodeId } ?: return
        pushHistory()
        val rect = CanvasSnapEngine.resolveAnchorRect(
            slot = slot,
            canvasW = uiState.canvasWidthDp,
            canvasH = uiState.canvasHeightDp,
            nodeW = target.widthDp,
            nodeH = target.heightDp,
            existingNodes = screen.nodes.filter { it.id != nodeId },
            isDesktopOrTablet = screen.deviceFrame.isDesktopOrTablet
        )
        mutateActiveNodes { list ->
            list.map {
                if (it.id == nodeId) it.copy(
                    anchorSlot = slot,
                    xDp = rect.xDp,
                    yDp = rect.yDp,
                    widthDp = rect.widthDp,
                    heightDp = rect.heightDp
                ) else it
            }
        }
        autoSaveIfReady()
    }

    fun nudgeSelectedNode(dxDp: Float, dyDp: Float) {
        val id = uiState.selectedNodeId ?: return
        moveNode(id, dxDp, dyDp)
        finishDrag()
    }

    fun applyMotionPresetToSelected(preset: MotionPresetId, stiffness: Float, damping: Float) {
        val id = uiState.selectedNodeId ?: return
        updateNode(id, recordHistory = true) {
            it.copy(
                motionPresetId = preset,
                enterTransition = preset.transitionPreset,
                spring = it.spring.copy(stiffness = stiffness, dampingRatio = damping)
            )
        }
        uiState = uiState.copy(statusToast = "Applied [${preset.code}] ${preset.label}")
        autoSaveIfReady()
    }

    fun importMockupFromJson(rawJson: String): Boolean {
        val parsed = ProjectPersistenceRepository.parseMockupJson(rawJson)
        return parsed.fold(
            onSuccess = { snap ->
                val newId = "proj_${uid()}"
                val firstPage = snap.pages.firstOrNull { it.id == snap.activePageId } ?: snap.pages.firstOrNull() ?: return false
                val firstScreen = firstPage.screens.firstOrNull { it.id == snap.activeScreenId } ?: firstPage.screens.firstOrNull() ?: return false
                val rec = StudioProjectRecord(
                    id = newId,
                    name = snap.projectName.ifBlank { "Imported Mockup" },
                    updatedAt = "Just now",
                    pages = snap.pages,
                    activePageId = firstPage.id,
                    activeScreenId = firstScreen.id
                )
                uiState = uiState.copy(
                    projects = listOf(rec) + uiState.projects,
                    activeProjectId = newId,
                    projectName = rec.name,
                    paletteId = snap.paletteId,
                    isDarkMode = snap.isDarkMode,
                    pages = snap.pages,
                    activePageId = firstPage.id,
                    activeScreenId = firstScreen.id,
                    selectedNodeId = null,
                    canvasWidthDp = snap.canvasWidthDp,
                    canvasHeightDp = snap.canvasHeightDp,
                    statusToast = "Imported ${rec.name} (${snap.pages.sumOf { it.screens.size }} screens)"
                )
                autoSaveIfReady()
                true
            },
            onFailure = { err ->
                uiState = uiState.copy(statusToast = "Mockup import failed: ${err.message?.take(60) ?: "Invalid JSON"}")
                false
            }
        )
    }

    fun importMockupFromDriveUrl(urlOrId: String) {
        if (urlOrId.isBlank()) return
        uiState = uiState.copy(statusToast = "Fetching mockup from Google Drive...")
        viewModelScope.launch {
            val res = ProjectPersistenceRepository.fetchMockupFromDriveUrl(urlOrId)
            res.fold(
                onSuccess = { snap ->
                    importMockupFromJson(com.motionui.playground.engine.ExportGenerator.toJson(snap))
                },
                onFailure = { err ->
                    uiState = uiState.copy(statusToast = "Drive mockup fetch failed: ${err.message?.take(55) ?: "Check sharing"}")
                }
            )
        }
    }

    fun saveOptionalGeminiApiKey(context: Context, key: String) {
        ProjectPersistenceRepository.saveOptionalGeminiApiKey(context, key)
        uiState = uiState.copy(
            optionalGeminiApiKey = key.trim(),
            statusToast = if (key.isBlank()) "Gemini API key cleared" else "Gemini API key saved locally"
        )
    }

    private fun mutateActiveScreen(transform: (PlaygroundScreenModel) -> PlaygroundScreenModel) {
        val updatedPages = uiState.pages.map { page ->
            if (page.id != uiState.activePageId) page
            else page.copy(
                screens = page.screens.map { scr ->
                    if (scr.id != uiState.activeScreenId) scr else transform(scr)
                }
            )
        }
        uiState = uiState.copy(pages = updatedPages)
    }

    fun exportSnapshot(): PlaygroundSnapshot = PlaygroundSnapshot(
        projectName = uiState.projectName,
        paletteId = uiState.paletteId,
        isDarkMode = uiState.isDarkMode,
        activePageId = uiState.activePageId,
        activeScreenId = uiState.activeScreenId,
        speedMultiplier = uiState.speedMultiplier,
        canvasWidthDp = uiState.canvasWidthDp,
        canvasHeightDp = uiState.canvasHeightDp,
        pages = uiState.pages
    )

    private fun mutateActivePage(transform: (DesignPage) -> DesignPage) {
        val pid = uiState.activePageId
        uiState = uiState.copy(
            pages = uiState.pages.map { if (it.id == pid) transform(it) else it }
        )
    }

    private fun mutateActiveNodes(transform: (List<CanvasNode>) -> List<CanvasNode>) {
        val sid = uiState.activeScreenId
        mutateActivePage { page ->
            page.copy(
                screens = page.screens.map { scr ->
                    if (scr.id == sid) scr.copy(nodes = transform(scr.nodes)) else scr
                }
            )
        }
    }

    private fun buildInitialState(template: StarterTemplate): PlaygroundUiState {
        val pages = when (template) {
            StarterTemplate.MOBILE_CHAT -> listOf(
                DesignPage(
                    id = "pg_flows",
                    name = "App Flows",
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "inbox",
                            name = "Inbox",
                            screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
                            nodes = listOf(
                                CanvasNode(
                                    id = "c1", type = ElementType.HEADER_BAR, layerName = "Top Bar",
                                    title = "Messages", subtitle = "3 unread · M3 Expressive",
                                    xDp = 16f, yDp = 16f, widthDp = 344f, heightDp = 64f, zIndex = 1,
                                    enterTransition = TransitionPreset.FADE_THROUGH,
                                    spring = SpringConfig(380f, 0.86f, 1f, 0)
                                ),
                                CanvasNode(
                                    id = "c2", type = ElementType.PILL_CHIP, layerName = "Filter All",
                                    title = "All Chats", xDp = 16f, yDp = 92f, widthDp = 104f, heightDp = 36f, zIndex = 2,
                                    isToggled = true, tapAction = TapActionType.TOGGLE_STATE,
                                    spring = SpringConfig(420f, 0.78f, 1f, 40)
                                ),
                                CanvasNode(
                                    id = "c3", type = ElementType.PILL_CHIP, layerName = "Filter Unread",
                                    title = "Unread", xDp = 128f, yDp = 92f, widthDp = 96f, heightDp = 36f, zIndex = 2,
                                    tapAction = TapActionType.TOGGLE_STATE,
                                    spring = SpringConfig(420f, 0.78f, 1f, 80)
                                ),
                                CanvasNode(
                                    id = "c4", type = ElementType.FEATURE_CARD, layerName = "Thread · Alex",
                                    title = "Alex Rivera", subtitle = "Check out the multi-page Flow Board!",
                                    xDp = 16f, yDp = 144f, widthDp = 344f, heightDp = 88f, zIndex = 3,
                                    enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                                    tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "thread",
                                    spring = SpringConfig(380f, 0.74f, 1f, 100)
                                ),
                                CanvasNode(
                                    id = "c5", type = ElementType.FEATURE_CARD, layerName = "Thread · Design",
                                    title = "Design Systems", subtitle = "Material 3 Expressive tokens locked",
                                    xDp = 16f, yDp = 244f, widthDp = 344f, heightDp = 88f, zIndex = 4,
                                    enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                                    tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "thread",
                                    spring = SpringConfig(400f, 0.78f, 1f, 150)
                                ),
                                CanvasNode(
                                    id = "c6", type = ElementType.FLOATING_FAB, layerName = "Compose FAB",
                                    title = "+", xDp = 296f, yDp = 560f, widthDp = 64f, heightDp = 64f, zIndex = 10,
                                    enterTransition = TransitionPreset.ELASTIC_POP,
                                    tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "thread",
                                    spring = SpringConfig(360f, 0.65f, 1f, 220)
                                ),
                                CanvasNode(
                                    id = "c7", type = ElementType.TAB_BAR, layerName = "Navigation Bar",
                                    title = "Chats · Explore · Profile", xDp = 16f, yDp = 640f, widthDp = 344f, heightDp = 64f, zIndex = 9,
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
                                    id = "t1", type = ElementType.HEADER_BAR, layerName = "Thread Header",
                                    title = "← Alex Rivera", subtitle = "Tap to return to Inbox",
                                    xDp = 16f, yDp = 16f, widthDp = 344f, heightDp = 64f, zIndex = 1,
                                    tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "inbox"
                                ),
                                CanvasNode(
                                    id = "t2", type = ElementType.CHAT_BUBBLE, layerName = "Incoming Bubble",
                                    title = "Multi-page + layer tree feels just like Figma!",
                                    subtitle = "Alex · 11:18 AM",
                                    xDp = 16f, yDp = 104f, widthDp = 264f, heightDp = 76f, zIndex = 2,
                                    enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                                    spring = SpringConfig(420f, 0.78f, 1f, 80)
                                ),
                                CanvasNode(
                                    id = "t3", type = ElementType.CHAT_BUBBLE, layerName = "Outgoing Bubble",
                                    title = "And 100% Material 3 Expressive with Flow Board arrows.",
                                    subtitle = "You · 11:19 AM",
                                    xDp = 96f, yDp = 196f, widthDp = 264f, heightDp = 76f, zIndex = 3,
                                    isToggled = true, enterTransition = TransitionPreset.ELASTIC_POP,
                                    spring = SpringConfig(380f, 0.70f, 1f, 150)
                                ),
                                CanvasNode(
                                    id = "t4", type = ElementType.INPUT_FIELD, layerName = "Message Composer",
                                    title = "Message Alex...",
                                    xDp = 16f, yDp = 640f, widthDp = 344f, heightDp = 56f, zIndex = 5
                                )
                            )
                        )
                    )
                ),
                DesignPage(
                    id = "pg_components",
                    name = "Components",
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "kit",
                            name = "M3E Token Kit",
                            screenTransition = ScreenTransitionType.FADE_THROUGH,
                            nodes = listOf(
                                CanvasNode(
                                    id = "k1", type = ElementType.TEXT_BLOCK, layerName = "Kit Title",
                                    title = "M3 Expressive Kit", fontSizeSp = 22f,
                                    xDp = 16f, yDp = 24f, widthDp = 280f, heightDp = 44f, zIndex = 1
                                ),
                                CanvasNode(
                                    id = "k2", type = ElementType.HERO_CARD, layerName = "Hero Token",
                                    title = "Tonal Elevation", subtitle = "Zero glass · Crisp pill shapes",
                                    xDp = 16f, yDp = 84f, widthDp = 344f, heightDp = 148f, zIndex = 2
                                ),
                                CanvasNode(
                                    id = "k3", type = ElementType.ACTION_BUTTON, layerName = "Primary CTA",
                                    title = "Primary", isToggled = true,
                                    xDp = 16f, yDp = 252f, widthDp = 164f, heightDp = 50f, zIndex = 3
                                ),
                                CanvasNode(
                                    id = "k4", type = ElementType.ACTION_BUTTON, layerName = "Secondary CTA",
                                    title = "Secondary",
                                    xDp = 196f, yDp = 252f, widthDp = 164f, heightDp = 50f, zIndex = 3
                                )
                            )
                        )
                    )
                )
            )

            StarterTemplate.MUSIC_PLAYER -> listOf(
                DesignPage(
                    id = "pg_audio",
                    name = "Audio Flows",
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "player",
                            name = "Now Playing",
                            screenTransition = ScreenTransitionType.MORPH_ZOOM,
                            nodes = listOf(
                                CanvasNode(
                                    id = "m1", type = ElementType.HEADER_BAR, layerName = "Header",
                                    title = "Now Playing", subtitle = "Hi-Res Spatial",
                                    xDp = 16f, yDp = 16f, widthDp = 344f, heightDp = 64f, zIndex = 1
                                ),
                                CanvasNode(
                                    id = "m2", type = ElementType.IMAGE_FRAME, layerName = "Album Art",
                                    title = "Midnight City", subtitle = "M83 · Hurry Up",
                                    xDp = 16f, yDp = 96f, widthDp = 344f, heightDp = 228f, zIndex = 2,
                                    enterTransition = TransitionPreset.MORPH_EXPAND
                                ),
                                CanvasNode(
                                    id = "m3", type = ElementType.MEDIA_PLAYER, layerName = "Transport",
                                    title = "02:14 / 04:03", subtitle = "Tap play/pause",
                                    xDp = 16f, yDp = 344f, widthDp = 344f, heightDp = 80f, zIndex = 3,
                                    isToggled = true, tapAction = TapActionType.TOGGLE_STATE
                                ),
                                CanvasNode(
                                    id = "m4", type = ElementType.METRIC_TILE, layerName = "Bitrate Tile",
                                    title = "96 kHz", subtitle = "Lossless",
                                    xDp = 16f, yDp = 444f, widthDp = 164f, heightDp = 104f, zIndex = 4
                                ),
                                CanvasNode(
                                    id = "m5", type = ElementType.METRIC_TILE, layerName = "Queue Link",
                                    title = "Up Next", subtitle = "Tap for Queue",
                                    xDp = 196f, yDp = 444f, widthDp = 164f, heightDp = 104f, zIndex = 4,
                                    tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "queue"
                                )
                            )
                        ),
                        PlaygroundScreenModel(
                            id = "queue",
                            name = "Queue",
                            screenTransition = ScreenTransitionType.MODAL_SHEET,
                            nodes = listOf(
                                CanvasNode(
                                    id = "q1", type = ElementType.HEADER_BAR, layerName = "Queue Header",
                                    title = "← Up Next", subtitle = "Return to Player",
                                    xDp = 16f, yDp = 16f, widthDp = 344f, heightDp = 64f, zIndex = 1,
                                    tapAction = TapActionType.NAVIGATE_SCREEN, targetScreenId = "player"
                                ),
                                CanvasNode(
                                    id = "q2", type = ElementType.FEATURE_CARD, layerName = "Track 1",
                                    title = "Wait", subtitle = "M83 · 5:43",
                                    xDp = 16f, yDp = 100f, widthDp = 344f, heightDp = 84f, zIndex = 2
                                )
                            )
                        )
                    )
                )
            )

            StarterTemplate.FINTECH_CARD -> listOf(
                DesignPage(
                    id = "pg_fin",
                    name = "Wallet",
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "wallet",
                            name = "Overview",
                            screenTransition = ScreenTransitionType.FADE_THROUGH,
                            nodes = listOf(
                                CanvasNode(
                                    id = "f1", type = ElementType.HERO_CARD, layerName = "Balance Card",
                                    title = "$24,890.50", subtitle = "Total Balance · +4.2%",
                                    xDp = 16f, yDp = 24f, widthDp = 344f, heightDp = 152f, zIndex = 1
                                ),
                                CanvasNode(
                                    id = "f2", type = ElementType.METRIC_TILE, layerName = "Daily Spend",
                                    title = "$1,420", subtitle = "Spent Today",
                                    xDp = 16f, yDp = 192f, widthDp = 164f, heightDp = 108f, zIndex = 2
                                ),
                                CanvasNode(
                                    id = "f3", type = ElementType.METRIC_TILE, layerName = "APY Tile",
                                    title = "4.85%", subtitle = "Savings APY",
                                    xDp = 196f, yDp = 192f, widthDp = 164f, heightDp = 108f, zIndex = 2
                                ),
                                CanvasNode(
                                    id = "f4", type = ElementType.ACTION_BUTTON, layerName = "Send Button",
                                    title = "Send Money", isToggled = true,
                                    xDp = 16f, yDp = 320f, widthDp = 164f, heightDp = 52f, zIndex = 3
                                ),
                                CanvasNode(
                                    id = "f5", type = ElementType.ACTION_BUTTON, layerName = "Request Button",
                                    title = "Request",
                                    xDp = 196f, yDp = 320f, widthDp = 164f, heightDp = 52f, zIndex = 3
                                )
                            )
                        )
                    )
                )
            )

            StarterTemplate.BLANK_CANVAS -> listOf(
                DesignPage(
                    id = "pg_blank",
                    name = "Page 1",
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "blank",
                            name = "Artboard 1",
                            screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
                            nodes = emptyList()
                        )
                    )
                )
            )
        }

        val firstPage = pages.first()
        return PlaygroundUiState(
            pages = pages,
            activePageId = firstPage.id,
            activeScreenId = firstPage.screens.first().id,
            selectedNodeId = null,
            activeTemplate = template
        )
    }
}
