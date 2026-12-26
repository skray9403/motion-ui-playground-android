package com.motionui.playground.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.engine.SpringMath
import com.motionui.playground.model.SpringConfig
import com.motionui.playground.ui.theme.LocalStudioChrome
import kotlin.math.abs

@Composable
fun LivePhysicsTuner(
    spring: SpringConfig,
    onChange: (SpringConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val (samples, metrics) = remember(spring.stiffness, spring.dampingRatio, spring.mass) {
        SpringMath.sampleCurve(spring.stiffness, spring.dampingRatio, spring.mass)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(chrome.floatingChromeElevated, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SPRING PHYSICS",
                color = chrome.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "${metrics.regime} · ${metrics.settleMs}ms · +${metrics.overshootPct}%",
                color = chrome.textSecondary,
                fontSize = 11.sp
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .background(chrome.artboardSurface, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            val w = size.width
            val h = size.height
            val targetY = h * 0.28f
            val baseY = h * 0.88f

            drawLine(
                color = chrome.hairline,
                start = Offset(0f, targetY),
                end = Offset(w, targetY),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            )

            // Velocity overlay (amber)
            val maxVel = samples.maxOfOrNull { abs(it.velocity) }?.coerceAtLeast(1f) ?: 1f
            val velPath = Path()
            samples.forEachIndexed { idx, pt ->
                val x = (idx.toFloat() / (samples.size - 1)) * w
                val normV = (pt.velocity / maxVel).coerceIn(-1f, 1f)
                val y = baseY - (normV * 0.5f + 0.1f) * (baseY - targetY)
                if (idx == 0) velPath.moveTo(x, y) else velPath.lineTo(x, y)
            }
            drawPath(
                path = velPath,
                color = Color(0xFFF59E0B).copy(alpha = 0.55f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )

            // Displacement curve
            val posPath = Path()
            samples.forEachIndexed { idx, pt ->
                val x = (idx.toFloat() / (samples.size - 1)) * w
                val y = baseY - pt.value * (baseY - targetY)
                if (idx == 0) posPath.moveTo(x, y) else posPath.lineTo(x, y)
            }
            drawPath(
                path = posPath,
                color = chrome.accent,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }

        TunerSlider(
            label = "Stiffness",
            valueText = "${spring.stiffness.toInt()}",
            value = spring.stiffness,
            range = 80f..1000f,
            onValueChange = { onChange(spring.copy(stiffness = it)) }
        )
        TunerSlider(
            label = "Damping Ratio (ζ)",
            valueText = "%.2f".format(spring.dampingRatio),
            value = spring.dampingRatio,
            range = 0.30f..1.25f,
            onValueChange = { onChange(spring.copy(dampingRatio = it)) }
        )
        TunerSlider(
            label = "Stagger Delay",
            valueText = "${spring.delayMs} ms",
            value = spring.delayMs.toFloat(),
            range = 0f..600f,
            onValueChange = { onChange(spring.copy(delayMs = it.toInt())) }
        )
    }
}

@Composable
fun TunerSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val chrome = LocalStudioChrome.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = chrome.textSecondary, fontSize = 12.sp)
            Text(valueText, color = chrome.textPrimary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = chrome.accent,
                activeTrackColor = chrome.accent,
                inactiveTrackColor = chrome.chipUnselectedBg
            )
        )
    }
}
