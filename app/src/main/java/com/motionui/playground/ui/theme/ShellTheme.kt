package com.motionui.playground.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.motionui.playground.model.ShellDesign

data class ShellTokens(
    val design: ShellDesign,
    val bg: Color,
    val surfaceLowest: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val text: Color,
    val textMuted: Color,
    val outline: Color,
    val divider: Color,
    val cardRadius: Dp,
    val controlRadius: Dp,
    val cardBorderWidth: Dp
)

private val M3EShellTokens = ShellTokens(
    design = ShellDesign.M3E,
    bg = Color(0xFF111318),
    surfaceLowest = Color(0xFF0C0E13),
    surface = Color(0xFF191C22),
    surfaceHigh = Color(0xFF242832),
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF004A77),
    onPrimaryContainer = Color(0xFFC2E7FF),
    text = Color(0xFFE3E7F0),
    textMuted = Color(0xFF9AA3B5),
    outline = Color(0xFF333947),
    divider = Color(0xFF282D38),
    cardRadius = 26.dp,
    controlRadius = 999.dp,
    cardBorderWidth = 0.dp
)

private val AppleShellTokens = ShellTokens(
    design = ShellDesign.APPLE,
    bg = Color(0xFF000000),
    surfaceLowest = Color(0xFF0A0A0C),
    surface = Color(0xFF1C1C1E),
    surfaceHigh = Color(0xFF2C2C2E),
    primary = Color(0xFF0A84FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF0A84FF),
    onPrimaryContainer = Color(0xFFFFFFFF),
    text = Color(0xFFFFFFFF),
    textMuted = Color(0xFF98989F),
    outline = Color(0xFF38383A),
    divider = Color(0xFF2C2C2E),
    cardRadius = 14.dp,
    controlRadius = 10.dp,
    cardBorderWidth = 0.75.dp
)

val LocalShellTokens = staticCompositionLocalOf { M3EShellTokens }

@Composable
fun PlaygroundShellTheme(
    shell: ShellDesign,
    content: @Composable () -> Unit
) {
    val tokens = if (shell == ShellDesign.M3E) M3EShellTokens else AppleShellTokens
    CompositionLocalProvider(LocalShellTokens provides tokens) {
        content()
    }
}
