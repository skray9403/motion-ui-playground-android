package com.motionui.playground.engine

import com.motionui.playground.model.AnchorRect
import com.motionui.playground.model.AnchorSlot
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.SnapGuide
import com.motionui.playground.model.SnapResult
import com.motionui.playground.model.SpacingGuide
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.roundToInt

object CanvasSnapEngine {
    const val GRID_DP = 8f
    const val SNAP_THRESHOLD_DP = 7f
    const val MIN_NODE_WIDTH_DP = 44f
    const val MIN_NODE_HEIGHT_DP = 32f

    fun snapPosition(
        rawX: Float,
        rawY: Float,
        nodeWidth: Float,
        nodeHeight: Float,
        canvasWidth: Float,
        canvasHeight: Float,
        siblings: List<CanvasNode>,
        snapToGrid: Boolean
    ): SnapResult {
        var x = rawX.coerceIn(0f, (canvasWidth - nodeWidth).coerceAtLeast(0f))
        var y = rawY.coerceIn(0f, (canvasHeight - nodeHeight).coerceAtLeast(0f))
        val guides = mutableListOf<SnapGuide>()
        val spacingGuides = mutableListOf<SpacingGuide>()

        var snappedX = false
        var snappedY = false

        // 1. Canvas center alignment (highest priority, Figma-style)
        val canvasCenterX = canvasWidth / 2f
        val nodeCenterX = x + nodeWidth / 2f
        if (abs(nodeCenterX - canvasCenterX) <= SNAP_THRESHOLD_DP) {
            x = canvasCenterX - nodeWidth / 2f
            guides.add(SnapGuide(isVertical = true, positionDp = canvasCenterX, isCenterGuide = true))
            snappedX = true
        }

        val canvasCenterY = canvasHeight / 2f
        val nodeCenterY = y + nodeHeight / 2f
        if (abs(nodeCenterY - canvasCenterY) <= SNAP_THRESHOLD_DP) {
            y = canvasCenterY - nodeHeight / 2f
            guides.add(SnapGuide(isVertical = false, positionDp = canvasCenterY, isCenterGuide = true))
            snappedY = true
        }

        // 2. Sibling edge & center alignment
        for (other in siblings) {
            if (!snappedX) {
                val otherLeft = other.xDp
                val otherRight = other.xDp + other.widthDp
                val otherCenterX = other.xDp + other.widthDp / 2f
                when {
                    abs(x - otherLeft) <= SNAP_THRESHOLD_DP -> {
                        x = otherLeft
                        guides.add(SnapGuide(isVertical = true, positionDp = otherLeft))
                        snappedX = true
                    }
                    abs((x + nodeWidth) - otherRight) <= SNAP_THRESHOLD_DP -> {
                        x = otherRight - nodeWidth
                        guides.add(SnapGuide(isVertical = true, positionDp = otherRight))
                        snappedX = true
                    }
                    abs((x + nodeWidth / 2f) - otherCenterX) <= SNAP_THRESHOLD_DP -> {
                        x = otherCenterX - nodeWidth / 2f
                        guides.add(SnapGuide(isVertical = true, positionDp = otherCenterX))
                        snappedX = true
                    }
                }
            }
            if (!snappedY) {
                val otherTop = other.yDp
                val otherBottom = other.yDp + other.heightDp
                val otherCenterY = other.yDp + other.heightDp / 2f
                when {
                    abs(y - otherTop) <= SNAP_THRESHOLD_DP -> {
                        y = otherTop
                        guides.add(SnapGuide(isVertical = false, positionDp = otherTop))
                        snappedY = true
                    }
                    abs((y + nodeHeight) - otherBottom) <= SNAP_THRESHOLD_DP -> {
                        y = otherBottom - nodeHeight
                        guides.add(SnapGuide(isVertical = false, positionDp = otherBottom))
                        snappedY = true
                    }
                    abs((y + nodeHeight / 2f) - otherCenterY) <= SNAP_THRESHOLD_DP -> {
                        y = otherCenterY - nodeHeight / 2f
                        guides.add(SnapGuide(isVertical = false, positionDp = otherCenterY))
                        snappedY = true
                    }
                }
            }
        }

        // 3. Figma-style Equal-Distance Spacing Detection (Vertical & Horizontal)
        if (!snappedY && siblings.size >= 2) {
            val vSorted = siblings
                .filter { horizontalOverlap(x, x + nodeWidth, it.xDp, it.xDp + it.widthDp) }
                .sortedBy { it.yDp }
            if (vSorted.size >= 2) {
                for (i in 0 until vSorted.size - 1) {
                    val a = vSorted[i]
                    val b = vSorted[i + 1]
                    val refGap = b.yDp - (a.yDp + a.heightDp)
                    if (refGap > 2f) {
                        val expectedBelowB = b.yDp + b.heightDp + refGap
                        if (abs(y - expectedBelowB) <= SNAP_THRESHOLD_DP) {
                            y = expectedBelowB
                            snappedY = true
                            val crossX = x + nodeWidth / 2f
                            spacingGuides.add(
                                SpacingGuide(
                                    isVertical = true,
                                    startDp = a.yDp + a.heightDp,
                                    endDp = b.yDp,
                                    crossAxisDp = crossX,
                                    gapDp = refGap.roundToInt()
                                )
                            )
                            spacingGuides.add(
                                SpacingGuide(
                                    isVertical = true,
                                    startDp = b.yDp + b.heightDp,
                                    endDp = y,
                                    crossAxisDp = crossX,
                                    gapDp = refGap.roundToInt()
                                )
                            )
                            break
                        }
                        val expectedAboveA = a.yDp - refGap - nodeHeight
                        if (abs(y - expectedAboveA) <= SNAP_THRESHOLD_DP) {
                            y = expectedAboveA
                            snappedY = true
                            val crossX = x + nodeWidth / 2f
                            spacingGuides.add(
                                SpacingGuide(
                                    isVertical = true,
                                    startDp = y + nodeHeight,
                                    endDp = a.yDp,
                                    crossAxisDp = crossX,
                                    gapDp = refGap.roundToInt()
                                )
                            )
                            spacingGuides.add(
                                SpacingGuide(
                                    isVertical = true,
                                    startDp = a.yDp + a.heightDp,
                                    endDp = b.yDp,
                                    crossAxisDp = crossX,
                                    gapDp = refGap.roundToInt()
                                )
                            )
                            break
                        }
                    }
                }
            }
        }

        if (!snappedX && siblings.size >= 2) {
            val hSorted = siblings
                .filter { horizontalOverlap(y, y + nodeHeight, it.yDp, it.yDp + it.heightDp) }
                .sortedBy { it.xDp }
            if (hSorted.size >= 2) {
                for (i in 0 until hSorted.size - 1) {
                    val a = hSorted[i]
                    val b = hSorted[i + 1]
                    val refGap = b.xDp - (a.xDp + a.widthDp)
                    if (refGap > 2f) {
                        val expectedRightOfB = b.xDp + b.widthDp + refGap
                        if (abs(x - expectedRightOfB) <= SNAP_THRESHOLD_DP) {
                            x = expectedRightOfB
                            snappedX = true
                            val crossY = y + nodeHeight / 2f
                            spacingGuides.add(
                                SpacingGuide(
                                    isVertical = false,
                                    startDp = a.xDp + a.widthDp,
                                    endDp = b.xDp,
                                    crossAxisDp = crossY,
                                    gapDp = refGap.roundToInt()
                                )
                            )
                            spacingGuides.add(
                                SpacingGuide(
                                    isVertical = false,
                                    startDp = b.xDp + b.widthDp,
                                    endDp = x,
                                    crossAxisDp = crossY,
                                    gapDp = refGap.roundToInt()
                                )
                            )
                            break
                        }
                    }
                }
            }
        }

        // 4. Soft 8dp grid snap when no smart guide matched
        if (snapToGrid) {
            if (!snappedX) x = round(x / GRID_DP) * GRID_DP
            if (!snappedY) y = round(y / GRID_DP) * GRID_DP
        }

        return SnapResult(
            snappedX = x.coerceIn(0f, (canvasWidth - nodeWidth).coerceAtLeast(0f)),
            snappedY = y.coerceIn(0f, (canvasHeight - nodeHeight).coerceAtLeast(0f)),
            guides = guides,
            spacingGuides = spacingGuides
        )
    }

