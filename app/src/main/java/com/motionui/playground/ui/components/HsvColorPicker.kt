package com.motionui.playground.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.ui.theme.LocalStudioChrome

@Composable
fun HsvColorPickerPanel(
    currentHex: String,
    onHexSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val initialColor = parseHexColorOrNull(currentHex) ?: chrome.accent
    val initialHsv = remember(currentHex) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(initialColor.toArgb(), hsv)
        hsv
    }

    var hue by remember(currentHex) { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember(currentHex) { mutableFloatStateOf(initialHsv[1].coerceAtLeast(0.15f)) }
    var value by remember(currentHex) { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.25f)) }
    var hexInput by remember(currentHex) { mutableStateOf(currentHex.ifBlank { colorToHex(initialColor) }) }

    fun emitColor(h: Float, s: Float, v: Float) {
        val argb = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
        val hex = String.format("#%06X", 0xFFFFFF and argb)
        hexInput = hex
        onHexSelected(hex)
    }

    val pureHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    val activeColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(chrome.floatingChromeElevated, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 2D Saturation / Value Pad
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
                .clip(RoundedCornerShape(12.dp))
                .pointerInput(hue) {
                    detectTapGestures { offset ->
                        val s = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val v = (1f - offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        sat = s
                        value = v
                        emitColor(hue, s, v)
                    }
                }
                .pointerInput(hue) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val s = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val v = (1f - change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        sat = s
                        value = v
                        emitColor(hue, s, v)
                    }
                }
        ) {
            drawRect(brush = Brush.horizontalGradient(listOf(Color.White, pureHueColor)))
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val cx = sat * size.width
            val cy = (1f - value) * size.height
            drawCircle(color = Color.Black.copy(alpha = 0.5f), radius = 10.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = 8.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 2.5.dp.toPx()))
        }

        // Hue Rainbow Slider
        val rainbowColors = listOf(
            Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(999.dp))
                .pointerInput(sat, value) {
                    detectTapGestures { offset ->
                        val h = ((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) * 360f
                        hue = h
                        emitColor(h, sat, value)
                    }
                }
                .pointerInput(sat, value) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val h = ((change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) * 360f
                        hue = h
                        emitColor(h, sat, value)
                    }
                }
        ) {
            drawRect(brush = Brush.horizontalGradient(rainbowColors))
            val hx = (hue / 360f) * size.width
            drawCircle(color = Color.White, radius = 9.dp.toPx(), center = Offset(hx, size.height / 2f))
            drawCircle(color = pureHueColor, radius = 6.dp.toPx(), center = Offset(hx, size.height / 2f))
        }

        // Preview Dot + Direct Hex Input
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(activeColor)
                    .border(1.5.dp, chrome.hairline, CircleShape)
            )
            OutlinedTextField(
                value = hexInput,
                onValueChange = { next ->
                    hexInput = next
                    val cleaned = next.trim()
                    if (cleaned.startsWith("#") && (cleaned.length == 7 || cleaned.length == 9)) {
                        if (parseHexColorOrNull(cleaned) != null) {
                            onHexSelected(cleaned.uppercase())
                        }
                    }
                },
                singleLine = true,
                label = { Text("Hex (#RRGGBB)", fontSize = 11.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = chrome.textPrimary,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = chrome.accent,
                    unfocusedBorderColor = chrome.hairline,
                    focusedTextColor = chrome.textPrimary,
                    unfocusedTextColor = chrome.textPrimary
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun colorToHex(color: Color): String {
    return String.format("#%06X", 0xFFFFFF and color.toArgb())
}
