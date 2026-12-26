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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.SnapGuide
import com.motionui.playground.model.SpacingGuide
import com.motionui.playground.model.TapActionType
import com.motionui.playground.ui.theme.LocalStudioChrome
import kotlin.math.roundToInt

@Composable
fun FreeformCanvas(
    nodes: List<CanvasNode>,
    selectedNodeId: String?,
    draggingNodeId: String?,
    activeGuides: List<SnapGuide>,
    spacingGuides: List<SpacingGuide> = emptyList(),
    externalZoom: Float? = null,
    onZoomChange: ((Float) -> Unit)? = null,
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
    onOpenDesignInspector: () -> Unit,
    onOpenMotionInspector: () -> Unit,
    onDuplicateNode: (String) -> Unit,
    onDeleteNode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val density = LocalDensity.current

    var internalZoom by remember { mutableFloatStateOf(0.84f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val zoom = externalZoom ?: internalZoom
    val effectiveZoom = if (isPlayMode) 1f else zoom
    val effectivePanX = if (isPlayMode) 0f else panX
    val effectivePanY = if (isPlayMode) 0f else panY
    val currentZoomState by rememberUpdatedState(effectiveZoom)
    val isDraggingAnyNode by rememberUpdatedState(draggingNodeId != null)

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
                        if (!isDraggingAnyNode) {
                            val nextZoom = (currentZoomState * gestureZoom).coerceIn(0.32f, 2.2f)
                            if (onZoomChange != null) onZoomChange(nextZoom) else internalZoom = nextZoom
                            panX = (panX + pan.x).coerceIn(-900f, 900f)
                            panY = (panY + pan.y).coerceIn(-900f, 900f)
                        }
                    }
                }
            },
        contentAlignment = Alignment.TopCenter
    ) {
        // Artboard Frame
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
        ) {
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

            val visibleNodes = remember(nodes) { nodes.filter { it.isVisible }.sortedBy { it.zIndex } }
            visibleNodes.forEach { node ->
                val isSelected = !isPlayMode && node.id == selectedNodeId
                val isDragging = !isPlayMode && node.id == draggingNodeId
                var isPressed by remember(node.id) { mutableStateOf(false) }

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
                                detectTapGestures(onTap = { onSelectNode(node.id) })
                            }
                        }
                        .pointerInput(node.id, isPlayMode, node.isLocked) {
                            if (!isPlayMode && !node.isLocked) {
                                detectDragGestures(
                                    onDragStart = { onSelectNode(node.id) },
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

                    if (isSelected) {
                        val outlineColor = if (node.isLocked) chrome.textSecondary else chrome.accent
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(1.5.dp, outlineColor, RoundedCornerShape(6.dp))
                        )

                        if (node.isLocked) {
                            Surface(
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                                shape = CircleShape,
                                color = chrome.floatingChromeElevated
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = chrome.textSecondary,
                                    modifier = Modifier.padding(4.dp).size(12.dp)
                                )
                            }
                        } else {
                            SelectionHandleDot(Modifier.align(Alignment.TopStart).offset((-4).dp, (-4).dp), chrome.accent)
                            SelectionHandleDot(Modifier.align(Alignment.TopEnd).offset(4.dp, (-4).dp), chrome.accent)
                            SelectionHandleDot(Modifier.align(Alignment.BottomStart).offset((-4).dp, 4.dp), chrome.accent)

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(12.dp, 12.dp)
                                    .size(32.dp)
                                    .pointerInput(node.id) {
                                        detectDragGestures(
                                            onDragEnd = { onFinishDrag() },
                                            onDragCancel = { onFinishDrag() },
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
            }

            // Smart Alignment Guides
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

            // Equal-Distance Spacing Guides (Figma-style magenta brackets + dp pills)
            if (!isPlayMode && spacingGuides.isNotEmpty()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1550f)
                ) {
                    val cap = 5.dp.toPx()
                    spacingGuides.forEach { sg ->
                        val color = chrome.guideMagenta
                        if (sg.isVertical) {
                            val xPx = sg.crossAxisDp.dp.toPx()
                            val y1 = sg.startDp.dp.toPx()
                            val y2 = sg.endDp.dp.toPx()
                            drawLine(color, Offset(xPx, y1), Offset(xPx, y2), strokeWidth = 1.5.dp.toPx())
                            drawLine(color, Offset(xPx - cap, y1), Offset(xPx + cap, y1), strokeWidth = 1.5.dp.toPx())
                            drawLine(color, Offset(xPx - cap, y2), Offset(xPx + cap, y2), strokeWidth = 1.5.dp.toPx())
                        } else {
                            val yPx = sg.crossAxisDp.dp.toPx()
                            val x1 = sg.startDp.dp.toPx()
                            val x2 = sg.endDp.dp.toPx()
                            drawLine(color, Offset(x1, yPx), Offset(x2, yPx), strokeWidth = 1.5.dp.toPx())
                            drawLine(color, Offset(x1, yPx - cap), Offset(x1, yPx + cap), strokeWidth = 1.5.dp.toPx())
                            drawLine(color, Offset(x2, yPx - cap), Offset(x2, yPx + cap), strokeWidth = 1.5.dp.toPx())
                        }
                    }
                }
                spacingGuides.forEach { sg ->
                    val pillX = if (sg.isVertical) sg.crossAxisDp + 6f else (sg.startDp + sg.endDp) / 2f - 18f
                    val pillY = if (sg.isVertical) (sg.startDp + sg.endDp) / 2f - 9f else sg.crossAxisDp + 6f
                    Surface(
                        modifier = Modifier
                            .offset(pillX.dp, pillY.dp)
                            .zIndex(1600f),
                        shape = RoundedCornerShape(6.dp),
                        color = chrome.guideMagenta
                    ) {
                        Text(
                            text = "${sg.gapDp}dp",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            // Floating M3E Selection Pill or Live Coordinate HUD
            val selectedNode = visibleNodes.firstOrNull { it.id == selectedNodeId }
            if (!isPlayMode && selectedNode != null) {
                val barY = if (selectedNode.yDp > 56f) {
                    selectedNode.yDp - 46f
                } else {
                    (selectedNode.yDp + selectedNode.heightDp + 10f).coerceAtMost(canvasHeightDp - 46f)
                }
                val barX = (selectedNode.xDp + selectedNode.widthDp / 2f - 108f)
                    .coerceIn(8f, (canvasWidthDp - 224f).coerceAtLeast(8f))

                if (draggingNodeId == selectedNode.id) {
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
                    Surface(
                        modifier = Modifier
                            .offset(barX.dp, barY.dp)
                            .zIndex(2000f),
                        shape = RoundedCornerShape(999.dp),
                        color = chrome.floatingChromeElevated,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniActionButton(Icons.Rounded.Palette, "Design", chrome.accent, onOpenDesignInspector)
                            MiniActionButton(Icons.Rounded.Tune, "Motion", chrome.textPrimary, onOpenMotionInspector)
                            MiniActionButton(Icons.Rounded.ContentCopy, null, chrome.textPrimary) {
                                onDuplicateNode(selectedNode.id)
                            }
                            MiniActionButton(Icons.Rounded.DeleteOutline, null, chrome.danger) {
                                onDeleteNode(selectedNode.id)
                            }
                        }
                    }
                }
            }
        }

        // Reset Zoom/Pan Chip
        if (!isPlayMode && (zoom != 1f || panX != 0f || panY != 0f)) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 12.dp)
                    .clickable {
                        internalZoom = 1f
                        onZoomChange?.invoke(1f)
                        panX = 0f
                        panY = 0f
                    },
                shape = RoundedCornerShape(999.dp),
                color = chrome.floatingChromeElevated,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "${(zoom * 100).toInt()}% · Reset",
                    color = chrome.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Multi-Artboard Figma / FigCraft Flow Board View:
 * Shows every artboard on the active page side-by-side with live curved prototype arrows.
 */
@Composable
fun FlowBoardCanvas(
    screens: List<PlaygroundScreenModel>,
    activeScreenId: String,
    canvasWidthDp: Float,
    canvasHeightDp: Float,
    onSelectArtboard: (String) -> Unit,
    onAddArtboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    var zoom by remember { mutableFloatStateOf(0.46f) }
    var panX by remember { mutableFloatStateOf(24f) }
    var panY by remember { mutableFloatStateOf(40f) }

    val spacingDp = 72f
    val boardStrideDp = canvasWidthDp + spacingDp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(chrome.canvasBackdrop)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    zoom = (zoom * gestureZoom).coerceIn(0.28f, 1.25f)
                    panX = (panX + pan.x).coerceIn(-1600f, 1600f)
                    panY = (panY + pan.y).coerceIn(-1200f, 1200f)
                }
            }
    ) {
        // Infinite dot grid backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepPx = 24.dp.toPx()
            val dotRadius = 1.dp.toPx()
            var x = stepPx
            while (x < size.width) {
                var y = stepPx
                while (y < size.height) {
                    drawCircle(chrome.dotGridColor.copy(alpha = 0.7f), dotRadius, Offset(x, y))
                    y += stepPx
                }
                x += stepPx
            }
        }

        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = panX
                    translationY = panY
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                }
        ) {
            // Render each artboard side-by-side
            screens.forEachIndexed { idx, screen ->
                val boardX = idx * boardStrideDp
                val isActive = screen.id == activeScreenId

                Column(
                    modifier = Modifier
                        .offset(x = boardX.dp, y = 0.dp)
                        .width(canvasWidthDp.dp)
                ) {
                    // Artboard label header
                    Row(
                        modifier = Modifier
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isActive) chrome.accent else chrome.floatingChromeElevated)
                            .clickable { onSelectArtboard(screen.id) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = screen.name,
                            color = if (isActive) chrome.onAccent else chrome.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${screen.nodes.size} layers · ${screen.screenTransition.label}",
                            color = if (isActive) chrome.onAccent.copy(alpha = 0.8f) else chrome.textSecondary,
                            fontSize = 14.sp
                        )
                    }

                    // Scaled-preview Artboard Card (tap to jump into focus editing)
                    Box(
                        modifier = Modifier
                            .width(canvasWidthDp.dp)
                            .height(canvasHeightDp.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(chrome.artboardSurface)
                            .border(
                                width = if (isActive) 3.dp else 1.5.dp,
                                color = if (isActive) chrome.accent else chrome.hairline,
                                shape = RoundedCornerShape(28.dp)
                            )
                            .clickable { onSelectArtboard(screen.id) }
                    ) {
                        screen.nodes.filter { it.isVisible }.sortedBy { it.zIndex }.forEach { node ->
                            Box(
                                modifier = Modifier
                                    .offset(x = node.xDp.dp, y = node.yDp.dp)
                                    .width(node.widthDp.dp)
                                    .height(node.heightDp.dp)
                                    .graphicsLayer {
                                        alpha = node.opacity
                                        rotationZ = node.rotationDeg
                                    }
                            ) {
                                NodeSurfaceRenderer(node = node)
                            }
                        }
                    }
                }
            }

            // "+ New Artboard" card at the end of the row
            val addX = screens.size * boardStrideDp
            Surface(
                onClick = onAddArtboard,
                modifier = Modifier
                    .offset(x = addX.dp, y = 48.dp)
                    .width(220.dp)
                    .height(220.dp),
                shape = RoundedCornerShape(32.dp),
                color = chrome.floatingChromeBg
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Artboard",
                        tint = chrome.accent,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "New Artboard",
                        color = chrome.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Live Figma Prototype Noodle Connectors (curved Bézier arrows)
            val totalW = ((screens.size + 1) * boardStrideDp).coerceAtLeast(800f)
            Canvas(
                modifier = Modifier
                    .width(totalW.dp)
                    .height((canvasHeightDp + 80f).dp)
                    .zIndex(500f)
            ) {
                val headerOffsetPx = 48.dp.toPx()
                val stridePx = boardStrideDp.dp.toPx()
                val boardWPx = canvasWidthDp.dp.toPx()

                screens.forEachIndexed { srcIdx, srcScreen ->
                    srcScreen.nodes.filter {
                        it.isVisible && it.tapAction == TapActionType.NAVIGATE_SCREEN && it.targetScreenId != null
                    }.forEach { node ->
                        val dstIdx = screens.indexOfFirst { it.id == node.targetScreenId }
                        if (dstIdx >= 0 && dstIdx != srcIdx) {
                            val goingRight = dstIdx > srcIdx
                            val startX = srcIdx * stridePx + if (goingRight) {
                                (node.xDp + node.widthDp).dp.toPx()
                            } else {
                                node.xDp.dp.toPx()
                            }
                            val startY = headerOffsetPx + (node.yDp + node.heightDp / 2f).dp.toPx()
                            val endX = dstIdx * stridePx + if (goingRight) 0f else boardWPx
                            val endY = headerOffsetPx + 120.dp.toPx()

                            val ctrlOffset = 90.dp.toPx() * if (goingRight) 1f else -1f
                            val path = Path().apply {
                                moveTo(startX, startY)
                                cubicTo(
                                    startX + ctrlOffset, startY,
                                    endX - ctrlOffset, endY,
                                    endX, endY
                                )
                            }
                            drawPath(
                                path = path,
                                color = chrome.accent,
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawCircle(
                                color = chrome.accent,
                                radius = 7.dp.toPx(),
                                center = Offset(startX, startY)
                            )
                            drawCircle(
                                color = chrome.secondaryAccent,
                                radius = 8.dp.toPx(),
                                center = Offset(endX, endY)
                            )
                        }
                    }
                }
            }
        }

        // Flow Board status pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            shape = RoundedCornerShape(999.dp),
            color = chrome.floatingChromeElevated,
            shadowElevation = 4.dp
        ) {
            Text(
                text = "Flow Board · ${screens.size} artboards · Tap any artboard to edit",
                color = chrome.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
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
