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
import androidx.compose.material3.TextButton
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
import com.motionui.playground.model.CustomSpringOverride
import com.motionui.playground.ui.theme.LocalShellTokens
import kotlin.math.abs

@Composable
fun LivePhysicsTuner(
    stiffness: Float,
    dampingRatio: Float,
    mass: Float,
    isCustom: Boolean,
    onTune: (CustomSpringOverride) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shell = LocalShellTokens.current
    val (samples, metrics) = remember(stiffness, dampingRatio, mass) {
        SpringMath.sampleCurve(stiffness, dampingRatio, mass)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(shell.surfaceLowest, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "LIVE SPRING PHYSICS",
                    color = shell.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${metrics.regime} · ${metrics.settleMs}ms · +${metrics.overshootPct}%",
                    color = shell.textMuted,
                    fontSize = 11.sp
                )
            }
            if (isCustom) {
                TextButton(onClick = onReset) {
                    Text("Reset", color = shell.primary, fontSize = 12.sp)
                }
            }
        }

        // Displacement + Velocity Curve Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(shell.surface, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            val w = size.width
            val h = size.height
            val targetY = h * 0.28f
            val baseY = h * 0.88f

            // Target 1.0 dashed line
            drawLine(
                color = shell.outline,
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

            // Displacement curve (primary)
            val posPath = Path()
            samples.forEachIndexed { idx, pt ->
                val x = (idx.toFloat() / (samples.size - 1)) * w
                val y = baseY - pt.value * (baseY - targetY)
                if (idx == 0) posPath.moveTo(x, y) else posPath.lineTo(x, y)
            }
            drawPath(
                path = posPath,
                color = shell.primary,
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
        }

        PhysicsSliderRow(
            label = "Stiffness",
            valueText = "${stiffness.toInt()}",
            value = stiffness,
            range = 80f..1000f,
            onChange = { onTune(CustomSpringOverride(it, dampingRatio, mass)) }
        )
        PhysicsSliderRow(
            label = "Damping Ratio (ζ)",
            valueText = "%.2f".format(dampingRatio),
            value = dampingRatio,
            range = 0.30f..1.25f,
            onChange = { onTune(CustomSpringOverride(stiffness, it, mass)) }
        )
        PhysicsSliderRow(
            label = "Mass",
            valueText = "%.2f".format(mass),
            value = mass,
            range = 0.5f..2.5f,
            onChange = { onTune(CustomSpringOverride(stiffness, dampingRatio, it)) }
        )
    }
}

@Composable
private fun PhysicsSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    val shell = LocalShellTokens.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = shell.textMuted, fontSize = 11.sp)
            Text(valueText, color = shell.text, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = shell.primary,
                activeTrackColor = shell.primary,
                inactiveTrackColor = shell.surfaceHigh
            )
        )
    }
}
