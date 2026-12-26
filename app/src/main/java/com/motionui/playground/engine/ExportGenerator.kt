package com.motionui.playground.engine

import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.model.ExportFormat
import com.motionui.playground.model.LayoutWidth
import com.motionui.playground.model.PlaygroundAppState
import com.motionui.playground.model.PlaygroundBlock
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.TapActionType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object ExportGenerator {
    val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun generate(state: PlaygroundAppState, format: ExportFormat): String {
        val activeScreen = state.screens.getOrNull(state.activeScreenIndex)
            ?: state.screens.firstOrNull()
            ?: PlaygroundScreenModel("scr_1", "Screen 1")

        return when (format) {
            ExportFormat.GEMINI -> generateGeminiSpec(state)
            ExportFormat.JSON -> json.encodeToString(state)
            ExportFormat.COMPOSE -> generateCompose(activeScreen)
            ExportFormat.SWIFTUI -> generateSwiftUi(activeScreen)
        }
    }

    private fun generateGeminiSpec(state: PlaygroundAppState): String {
        val flows = buildList {
            for (scr in state.screens) {
                for (blk in scr.blocks) {
                    val act = blk.tapAction ?: continue
                    when (act.type) {
                        TapActionType.NAVIGATE -> {
                            val dst = state.screens.find { it.id == act.targetScreenId }?.name ?: "Screen"
                            val tr = (act.transitionOverride ?: state.screenTransition).label
                            add("- **${scr.name}** -> tap `${blk.label}` (${blk.type.id}) -> navigate to **$dst** via **$tr**")
                        }
                        TapActionType.BACK -> {
                            val tr = (act.transitionOverride ?: state.screenTransition).label
                            add("- **${scr.name}** -> tap `${blk.label}` (${blk.type.id}) -> **Go Back** via **$tr**")
                        }
                        TapActionType.SHEET -> {
                            add("- **${scr.name}** -> tap `${blk.label}` (${blk.type.id}) -> open Bottom Sheet: \"${act.sheetTitle ?: blk.label}\"")
                        }
                        TapActionType.TOAST -> {
                            add("- **${scr.name}** -> tap `${blk.label}` (${blk.type.id}) -> show Toast: \"${act.toastMessage ?: blk.label}\"")
                        }
                        TapActionType.NONE -> Unit
                    }
                }
            }
        }

        val screenSections = state.screens.mapIndexed { sIdx, scr ->
            val lines = scr.blocks.mapIndexed { idx, b ->
                val vis = DesignLanguages.get(b.visualId)
                val motId = b.motionId ?: b.visualId
                val mot = DesignLanguages.get(motId)
                val springDesc = b.customSpring?.let {
                    "Custom Spring(dampingRatio=${"%.2f".format(it.dampingRatio)}f, stiffness=${it.stiffness.toInt()}f, mass=${"%.2f".format(it.mass)})"
                } ?: "${mot.id.shortName} (${mot.composeRef})"
                val exit = (b.exitTransition ?: b.enterTransition).label
                val delay = if (b.delayMs > 0) ", delay=${b.delayMs}ms" else ""
                val span = if (b.layoutWidth == LayoutWidth.HALF) "Half/2-Col" else "Full"
                "  ${idx + 1}. **${b.label}** (`${b.type.id}`, $span) — Visual: ${vis.id.shortName} | Motion: $springDesc | Enter: ${b.enterTransition.label}, Exit: $exit$delay"
            }.joinToString("\n").ifEmpty { "  _(empty)_" }
            "### Screen ${sIdx + 1}: ${scr.name} (${scr.blocks.size} elements)\n$lines"
        }.joinToString("\n\n")

        val jsonPayload = json.encodeToString(state)

        return buildString {
            appendLine("# Native Android UI & Motion Spec (Exported from Motion UI Playground)")
            appendLine()
            appendLine("Build this multi-screen interactive UI faithfully with the exact visual language tokens, spring physics, enter/exit transitions, stagger delays, and tap navigation flows below.")
            appendLine()
            appendLine("- **App Shell:** ${state.shell.displayName}")
            appendLine("- **Default Screen Transition:** ${state.screenTransition.label} (`${state.screenTransition.id}`)")
            appendLine("- **Screens:** ${state.screens.joinToString(" · ") { it.name }}")
            appendLine()
            appendLine("## Interactive Navigation & Tap Flows")
            if (flows.isEmpty()) {
                appendLine("- No custom tap actions wired.")
            } else {
                flows.forEach { appendLine(it) }
            }
            appendLine()
            appendLine("## Screen Breakdown")
            appendLine(screenSections)
            appendLine()
            appendLine("## Machine-Readable App Spec (JSON)")
            appendLine("```json")
            appendLine(jsonPayload)
            appendLine("```")
        }
    }

    private fun composeSpringExpr(b: PlaygroundBlock): String {
        val custom = b.customSpring
        if (custom != null) {
            return "spring(dampingRatio = ${"%.2f".format(custom.dampingRatio)}f, stiffness = ${custom.stiffness.toInt()}f)"
        }
        return DesignLanguages.get(b.motionId ?: b.visualId).composeRef
    }

    private fun generateCompose(screen: PlaygroundScreenModel): String {
        val safeName = screen.name.replace(Regex("[^A-Za-z0-9]"), "").ifEmpty { "PlaygroundScreen" }
        val body = screen.blocks.mapIndexed { idx, b ->
            val vis = DesignLanguages.get(b.visualId)
            val springExpr = composeSpringExpr(b)
            """        // ${idx + 1}. ${b.type.label} (${vis.id.shortName}, Enter: ${b.enterTransition.label}, Delay: ${b.delayMs}ms)
        StudioBlock(
            title = "${b.label.replace("\"", "\\\"")}",
            cornerRadius = ${vis.radiusDp}.dp,
            motionSpec = $springExpr
        )"""
        }.joinToString("\n\n")

        return """import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ${safeName}Screen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
$body
    }
}"""
    }

    private fun generateSwiftUi(screen: PlaygroundScreenModel): String {
        val safeName = screen.name.replace(Regex("[^A-Za-z0-9]"), "").ifEmpty { "PlaygroundView" }
        val body = screen.blocks.mapIndexed { idx, b ->
            val vis = DesignLanguages.get(b.visualId)
            val mot = DesignLanguages.get(b.motionId ?: b.visualId)
            val springExpr = b.customSpring?.let {
                ".interpolatingSpring(mass: ${"%.2f".format(it.mass)}, stiffness: ${it.stiffness.toInt()}, damping: ${"%.1f".format(2 * it.dampingRatio * kotlin.math.sqrt(it.stiffness * it.mass))})"
            } ?: mot.swiftUiRef
            """            // ${idx + 1}. ${b.type.label} (${vis.id.shortName})
            StudioBlockView(title: "${b.label.replace("\"", "\\\"")}", radius: ${vis.radiusDp})
                .animation($springExpr, value: isActive)"""
        }.joinToString("\n\n")

        return """import SwiftUI

struct $safeName: View {
    @State private var isActive = false

    var body: some View {
        VStack(spacing: 12) {
$body
        }
        .padding(16)
    }
}"""
    }
}
