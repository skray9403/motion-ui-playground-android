package com.motionui.playground.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FlipToFront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.SnapGuide
import com.motionui.playground.ui.theme.LocalStudioChrome
import kotlin.math.roundToInt

@Composable
fun FreeformCanvas(
    nodes: List<CanvasNode>,
    selectedNodeId: String?,
    draggingNodeId: String?,
    activeGuides: List<SnapGuide>,
    canvasWidthDp: Float,
    canvasHeightDp: Float,
    isPlayMode: Boolean,
    showDotGrid: Boolean,
    replayTick: Int,
    speedMultiplier: Float,
    onSelectNode: (String?) -> Unit,
    onMoveNode: (String, Float, Float) -> Unit,
    onFinishDrag: () -> Unit,
    onResizeNode: (String, Float, Float) -> Unit,
    onPlayTap: (CanvasNode) -> Unit,
    onOpenMotionInspector: () -> Unit,
    onDuplicateNode: (String) -> Unit,
    onBringToFront: (String) -> Unit,
    onDeleteNode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val density = LocalDensity.current

    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val effectiveZoom = if (isPlayMode) 1f else zoom
    val effectivePanX = if (isPlayMode) 0f else panX
    val effectivePanY = if (isPlayMode) 0f else panY
    val currentZoomState by rememberUpdatedState(effectiveZoom)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isPlayMode) chrome.artboardSurface else chrome.canvasBackdrop)
            .pointerInput(isPlayMode) {
                if (!isPlayMode) {
                    detectTapGestures(onTap = { onSelectNode(null) })
                }
            }
            .pointerInput(isPlayMode) {
                if (!isPlayMode) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val nextZoom = (zoom * gestureZoom).coerceIn(0.6f, 2.0f)
                        zoom = nextZoom
                        panX = (panX + pan.x).coerceIn(-600f, 600f)
                        panY = (panY + pan.y).coerceIn(-800f, 800f)
                    }
                }
            },
        contentAlignment = Alignment.TopCenter
    ) {
        // Artboard surface
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = effectiveZoom
                    scaleY = effectiveZoom
                    translationX = effectivePanX
                    translationY = effectivePanY
                }
                .width(canvasWidthDp.dp)
                .height(canvasHeightDp.dp)
                .clip(RoundedCornerShape(if (isPlayMode) 0.dp else 28.dp))
                .background(chrome.artboardSurface)
                .then(
                    if (!isPlayMode) {
                        Modifier.border(
                            width = 1.dp,
                            color = chrome.hairline.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(28.dp)
                        )
                    } else Modifier
                )
        ) {
            // Subtle Figma dot grid in Edit Mode
            if (!isPlayMode && showDotGrid) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stepPx = 16.dp.toPx()
                    val dotRadius = 1.dp.toPx()
                    var x = stepPx
                    while (x < size.width) {
                        var y = stepPx
                        while (y < size.height) {
                            drawCircle(
                                color = chrome.dotGridColor,
                                radius = dotRadius,
                                center = Offset(x, y)
                            )
                            y += stepPx
                        }
                        x += stepPx
                    }
                }
            }

            // Render all freeform nodes sorted by zIndex
            val sortedNodes = remember(nodes) { nodes.sortedBy { it.zIndex } }
            sortedNodes.forEach { node ->
                val isSelected = !isPlayMode && node.id == selectedNodeId
                val isDragging = !isPlayMode && node.id == draggingNodeId
                var isPressed by remember(node.id) { mutableStateOf(false) }

                val nodeWidthPx = with(density) { node.widthDp.dp.toPx() }
                val nodeHeightPx = with(density) { node.heightDp.dp.toPx() }
                val xPx = with(density) { node.xDp.dp.toPx() }
                val yPx = with(density) { node.yDp.dp.toPx() }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                        .width(node.widthDp.dp)
                        .height(node.heightDp.dp)
                        .zIndex(if (isDragging) 1000f else node.zIndex.toFloat())
                        .pointerInput(node.id, isPlayMode) {
                            if (isPlayMode) {
                                detectTapGestures(
                                    onPress = {
                                        isPressed = true
                                        tryAwaitRelease()
                                        isPressed = false
                                    },
                                    onTap = { onPlayTap(node) }
                                )
                            } else {
                                detectTapGestures(
                                    onTap = { onSelectNode(node.id) }
                                )
                            }
                        }
                        .pointerInput(node.id, isPlayMode) {
                            if (!isPlayMode) {
                                detectDragGestures(
                                    onDragStart = {
                                        onSelectNode(node.id)
                                    },
                                    onDragEnd = { onFinishDrag() },
                                    onDragCancel = { onFinishDrag() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val dxDp = (dragAmount.x / density.density) / currentZoomState
                                        val dyDp = (dragAmount.y / density.density) / currentZoomState
                                        onMoveNode(node.id, dxDp, dyDp)
                                    }
                                )
                            }
                        }
                ) {
                    AnimatedCanvasNodeContent(
                        node = node,
                        replayTick = replayTick,
                        speedMultiplier = speedMultiplier,
                        isPressed = isPressed,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Figma selection bounding box + corner resize handles
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(
                                    width = 1.5.dp,
                                    color = chrome.accent,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )

                        // Visual corner handles (top-left, top-right, bottom-left)
                        SelectionHandleDot(Modifier.align(Alignment.TopStart).offset((-4).dp, (-4).dp), chrome.accent)
                        SelectionHandleDot(Modifier.align(Alignment.TopEnd).offset(4.dp, (-4).dp), chrome.accent)
                        SelectionHandleDot(Modifier.align(Alignment.BottomStart).offset((-4).dp, 4.dp), chrome.accent)

                        // Interactive bottom-right resize handle with generous 32dp thumb target
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(12.dp, 12.dp)
                                .size(32.dp)
                                .pointerInput(node.id) {
                                    detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val dwDp = (dragAmount.x / density.density) / currentZoomState
                                            val dhDp = (dragAmount.y / density.density) / currentZoomState
                                            onResizeNode(node.id, dwDp, dhDp)
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.dp, chrome.accent, CircleShape)
                            )
                        }
                    }
                }
            }

            // Figma Smart Alignment Guides
            if (!isPlayMode && activeGuides.isNotEmpty()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1500f)
                ) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    activeGuides.forEach { guide ->
                        val color = if (guide.isCenterGuide) chrome.guideMagenta else chrome.guideCyan
                        val posPx = guide.positionDp.dp.toPx()
                        if (guide.isVertical) {
                            drawLine(
                                color = color,
                                start = Offset(posPx, 0f),
                                end = Offset(posPx, size.height),
                                strokeWidth = 1.25.dp.toPx(),
                                pathEffect = if (guide.isCenterGuide) null else dash
                            )
                        } else {
                            drawLine(
                                color = color,
                                start = Offset(0f, posPx),
                                end = Offset(size.width, posPx),
                                strokeWidth = 1.25.dp.toPx(),
                                pathEffect = if (guide.isCenterGuide) null else dash
                            )
                        }
                    }
                }
            }

            // Floating mini-toolbar above/below selected element (only when not actively dragging)
            val selectedNode = nodes.firstOrNull { it.id == selectedNodeId }
            if (!isPlayMode && selectedNode != null) {
                val barY = if (selectedNode.yDp > 56f) {
                    selectedNode.yDp - 44f
                } else {
                    (selectedNode.yDp + selectedNode.heightDp + 10f).coerceAtMost(canvasHeightDp - 44f)
                }
                val barX = (selectedNode.xDp + selectedNode.widthDp / 2f - 102f)
                    .coerceIn(8f, (canvasWidthDp - 212f).coerceAtLeast(8f))

                if (draggingNodeId == selectedNode.id) {
                    // Live Figma coordinate HUD pill while dragging
                    Surface(
                        modifier = Modifier
                            .offset(barX.dp, barY.dp)
                            .zIndex(2000f),
                        shape = RoundedCornerShape(999.dp),
                        color = chrome.accent,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "${selectedNode.xDp.toInt()}, ${selectedNode.yDp.toInt()}  ·  ${selectedNode.widthDp.toInt()}×${selectedNode.heightDp.toInt()}",
                            color = chrome.onAccent,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    // Floating quick action pill for the selected node
                    Surface(
                        modifier = Modifier
                            .offset(barX.dp, barY.dp)
                            .zIndex(2000f),
                        shape = RoundedCornerShape(999.dp),
                        color = chrome.floatingChromeElevated,
                        shadowElevation = 8.dp,
                        border = if (chrome.hairlineWidth > 0.dp) {
                            androidx.compose.foundation.BorderStroke(chrome.hairlineWidth, chrome.hairline)
                        } else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniActionButton(
                                icon = Icons.Rounded.Tune,
                                label = "Motion",
                                tint = chrome.accent,
                                onClick = onOpenMotionInspector
                            )
                            MiniActionButton(
                                icon = Icons.Rounded.ContentCopy,
                                label = null,
                                tint = chrome.textPrimary,
                                onClick = { onDuplicateNode(selectedNode.id) }
                            )
                            MiniActionButton(
                                icon = Icons.Rounded.FlipToFront,
                                label = null,
                                tint = chrome.textPrimary,
                                onClick = { onBringToFront(selectedNode.id) }
                            )
                            MiniActionButton(
                                icon = Icons.Rounded.DeleteOutline,
                                label = null,
                                tint = Color(0xFFFF6B6B),
                                onClick = { onDeleteNode(selectedNode.id) }
                            )
                        }
                    }
                }
            }
        }

        // Floating Reset View pill whenever user zooms or pans
        if (!isPlayMode && (zoom != 1f || panX != 0f || panY != 0f)) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 12.dp)
                    .clickable {
                        zoom = 1f
                        panX = 0f
                        panY = 0f
                    },
                shape = RoundedCornerShape(999.dp),
                color = chrome.floatingChromeBg,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "${(zoom * 100).toInt()}% · Reset",
                    color = chrome.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun SelectionHandleDot(modifier: Modifier, accent: Color) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.5.dp, accent, CircleShape)
    )
}

@Composable
private fun MiniActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String?,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        if (label != null) {
            Text(
                text = label,
                color = tint,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
