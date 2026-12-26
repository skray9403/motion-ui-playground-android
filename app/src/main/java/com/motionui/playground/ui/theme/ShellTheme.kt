package com.motionui.playground.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.motionui.playground.model.StudioPaletteId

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
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val guideMagenta: Color,
    val guideCyan: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean,
    val dockRadius: Dp,
    val pillRadius: Dp,
    val cardRadius: Dp,
    val sheetRadius: Dp
)

fun studioTokensFor(palette: StudioPaletteId, isDark: Boolean): StudioChromeTokens {
    return when (palette) {
        StudioPaletteId.IRIS -> if (isDark) {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFF100E14),
                artboardSurface = Color(0xFF141218),
                dotGridColor = Color(0xFF332E3D),
                floatingChromeBg = Color(0xFF1D1B20),
                floatingChromeElevated = Color(0xFF2B2831),
                chipUnselectedBg = Color(0xFF242129),
                surfaceContainerHigh = Color(0xFF2B2831),
                hairline = Color(0xFF49454F),
                accent = Color(0xFFD0BCFF),
                accentContainer = Color(0xFF4F378B),
                onAccent = Color(0xFF381E72),
                onAccentContainer = Color(0xFFEADDFF),
                secondaryAccent = Color(0xFFFFB1C8),
                tertiaryContainer = Color(0xFF8E004A),
                onTertiaryContainer = Color(0xFFFFD9E2),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFF78D9EC),
                danger = Color(0xFFFF897D),
                textPrimary = Color(0xFFE6E0E9),
                textSecondary = Color(0xFFCAC4D0),
                isDark = true,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        } else {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFFEBE4F5),
                artboardSurface = Color(0xFFFFFFFF),
                dotGridColor = Color(0xFFCAC4D0),
                floatingChromeBg = Color(0xFFFCF8FF),
                floatingChromeElevated = Color(0xFFFFFFFF),
                chipUnselectedBg = Color(0xFFEFE9F7),
                surfaceContainerHigh = Color(0xFFF6F1FC),
                hairline = Color(0xFFCAC4D0),
                accent = Color(0xFF5E35B1),
                accentContainer = Color(0xFFE9DDFF),
                onAccent = Color(0xFFFFFFFF),
                onAccentContainer = Color(0xFF22005D),
                secondaryAccent = Color(0xFFD81B60),
                tertiaryContainer = Color(0xFFFFD9E2),
                onTertiaryContainer = Color(0xFF3E001D),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFF1B56DB),
                danger = Color(0xFFBA1A1A),
                textPrimary = Color(0xFF1C1B1F),
                textSecondary = Color(0xFF49454F),
                isDark = false,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        }

        StudioPaletteId.TERRACOTTA -> if (isDark) {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFF130C0A),
                artboardSurface = Color(0xFF1A110F),
                dotGridColor = Color(0xFF3D2D29),
                floatingChromeBg = Color(0xFF231917),
                floatingChromeElevated = Color(0xFF352724),
                chipUnselectedBg = Color(0xFF2C201D),
                surfaceContainerHigh = Color(0xFF352724),
                hairline = Color(0xFF53433F),
                accent = Color(0xFFFFB4A1),
                accentContainer = Color(0xFF8B2B15),
                onAccent = Color(0xFF631908),
                onAccentContainer = Color(0xFFFFDBD1),
                secondaryAccent = Color(0xFFFFD08A),
                tertiaryContainer = Color(0xFF6E4600),
                onTertiaryContainer = Color(0xFFFFE0B2),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFFFFD08A),
                danger = Color(0xFFFF897D),
                textPrimary = Color(0xFFF1DFDA),
                textSecondary = Color(0xFFD8C2BC),
                isDark = true,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        } else {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFFF3E2DC),
                artboardSurface = Color(0xFFFFFFFF),
                dotGridColor = Color(0xFFD8C2BC),
                floatingChromeBg = Color(0xFFFFF8F6),
                floatingChromeElevated = Color(0xFFFFFFFF),
                chipUnselectedBg = Color(0xFFF7E8E3),
                surfaceContainerHigh = Color(0xFFFDF1ED),
                hairline = Color(0xFFD8C2BC),
                accent = Color(0xFFC84B31),
                accentContainer = Color(0xFFFFDBD1),
                onAccent = Color(0xFFFFFFFF),
                onAccentContainer = Color(0xFF3D0B00),
                secondaryAccent = Color(0xFFD98A1A),
                tertiaryContainer = Color(0xFFFFE0B2),
                onTertiaryContainer = Color(0xFF3A2200),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFF1B56DB),
                danger = Color(0xFFBA1A1A),
                textPrimary = Color(0xFF231917),
                textSecondary = Color(0xFF53433F),
                isDark = false,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        }

        StudioPaletteId.MATCHA -> if (isDark) {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFF0B0E0A),
                artboardSurface = Color(0xFF10140F),
                dotGridColor = Color(0xFF2E362C),
                floatingChromeBg = Color(0xFF181D17),
                floatingChromeElevated = Color(0xFF272E26),
                chipUnselectedBg = Color(0xFF1F251E),
                surfaceContainerHigh = Color(0xFF272E26),
                hairline = Color(0xFF424940),
                accent = Color(0xFFA1D39A),
                accentContainer = Color(0xFF235024),
                onAccent = Color(0xFF0A390F),
                onAccentContainer = Color(0xFFBCF0B4),
                secondaryAccent = Color(0xFFFFAED4),
                tertiaryContainer = Color(0xFF7F2353),
                onTertiaryContainer = Color(0xFFFFD8E8),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFFA1D39A),
                danger = Color(0xFFFF897D),
                textPrimary = Color(0xFFE0E4DC),
                textSecondary = Color(0xFFC2C9BD),
                isDark = true,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        } else {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFFE4EBE0),
                artboardSurface = Color(0xFFFFFFFF),
                dotGridColor = Color(0xFFC2C9BD),
                floatingChromeBg = Color(0xFFF7FBF1),
                floatingChromeElevated = Color(0xFFFFFFFF),
                chipUnselectedBg = Color(0xFFEBF0E5),
                surfaceContainerHigh = Color(0xFFF1F5EB),
                hairline = Color(0xFFC2C9BD),
                accent = Color(0xFF3B6939),
                accentContainer = Color(0xFFBCF0B4),
                onAccent = Color(0xFFFFFFFF),
                onAccentContainer = Color(0xFF002204),
                secondaryAccent = Color(0xFF9C3A6B),
                tertiaryContainer = Color(0xFFFFD8E8),
                onTertiaryContainer = Color(0xFF3D0024),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFF3B6939),
                danger = Color(0xFFBA1A1A),
                textPrimary = Color(0xFF181D17),
                textSecondary = Color(0xFF424940),
                isDark = false,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        }

        StudioPaletteId.COBALT -> if (isDark) {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFF0D0E12),
                artboardSurface = Color(0xFF121318),
                dotGridColor = Color(0xFF2F323E),
                floatingChromeBg = Color(0xFF1A1B20),
                floatingChromeElevated = Color(0xFF282B33),
                chipUnselectedBg = Color(0xFF212329),
                surfaceContainerHigh = Color(0xFF282B33),
                hairline = Color(0xFF45464F),
                accent = Color(0xFFB2C5FF),
                accentContainer = Color(0xFF003FA4),
                onAccent = Color(0xFF002B75),
                onAccentContainer = Color(0xFFDAE2FF),
                secondaryAccent = Color(0xFFFCD25B),
                tertiaryContainer = Color(0xFF634900),
                onTertiaryContainer = Color(0xFFFFEAAD),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFFB2C5FF),
                danger = Color(0xFFFF897D),
                textPrimary = Color(0xFFE2E2E9),
                textSecondary = Color(0xFFC5C6D0),
                isDark = true,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        } else {
            StudioChromeTokens(
                canvasBackdrop = Color(0xFFE4E7F4),
                artboardSurface = Color(0xFFFFFFFF),
                dotGridColor = Color(0xFFC5C6D0),
                floatingChromeBg = Color(0xFFF9F9FF),
                floatingChromeElevated = Color(0xFFFFFFFF),
                chipUnselectedBg = Color(0xFFECEDF6),
                surfaceContainerHigh = Color(0xFFF2F3FA),
                hairline = Color(0xFFC5C6D0),
                accent = Color(0xFF1B56DB),
                accentContainer = Color(0xFFDAE2FF),
                onAccent = Color(0xFFFFFFFF),
                onAccentContainer = Color(0xFF001849),
                secondaryAccent = Color(0xFFC49100),
                tertiaryContainer = Color(0xFFFFEAAD),
                onTertiaryContainer = Color(0xFF322400),
                guideMagenta = Color(0xFFFF5252),
                guideCyan = Color(0xFF1B56DB),
                danger = Color(0xFFBA1A1A),
                textPrimary = Color(0xFF1A1B20),
                textSecondary = Color(0xFF45464F),
                isDark = false,
                dockRadius = 30.dp,
                pillRadius = 999.dp,
                cardRadius = 24.dp,
                sheetRadius = 30.dp
            )
        }
    }
}

