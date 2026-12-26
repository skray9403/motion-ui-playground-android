package com.motionui.playground.engine

import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.model.PlaygroundSnapshot
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object ExportGenerator {
    private val json = Json { prettyPrint = true; encodeDefaults = true }

    fun toJson(snapshot: PlaygroundSnapshot): String = json.encodeToString(snapshot)

    fun toGeminiHandoffMarkdown(snapshot: PlaygroundSnapshot): String {
        val sb = StringBuilder()
        sb.appendLine("# Motion UI Playground — Gemini Android Handoff Spec (v2 Freeform)")
        sb.appendLine()
        sb.appendLine("Build this native Android Jetpack Compose app matching the exact 2D freeform coordinates, sizes, design languages, transitions, spring physics, and multi-screen navigation below.")
        sb.appendLine()
        sb.appendLine("- **App Shell:** ${snapshot.shell.label}")
        sb.appendLine("- **Artboard Size:** ${snapshot.canvasWidthDp.toInt()}dp × ${snapshot.canvasHeightDp.toInt()}dp")
        sb.appendLine("- **Playback Speed:** ${snapshot.speedMultiplier}x")
        sb.appendLine("- **Total Screens:** ${snapshot.screens.size}")
        sb.appendLine()

        snapshot.screens.forEachIndexed { sIdx, screen ->
            sb.appendLine("## Screen ${sIdx + 1}: ${screen.name}")
            sb.appendLine("- **Screen Transition:** `${screen.screenTransition.label}`")
            sb.appendLine("- **Elements (${screen.nodes.size}):**")
            sb.appendLine()
            screen.nodes.sortedBy { it.zIndex }.forEachIndexed { bIdx, node ->
                val lang = DesignLanguages.get(node.languageId)
                val (_, metrics) = SpringMath.sampleCurve(
                    stiffness = node.spring.stiffness,
                    dampingRatio = node.spring.dampingRatio,
                    mass = node.spring.mass
                )
                val targetName = node.targetScreenId?.let { tid ->
                    snapshot.screens.firstOrNull { it.id == tid }?.name
                }
                sb.appendLine("### ${bIdx + 1}. ${node.title} (${node.type.label})")
                sb.appendLine("- **2D Geometry:** `x=${node.xDp.toInt()}dp, y=${node.yDp.toInt()}dp, w=${node.widthDp.toInt()}dp, h=${node.heightDp.toInt()}dp, z=${node.zIndex}`")
                sb.appendLine("- **Design Language:** ${node.languageId.displayName} (radius=${node.cornerRadiusOverrideDp?.toInt() ?: lang.radiusDp}dp)")
                sb.appendLine("- **Enter / Exit Transition:** `${node.enterTransition.label}` / `${node.exitTransition.label}` (stagger delay: ${node.spring.delayMs}ms)")
                sb.appendLine("- **Spring Physics:** `spring(dampingRatio = ${"%.2f".format(node.spring.dampingRatio)}f, stiffness = ${node.spring.stiffness.toInt()}f)` | mass=${"%.1f".format(node.spring.mass)} | ${metrics.regime} (settle ~${metrics.settleMs}ms, overshoot ${metrics.overshootPct}%)")
                sb.appendLine("- **Press Scale:** `${"%.2f".format(node.pressScale)}f` | **Tap Action:** `${node.tapAction.label}`${if (targetName != null) " -> **$targetName**" else ""}")
                sb.appendLine()
            }
        }

        sb.appendLine("## Machine-Readable JSON Snapshot")
        sb.appendLine("```json")
        sb.appendLine(toJson(snapshot))
        sb.appendLine("```")
        return sb.toString()
    }
}
