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

@Immutable
data class StudioChromeTokens(
    val canvasBackdrop: Color,
    val artboardSurface: Color,
    val dotGridColor: Color,
    val floatingChromeBg: Color,
    val floatingChromeElevated: Color,
    val chipUnselectedBg: Color,
    val surfaceContainerHigh: Color,
    val hairline: Color,
    val accent: Color,
    val accentContainer: Color,
    val onAccent: Color,
    val onAccentContainer: Color,
    val secondaryAccent: Color,
    val guideMagenta: Color,
    val guideCyan: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val dockRadius: Dp,
    val pillRadius: Dp,
    val cardRadius: Dp,
    val sheetRadius: Dp
)

// Pure Google Material 3 Expressive Dark Tonal Hierarchy (Zero Glass, Zero iOS Shell)
val M3EStudioTokens = StudioChromeTokens(
    canvasBackdrop = Color(0xFF0D1016),
    artboardSurface = Color(0xFF12151C),
    dotGridColor = Color(0xFF282E3B),
    floatingChromeBg = Color(0xFF1B1F29),
    floatingChromeElevated = Color(0xFF242A37),
    chipUnselectedBg = Color(0xFF212632),
    surfaceContainerHigh = Color(0xFF2B3140),
    hairline = Color(0xFF313847),
    accent = Color(0xFFA8C7FA),
    accentContainer = Color(0xFF004A77),
    onAccent = Color(0xFF062E6F),
    onAccentContainer = Color(0xFFC2E7FF),
    secondaryAccent = Color(0xFF80DA88),
    guideMagenta = Color(0xFFF28B82),
    guideCyan = Color(0xFF78D9EC),
    danger = Color(0xFFF28B82),
    textPrimary = Color(0xFFE5E9F2),
    textSecondary = Color(0xFF9AA3B5),
    dockRadius = 30.dp,
    pillRadius = 999.dp,
    cardRadius = 22.dp,
    sheetRadius = 28.dp
)

val LocalStudioChrome = staticCompositionLocalOf { M3EStudioTokens }

@Composable
fun MotionStudioTheme(
    content: @Composable () -> Unit
) {
    val tokens = M3EStudioTokens
    val colorScheme = darkColorScheme(
        primary = tokens.accent,
        onPrimary = tokens.onAccent,
        primaryContainer = tokens.accentContainer,
        onPrimaryContainer = tokens.onAccentContainer,
        secondary = tokens.secondaryAccent,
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
