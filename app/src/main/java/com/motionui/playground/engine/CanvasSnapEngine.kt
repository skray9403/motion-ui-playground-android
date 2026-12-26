package com.motionui.playground.engine

import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.SnapGuide
import com.motionui.playground.model.SnapResult
import kotlin.math.abs
import kotlin.math.round

object CanvasSnapEngine {
    const val GRID_DP = 8f
    const val SNAP_THRESHOLD_DP = 7f
    const val MIN_NODE_WIDTH_DP = 52f
    const val MIN_NODE_HEIGHT_DP = 36f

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

        // 3. Soft 8dp grid snap when no smart guide matched
        if (snapToGrid) {
            if (!snappedX) x = round(x / GRID_DP) * GRID_DP
            if (!snappedY) y = round(y / GRID_DP) * GRID_DP
        }

        return SnapResult(
            snappedX = x.coerceIn(0f, (canvasWidth - nodeWidth).coerceAtLeast(0f)),
            snappedY = y.coerceIn(0f, (canvasHeight - nodeHeight).coerceAtLeast(0f)),
            guides = guides
        )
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
