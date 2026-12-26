package com.motionui.playground

import com.motionui.playground.data.CatalogLookupResult
import com.motionui.playground.data.CatalogRegistry
import com.motionui.playground.data.DriveKitRepository
import com.motionui.playground.data.ProjectPersistenceRepository
import com.motionui.playground.engine.CanvasSnapEngine
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.engine.SpringMath
import com.motionui.playground.model.AlignMode
import com.motionui.playground.model.AnchorSlot
import com.motionui.playground.model.AxisSizing
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.DeviceFramePreset
import com.motionui.playground.model.DriveUrlUtils
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LayoutMode
import com.motionui.playground.model.MotionPresetId
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.state.PlaygroundViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaygroundEngineTest {

    @Test
    fun springCurveComputesValidMetrics() {
        val (samples, metrics) = SpringMath.sampleCurve(stiffness = 380f, dampingRatio = 0.72f)
        assertTrue(samples.size >= 40)
        assertTrue(metrics.settleMs in 100..2000)
        assertTrue(metrics.overshootPct >= 0)
    }

    @Test
    fun canvasSnapEngineSnapsToCenterAndSiblings() {
        val sibling = CanvasNode(
            id = "sib",
            type = ElementType.FEATURE_CARD,
            title = "Sibling",
            xDp = 24f,
            yDp = 40f,
            widthDp = 312f,
            heightDp = 80f
        )
        val res = CanvasSnapEngine.snapPosition(
            rawX = 26f,
            rawY = 140f,
            nodeWidth = 312f,
            nodeHeight = 80f,
            canvasWidth = 360f,
            canvasHeight = 740f,
            siblings = listOf(sibling),
            snapToGrid = true
        )
        assertEquals(24f, res.snappedX, 0.01f)
        assertTrue(res.guides.any { it.isVertical })
    }

    @Test
    fun viewModelUndoRedoAndAlignWork() {
        val vm = PlaygroundViewModel()
        val initialCount = vm.uiState.activeScreen.nodes.size
        vm.addNode(ElementType.ACTION_BUTTON)
        assertEquals(initialCount + 1, vm.uiState.activeScreen.nodes.size)
        val addedId = vm.uiState.selectedNodeId!!
        vm.alignNode(addedId, AlignMode.CENTER_H)
        vm.undo()
        vm.undo()
        assertEquals(initialCount, vm.uiState.activeScreen.nodes.size)
        vm.redo()
        assertEquals(initialCount + 1, vm.uiState.activeScreen.nodes.size)
    }

    @Test
    fun driveKitUrlParsingAndThemeApplicationWork() {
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

    @Test
    fun catalogCodesAreUniqueAndComplete() {
        val allCodes = CatalogRegistry.allCodes()
        assertEquals(27, ElementType.entries.size)
        assertEquals(17, CatalogRegistry.builtInKits.size)
        assertEquals(10, MotionPresetId.entries.size)
        assertEquals(8, ScreenTransitionType.entries.size)
        assertEquals(62, allCodes.size)
        assertEquals(62, allCodes.toSet().size)
        assertTrue(CatalogRegistry.findByCode("E-24") is CatalogLookupResult.Element)
        assertTrue(CatalogRegistry.findByCode("K-01") is CatalogLookupResult.Kit)
        assertTrue(CatalogRegistry.findByCode("M-01") is CatalogLookupResult.Motion)
        assertTrue(CatalogRegistry.findByCode("T-03") is CatalogLookupResult.Transition)
    }

    @Test
    fun equalDistanceVerticalSnapEmitsSpacingGuides() {
        val a = CanvasNode(id = "a", type = ElementType.FEATURE_CARD, title = "A", xDp = 20f, yDp = 20f, widthDp = 300f, heightDp = 80f)
        val b = CanvasNode(id = "b", type = ElementType.FEATURE_CARD, title = "B", xDp = 20f, yDp = 120f, widthDp = 300f, heightDp = 80f)
        // Gap(a, b) = 20dp; dragging c near y = 220 (within 7dp threshold -> 223)
        val res = CanvasSnapEngine.snapPosition(
            rawX = 20f,
            rawY = 223f,
            nodeWidth = 300f,
            nodeHeight = 80f,
            canvasWidth = 360f,
            canvasHeight = 740f,
            siblings = listOf(a, b),
            snapToGrid = false
        )
        assertEquals(220f, res.snappedY, 0.01f)
        assertEquals(2, res.spacingGuides.size)
        assertTrue(res.spacingGuides.all { it.gapDp == 20 && it.isVertical })
    }

    @Test
    fun anchorSlotFabClearsBottomNavAndDesktopConvertsToRail() {
        val bottomNav = CanvasNode(
            id = "nav",
            type = ElementType.TAB_BAR,
            title = "Nav",
            anchorSlot = AnchorSlot.BOTTOM_NAV
        )
        val fabRect = CanvasSnapEngine.resolveAnchorRect(
            slot = AnchorSlot.BOTTOM_RIGHT_FAB,
            canvasW = 360f,
            canvasH = 740f,
            nodeW = 60f,
            nodeH = 60f,
            existingNodes = listOf(bottomNav),
            isDesktopOrTablet = false
        )
        assertTrue("FAB must sit above bottom nav bar", fabRect.yDp <= 740f - 60f - 80f)

        val desktopNavRect = CanvasSnapEngine.resolveAnchorRect(
            slot = AnchorSlot.BOTTOM_NAV,
            canvasW = DeviceFramePreset.DESKTOP.widthDp,
            canvasH = DeviceFramePreset.DESKTOP.heightDp,
            nodeW = 328f,
            nodeH = 64f,
            existingNodes = emptyList(),
            isDesktopOrTablet = true
        )
        assertEquals(AnchorSlot.LEFT_RAIL, desktopNavRect.resolvedSlot)
        assertEquals(0f, desktopNavRect.xDp, 0.01f)
        assertEquals(DeviceFramePreset.DESKTOP.heightDp, desktopNavRect.heightDp, 0.01f)
    }

    @Test
    fun legacyV3SnapshotImportsCleanlyIntoV4() {
        val legacyJson = """
            {
              "schemaVersion": "motion-ui-studio-android-v3-m3e",
              "activePageId": "p1",
              "activeScreenId": "s1",
              "speedMultiplier": 1.0,
              "pages": [
                {
                  "id": "p1",
                  "name": "Main",
                  "screens": [
                    {
                      "id": "s1",
                      "name": "Home",
                      "nodes": [
                        { "id": "n1", "type": "HERO_CARD", "title": "Legacy Card" }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val parsed = ProjectPersistenceRepository.parseMockupJson(legacyJson).getOrNull()
        assertNotNull(parsed)
        assertEquals("Home", parsed!!.pages.first().screens.first().name)
        assertEquals(LayoutMode.FREEFORM, parsed.pages.first().screens.first().layoutMode)
    }

    @Test
    fun composeExporterEmitsScaffoldAndAdaptiveColumnForAnchoredScreen() {
        val vm = PlaygroundViewModel()
        vm.setActiveLayoutMode(LayoutMode.ADAPTIVE_COLUMN)
        vm.addAnchoredNode(AnchorSlot.TOP_BAR)
        vm.addAnchoredNode(AnchorSlot.BOTTOM_NAV)
        vm.addAnchoredNode(AnchorSlot.BOTTOM_RIGHT_FAB)
        vm.addNode(ElementType.HERO_CARD)
        val addedId = vm.uiState.selectedNodeId!!
        vm.updateNode(addedId) { it.copy(widthSizing = AxisSizing.FILL, heightSizing = AxisSizing.HUG) }

        val code = ExportGenerator.toComposeKotlin(vm.exportSnapshot())
        assertTrue(code.contains("Scaffold("))
        assertTrue(code.contains("topBar ="))
        assertTrue(code.contains("bottomBar ="))
        assertTrue(code.contains("floatingActionButton ="))
        assertTrue(code.contains("Column("))
        assertTrue(code.contains(".fillMaxWidth()"))
        assertTrue(code.contains("spring<Float>("))
    }
}