val M3EStudioTokens = studioTokensFor(StudioPaletteId.IRIS, isDark = true)

val LocalStudioChrome = staticCompositionLocalOf { M3EStudioTokens }

@Composable
fun MotionStudioTheme(
    palette: StudioPaletteId = StudioPaletteId.IRIS,
    isDark: Boolean = true,
    content: @Composable () -> Unit
) {
    val tokens = studioTokensFor(palette, isDark)
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.onAccent,
            primaryContainer = tokens.accentContainer,
            onPrimaryContainer = tokens.onAccentContainer,
            secondary = tokens.secondaryAccent,
            tertiaryContainer = tokens.tertiaryContainer,
            onTertiaryContainer = tokens.onTertiaryContainer,
            background = tokens.canvasBackdrop,
            surface = tokens.floatingChromeBg,
            surfaceVariant = tokens.surfaceContainerHigh,
            onBackground = tokens.textPrimary,
            onSurface = tokens.textPrimary,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.hairline
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.onAccent,
            primaryContainer = tokens.accentContainer,
            onPrimaryContainer = tokens.onAccentContainer,
            secondary = tokens.secondaryAccent,
            tertiaryContainer = tokens.tertiaryContainer,
            onTertiaryContainer = tokens.onTertiaryContainer,
            background = tokens.canvasBackdrop,
            surface = tokens.floatingChromeBg,
            surfaceVariant = tokens.surfaceContainerHigh,
            onBackground = tokens.textPrimary,
            onSurface = tokens.textPrimary,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.hairline
        )
    }
    CompositionLocalProvider(LocalStudioChrome provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
