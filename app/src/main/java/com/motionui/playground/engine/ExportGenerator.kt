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
        sb.appendLine("# Motion UI Studio — Gemini / FigCraft Handoff Spec (v3 M3E)")
        sb.appendLine()
        sb.appendLine("Build this native Android Jetpack Compose app matching the exact multi-page, multi-artboard, multi-layer geometry, visual styling, prototype links, and spring physics below.")
        sb.appendLine()
        sb.appendLine("- **Studio Shell:** ${snapshot.shell}")
        sb.appendLine("- **Artboard Frame:** ${snapshot.canvasWidthDp.toInt()}dp × ${snapshot.canvasHeightDp.toInt()}dp")
        sb.appendLine("- **Playback Speed:** ${snapshot.speedMultiplier}x")
        sb.appendLine("- **Pages:** ${snapshot.pages.size}")
        sb.appendLine()

        val allScreens = snapshot.pages.flatMap { it.screens }

        snapshot.pages.forEachIndexed { pIdx, page ->
            sb.appendLine("## Page ${pIdx + 1}: ${page.name} (${page.screens.size} artboards)")
            sb.appendLine()
            page.screens.forEachIndexed { sIdx, screen ->
                sb.appendLine("### Artboard ${sIdx + 1}: ${screen.name}")
                sb.appendLine("- **Screen Transition:** `${screen.screenTransition.label}`")
                if (screen.bgHex != null) sb.appendLine("- **Artboard Background:** `${screen.bgHex}`")
                sb.appendLine("- **Layers (${screen.nodes.size}):**")
                sb.appendLine()
                screen.nodes.sortedBy { it.zIndex }.forEachIndexed { lIdx, node ->
                    val lang = DesignLanguages.get(node.languageId)
                    val (_, metrics) = SpringMath.sampleCurve(
                        stiffness = node.spring.stiffness,
                        dampingRatio = node.spring.dampingRatio,
                        mass = node.spring.mass
                    )
                    val targetName = node.targetScreenId?.let { tid ->
                        allScreens.firstOrNull { it.id == tid }?.name
                    }
                    val flags = buildList {
                        if (!node.isVisible) add("HIDDEN")
                        if (node.isLocked) add("LOCKED")
                    }.joinToString(", ")
                    sb.appendLine("#### ${lIdx + 1}. ${node.layerName} — `${node.type.label}`${if (flags.isNotEmpty()) " [$flags]" else ""}")
                    sb.appendLine("- **Geometry:** `x=${node.xDp.toInt()}dp, y=${node.yDp.toInt()}dp, w=${node.widthDp.toInt()}dp, h=${node.heightDp.toInt()}dp, rot=${node.rotationDeg.toInt()}°, opacity=${(node.opacity * 100).toInt()}%, z=${node.zIndex}`")
                    sb.appendLine("- **Style:** ${node.languageId.displayName} | radius=${node.cornerRadiusOverrideDp?.toInt() ?: lang.radiusDp}dp${node.fillHex?.let { " | fill=$it" } ?: ""}${if (node.strokeWidthDp > 0f) " | stroke=${node.strokeWidthDp}dp ${node.strokeHex ?: ""}" else ""}")
                    sb.appendLine("- **Content:** title=\"${node.title}\"${if (node.subtitle.isNotBlank()) ", subtitle=\"${node.subtitle}\"" else ""}")
                    sb.appendLine("- **Motion:** Enter `${node.enterTransition.label}` / Exit `${node.exitTransition.label}` (delay ${node.spring.delayMs}ms) | `spring(dampingRatio = ${"%.2f".format(node.spring.dampingRatio)}f, stiffness = ${node.spring.stiffness.toInt()}f)` (${metrics.regime}, ~${metrics.settleMs}ms, +${metrics.overshootPct}%)")
                    sb.appendLine("- **Interaction:** Press `${"%.2f".format(node.pressScale)}x` | Tap `${node.tapAction.label}`${if (targetName != null) " -> **$targetName**" else ""}")
                    sb.appendLine()
                }
            }
        }

        sb.appendLine("## Machine-Readable JSON Snapshot")
        sb.appendLine("```json")
        sb.appendLine(toJson(snapshot))
        sb.appendLine("```")
        return sb.toString()
    }
}
