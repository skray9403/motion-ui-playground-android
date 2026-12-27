package com.motionui.playground.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.AnchorSlot
import com.motionui.playground.model.AxisSizing
import com.motionui.playground.model.DeviceFramePreset
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LayoutMode
import com.motionui.playground.model.MotionPresetId
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.model.TapActionType
import com.motionui.playground.state.PlaygroundViewModel
import com.motionui.playground.ui.components.AdaptiveCanvas
import com.motionui.playground.ui.components.DesignInspectorSheetContent
import com.motionui.playground.ui.components.DriveKitsSheetContent
import com.motionui.playground.ui.components.FreeformCanvas
import com.motionui.playground.ui.components.LayersSheetContent
import com.motionui.playground.ui.components.MotionInspectorSheetContent
import com.motionui.playground.ui.theme.LocalStudioChrome
import com.motionui.playground.ui.views.DevHandoffView
import com.motionui.playground.ui.views.MotionLabModal
import com.motionui.playground.ui.views.ProjectsHubView
import com.motionui.playground.ui.views.ComponentCatalogDetailView
import com.motionui.playground.ui.views.CatalogSectionId
import com.motionui.playground.ui.views.PrototypePlayerView
import kotlinx.coroutines.delay

private enum class FormaView { HUB, EDITOR, PLAYER, EXPORT }

private enum class StudioDock(val label: String, val icon: ImageVector) {
    INSERT("Insert", Icons.Rounded.AddBox),
    KITS("Kits", Icons.Rounded.CloudSync),
    INSPECT("Inspect", Icons.Rounded.Tune),
    MOTION("Motion", Icons.Rounded.Waves),
    LAYERS("Layers", Icons.Rounded.Layers),
    FLOW("Flow", Icons.Rounded.AccountTree)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(viewModel: PlaygroundViewModel) {
    val state = viewModel.uiState
    val chrome = LocalStudioChrome.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        viewModel.initStudioStorage(context)
    }

    LaunchedEffect(state.statusToast) {
        if (state.statusToast.isNotBlank()) {
            delay(2200L)
            viewModel.clearStatusToast()
        }
    }

    var currentView by remember { mutableStateOf(FormaView.HUB) }
    var previousView by remember { mutableStateOf(FormaView.HUB) }
    var activeDock by remember { mutableStateOf<StudioDock?>(null) }
    var activeLabPreset by remember { mutableStateOf<MotionPresetId?>(null) }
    var activeCatalogSection by remember { mutableStateOf<CatalogSectionId?>(null) }
    var showMockupImportSheet by remember { mutableStateOf(false) }
    var showDriveKitsFromHub by remember { mutableStateOf(false) }
    var fabExpanded by remember { mutableStateOf(false) }
    var showNudgePad by remember { mutableStateOf(false) }
    var canvasZoom by remember { mutableFloatStateOf(0.84f) }

    val canNavigateBack = activeLabPreset != null ||
        activeCatalogSection != null ||
        showMockupImportSheet ||
        showDriveKitsFromHub ||
        activeDock != null ||
        fabExpanded ||
        showNudgePad ||
        currentView != FormaView.HUB

    BackHandler(enabled = canNavigateBack) {
        when {
            activeLabPreset != null -> activeLabPreset = null
            activeCatalogSection != null -> activeCatalogSection = null
            showMockupImportSheet -> showMockupImportSheet = false
            showDriveKitsFromHub -> showDriveKitsFromHub = false
            activeDock != null -> activeDock = null
            fabExpanded -> fabExpanded = false
            showNudgePad -> showNudgePad = false
            currentView == FormaView.PLAYER -> currentView = FormaView.EDITOR
            currentView == FormaView.EXPORT -> currentView = previousView
            currentView == FormaView.EDITOR -> {
                if (state.selectedNodeId != null) {
                    viewModel.selectNode(null)
                } else {
                    currentView = FormaView.HUB
                }
            }
        }
    }

