package com.motionui.playground

import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.engine.SpringMath
import com.motionui.playground.model.ExportFormat
import com.motionui.playground.model.LanguageId
import com.motionui.playground.state.PlaygroundViewModel
import com.motionui.playground.state.StarterTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaygroundEngineTest {

    @Test
    fun nineDesignLanguagesOnly_noXiaomiOrOneUi() {
        assertEquals(9, LanguageId.entries.size)
        assertEquals(9, DesignLanguages.all.size)
        for (lang in LanguageId.entries) {
            val lower = lang.displayName.lowercase()
            assertFalse(lower.contains("xiaomi"))
            assertFalse(lower.contains("miui"))
            assertFalse(lower.contains("one ui"))
            assertFalse(lower.contains("samsung"))
        }
    }

    @Test
    fun rk4SpringMath_convergesAndClassifiesRegime() {
        val (samples, metrics) = SpringMath.sampleCurve(stiffness = 400f, dampingRatio = 0.72f, mass = 1f)
        assertTrue(samples.size > 50)
        assertEquals("Underdamped (Bouncy)", metrics.regime)
        assertTrue(metrics.overshootPct > 0)
        assertTrue(samples.last().value in 0.95f..1.05f)
    }

    @Test
    fun exportGenerator_producesGeminiSpecAndValidJson() {
        val state = PlaygroundViewModel.buildStarterState(StarterTemplate.MOBILE_CHAT)
        val geminiSpec = ExportGenerator.generate(state, ExportFormat.GEMINI)
        assertTrue(geminiSpec.contains("# Native Android UI & Motion Spec"))
        assertTrue(geminiSpec.contains("Chat Thread"))
        assertTrue(geminiSpec.contains("```json"))

        val jsonOut = ExportGenerator.generate(state, ExportFormat.JSON)
        val roundTrip = ExportGenerator.json.decodeFromString<com.motionui.playground.model.PlaygroundAppState>(jsonOut)
        assertEquals(state.screens.size, roundTrip.screens.size)

        val composeOut = ExportGenerator.generate(state, ExportFormat.COMPOSE)
        assertTrue(composeOut.contains("@Composable"))
        assertTrue(composeOut.contains("fun InboxScreen()"))
    }
}
