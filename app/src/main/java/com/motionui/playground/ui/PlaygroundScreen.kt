package com.motionui.playground.ui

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.state.PlaygroundViewModel
import com.motionui.playground.ui.components.AddElementSheetContent
import com.motionui.playground.ui.components.DesignInspectorSheetContent
import com.motionui.playground.ui.components.DriveKitsSheetContent
import com.motionui.playground.ui.components.FlowBoardCanvas
import com.motionui.playground.ui.components.FreeformCanvas
import com.motionui.playground.ui.components.GeminiExportDialog
import com.motionui.playground.ui.components.LayersSheetContent
import com.motionui.playground.ui.components.MotionInspectorSheetContent
import com.motionui.playground.ui.components.PagesAndArtboardsSheetContent
import com.motionui.playground.ui.components.StudioSettingsSheetContent
import com.motionui.playground.ui.theme.LocalStudioChrome

private enum class ActiveSheet {
    NONE, ADD, LAYERS, DESIGN, MOTION, PAGES, SETTINGS, DRIVE_KITS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(viewModel: PlaygroundViewModel) {
    val state = viewModel.uiState
    val chrome = LocalStudioChrome.current
    val context = LocalContext.current
    LaunchedEffect(Unit) { viewModel.initDriveKits(context) }

    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
    var showExportDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (state.isPlayMode) chrome.artboardSurface else chrome.canvasBackdrop)
    ) {
        // 1. Main Workspace: Either Multi-Artboard Flow Board OR Single-Artboard Freeform Canvas
        if (state.isFlowBoardMode && !state.isPlayMode) {
            FlowBoardCanvas(
                screens = state.allScreensInActivePage,
                activeScreenId = state.activeScreenId,
                canvasWidthDp = state.canvasWidthDp,
                canvasHeightDp = state.canvasHeightDp,
                onSelectArtboard = { id -> viewModel.selectScreen(id, exitFlowBoard = true) },
                onAddArtboard = { viewModel.addScreen("") },
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 56.dp, bottom = 82.dp)
            )
        } else {
            AnimatedContent(
                targetState = state.activeScreen,
                transitionSpec = {
                    when (targetState.screenTransition) {
                        ScreenTransitionType.SLIDE_HORIZONTAL -> {
                            (slideInHorizontally { it / 2 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 3 } + fadeOut())
                        }
                        ScreenTransitionType.SHARED_AXIS -> {
                            (slideInHorizontally { it / 4 } + scaleIn(initialScale = 0.94f) + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 4 } + scaleOut(targetScale = 0.96f) + fadeOut())
                        }
                        ScreenTransitionType.MODAL_SHEET -> {
                            (slideInVertically { it / 2 } + fadeIn()) togetherWith fadeOut()
                        }
                        ScreenTransitionType.MORPH_ZOOM -> {
                            (scaleIn(initialScale = 0.86f, animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) + fadeIn()) togetherWith
                                (scaleOut(targetScale = 1.06f) + fadeOut())
                        }
                        ScreenTransitionType.FADE_THROUGH -> fadeIn() togetherWith fadeOut()
                    }
                },
                label = "ArtboardTransition",
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(
                        top = if (state.isPlayMode) 0.dp else 56.dp,
                        bottom = if (state.isPlayMode) 0.dp else 82.dp
                    )
            ) { screen ->
                FreeformCanvas(
                    nodes = screen.nodes,
                    selectedNodeId = state.selectedNodeId,
                    draggingNodeId = state.draggingNodeId,
                    activeGuides = state.activeGuides,
                    canvasWidthDp = state.canvasWidthDp,
                    canvasHeightDp = state.canvasHeightDp,
                    isPlayMode = state.isPlayMode,
                    showDotGrid = state.showDotGrid,
                    replayTick = state.replayTick,
                    speedMultiplier = state.speedMultiplier,
                    onSelectNode = viewModel::selectNode,
                    onMoveNode = viewModel::moveNode,
                    onFinishDrag = viewModel::finishDrag,
                    onResizeNode = viewModel::resizeNode,
                    onPlayTap = viewModel::handlePlayTap,
                    onOpenDesignInspector = { activeSheet = ActiveSheet.DESIGN },
                    onOpenMotionInspector = { activeSheet = ActiveSheet.MOTION },
                    onDuplicateNode = viewModel::duplicateNode,
                    onDeleteNode = viewModel::deleteNode
                )
            }
        }

        // 2. Pure Material 3 Expressive Single-Row Floating Top Bar
        AnimatedVisibility(
            visible = !state.isPlayMode,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Page / Artboard selector pill
                Surface(
                    onClick = { activeSheet = ActiveSheet.PAGES },
                    shape = RoundedCornerShape(chrome.pillRadius),
                    color = chrome.floatingChromeBg,
                    shadowElevation = 4.dp,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Column {
                            Text(
                                text = state.activeScreen.name,
                                color = chrome.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.activePage.name,
                                color = chrome.textSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Pages and artboards",
                            tint = chrome.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Right studio action pills: Undo, Redo, Flow Board, Settings, Export, Play
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopIconPill(
                        icon = Icons.Rounded.Undo,
                        contentDescription = "Undo",
                        enabled = state.canUndo,
                        onClick = viewModel::undo
                    )
                    TopIconPill(
                        icon = Icons.Rounded.Redo,
                        contentDescription = "Redo",
                        enabled = state.canRedo,
                        onClick = viewModel::redo
                    )
                    TopIconPill(
                        icon = Icons.Rounded.AccountTree,
                        contentDescription = "Flow Board",
                        active = state.isFlowBoardMode,
                        onClick = viewModel::toggleFlowBoardMode
                    )
                    TopIconPill(
                        icon = Icons.Rounded.CloudSync,
                        contentDescription = "Google Drive Kits",
                        active = state.syncedDriveKits.isNotEmpty(),
                        onClick = { activeSheet = ActiveSheet.DRIVE_KITS }
                    )
                    TopIconPill(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Studio Preferences",
                        onClick = { activeSheet = ActiveSheet.SETTINGS }
                    )
                    TopIconPill(
                        icon = Icons.Rounded.AutoAwesome,
                        contentDescription = "Export Gemini Spec",
                        onClick = { showExportDialog = true }
                    )
                    Surface(
                        onClick = { viewModel.setPlayMode(true) },
                        shape = RoundedCornerShape(chrome.pillRadius),
                        color = chrome.accent,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = chrome.onAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Play",
                                color = chrome.onAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 3. Play Mode Minimal Exit/Replay Floating Pill
        AnimatedVisibility(
            visible = state.isPlayMode,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = chrome.floatingChromeBg,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { viewModel.setPlayMode(false) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Exit", tint = chrome.textPrimary, modifier = Modifier.size(15.dp))
                        Text("Exit", color = chrome.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { viewModel.triggerReplay() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = "Replay", tint = chrome.accent, modifier = Modifier.size(15.dp))
                        Text("Replay", color = chrome.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 4. Material 3 Expressive Floating Bottom Studio Dock
        AnimatedVisibility(
            visible = !state.isPlayMode,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp, start = 12.dp, end = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(chrome.dockRadius),
                color = chrome.floatingChromeBg,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockButton(
                        icon = Icons.Rounded.Add,
                        label = "Add",
                        highlighted = true,
                        onClick = { activeSheet = ActiveSheet.ADD }
                    )
                    DockButton(
                        icon = Icons.Rounded.Layers,
                        label = "Layers",
                        onClick = { activeSheet = ActiveSheet.LAYERS }
                    )
                    DockButton(
                        icon = Icons.Rounded.Palette,
                        label = "Design",
                        enabled = state.selectedNode != null,
                        onClick = { activeSheet = ActiveSheet.DESIGN }
                    )
                    DockButton(
                        icon = Icons.Rounded.Tune,
                        label = "Motion",
                        enabled = state.selectedNode != null,
                        onClick = { activeSheet = ActiveSheet.MOTION }
                    )
                    Surface(
                        onClick = { viewModel.triggerReplay() },
                        shape = CircleShape,
                        color = chrome.floatingChromeElevated,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Replay",
                                tint = chrome.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // M3E Modal Bottom Sheets
    if (activeSheet != ActiveSheet.NONE) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = ActiveSheet.NONE },
            sheetState = sheetState,
            containerColor = chrome.floatingChromeBg,
            shape = RoundedCornerShape(topStart = chrome.sheetRadius, topEnd = chrome.sheetRadius)
        ) {
            when (activeSheet) {
                ActiveSheet.ADD -> AddElementSheetContent(
                    onAdd = { type ->
                        viewModel.addNode(type)
                        activeSheet = ActiveSheet.NONE
                    }
                )
                ActiveSheet.LAYERS -> LayersSheetContent(
                    nodes = state.activeScreen.nodes,
                    selectedNodeId = state.selectedNodeId,
                    onSelect = { id ->
                        viewModel.selectNode(id)
                        activeSheet = ActiveSheet.NONE
                    },
                    onToggleVisibility = viewModel::toggleVisibility,
                    onToggleLock = viewModel::toggleLock,
                    onMoveZ = viewModel::moveLayerZ,
                    onDuplicate = viewModel::duplicateNode,
                    onDelete = viewModel::deleteNode
                )
                ActiveSheet.DESIGN -> {
                    val node = state.selectedNode
                    if (node != null) {
                        DesignInspectorSheetContent(
                            node = node,
                            onAlign = { mode -> viewModel.alignNode(node.id, mode) },
                            onApplyLanguage = { lang -> viewModel.applyLanguageToNode(node.id, lang) },
                            onUpdate = { fn -> viewModel.updateNode(node.id, recordHistory = true, transform = fn) }
                        )
                    } else {
                        Box(Modifier.fillMaxWidth().padding(24.dp)) {
                            Text("Select a layer on the canvas or from Layers first.", color = chrome.textSecondary)
                        }
                    }
                }
                ActiveSheet.MOTION -> {
                    val node = state.selectedNode
                    if (node != null) {
                        MotionInspectorSheetContent(
                            node = node,
                            screens = state.allScreensInActivePage,
                            onUpdate = { fn -> viewModel.updateNode(node.id, recordHistory = true, transform = fn) },
                            onReplay = {
                                activeSheet = ActiveSheet.NONE
                                viewModel.triggerReplay()
                            }
                        )
                    } else {
                        Box(Modifier.fillMaxWidth().padding(24.dp)) {
                            Text("Select a layer on the canvas or from Layers first.", color = chrome.textSecondary)
                        }
                    }
                }
                ActiveSheet.PAGES -> PagesAndArtboardsSheetContent(
                    pages = state.pages,
                    activePageId = state.activePageId,
                    activeScreenId = state.activeScreenId,
                    onSelectPage = viewModel::selectPage,
                    onAddPage = viewModel::addPage,
                    onDeletePage = viewModel::deletePage,
                    onSelectScreen = { id ->
                        viewModel.selectScreen(id, exitFlowBoard = true)
                        activeSheet = ActiveSheet.NONE
                    },
                    onAddScreen = viewModel::addScreen,
                    onDeleteScreen = viewModel::deleteScreen,
                    onChangeTransition = viewModel::updateScreenTransition
                )
                ActiveSheet.SETTINGS -> StudioSettingsSheetContent(
                    speedMultiplier = state.speedMultiplier,
                    snapToGrid = state.snapToGrid,
                    showDotGrid = state.showDotGrid,
                    activeTemplate = state.activeTemplate,
                    onSetSpeed = viewModel::setSpeed,
                    onToggleSnap = viewModel::toggleSnapToGrid,
                    onToggleDotGrid = viewModel::toggleDotGrid,
                    onLoadTemplate = { tpl ->
                        viewModel.loadTemplate(tpl)
                        activeSheet = ActiveSheet.NONE
                    }
                )
                ActiveSheet.DRIVE_KITS -> DriveKitsSheetContent(
                    syncedKits = state.syncedDriveKits,
                    disabledKitIds = state.disabledDriveKitIds,
                    manifestUrl = state.driveManifestUrl,
                    isSyncing = state.isSyncingDriveKits,
                    statusMessage = state.driveSyncStatus,
                    onUpdateManifestUrl = viewModel::updateDriveManifestUrl,
                    onSyncNow = { viewModel.syncDriveKits(context) },
                    onImportSingleUrl = { url -> viewModel.importDriveKitUrl(context, url) },
                    onToggleKitEnabled = viewModel::toggleDriveKitEnabled,
                    onApplyKitTheme = { kit ->
                        viewModel.applyDriveKitThemeToActiveArtboard(kit)
                        activeSheet = ActiveSheet.NONE
                    },
                    onAddTemplateToCanvas = { kit, tpl ->
                        viewModel.addNodeFromDriveTemplate(kit, tpl)
                        activeSheet = ActiveSheet.NONE
                    },
                    onDeleteKit = { kitId -> viewModel.deleteDriveKit(context, kitId) }
                )
                ActiveSheet.NONE -> Unit
            }
        }
    }

    if (showExportDialog) {
        GeminiExportDialog(
            snapshot = viewModel.exportSnapshot(),
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
private fun TopIconPill(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (active) chrome.accentContainer else chrome.floatingChromeBg,
        shadowElevation = 4.dp,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = when {
                    !enabled -> chrome.textSecondary.copy(alpha = 0.35f)
                    active -> chrome.onAccentContainer
                    else -> chrome.textPrimary
                },
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun DockButton(
    icon: ImageVector,
    label: String,
    highlighted: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    val bg = when {
        highlighted -> chrome.accent
        else -> chrome.floatingChromeElevated.copy(alpha = if (enabled) 1f else 0.45f)
    }
    val fg = when {
        highlighted -> chrome.onAccent
        enabled -> chrome.textPrimary
        else -> chrome.textSecondary.copy(alpha = 0.45f)
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(chrome.pillRadius))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(17.dp))
        Text(text = label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
