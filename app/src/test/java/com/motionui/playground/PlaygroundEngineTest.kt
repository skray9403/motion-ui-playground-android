package com.motionui.playground

import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.data.DriveKitRepository
import com.motionui.playground.model.DriveUrlUtils
import com.motionui.playground.engine.CanvasSnapEngine
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.engine.SpringMath
import com.motionui.playground.model.AlignMode
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.DesignPage
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.PlaygroundSnapshot
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.model.SpringConfig
import com.motionui.playground.model.TransitionPreset
import com.motionui.playground.state.PlaygroundViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaygroundEngineTest {

    @Test
    fun nineDesignLanguagesOnly_noXiaomiOrOneUi() {
        val all = DesignLanguages.all
        assertEquals(9, all.size)
        val joined = LanguageId.entries.joinToString(" ") { it.displayName.lowercase() }
        assertFalse(joined.contains("xiaomi"))
        assertFalse(joined.contains("miuix"))
        assertFalse(joined.contains("one ui"))
        assertFalse(joined.contains("samsung"))
    }

    @Test
    fun rk4SpringMath_convergesAndClassifiesRegime() {
        val (samples, metrics) = SpringMath.sampleCurve(
            stiffness = 380f,
            dampingRatio = 0.72f,
            mass = 1.0f
        )
        assertTrue(samples.size >= 90)
        assertTrue(samples.last().value in 0.95f..1.05f)
        assertTrue(metrics.regime.contains("Underdamped"))
        assertTrue(metrics.overshootPct > 0)
    }

    @Test
    fun canvasSnapEngine_snapsToCenterAndSiblingsAndClampsSize() {
        val sibling = CanvasNode(
            id = "s1",
            type = ElementType.ACTION_BUTTON,
            title = "Sibling",
            xDp = 24f,
            yDp = 120f,
            widthDp = 160f,
            heightDp = 50f
        )
        val centerSnap = CanvasSnapEngine.snapPosition(
            rawX = 136f,
            rawY = 200f,
            nodeWidth = 100f,
            nodeHeight = 50f,
            canvasWidth = 376f,
            canvasHeight = 720f,
            siblings = listOf(sibling),
            snapToGrid = true
        )
        assertEquals(138f, centerSnap.snappedX, 0.01f)
        assertTrue(centerSnap.guides.any { it.isVertical && it.isCenterGuide })

        val (clampedW, clampedH) = CanvasSnapEngine.clampSize(
            rawW = 20f,
            rawH = 999f,
            nodeX = 16f,
            nodeY = 100f,
            canvasWidth = 376f,
            canvasHeight = 720f,
            snapToGrid = true
        )
        assertTrue(clampedW >= CanvasSnapEngine.MIN_NODE_WIDTH_DP)
        assertTrue(clampedH <= 620f)
    }

    @Test
    fun viewModel_supportsMultiPageUndoRedoLayersAndAlignment() {
        val vm = PlaygroundViewModel()
        assertEquals(2, vm.uiState.pages.size)

        val initialCount = vm.uiState.activeScreen.nodes.size
        vm.addNode(ElementType.RECTANGLE)
        assertEquals(initialCount + 1, vm.uiState.activeScreen.nodes.size)
        assertTrue(vm.uiState.canUndo)

        val addedId = vm.uiState.selectedNodeId!!
        vm.alignNode(addedId, AlignMode.LEFT)
        assertEquals(16f, vm.uiState.selectedNode!!.xDp, 0.01f)

        vm.toggleLock(addedId)
        assertTrue(vm.uiState.selectedNode!!.isLocked)

        vm.undo() // undo lock
        assertFalse(vm.uiState.selectedNode!!.isLocked)
        assertTrue(vm.uiState.canRedo)

        vm.redo() // redo lock
        assertTrue(vm.uiState.selectedNode!!.isLocked)

        vm.addPage("Onboarding")
        assertEquals(3, vm.uiState.pages.size)
        assertEquals("Onboarding", vm.uiState.activePage.name)
    }

    @Test
    fun exportGenerator_producesV3MultiPageM3ESpecAndValidJson() {
        val snapshot = PlaygroundSnapshot(
            activePageId = "p1",
            activeScreenId = "home",
            speedMultiplier = 1.0f,
            pages = listOf(
                DesignPage(
                    id = "p1",
                    name = "App Flows",
                    screens = listOf(
                        PlaygroundScreenModel(
                            id = "home",
                            name = "Home",
                            screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
                            nodes = listOf(
                                CanvasNode(
                                    id = "n1",
                                    type = ElementType.HERO_CARD,
                                    layerName = "Hero Banner",
                                    title = "Hero",
                                    languageId = LanguageId.MATERIAL_3E,
                                    xDp = 16f,
                                    yDp = 32f,
                                    widthDp = 344f,
                                    heightDp = 152f,
                                    rotationDeg = 5f,
                                    opacity = 0.9f,
                                    fillHex = "#004A77",
                                    zIndex = 2,
                                    enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                                    spring = SpringConfig(380f, 0.72f, 1.0f, 40)
                                )
                            )
                        )
                    )
                )
            )
        )
        val md = ExportGenerator.toGeminiHandoffMarkdown(snapshot)
        val json = ExportGenerator.toJson(snapshot)
        assertTrue(md.contains("v3 M3E"))
        assertTrue(md.contains("Page 1: App Flows"))
        assertTrue(md.contains("Hero Banner"))
        assertTrue(md.contains("rot=5°"))
        assertTrue(json.contains("\"schemaVersion\": \"motion-ui-studio-android-v3-m3e\""))
    }

    @Test
    fun driveKitNormalizationParsingAndTemplateInsertion_worksCleanly() {
        val shareUrl = "https://drive.google.com/file/d/1nItu16gXLvEDpnr4enuy56X63CpNHuah/view?usp=drivesdk"
        assertEquals(
            "https://drive.google.com/uc?export=download&id=1nItu16gXLvEDpnr4enuy56X63CpNHuah",
            DriveUrlUtils.normalizeDriveDownloadUrl(shareUrl)
        )
        assertEquals(ElementType.SONNER_TOAST, DriveUrlUtils.resolveElementType("SONNER_TOAST"))
        assertEquals(ElementType.INPUT_FIELD, DriveUrlUtils.resolveElementType("SEARCH_BAR"))

        val rawKit = """
            {
              "id": "kit_test_shadcn",
              "name": "shadcn/ui Test Kit",
              "theme": { "cardHex": "#18181B", "borderHex": "#27272A", "cornerRadiusDp": 12 },
              "templates": [
                { "id": "t1", "name": "Sonner Toast", "type": "SONNER_TOAST", "title": "Saved", "subtitle": "Just now", "wDp": 312, "hDp": 72 }
              ]
            }
        """.trimIndent()
        val parsed = DriveKitRepository.parseKitJson(rawKit)
        assertEquals("shadcn/ui Test Kit", parsed.name)
        assertEquals(1, parsed.templates.size)

        val vm = PlaygroundViewModel()
        val beforeCount = vm.uiState.activeScreen.nodes.size
        vm.addNodeFromDriveTemplate(parsed, parsed.templates.first())
        assertEquals(beforeCount + 1, vm.uiState.activeScreen.nodes.size)
        assertEquals(ElementType.SONNER_TOAST, vm.uiState.selectedNode?.type)

        vm.applyDriveKitThemeToActiveArtboard(parsed)
        assertTrue(vm.uiState.activeScreen.nodes.all { it.fillHex == "#18181B" && it.cornerRadiusOverrideDp == 12f })
    }
}
