package com.motionui.playground.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.BlockType
import com.motionui.playground.model.LayoutWidth
import com.motionui.playground.model.PlaygroundBlock
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.ShellDesign
import com.motionui.playground.model.TapActionType
import com.motionui.playground.model.TransitionId
import com.motionui.playground.state.PlaygroundViewModel
import com.motionui.playground.state.StarterTemplate
import com.motionui.playground.ui.components.AnimatedPlaygroundBlock
import com.motionui.playground.ui.components.ElementInspectorSheet
import com.motionui.playground.ui.components.ExportAndImportSheet
import com.motionui.playground.ui.theme.LocalShellTokens
import com.motionui.playground.ui.theme.PlaygroundShellTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundRootScreen(viewModel: PlaygroundViewModel) {
    val state by viewModel.state.collectAsState()
    val playMode by viewModel.playMode.collectAsState()
    val selectedUid by viewModel.selectedUid.collectAsState()
    val navHistory by viewModel.navHistory.collectAsState()
    val transitionOverride by viewModel.activeTransitionOverride.collectAsState()
    val liveToast by viewModel.liveToast.collectAsState()
    val liveSheetTitle by viewModel.liveSheetTitle.collectAsState()
    val replayNonce by viewModel.replayNonce.collectAsState()

    var paletteOpen by remember { mutableStateOf(false) }
    var exportOpen by remember { mutableStateOf(false) }
    var inspectorOpen by remember { mutableStateOf(false) }

    LaunchedEffect(liveToast) {
        if (liveToast != null) {
            delay(2200)
            viewModel.dismissToast()
        }
    }

    val activeScreen = state.screens.getOrNull(state.activeScreenIndex)
        ?: state.screens.firstOrNull()
        ?: PlaygroundScreenModel("scr_1", "Screen 1")

    val selectedBlock = activeScreen.blocks.find { it.uid == selectedUid }

    PlaygroundShellTheme(shell = state.shell) {
        val shell = LocalShellTokens.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(shell.bg)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Surface(
                    color = shell.surface,
                    border = if (shell.cardBorderWidth > 0.dp) BorderStroke(shell.cardBorderWidth, shell.divider) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Motion UI Playground",
                                    color = shell.text,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (playMode) "LIVE APP MODE · 120Hz Native" else "Tap any block to inspect · Drag/reorder",
                                    color = if (playMode) shell.primary else shell.textMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                // Play / Edit toggle
                                Surface(
                                    color = if (playMode) shell.primaryContainer else shell.primary,
                                    shape = RoundedCornerShape(shell.controlRadius),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(shell.controlRadius))
                                        .clickable { viewModel.togglePlayMode() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (playMode) Icons.Rounded.Edit else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = if (playMode) shell.onPrimaryContainer else shell.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (playMode) "Edit" else "Play",
                                            color = if (playMode) shell.onPrimaryContainer else shell.onPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                // Export for Gemini
                                Surface(
                                    color = shell.surfaceHigh,
                                    shape = RoundedCornerShape(shell.controlRadius),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(shell.controlRadius))
                                        .clickable { exportOpen = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "Export for Gemini",
                                            tint = shell.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Gemini",
                                            color = shell.text,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        // Shell + Speed + Starters strip
                        if (!playMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShellDesign.entries.forEach { design ->
                                    PillChip(
                                        label = design.displayName,
                                        active = state.shell == design,
                                        onClick = { viewModel.setShell(design) }
                                    )
                                }
                                listOf(1f, 0.5f, 0.25f).forEach { spd ->
                                    PillChip(
                                        label = "${spd}×",
                                        active = state.speedFactor == spd,
                                        onClick = { viewModel.setSpeed(spd) }
                                    )
                                }
                                StarterTemplate.entries.forEach { tpl ->
                                    PillChip(
                                        label = tpl.label,
                                        active = false,
                                        onClick = { viewModel.loadStarter(tpl) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Multi-Screen Switcher & Screen Transition Strip
                if (!playMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(shell.surfaceLowest)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.screens.forEachIndexed { idx, scr ->
                            PillChip(
                                label = "${scr.name} (${scr.blocks.size})",
                                active = idx == state.activeScreenIndex,
                                onClick = { viewModel.selectScreen(idx) }
                            )
                        }
                        PillChip(
                            label = "+ Screen",
                            active = false,
                            onClick = { viewModel.addScreen() }
                        )
                        PillChip(
                            label = "↻ Replay",
                            active = false,
                            onClick = { viewModel.replayAnimations() }
                        )
                    }
                } else if (navHistory.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(shell.surfaceLowest)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = shell.surfaceHigh,
                            shape = RoundedCornerShape(shell.controlRadius),
                            modifier = Modifier
                                .clip(RoundedCornerShape(shell.controlRadius))
                                .clickable { viewModel.navigateBack() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = shell.text, modifier = Modifier.size(15.dp))
                                Text("Back (${navHistory.size})", color = shell.text, fontSize = 12.sp)
                            }
                        }
                        IconButton(onClick = { viewModel.replayAnimations() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Replay", tint = shell.textMuted)
                        }
                    }
                }

                // Main Interactive Multi-Screen Canvas
                val effectiveScreenTr = transitionOverride ?: state.screenTransition
                val durationMs = (240 / state.speedFactor).toInt().coerceIn(120, 900)

                AnimatedContent(
                    targetState = activeScreen,
                    transitionSpec = {
                        when (effectiveScreenTr) {
                            TransitionId.SLIDE_PUSH ->
                                (slideInHorizontally(tween(durationMs)) { it / 2 } + fadeIn(tween(durationMs))) togetherWith
                                    (slideOutHorizontally(tween(durationMs)) { -it / 3 } + fadeOut(tween(durationMs)))
                            TransitionId.SHEET_RISE ->
                                (slideInVertically(tween(durationMs)) { it / 2 } + fadeIn(tween(durationMs))) togetherWith
                                    fadeOut(tween(durationMs))
                            TransitionId.CONTAINER_MORPH ->
                                (scaleIn(tween(durationMs), initialScale = 0.88f) + fadeIn(tween(durationMs))) togetherWith
                                    (scaleOut(tween(durationMs), targetScale = 1.06f) + fadeOut(tween(durationMs)))
                            else ->
                                (fadeIn(tween(durationMs)) + scaleIn(tween(durationMs), initialScale = 0.96f)) togetherWith
                                    fadeOut(tween(durationMs))
                        }
                    },
                    label = "screenTransition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { screen ->
                    if (screen.blocks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Canvas is empty", color = shell.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Tap + Add Element below to plug components into this screen.",
                                    color = shell.textMuted,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Pair consecutive HALF-width blocks into 2-column rows
                            var idx = 0
                            while (idx < screen.blocks.size) {
                                val current = screen.blocks[idx]
                                val next = screen.blocks.getOrNull(idx + 1)
                                if (current.layoutWidth == LayoutWidth.HALF && next?.layoutWidth == LayoutWidth.HALF) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CanvasBlockWrapper(
                                            block = current,
                                            index = idx,
                                            total = screen.blocks.size,
                                            selected = !playMode && current.uid == selectedUid,
                                            playMode = playMode,
                                            speedFactor = state.speedFactor,
                                            replayNonce = replayNonce,
                                            screens = state.screens,
                                            onSelect = {
                                                viewModel.selectBlock(current.uid)
                                                inspectorOpen = true
                                            },
                                            onMoveUp = { viewModel.moveBlock(idx, idx - 1) },
                                            onMoveDown = { viewModel.moveBlock(idx, idx + 1) },
                                            onToggleWidth = {
                                                viewModel.updateBlock(current.uid) {
                                                    it.copy(layoutWidth = LayoutWidth.FULL)
                                                }
                                            },
                                            onDuplicate = { viewModel.duplicateBlock(current.uid) },
                                            onDelete = { viewModel.removeBlock(current.uid) },
                                            onTriggerAction = { viewModel.executeTapAction(it) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        val nextIdx = idx + 1
                                        CanvasBlockWrapper(
                                            block = next,
                                            index = nextIdx,
                                            total = screen.blocks.size,
                                            selected = !playMode && next.uid == selectedUid,
                                            playMode = playMode,
                                            speedFactor = state.speedFactor,
                                            replayNonce = replayNonce,
                                            screens = state.screens,
                                            onSelect = {
                                                viewModel.selectBlock(next.uid)
                                                inspectorOpen = true
                                            },
                                            onMoveUp = { viewModel.moveBlock(nextIdx, nextIdx - 1) },
                                            onMoveDown = { viewModel.moveBlock(nextIdx, nextIdx + 1) },
                                            onToggleWidth = {
                                                viewModel.updateBlock(next.uid) {
                                                    it.copy(layoutWidth = LayoutWidth.FULL)
                                                }
                                            },
                                            onDuplicate = { viewModel.duplicateBlock(next.uid) },
                                            onDelete = { viewModel.removeBlock(next.uid) },
                                            onTriggerAction = { viewModel.executeTapAction(it) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    idx += 2
                                } else {
                                    val curIdx = idx
                                    CanvasBlockWrapper(
                                        block = current,
                                        index = curIdx,
                                        total = screen.blocks.size,
                                        selected = !playMode && current.uid == selectedUid,
                                        playMode = playMode,
                                        speedFactor = state.speedFactor,
                                        replayNonce = replayNonce,
                                        screens = state.screens,
                                        onSelect = {
                                            viewModel.selectBlock(current.uid)
                                            inspectorOpen = true
                                        },
                                        onMoveUp = { viewModel.moveBlock(curIdx, curIdx - 1) },
                                        onMoveDown = { viewModel.moveBlock(curIdx, curIdx + 1) },
                                        onToggleWidth = {
                                            viewModel.updateBlock(current.uid) {
                                                it.copy(
                                                    layoutWidth = if (it.layoutWidth == LayoutWidth.FULL) LayoutWidth.HALF else LayoutWidth.FULL
                                                )
                                            }
                                        },
                                        onDuplicate = { viewModel.duplicateBlock(current.uid) },
                                        onDelete = { viewModel.removeBlock(current.uid) },
                                        onTriggerAction = { viewModel.executeTapAction(it) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    idx += 1
                                }
                            }
                            Spacer(Modifier.height(72.dp))
                        }
                    }
                }

                // Bottom Action Bar in Edit Mode
                if (!playMode) {
                    Surface(
                        color = shell.surface,
                        border = if (shell.cardBorderWidth > 0.dp) BorderStroke(shell.cardBorderWidth, shell.divider) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { paletteOpen = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = shell.primary,
                                    contentColor = shell.onPrimary
                                ),
                                shape = RoundedCornerShape(shell.controlRadius),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(" Add Element", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            if (selectedBlock != null) {
                                Button(
                                    onClick = { inspectorOpen = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = shell.primaryContainer,
                                        contentColor = shell.onPrimaryContainer
                                    ),
                                    shape = RoundedCornerShape(shell.controlRadius),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(" Inspect & Motion", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Live Toast Overlay
            AnimatedVisibility(
                visible = liveToast != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 84.dp)
            ) {
                Surface(
                    color = shell.primaryContainer,
                    shape = RoundedCornerShape(999.dp),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = liveToast ?: "",
                        color = shell.onPrimaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }

            // Live Interactive Bottom Sheet Overlay (triggered by Play Mode tap actions)
            if (liveSheetTitle != null) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.dismissSheet() },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = shell.surface,
                    contentColor = shell.text
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(liveSheetTitle ?: "", color = shell.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Interactive native bottom sheet triggered from your prototype action.",
                            color = shell.textMuted,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = {
                                val title = liveSheetTitle ?: "Action"
                                viewModel.dismissSheet()
                                viewModel.showToast("$title confirmed")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = shell.primary,
                                contentColor = shell.onPrimary
                            ),
                            shape = RoundedCornerShape(shell.controlRadius),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Confirm Action")
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }

            // Component Palette Bottom Sheet
            if (paletteOpen) {
                ModalBottomSheet(
                    onDismissRequest = { paletteOpen = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = shell.surface,
                    contentColor = shell.text
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "PLUG ELEMENT ONTO ${activeScreen.name.uppercase()}",
                            color = shell.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        BlockType.entries.forEach { blockType ->
                            Surface(
                                color = shell.surfaceHigh,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        viewModel.addBlock(blockType)
                                        paletteOpen = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(blockType.label, color = shell.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        Text(blockType.defaultTitle, color = shell.textMuted, fontSize = 11.sp)
                                    }
                                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = shell.primary)
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }

            // Element Inspector Bottom Sheet
            if (inspectorOpen && selectedBlock != null && !playMode) {
                ElementInspectorSheet(
                    block = selectedBlock,
                    screens = state.screens,
                    activeScreenId = activeScreen.id,
                    defaultScreenTransition = state.screenTransition,
                    onUpdate = { transform -> viewModel.updateBlock(selectedBlock.uid, transform) },
                    onTestAction = { viewModel.executeTapAction(selectedBlock) },
                    onDismiss = { inspectorOpen = false }
                )
            }

            // Export for Gemini & Import Bottom Sheet
            if (exportOpen) {
                ExportAndImportSheet(
                    state = state,
                    onImportJson = { viewModel.importJson(it) },
                    onNotify = { viewModel.showToast(it) },
                    onDismiss = { exportOpen = false }
                )
            }
        }
    }
}

@Composable
private fun CanvasBlockWrapper(
    block: PlaygroundBlock,
    index: Int,
    total: Int,
    selected: Boolean,
    playMode: Boolean,
    speedFactor: Float,
    replayNonce: Int,
    screens: List<PlaygroundScreenModel>,
    onSelect: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleWidth: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onTriggerAction: (PlaygroundBlock) -> Unit,
    modifier: Modifier = Modifier
) {
    val shell = LocalShellTokens.current
    val actionBadge = when (block.tapAction?.type) {
        TapActionType.NAVIGATE -> "→ ${screens.find { it.id == block.tapAction.targetScreenId }?.name ?: "Screen"}"
        TapActionType.BACK -> "← Back"
        TapActionType.SHEET -> "Sheet"
        TapActionType.TOAST -> "Toast"
        else -> null
    }

    Surface(
        color = if (selected) shell.surface else Color.Transparent,
        border = if (selected) BorderStroke(1.5.dp, shell.primary) else null,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .then(if (!playMode) Modifier.clickable(onClick = onSelect) else Modifier)
    ) {
        Column(modifier = Modifier.padding(if (playMode) 0.dp else 6.dp)) {
            if (!playMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${index + 1}. ${block.visualId.shortName} · ${block.enterTransition.label}",
                            color = shell.textMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (actionBadge != null) {
                            Surface(color = shell.primaryContainer, shape = RoundedCornerShape(999.dp)) {
                                Text(
                                    text = actionBadge,
                                    color = shell.onPrimaryContainer,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MiniIconBtn(Icons.Rounded.ViewColumn, "Toggle 2-col", onToggleWidth)
                        if (index > 0) MiniIconBtn(Icons.Rounded.ArrowUpward, "Move up", onMoveUp)
                        if (index < total - 1) MiniIconBtn(Icons.Rounded.ArrowDownward, "Move down", onMoveDown)
                        MiniIconBtn(Icons.Rounded.ContentCopy, "Duplicate", onDuplicate)
                        MiniIconBtn(Icons.Rounded.Delete, "Delete", onDelete, tint = Color(0xFFF87171))
                    }
                }
            }

            AnimatedPlaygroundBlock(
                block = block,
                speedFactor = speedFactor,
                replayNonce = replayNonce,
                playMode = playMode,
                onTriggerAction = onTriggerAction
            )
        }
    }
}

@Composable
private fun MiniIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit,
    tint: Color? = null
) {
    val shell = LocalShellTokens.current
    Icon(
        imageVector = icon,
        contentDescription = desc,
        tint = tint ?: shell.textMuted,
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(3.dp)
    )
}

@Composable
private fun PillChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val shell = LocalShellTokens.current
    Surface(
        color = if (active) shell.primaryContainer else shell.surfaceHigh,
        shape = RoundedCornerShape(shell.controlRadius),
        modifier = Modifier
            .clip(RoundedCornerShape(shell.controlRadius))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (active) shell.onPrimaryContainer else shell.text,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
