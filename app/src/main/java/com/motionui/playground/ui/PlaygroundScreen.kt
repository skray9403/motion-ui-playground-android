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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.state.PlaygroundViewModel
import com.motionui.playground.ui.components.AddElementSheetContent
import com.motionui.playground.ui.components.FreeformCanvas
import com.motionui.playground.ui.components.GeminiExportDialog
import com.motionui.playground.ui.components.MotionInspectorSheetContent
import com.motionui.playground.ui.components.ScreensManagerSheetContent
import com.motionui.playground.ui.components.StudioSettingsSheetContent
import com.motionui.playground.ui.components.StyleInspectorSheetContent
import com.motionui.playground.ui.theme.LocalStudioChrome

private enum class ActiveSheet {
    NONE, ADD, MOTION, STYLE, SCREENS, SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(viewModel: PlaygroundViewModel) {
    val state = viewModel.uiState
    val chrome = LocalStudioChrome.current

    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
    var showExportDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (state.isPlayMode) chrome.artboardSurface else chrome.canvasBackdrop)
    ) {
        // 1. Full-bleed 2D Freeform Canvas with real screen-to-screen transitions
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
            label = "ScreenTransition",
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(
                    top = if (state.isPlayMode) 0.dp else 56.dp,
                    bottom = if (state.isPlayMode) 0.dp else 80.dp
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
                onOpenMotionInspector = { activeSheet = ActiveSheet.MOTION },
                onDuplicateNode = viewModel::duplicateNode,
                onBringToFront = viewModel::bringToFront,
                onDeleteNode = viewModel::deleteNode
            )
        }

        // 2. Minimal Single-Row Floating Top Bar (Edit Mode)
        AnimatedVisibility(
            visible = !state.isPlayMode,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Screen switcher pill
                Surface(
                    onClick = { activeSheet = ActiveSheet.SCREENS },
                    shape = RoundedCornerShape(chrome.pillRadius),
                    color = chrome.floatingChromeBg,
                    border = if (chrome.hairlineWidth > 0.dp) BorderStroke(chrome.hairlineWidth, chrome.hairline) else null,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = state.activeScreen.name,
                            color = chrome.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Switch screen",
                            tint = chrome.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Right action cluster: Settings, Gemini Export, Play
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopIconPill(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Studio Settings",
                        onClick = { activeSheet = ActiveSheet.SETTINGS }
                    )
                    TopIconPill(
                        icon = Icons.Rounded.AutoAwesome,
                        contentDescription = "Export to Gemini",
                        onClick = { showExportDialog = true }
                    )
                    Surface(
                        onClick = { viewModel.setPlayMode(true) },
                        shape = RoundedCornerShape(chrome.pillRadius),
                        color = chrome.accent,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = chrome.onAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Play",
                                color = chrome.onAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 3. Play Mode Floating Minimal Exit/Replay Pill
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
                color = chrome.floatingChromeBg.copy(alpha = 0.88f),
                border = BorderStroke(0.75.dp, chrome.hairline.copy(alpha = 0.6f)),
                shadowElevation = 6.dp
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
                        Icon(Icons.Rounded.Close, contentDescription = "Exit Play Mode", tint = chrome.textPrimary, modifier = Modifier.size(15.dp))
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

        // 4. Sleek Floating Bottom Dock (M3E Floating Toolbar / Apple HIG Capsule)
        AnimatedVisibility(
            visible = !state.isPlayMode,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(chrome.dockRadius),
                color = chrome.floatingChromeBg,
                border = if (chrome.hairlineWidth > 0.dp) BorderStroke(chrome.hairlineWidth, chrome.hairline) else null,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockButton(
                        icon = Icons.Rounded.Add,
                        label = "Add",
                        highlighted = true,
                        onClick = { activeSheet = ActiveSheet.ADD }
                    )
                    DockButton(
                        icon = Icons.Rounded.Tune,
                        label = "Motion",
                        enabled = state.selectedNode != null,
                        onClick = { activeSheet = ActiveSheet.MOTION }
                    )
                    DockButton(
                        icon = Icons.Rounded.Palette,
                        label = "Style",
                        enabled = state.selectedNode != null,
                        onClick = { activeSheet = ActiveSheet.STYLE }
                    )
                    DockButton(
                        icon = Icons.Rounded.Replay,
                        label = "Replay",
                        onClick = { viewModel.triggerReplay() }
                    )
                }
            }
        }
    }

    // Modal Bottom Sheets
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
                ActiveSheet.MOTION -> {
                    val node = state.selectedNode
                    if (node != null) {
                        MotionInspectorSheetContent(
                            node = node,
                            screens = state.screens,
                            onUpdate = { fn -> viewModel.updateNode(node.id, fn) },
                            onReplay = {
                                activeSheet = ActiveSheet.NONE
                                viewModel.triggerReplay()
                            }
                        )
                    } else {
                        Box(Modifier.fillMaxWidth().padding(24.dp)) {
                            Text("Tap any element on the canvas first.", color = chrome.textSecondary)
                        }
                    }
                }
                ActiveSheet.STYLE -> {
                    val node = state.selectedNode
                    if (node != null) {
                        StyleInspectorSheetContent(
                            node = node,
                            onApplyLanguage = { lang -> viewModel.applyLanguageToNode(node.id, lang) },
                            onUpdate = { fn -> viewModel.updateNode(node.id, fn) }
                        )
                    } else {
                        Box(Modifier.fillMaxWidth().padding(24.dp)) {
                            Text("Tap any element on the canvas first.", color = chrome.textSecondary)
                        }
                    }
                }
                ActiveSheet.SCREENS -> ScreensManagerSheetContent(
                    screens = state.screens,
                    activeScreenId = state.activeScreenId,
                    onSelectScreen = { id ->
                        viewModel.selectScreen(id)
                        activeSheet = ActiveSheet.NONE
                    },
                    onAddScreen = viewModel::addScreen,
                    onDeleteScreen = viewModel::deleteScreen,
                    onChangeTransition = viewModel::updateScreenTransition
                )
                ActiveSheet.SETTINGS -> StudioSettingsSheetContent(
                    shell = state.shell,
                    speedMultiplier = state.speedMultiplier,
                    snapToGrid = state.snapToGrid,
                    showDotGrid = state.showDotGrid,
                    activeTemplate = state.activeTemplate,
                    onSetShell = viewModel::setShell,
                    onSetSpeed = viewModel::setSpeed,
                    onToggleSnap = viewModel::toggleSnapToGrid,
                    onToggleDotGrid = viewModel::toggleDotGrid,
                    onLoadTemplate = { tpl ->
                        viewModel.loadTemplate(tpl)
                        activeSheet = ActiveSheet.NONE
                    }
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
    onClick: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = chrome.floatingChromeBg,
        border = if (chrome.hairlineWidth > 0.dp) BorderStroke(chrome.hairlineWidth, chrome.hairline) else null,
        shadowElevation = 4.dp,
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = chrome.textPrimary,
                modifier = Modifier.size(18.dp)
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
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(18.dp))
        Text(text = label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
