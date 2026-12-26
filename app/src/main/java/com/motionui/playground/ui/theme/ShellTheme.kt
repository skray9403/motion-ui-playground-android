package com.motionui.playground.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.motionui.playground.model.AppShell

@Immutable
data class StudioChromeTokens(
    val shell: AppShell,
    val canvasBackdrop: Color,
    val artboardSurface: Color,
    val dotGridColor: Color,
    val floatingChromeBg: Color,
    val floatingChromeElevated: Color,
    val chipUnselectedBg: Color,
    val hairline: Color,
    val hairlineWidth: Dp,
    val accent: Color,
    val onAccent: Color,
    val guideMagenta: Color,
    val guideCyan: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val dockRadius: Dp,
    val pillRadius: Dp,
    val sheetRadius: Dp
)

val M3EChromeTokens = StudioChromeTokens(
    shell = AppShell.M3E,
    canvasBackdrop = Color(0xFF0C0E13),
    artboardSurface = Color(0xFF111318),
    dotGridColor = Color(0xFF282D38),
    floatingChromeBg = Color(0xFF1B1F27),
    floatingChromeElevated = Color(0xFF252A35),
    chipUnselectedBg = Color(0xFF222731),
    hairline = Color(0xFF2E3442),
    hairlineWidth = 0.dp, // Solid tonal separation in M3E
    accent = Color(0xFFA8C7FA),
    onAccent = Color(0xFF062E6F),
    guideMagenta = Color(0xFFF28B82),
    guideCyan = Color(0xFF78D9EC),
    textPrimary = Color(0xFFE3E7F0),
    textSecondary = Color(0xFF9AA3B5),
    dockRadius = 28.dp,
    pillRadius = 999.dp,
    sheetRadius = 28.dp
)

val AppleHIGChromeTokens = StudioChromeTokens(
    shell = AppShell.APPLE_HIG,
    canvasBackdrop = Color(0xFF000000),
    artboardSurface = Color(0xFF0A0A0C),
    dotGridColor = Color(0xFF242428),
    floatingChromeBg = Color(0xEB1C1C1E),
    floatingChromeElevated = Color(0xFF2C2C2E),
    chipUnselectedBg = Color(0xFF242426),
    hairline = Color(0xFF3A3A3C),
    hairlineWidth = 0.75.dp,
    accent = Color(0xFF0A84FF),
    onAccent = Color(0xFFFFFFFF),
    guideMagenta = Color(0xFFFF375F),
    guideCyan = Color(0xFF64D2FF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF8E8E93),
    dockRadius = 22.dp,
    pillRadius = 12.dp,
    sheetRadius = 20.dp
)

val LocalStudioChrome = staticCompositionLocalOf { M3EChromeTokens }

@Composable
fun MotionStudioTheme(
    shell: AppShell,
    content: @Composable () -> Unit
) {
    val tokens = if (shell == AppShell.M3E) M3EChromeTokens else AppleHIGChromeTokens
    val colorScheme = darkColorScheme(
        primary = tokens.accent,
        onPrimary = tokens.onAccent,
        background = tokens.canvasBackdrop,
        surface = tokens.artboardSurface,
        surfaceVariant = tokens.floatingChromeBg,
        onBackground = tokens.textPrimary,
        onSurface = tokens.textPrimary,
        onSurfaceVariant = tokens.textSecondary,
        outline = tokens.hairline
    )
    CompositionLocalProvider(LocalStudioChrome provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
