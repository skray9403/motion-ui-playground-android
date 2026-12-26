package com.motionui.playground

import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.engine.CanvasSnapEngine
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.engine.SpringMath
import com.motionui.playground.model.AppShell
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.PlaygroundSnapshot
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.model.SpringConfig
import com.motionui.playground.model.TransitionPreset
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
        // Near canvas center X (canvasWidth = 376 -> center = 188; node width = 100 -> rawX = 136 -> center = 186, within 7dp)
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

        // Near sibling left edge (x = 24, rawX = 27 -> snaps to 24)
        val siblingSnap = CanvasSnapEngine.snapPosition(
            rawX = 27f,
            rawY = 250f,
            nodeWidth = 120f,
            nodeHeight = 50f,
            canvasWidth = 376f,
            canvasHeight = 720f,
            siblings = listOf(sibling),
            snapToGrid = true
        )
        assertEquals(24f, siblingSnap.snappedX, 0.01f)
        assertTrue(siblingSnap.guides.any { it.isVertical && !it.isCenterGuide })

        // Resize clamp enforces minimum bounds and canvas limits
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
    fun exportGenerator_producesFreeformV2GeminiSpecAndValidJson() {
        val snapshot = PlaygroundSnapshot(
            shell = AppShell.M3E,
            activeScreenId = "home",
            speedMultiplier = 1.0f,
            screens = listOf(
                PlaygroundScreenModel(
                    id = "home",
                    name = "Home",
                    screenTransition = ScreenTransitionType.SLIDE_HORIZONTAL,
                    nodes = listOf(
                        CanvasNode(
                            id = "n1",
                            type = ElementType.HERO_CARD,
                            title = "Hero",
                            languageId = LanguageId.MATERIAL_3E,
                            xDp = 16f,
                            yDp = 32f,
                            widthDp = 344f,
                            heightDp = 152f,
                            zIndex = 2,
                            enterTransition = TransitionPreset.SPRING_SLIDE_UP,
                            spring = SpringConfig(380f, 0.72f, 1.0f, 40)
                        )
                    )
                )
            )
        )
        val md = ExportGenerator.toGeminiHandoffMarkdown(snapshot)
        val json = ExportGenerator.toJson(snapshot)
        assertTrue(md.contains("v2 Freeform"))
        assertTrue(md.contains("x=16dp, y=32dp, w=344dp, h=152dp, z=2"))
        assertTrue(json.contains("\"schemaVersion\": \"motion-ui-playground-android-v2\""))
    }
}