    val jsonFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { text ->
                if (viewModel.importMockupFromJson(text)) {
                    showMockupImportSheet = false
                    currentView = FormaView.EDITOR
                }
            }
        }
    }

    fun copyAndNotify(text: String, toast: String) {
        clipboard.setText(AnnotatedString(text))
    }

    fun shareMockupJson(jsonText: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${state.projectName}.mockup.json")
            putExtra(Intent.EXTRA_TEXT, jsonText)
        }
        context.startActivity(Intent.createChooser(intent, "Share .mockup.json to Gemini"))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentView) {
            FormaView.HUB -> {
                ProjectsHubView(
                    projects = state.projects,
                    syncedKits = state.syncedDriveKits,
                    paletteId = state.paletteId,
                    isDarkMode = state.isDarkMode,
                    onOpenProject = { id ->
                        viewModel.openProject(id)
                        currentView = FormaView.EDITOR
                    },
                    onCreateProject = { name, tpl ->
                        viewModel.createNewProject(name, tpl)
                        currentView = FormaView.EDITOR
                    },
                    onOpenMockupImport = { showMockupImportSheet = true },
                    onOpenDriveKits = { showDriveKitsFromHub = true },
                    onOpenGeminiBridge = { previousView = FormaView.HUB; currentView = FormaView.EXPORT },
                    onOpenMotionLab = { preset -> activeLabPreset = preset },
                    onOpenCatalogSection = { sec -> activeCatalogSection = sec },
                    onAddElementFromCloud = { type ->
                        viewModel.addNode(type)
                        currentView = FormaView.EDITOR
                    },
                    onCopyCloudSnippet = { code, label -> copyAndNotify(code, label) },
                    onCyclePalette = viewModel::cyclePalette,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onCopyTokensCss = {
                        copyAndNotify(
                            ":root { --md-primary: ${chrome.accent}; --md-surface: ${chrome.floatingChromeBg}; }",
                            "Tokens copied"
                        )
                    }
                )
            }

            FormaView.EDITOR -> {
                val activeScreen = state.activeScreen
                val autoFitZoom = remember(activeScreen.deviceFrame) {
                    when {
                        activeScreen.deviceFrame.widthDp >= 1200f -> 0.28f
                        activeScreen.deviceFrame.widthDp >= 800f -> 0.40f
                        activeScreen.deviceFrame.widthDp >= 600f -> 0.52f
                        else -> 0.84f
                    }
                }
                LaunchedEffect(activeScreen.deviceFrame) {
                    canvasZoom = autoFitZoom
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(chrome.floatingChromeBg)
                ) {
                    // 1. Clean Forma Studio Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                onClick = { currentView = FormaView.HUB },
                                shape = CircleShape,
                                color = chrome.chipUnselectedBg,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back to Hub", tint = chrome.textPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                            BasicTextField(
                                value = state.projectName,
                                onValueChange = viewModel::renameActiveProject,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = chrome.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(chrome.accent),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudioSmallIconBtn(Icons.Rounded.Undo, "Undo", enabled = state.canUndo, onClick = viewModel::undo)
                            StudioSmallIconBtn(Icons.Rounded.Redo, "Redo", enabled = state.canRedo, onClick = viewModel::redo)
                            Surface(
                                onClick = { currentView = FormaView.PLAYER },
                                shape = RoundedCornerShape(999.dp),
                                color = chrome.accent
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = chrome.onAccent, modifier = Modifier.size(15.dp))
                                    Text("Play", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                onClick = { previousView = FormaView.EDITOR; currentView = FormaView.EXPORT },
                                shape = RoundedCornerShape(999.dp),
                                color = chrome.tertiaryContainer,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Code, contentDescription = "Export", tint = chrome.onTertiaryContainer, modifier = Modifier.size(16.dp))
                                }
                            }
                            Surface(
                                onClick = viewModel::cyclePalette,
                                shape = CircleShape,
                                color = chrome.accentContainer,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Palette, contentDescription = "Palette", tint = chrome.onAccentContainer, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // 2. Screen Switcher + Device Frame + Layout Mode + Zoom Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(chrome.surfaceContainerHigh)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.allScreensInActivePage.forEach { scr ->
                                val active = scr.id == state.activeScreenId
                                Surface(
                                    onClick = { viewModel.selectScreen(scr.id) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) chrome.accent else chrome.chipUnselectedBg
                                ) {
                                    Text(
                                        text = scr.name,
                                        color = if (active) chrome.onAccent else chrome.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            // Device Frame cycler pill
                            Surface(
                                onClick = {
                                    val frames = DeviceFramePreset.entries
                                    val next = frames[(frames.indexOf(activeScreen.deviceFrame) + 1) % frames.size]
                                    viewModel.setActiveDeviceFrame(next)
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = chrome.accentContainer
                            ) {
                                Text(
                                    text = activeScreen.deviceFrame.shortLabel,
                                    color = chrome.onAccentContainer,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                            // Adaptive / Freeform Mode cycler pill
                            Surface(
                                onClick = {
                                    val modes = LayoutMode.entries
                                    val next = modes[(modes.indexOf(activeScreen.layoutMode) + 1) % modes.size]
                                    viewModel.setActiveLayoutMode(next)
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = chrome.tertiaryContainer
                            ) {
                                Text(
                                    text = activeScreen.layoutMode.label,
                                    color = chrome.onTertiaryContainer,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Surface(
                                onClick = { canvasZoom = (canvasZoom - 0.1f).coerceAtLeast(0.25f) },
                                shape = CircleShape,
                                color = chrome.chipUnselectedBg,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) { Text("-", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            }
                            Text(
                                text = "${(canvasZoom * 100).toInt()}%",
                                color = chrome.textPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                onClick = { canvasZoom = (canvasZoom + 0.1f).coerceAtMost(1.8f) },
                                shape = CircleShape,
                                color = chrome.chipUnselectedBg,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) { Text("+", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            }
                        }
                    }

                    // 3. Full Open Canvas Viewport — CRITICAL FIX: AnimatedContent keyed on activeScreenId ONLY!
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AnimatedContent(
                            targetState = state.activeScreenId,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "StudioScreenSwitch",
                            modifier = Modifier.fillMaxSize()
                        ) { screenId ->
                            val scr = state.allScreensInActivePage.firstOrNull { it.id == screenId } ?: activeScreen
                            if (scr.layoutMode != LayoutMode.FREEFORM) {
                                AdaptiveCanvas(
                                    nodes = scr.nodes,
                                    selectedNodeId = state.selectedNodeId,
                                    deviceFrame = scr.deviceFrame,
                                    layoutMode = scr.layoutMode,
                                    zoom = canvasZoom,
                                    isPlayMode = false,
                                    replayTick = state.replayTick,
                                    speedMultiplier = state.speedMultiplier,
                                    onSelectNode = viewModel::selectNode,
                                    onPlayTap = viewModel::handlePlayTap
                                )
                            } else {
                                FreeformCanvas(
                                    nodes = scr.nodes,
                                    selectedNodeId = state.selectedNodeId,
                                    draggingNodeId = state.draggingNodeId,
                                    activeGuides = state.activeGuides,
                                    spacingGuides = state.activeSpacingGuides,
                                    externalZoom = canvasZoom,
                                    onZoomChange = { canvasZoom = it },
                                    canvasWidthDp = scr.deviceFrame.widthDp,
                                    canvasHeightDp = scr.deviceFrame.heightDp,
                                    isPlayMode = false,
                                    showDotGrid = state.showDotGrid,
                                    replayTick = state.replayTick,
                                    speedMultiplier = state.speedMultiplier,
                                    onSelectNode = viewModel::selectNode,
                                    onMoveNode = viewModel::moveNode,
                                    onFinishDrag = viewModel::finishDrag,
                                    onResizeNode = viewModel::resizeNode,
                                    onPlayTap = viewModel::handlePlayTap,
                                    onOpenDesignInspector = { activeDock = StudioDock.INSPECT },
                                    onOpenMotionInspector = { activeDock = StudioDock.MOTION },
                                    onDuplicateNode = viewModel::duplicateNode,
                                    onDeleteNode = viewModel::deleteNode
                                )
                            }
                        }

                        // Floating 8px Nudge Pad (bottom-left when toggled)
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showNudgePad,
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut(),
                            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = chrome.floatingChromeBg,
                                shadowElevation = 8.dp,
                                modifier = Modifier.border(1.dp, chrome.hairline, RoundedCornerShape(20.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    NudgeKey("↑") { viewModel.nudgeSelectedNode(0f, -8f) }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        NudgeKey("←") { viewModel.nudgeSelectedNode(-8f, 0f) }
                                        Surface(
                                            onClick = { showNudgePad = false },
                                            shape = RoundedCornerShape(10.dp),
                                            color = chrome.accentContainer,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("8dp", color = chrome.onAccentContainer, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        NudgeKey("→") { viewModel.nudgeSelectedNode(8f, 0f) }
                                    }
                                    NudgeKey("↓") { viewModel.nudgeSelectedNode(0f, 8f) }
                                }
                            }
                        }

                        // Expandable Squircle FAB Menu (bottom-right)
                        Column(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnimatedVisibility(visible = fabExpanded) {
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FabMiniChip("✥ 8px Nudge", chrome.accentContainer, chrome.onAccentContainer) {
                                        showNudgePad = !showNudgePad
                                        fabExpanded = false
                                    }
                                    FabMiniChip(
                                        if (state.showDotGrid) "⊞ Grid ON" else "⊞ Grid OFF",
                                        chrome.accentContainer,
                                        chrome.onAccentContainer
                                    ) {
                                        viewModel.toggleDotGrid()
                                        fabExpanded = false
                                    }
                                    FabMiniChip("⊡ Zoom Fit", chrome.accentContainer, chrome.onAccentContainer) {
                                        canvasZoom = autoFitZoom
                                        fabExpanded = false
                                    }
                                    FabMiniChip("↥ Import .json", chrome.tertiaryContainer, chrome.onTertiaryContainer) {
                                        showMockupImportSheet = true
                                        fabExpanded = false
                                    }
                                }
                            }
                            Surface(
                                onClick = { fabExpanded = !fabExpanded },
                                shape = RoundedCornerShape(18.dp),
                                color = chrome.accent,
                                shadowElevation = 6.dp,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (fabExpanded) Icons.Rounded.Close else Icons.Rounded.Add,
                                        contentDescription = "Canvas Tools",
                                        tint = chrome.onAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3b. Unscaled Always-Reachable Contextual Selection Bar (Freeform + Adaptive)
                    val selForBar = state.selectedNode
                    if (selForBar != null) {
                        Surface(
                            color = chrome.floatingChromeElevated,
                            tonalElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.5.dp, chrome.hairline.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = chrome.accentContainer
                                ) {
                                    Text(
                                        text = "${selForBar.type.code} · ${selForBar.layerName}",
                                        color = chrome.onAccentContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    onClick = { activeDock = StudioDock.INSPECT },
                                    shape = RoundedCornerShape(999.dp),
                                    color = chrome.accent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Palette, contentDescription = "Design", tint = chrome.onAccent, modifier = Modifier.size(14.dp))
                                        Text("Design", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    onClick = { activeDock = StudioDock.MOTION },
                                    shape = RoundedCornerShape(999.dp),
                                    color = chrome.surfaceContainerHigh
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Tune, contentDescription = "Motion", tint = chrome.textPrimary, modifier = Modifier.size(14.dp))
                                        Text("Motion", color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Surface(
                                    onClick = { viewModel.duplicateNode(selForBar.id) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = chrome.surfaceContainerHigh
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate", tint = chrome.textPrimary, modifier = Modifier.size(14.dp))
                                        Text("Copy", color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                                Surface(
                                    onClick = { viewModel.deleteNode(selForBar.id) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = chrome.danger.copy(alpha = 0.14f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = chrome.danger, modifier = Modifier.size(14.dp))
                                        Text("Delete", color = chrome.danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Surface(
                                    onClick = { viewModel.selectNode(null) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = chrome.chipUnselectedBg
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Deselect",
                                        tint = chrome.textSecondary,
                                        modifier = Modifier.padding(6.dp).size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 4. Edge-to-Edge Connected M3 Bottom Bar (6 Studio Tools)
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(chrome.hairline.copy(alpha = 0.55f)))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(chrome.chipUnselectedBg)
                            .navigationBarsPadding()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        StudioDock.entries.forEach { dock ->
                            val selected = activeDock == dock
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeDock = if (selected) null else dock }
                                    .padding(vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(if (selected) 46.dp else 38.dp)
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (selected) chrome.accentContainer else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = dock.icon,
                                        contentDescription = dock.label,
                                        tint = if (selected) chrome.onAccentContainer else chrome.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = dock.label,
                                    color = if (selected) chrome.textPrimary else chrome.textSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            FormaView.PLAYER -> {
                PrototypePlayerView(
                    screens = state.allScreensInActivePage,
                    activeScreenId = state.activeScreenId,
                    replayTick = state.replayTick,
                    speedMultiplier = state.speedMultiplier,
                    onPlayTap = viewModel::handlePlayTap,
                    onReset = {
                        state.allScreensInActivePage.firstOrNull()?.let { viewModel.selectScreen(it.id) }
                        viewModel.triggerReplay()
                    },
                    onClose = { currentView = FormaView.EDITOR }
                )
            }

            FormaView.EXPORT -> {
                DevHandoffView(
                    snapshot = viewModel.exportSnapshot(),
                    optionalApiKey = state.optionalGeminiApiKey,
                    onBack = { currentView = previousView },
                    onCopyText = { text, msg -> copyAndNotify(text, msg) },
                    onShareMockupJson = { jsonText -> shareMockupJson(jsonText) },
                    onSaveApiKey = { key -> viewModel.saveOptionalGeminiApiKey(context, key) }
                )
            }
        }

        // Studio Contextual 30dp M3E Bottom Sheet
        if (currentView == FormaView.EDITOR && activeDock != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
            ModalBottomSheet(
                onDismissRequest = { activeDock = null },
                sheetState = sheetState,
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                containerColor = chrome.floatingChromeBg
            ) {
                when (activeDock) {
                    StudioDock.INSERT -> {
                        NumberedInsertSheetContent(
                            onAddAnchored = { slot ->
                                viewModel.addAnchoredNode(slot)
                                activeDock = null
                            },
                            onAddElement = { type ->
                                viewModel.addNode(type)
                                activeDock = null
                            }
                        )
                    }
                    StudioDock.KITS -> {
                        DriveKitsSheetContent(
                            manifestUrl = state.driveManifestUrl,
                            syncedKits = state.syncedDriveKits,
                            disabledKitIds = state.disabledDriveKitIds,
                            isSyncing = state.isSyncingDriveKits,
                            statusMessage = state.driveSyncStatus,
                            onUpdateManifestUrl = viewModel::updateDriveManifestUrl,
                            onSyncNow = { viewModel.syncDriveKits(context) },
                            onImportSingleUrl = { url -> viewModel.importDriveKitUrl(context, url) },
                            onToggleKitEnabled = viewModel::toggleDriveKitEnabled,
                            onDeleteKit = { id -> viewModel.deleteDriveKit(context, id) },
                            onAddTemplateToCanvas = { kit, tpl ->
                                viewModel.addNodeFromDriveTemplate(kit, tpl)
                                activeDock = null
                            },
                            onApplyKitTheme = { kit ->
                                viewModel.applyDriveKitThemeToActiveArtboard(kit)
                                activeDock = null
                            }
                        )
                    }
                    StudioDock.INSPECT -> {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            state.selectedNode?.let { sel ->
                                AdaptiveSizingAndAnchorBar(
                                    widthSizing = sel.widthSizing,
                                    heightSizing = sel.heightSizing,
                                    anchorSlot = sel.anchorSlot,
                                    elementCode = sel.type.code,
                                    onSetWidthSizing = { s -> viewModel.updateNode(sel.id, true) { it.copy(widthSizing = s) } },
                                    onSetHeightSizing = { s -> viewModel.updateNode(sel.id, true) { it.copy(heightSizing = s) } },
                                    onSetAnchorSlot = { slot -> viewModel.setNodeAnchorSlot(sel.id, slot) }
                                )
                            }
                            val selNode = state.selectedNode
                            if (selNode != null) {
                                DesignInspectorSheetContent(
                                    node = selNode,
                                    onAlign = { mode -> viewModel.alignNode(selNode.id, mode) },
                                    onApplyLanguage = { lang -> viewModel.applyLanguageToNode(selNode.id, lang) },
                                    onUpdate = { transform -> viewModel.updateNode(selNode.id, true, transform) },
                                    scrollable = false
                                )
                            } else {
                                Text(
                                    text = "Tap any element on the canvas to inspect its style, size, and anchor slot.",
                                    color = chrome.textSecondary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    }
                    StudioDock.MOTION -> {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            // Quick M-01..M-10 Motion Lab Launcher Strip
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "MOTION PRESETS (M-01–M-10 · TAP TO OPEN LAB)",
                                    color = chrome.accent,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MotionPresetId.entries.forEach { preset ->
                                        Surface(
                                            onClick = { activeLabPreset = preset },
                                            shape = RoundedCornerShape(14.dp),
                                            color = chrome.surfaceContainerHigh
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(preset.code, color = chrome.accent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                Text(preset.label, color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                            val selMotion = state.selectedNode
                            if (selMotion != null) {
                                MotionInspectorSheetContent(
                                    node = selMotion,
                                    screens = state.allScreensInActivePage,
                                    onUpdate = { transform -> viewModel.updateNode(selMotion.id, true, transform) },
                                    onReplay = viewModel::triggerReplay,
                                    scrollable = false
                                )
                            } else {
                                Text(
                                    text = "Tap any preset pill above to open the interactive Motion Lab, or select an element on canvas to tune its spring physics.",
                                    color = chrome.textSecondary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    }
                    StudioDock.LAYERS -> {
                        LayersSheetContent(
                            nodes = state.activeScreen.nodes,
                            selectedNodeId = state.selectedNodeId,
                            onSelect = { id -> viewModel.selectNode(id) },
                            onToggleVisibility = viewModel::toggleVisibility,
                            onToggleLock = viewModel::toggleLock,
                            onMoveZ = viewModel::moveLayerZ,
                            onDuplicate = viewModel::duplicateNode,
                            onDelete = viewModel::deleteNode
                        )
                    }
                    StudioDock.FLOW -> {
                        FlowPrototypeSheetContent(
                            selectedNode = state.selectedNode,
                            screens = state.allScreensInActivePage,
                            activeScreenId = state.activeScreenId,
                            onAddScreen = { viewModel.addScreen("") },
                            onSelectScreen = { id -> viewModel.selectScreen(id) },
                            onLinkNode = { nodeId, targetId, transition ->
                                viewModel.updateNode(nodeId, recordHistory = true) {
                                    it.copy(
                                        tapAction = if (targetId != null) TapActionType.NAVIGATE_SCREEN else TapActionType.SPRING_BOUNCE,
                                        targetScreenId = targetId
                                    )
                                }
                                if (targetId != null) {
                                    viewModel.updateScreenTransition(targetId, transition)
                                }
                            }
                        )
                    }
                    null -> Unit
                }
            }
        }

        // Hub Drive Kits Modal Sheet
        if (showDriveKitsFromHub) {
            ModalBottomSheet(
                onDismissRequest = { showDriveKitsFromHub = false },
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                containerColor = chrome.floatingChromeBg
            ) {
                DriveKitsSheetContent(
                    manifestUrl = state.driveManifestUrl,
                    syncedKits = state.syncedDriveKits,
                    disabledKitIds = state.disabledDriveKitIds,
                    isSyncing = state.isSyncingDriveKits,
                    statusMessage = state.driveSyncStatus,
                    onUpdateManifestUrl = viewModel::updateDriveManifestUrl,
                    onSyncNow = { viewModel.syncDriveKits(context) },
                    onImportSingleUrl = { url -> viewModel.importDriveKitUrl(context, url) },
                    onToggleKitEnabled = viewModel::toggleDriveKitEnabled,
                    onDeleteKit = { id -> viewModel.deleteDriveKit(context, id) },
                    onAddTemplateToCanvas = { kit, tpl ->
                        viewModel.addNodeFromDriveTemplate(kit, tpl)
                        showDriveKitsFromHub = false
                        currentView = FormaView.EDITOR
                    },
                    onApplyKitTheme = { kit ->
                        viewModel.applyDriveKitThemeToActiveArtboard(kit)
                        showDriveKitsFromHub = false
                        currentView = FormaView.EDITOR
                    }
                )
            }
        }

        // .mockup.json Import Modal Sheet (File Picker + Paste JSON + Drive URL)
        if (showMockupImportSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMockupImportSheet = false },
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                containerColor = chrome.floatingChromeBg
            ) {
                var pasteJson by remember { mutableStateOf("") }
                var driveUrl by remember { mutableStateOf("") }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Import .mockup.json", color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Load any mockup generated by Gemini via File Picker, Google Drive link, or pasted JSON.", color = chrome.textSecondary, fontSize = 12.sp)

                    Surface(
                        onClick = { jsonFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        shape = RoundedCornerShape(16.dp),
                        color = chrome.accent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = chrome.onAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open .json File from Device", color = chrome.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = driveUrl,
                            onValueChange = { driveUrl = it },
                            singleLine = true,
                            label = { Text("Google Drive .mockup.json link", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                if (driveUrl.isNotBlank()) {
                                    viewModel.importMockupFromDriveUrl(driveUrl)
                                    showMockupImportSheet = false
                                    currentView = FormaView.EDITOR
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = chrome.accentContainer
                        ) {
                            Text("Fetch", color = chrome.onAccentContainer, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp))
                        }
                    }

                    OutlinedTextField(
                        value = pasteJson,
                        onValueChange = { pasteJson = it },
                        minLines = 3,
                        maxLines = 6,
                        label = { Text("Or paste .mockup.json directly", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        onClick = {
                            if (pasteJson.isNotBlank() && viewModel.importMockupFromJson(pasteJson)) {
                                showMockupImportSheet = false
                                currentView = FormaView.EDITOR
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = chrome.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text("Load Pasted Mockup", color = chrome.onTertiaryContainer, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        // Interactive Motion Lab Modal
        // Full-Screen Interactive Component Catalog & Transitions Showcase
        activeCatalogSection?.let { sec ->
            ComponentCatalogDetailView(
                section = sec,
                onBack = { activeCatalogSection = null },
                onAddElementToCanvas = { type ->
                    viewModel.addNode(type)
                    activeCatalogSection = null
                    currentView = FormaView.EDITOR
                },
                onCopyCode = { code, msg -> copyAndNotify(code, msg) }
            )
        }

        activeLabPreset?.let { preset ->
            MotionLabModal(
                preset = preset,
                hasSelectedNode = state.selectedNode != null,
                onDismiss = { activeLabPreset = null },
                onApplyToElement = { p, stiff, damp ->
                    viewModel.applyMotionPresetToSelected(p, stiff, damp)
                    activeLabPreset = null
                },
                onSetScreenTransition = { p ->
                    viewModel.updateScreenTransition(state.activeScreenId, p.screenTransition)
                    activeLabPreset = null
                },
                onCopyCode = { snippet -> copyAndNotify(snippet, "Motion code copied") }
            )
        }

        // Floating Status Toast
        AnimatedVisibility(
            visible = state.statusToast.isNotBlank(),
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = chrome.textPrimary,
                shadowElevation = 8.dp
            ) {
                Text(
                    text = state.statusToast,
                    color = chrome.floatingChromeBg,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun StudioSmallIconBtn(
    icon: ImageVector,
    desc: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    Surface(
        onClick = { if (enabled) onClick() },
        shape = CircleShape,
        color = chrome.chipUnselectedBg,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = desc,
                tint = if (enabled) chrome.textPrimary else chrome.textSecondary.copy(alpha = 0.35f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun NudgeKey(label: String, onClick: () -> Unit) {
    val chrome = LocalStudioChrome.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = chrome.chipUnselectedBg,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun FabMiniChip(label: String, bg: Color, fg: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        shadowElevation = 5.dp
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun NumberedInsertSheetContent(
    onAddAnchored: (AnchorSlot) -> Unit,
    onAddElement: (ElementType) -> Unit
) {
    val chrome = LocalStudioChrome.current
    val grouped = remember { ElementType.entries.groupBy { it.category } }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Insert Components (E-01–E-27)", color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)

        // Snap-to-Area Scaffold Anchor Slots
        Text("QUICK SCAFFOLD SLOTS (AUTO-SNAP TO AREA)", color = chrome.accent, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                AnchorSlot.TOP_BAR,
                AnchorSlot.BOTTOM_NAV,
                AnchorSlot.BOTTOM_RIGHT_FAB,
                AnchorSlot.LEFT_RAIL,
                AnchorSlot.FLOATING_BOTTOM
            ).forEach { slot ->
                Surface(
                    onClick = { onAddAnchored(slot) },
                    shape = RoundedCornerShape(14.dp),
                    color = chrome.accentContainer
                ) {
                    Text(
                        text = "+ ${slot.shortLabel}",
                        color = chrome.onAccentContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }

        grouped.forEach { (category, types) ->
            Text(category.uppercase(), color = chrome.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            types.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { type ->
                        Surface(
                            onClick = { onAddElement(type) },
                            shape = RoundedCornerShape(18.dp),
                            color = chrome.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(6.dp), color = chrome.accentContainer) {
                                    Text(
                                        type.code,
                                        color = chrome.onAccentContainer,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    type.label,
                                    color = chrome.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AdaptiveSizingAndAnchorBar(
    widthSizing: AxisSizing,
    heightSizing: AxisSizing,
    anchorSlot: AnchorSlot,
    elementCode: String,
    onSetWidthSizing: (AxisSizing) -> Unit,
    onSetHeightSizing: (AxisSizing) -> Unit,
    onSetAnchorSlot: (AnchorSlot) -> Unit
) {
    val chrome = LocalStudioChrome.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "[$elementCode] ADAPTIVE SIZING & ANCHOR SLOT",
            color = chrome.accent,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AxisSizing.entries.forEach { s ->
                    Surface(
                        onClick = { onSetWidthSizing(s) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (widthSizing == s) chrome.accent else chrome.chipUnselectedBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                            Text("W:${s.label}", color = if (widthSizing == s) chrome.onAccent else chrome.textPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AxisSizing.entries.forEach { s ->
                    Surface(
                        onClick = { onSetHeightSizing(s) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (heightSizing == s) chrome.accent else chrome.chipUnselectedBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                            Text("H:${s.label}", color = if (heightSizing == s) chrome.onAccent else chrome.textPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnchorSlot.entries.forEach { slot ->
                val active = anchorSlot == slot
                Surface(
                    onClick = { onSetAnchorSlot(slot) },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) chrome.tertiaryContainer else chrome.chipUnselectedBg
                ) {
                    Text(
                        slot.shortLabel,
                        color = if (active) chrome.onTertiaryContainer else chrome.textPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowPrototypeSheetContent(
    selectedNode: com.motionui.playground.model.CanvasNode?,
    screens: List<com.motionui.playground.model.PlaygroundScreenModel>,
    activeScreenId: String,
    onAddScreen: () -> Unit,
    onSelectScreen: (String) -> Unit,
    onLinkNode: (String, String?, ScreenTransitionType) -> Unit
) {
    val chrome = LocalStudioChrome.current
    var selectedTransition by remember { mutableStateOf(ScreenTransitionType.SLIDE_HORIZONTAL) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Screens & Flow Transitions (T-01–T-08)", color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Surface(onClick = onAddScreen, shape = RoundedCornerShape(999.dp), color = chrome.accent) {
                Text("+ Screen", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ScreenTransitionType.entries.forEach { t ->
                val active = t == selectedTransition
                Surface(
                    onClick = { selectedTransition = t },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) chrome.accent else chrome.chipUnselectedBg
                ) {
                    Text(
                        "[${t.code}] ${t.label}",
                        color = if (active) chrome.onAccent else chrome.textPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (selectedNode != null) {
            Text("Tap target screen to wire [${selectedNode.type.code}] ${selectedNode.layerName}:", color = chrome.textSecondary, fontSize = 11.sp)
        } else {
            Text("Select an element on canvas to link it, or tap a screen below to switch:", color = chrome.textSecondary, fontSize = 11.sp)
        }

        screens.forEach { scr ->
            val isLinked = selectedNode?.targetScreenId == scr.id
            Surface(
                onClick = {
                    if (selectedNode != null && scr.id != activeScreenId) {
                        onLinkNode(selectedNode.id, if (isLinked) null else scr.id, selectedTransition)
                    } else {
                        onSelectScreen(scr.id)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = if (isLinked) chrome.accentContainer else chrome.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(scr.name, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${scr.nodes.size} layers · [${scr.screenTransition.code}] ${scr.screenTransition.label}", color = chrome.textSecondary, fontSize = 10.sp)
                    }
                    Text(
                        text = when {
                            isLinked -> "LINKED ⚡"
                            selectedNode != null && scr.id != activeScreenId -> "Link →"
                            scr.id == activeScreenId -> "ACTIVE"
                            else -> "Switch"
                        },
                        color = chrome.accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