    fun resolveAnchorRect(
        slot: AnchorSlot,
        canvasW: Float,
        canvasH: Float,
        nodeW: Float,
        nodeH: Float,
        existingNodes: List<CanvasNode>,
        isDesktopOrTablet: Boolean
    ): AnchorRect {
        val effectiveSlot = if (slot == AnchorSlot.BOTTOM_NAV && isDesktopOrTablet) {
            AnchorSlot.LEFT_RAIL
        } else {
            slot
        }
        val hasBottomNav = existingNodes.any {
            it.anchorSlot == AnchorSlot.BOTTOM_NAV && !isDesktopOrTablet
        }
        val hasLeftRail = existingNodes.any {
            it.anchorSlot == AnchorSlot.LEFT_RAIL || (it.anchorSlot == AnchorSlot.BOTTOM_NAV && isDesktopOrTablet)
        }
        val railOffset = if (hasLeftRail) 88f else 0f

        return when (effectiveSlot) {
            AnchorSlot.TOP_BAR -> AnchorRect(
                xDp = railOffset,
                yDp = 0f,
                widthDp = (canvasW - railOffset).coerceAtLeast(120f),
                heightDp = nodeH.coerceIn(52f, 72f),
                resolvedSlot = AnchorSlot.TOP_BAR
            )
            AnchorSlot.BOTTOM_NAV -> AnchorRect(
                xDp = 0f,
                yDp = (canvasH - nodeH.coerceIn(56f, 76f)).coerceAtLeast(0f),
                widthDp = canvasW,
                heightDp = nodeH.coerceIn(56f, 76f),
                resolvedSlot = AnchorSlot.BOTTOM_NAV
            )
            AnchorSlot.LEFT_RAIL -> AnchorRect(
                xDp = 0f,
                yDp = 0f,
                widthDp = 84f,
                heightDp = canvasH,
                resolvedSlot = AnchorSlot.LEFT_RAIL
            )
            AnchorSlot.BOTTOM_RIGHT_FAB -> {
                val fabW = nodeW.coerceIn(56f, 144f)
                val fabH = nodeH.coerceIn(56f, 64f)
                val bottomClearance = if (hasBottomNav) 84f else 20f
                AnchorRect(
                    xDp = (canvasW - fabW - 16f).coerceAtLeast(0f),
                    yDp = (canvasH - fabH - bottomClearance).coerceAtLeast(0f),
                    widthDp = fabW,
                    heightDp = fabH,
                    resolvedSlot = AnchorSlot.BOTTOM_RIGHT_FAB
                )
            }
            AnchorSlot.FLOATING_BOTTOM -> {
                val barW = min(nodeW, canvasW - 32f).coerceAtLeast(200f)
                val barH = nodeH.coerceIn(56f, 72f)
                AnchorRect(
                    xDp = ((canvasW - barW) / 2f).coerceAtLeast(0f),
                    yDp = (canvasH - barH - 20f).coerceAtLeast(0f),
                    widthDp = barW,
                    heightDp = barH,
                    resolvedSlot = AnchorSlot.FLOATING_BOTTOM
                )
            }
            AnchorSlot.NONE -> AnchorRect(
                xDp = 16f + railOffset,
                yDp = 80f,
                widthDp = nodeW.coerceAtMost(canvasW - 32f),
                heightDp = nodeH,
                resolvedSlot = AnchorSlot.NONE
            )
        }
    }

    private fun horizontalOverlap(a1: Float, a2: Float, b1: Float, b2: Float): Boolean {
        return min(a2, b2) > max(a1, b1) - 24f
    }

    fun clampSize(
        rawW: Float,
        rawH: Float,
        nodeX: Float,
        nodeY: Float,
        canvasWidth: Float,
        canvasHeight: Float,
        snapToGrid: Boolean
    ): Pair<Float, Float> {
        val maxW = (canvasWidth - nodeX).coerceAtLeast(MIN_NODE_WIDTH_DP)
        val maxH = (canvasHeight - nodeY).coerceAtLeast(MIN_NODE_HEIGHT_DP)
        var w = rawW.coerceIn(MIN_NODE_WIDTH_DP, maxW)
        var h = rawH.coerceIn(MIN_NODE_HEIGHT_DP, maxH)
        if (snapToGrid) {
            w = (round(w / GRID_DP) * GRID_DP).coerceIn(MIN_NODE_WIDTH_DP, maxW)
            h = (round(h / GRID_DP) * GRID_DP).coerceIn(MIN_NODE_HEIGHT_DP, maxH)
        }
        return w to h
    }
}
