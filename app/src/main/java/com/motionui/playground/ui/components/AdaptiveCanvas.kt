package com.motionui.playground.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.AnchorSlot
import com.motionui.playground.model.AxisSizing
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.DeviceFramePreset
import com.motionui.playground.model.LayoutMode
import com.motionui.playground.ui.theme.LocalStudioChrome

@Composable
fun AdaptiveCanvas(
    nodes: List<CanvasNode>,
    selectedNodeId: String?,
    deviceFrame: DeviceFramePreset,
    layoutMode: LayoutMode,
    zoom: Float,
    isPlayMode: Boolean,
    replayTick: Int,
    speedMultiplier: Float,
    onSelectNode: (String?) -> Unit,
    onPlayTap: (CanvasNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val visibleNodes = nodes.filter { it.isVisible }.sortedBy { it.zIndex }
    val isDesktopOrTablet = deviceFrame.isDesktopOrTablet

    val topBar = visibleNodes.firstOrNull { it.anchorSlot == AnchorSlot.TOP_BAR }
    val leftRail = visibleNodes.firstOrNull {
        it.anchorSlot == AnchorSlot.LEFT_RAIL || (it.anchorSlot == AnchorSlot.BOTTOM_NAV && isDesktopOrTablet)
    }
    val bottomNav = visibleNodes.firstOrNull {
        (it.anchorSlot == AnchorSlot.BOTTOM_NAV && !isDesktopOrTablet) || it.anchorSlot == AnchorSlot.FLOATING_BOTTOM
    }
    val fab = visibleNodes.firstOrNull { it.anchorSlot == AnchorSlot.BOTTOM_RIGHT_FAB }
    val bodyNodes = visibleNodes.filter {
        it.id != topBar?.id && it.id != leftRail?.id && it.id != bottomNav?.id && it.id != fab?.id
    }

    val columns = when {
        layoutMode == LayoutMode.ADAPTIVE_GRID && deviceFrame.widthDp >= 1000f -> 3
        layoutMode == LayoutMode.ADAPTIVE_GRID || isDesktopOrTablet -> 2
        else -> 1
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isPlayMode) chrome.artboardSurface else chrome.canvasBackdrop)
            .clickable { if (!isPlayMode) onSelectNode(null) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = if (isPlayMode) 1f else zoom
                    scaleY = if (isPlayMode) 1f else zoom
                }
                .width(deviceFrame.widthDp.dp)
                .height(deviceFrame.heightDp.dp)
                .clip(RoundedCornerShape(if (isPlayMode) 0.dp else 28.dp))
                .background(chrome.artboardSurface)
                .border(
                    width = if (isPlayMode) 0.dp else 2.dp,
                    color = chrome.hairline,
                    shape = RoundedCornerShape(if (isPlayMode) 0.dp else 28.dp)
                )
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (leftRail != null) {
                    AdaptiveNodeWrapper(
                        node = leftRail,
                        isSelected = !isPlayMode && leftRail.id == selectedNodeId,
                        isPlayMode = isPlayMode,
                        replayTick = replayTick,
                        speedMultiplier = speedMultiplier,
                        onSelectNode = onSelectNode,
                        onPlayTap = onPlayTap,
                        modifier = Modifier
                            .width(84.dp)
                            .fillMaxHeight()
                    )
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (topBar != null) {
                        AdaptiveNodeWrapper(
                            node = topBar,
                            isSelected = !isPlayMode && topBar.id == selectedNodeId,
                            isPlayMode = isPlayMode,
                            replayTick = replayTick,
                            speedMultiplier = speedMultiplier,
                            onSelectNode = onSelectNode,
                            onPlayTap = onPlayTap,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(topBar.heightDp.coerceIn(52f, 72f).dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (columns == 1) {
                            bodyNodes.forEach { node ->
                                AdaptiveNodeWrapper(
                                    node = node,
                                    isSelected = !isPlayMode && node.id == selectedNodeId,
                                    isPlayMode = isPlayMode,
                                    replayTick = replayTick,
                                    speedMultiplier = speedMultiplier,
                                    onSelectNode = onSelectNode,
                                    onPlayTap = onPlayTap,
                                    modifier = adaptiveModifierFor(node)
                                )
                            }
                        } else {
                            bodyNodes.chunked(columns).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { node ->
                                        AdaptiveNodeWrapper(
                                            node = node,
                                            isSelected = !isPlayMode && node.id == selectedNodeId,
                                            isPlayMode = isPlayMode,
                                            replayTick = replayTick,
                                            speedMultiplier = speedMultiplier,
                                            onSelectNode = onSelectNode,
                                            onPlayTap = onPlayTap,
                                            modifier = Modifier
                                                .weight(1f)
                                                .then(
                                                    when (node.heightSizing) {
                                                        AxisSizing.HUG -> Modifier.wrapContentHeight()
                                                        else -> Modifier.height(node.heightDp.dp)
                                                    }
                                                )
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Box(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    if (bottomNav != null) {
                        AdaptiveNodeWrapper(
                            node = bottomNav,
                            isSelected = !isPlayMode && bottomNav.id == selectedNodeId,
                            isPlayMode = isPlayMode,
                            replayTick = replayTick,
                            speedMultiplier = speedMultiplier,
                            onSelectNode = onSelectNode,
                            onPlayTap = onPlayTap,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(bottomNav.heightDp.coerceIn(56f, 76f).dp)
                        )
                    }
                }
            }

            if (fab != null) {
                AdaptiveNodeWrapper(
                    node = fab,
                    isSelected = !isPlayMode && fab.id == selectedNodeId,
                    isPlayMode = isPlayMode,
                    replayTick = replayTick,
                    speedMultiplier = speedMultiplier,
                    onSelectNode = onSelectNode,
                    onPlayTap = onPlayTap,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = if (bottomNav != null) 84.dp else 20.dp)
                        .width(fab.widthDp.coerceIn(56f, 144f).dp)
                        .height(fab.heightDp.coerceIn(56f, 64f).dp)
                )
            }

            if (!isPlayMode) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.accentContainer
                ) {
                    Text(
                        text = "${deviceFrame.shortLabel} · ${if (columns > 1) "${columns}col" else "1col"}",
                        color = chrome.onAccentContainer,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

private fun adaptiveModifierFor(node: CanvasNode): Modifier {
    val wMod = when (node.widthSizing) {
        AxisSizing.FILL -> Modifier.fillMaxWidth()
        AxisSizing.HUG -> Modifier.wrapContentWidth()
        AxisSizing.FIXED -> Modifier.width(node.widthDp.dp)
    }
    val hMod = when (node.heightSizing) {
        AxisSizing.HUG -> Modifier.wrapContentHeight()
        else -> Modifier.height(node.heightDp.dp)
    }
    return wMod.then(hMod)
}

@Composable
private fun AdaptiveNodeWrapper(
    node: CanvasNode,
    isSelected: Boolean,
    isPlayMode: Boolean,
    replayTick: Int,
    speedMultiplier: Float,
    onSelectNode: (String?) -> Unit,
    onPlayTap: (CanvasNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    Box(
        modifier = modifier
            .then(
                if (isSelected) Modifier.border(2.dp, chrome.accent, RoundedCornerShape(10.dp))
                else Modifier
            )
            .clickable {
                if (isPlayMode) onPlayTap(node) else onSelectNode(node.id)
            }
    ) {
        AnimatedCanvasNodeContent(
            node = node,
            replayTick = replayTick,
            speedMultiplier = speedMultiplier,
            isPressed = false,
            modifier = Modifier.fillMaxSize()
        )
    }
}
