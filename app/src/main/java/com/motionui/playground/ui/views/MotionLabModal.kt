package com.motionui.playground.ui.views

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.engine.SpringMath
import com.motionui.playground.model.MotionPresetId
import com.motionui.playground.ui.theme.LocalStudioChrome
import kotlinx.coroutines.delay

@Composable
fun MotionLabModal(
    preset: MotionPresetId,
    hasSelectedNode: Boolean,
    onDismiss: () -> Unit,
    onApplyToElement: (MotionPresetId, Float, Float) -> Unit,
    onSetScreenTransition: (MotionPresetId) -> Unit,
    onCopyCode: (String) -> Unit
) {
    val chrome = LocalStudioChrome.current
    var stiffness by remember(preset) { mutableFloatStateOf(preset.defaultStiffness) }
    var damping by remember(preset) { mutableFloatStateOf(preset.defaultDamping) }
    var speed by remember { mutableFloatStateOf(1f) }
    var loop by remember { mutableStateOf(false) }
    var scrubProgress by remember { mutableFloatStateOf(1f) }
    var isScrubbing by remember { mutableStateOf(false) }
    var replayTick by remember { mutableIntStateOf(0) }
    var codeLang by remember { mutableStateOf("Compose") }

    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(preset, stiffness, damping, speed, replayTick) {
        isScrubbing = false
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = damping.coerceIn(0.25f, 1.0f),
                stiffness = (stiffness * speed * speed).coerceAtLeast(40f)
            )
        )
    }

    LaunchedEffect(loop, speed) {
        while (loop) {
            delay((1200f / speed).toLong().coerceAtLeast(600L))
            replayTick++
        }
    }

    val (samples, metrics) = remember(stiffness, damping) {
        SpringMath.sampleCurve(stiffness = stiffness, dampingRatio = damping, mass = 1f)
    }

    val liveT = if (isScrubbing) scrubProgress else animProgress.value
    val codeSnippet = remember(codeLang, stiffness, damping, preset) {
        when (codeLang) {
            "Compose" -> "// [${preset.code}] ${preset.label}\nval spec = spring<Float>(\n    dampingRatio = ${"%.2f".format(damping)}f,\n    stiffness = ${stiffness.toInt()}f\n)"
            "CSS" -> "/* [${preset.code}] ${preset.label} */\ntransition: transform ${metrics.settleMs}ms cubic-bezier(0.34, ${"%.2f".format(1.18f + (1f - damping))}, 0.64, 1);"
            else -> "// [${preset.code}] ${preset.label}\n.animation(.spring(response: ${"%.2f".format(metrics.settleMs / 1000f)}, dampingFraction: ${"%.2f".format(damping)}), value: active)"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            color = chrome.floatingChromeBg,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Surface(shape = RoundedCornerShape(999.dp), color = chrome.accentContainer) {
                            Text(
                                text = "${preset.code} · ${preset.category.uppercase()}",
                                color = chrome.onAccentContainer,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = preset.label,
                            color = chrome.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = chrome.chipUnselectedBg,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Lab", tint = chrome.textPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Interactive Stage
                Surface(
                    onClick = { replayTick++ },
                    shape = RoundedCornerShape(24.dp),
                    color = chrome.floatingChromeElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .border(1.dp, chrome.hairline.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape((28f - 12f * liveT.coerceIn(0f, 1f)).dp),
                            color = chrome.accent,
                            modifier = Modifier.graphicsLayer {
                                val s = 0.62f + 0.38f * liveT
                                scaleX = s
                                scaleY = s
                                alpha = (0.35f + 0.65f * liveT).coerceIn(0f, 1f)
                                translationY = (1f - liveT) * 26f
                            }
                        ) {
                            Text(
                                text = "${preset.code} · ${preset.label}",
                                color = chrome.onAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                            )
                        }
                        Text(
                            text = "Tap stage to replay",
                            color = chrome.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                        )
                    }
                }

                // Playback + Speed + Scrubber
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = chrome.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { replayTick++ },
                                    shape = RoundedCornerShape(999.dp),
                                    color = chrome.accent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, tint = chrome.onAccent, modifier = Modifier.size(14.dp))
                                        Text("Replay", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    onClick = { loop = !loop },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (loop) chrome.accentContainer else chrome.chipUnselectedBg
                                ) {
                                    Text(
                                        text = if (loop) "Loop ON" else "Loop OFF",
                                        color = if (loop) chrome.onAccentContainer else chrome.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(1f to "1x", 0.5f to "0.5x", 0.25f to "0.25x").forEach { (spVal, label) ->
                                    val active = speed == spVal
                                    Surface(
                                        onClick = { speed = spVal; replayTick++ },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) chrome.accent else chrome.chipUnselectedBg
                                    ) {
                                        Text(
                                            label,
                                            color = if (active) chrome.onAccent else chrome.textSecondary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("TIMELINE SCRUBBER", color = chrome.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                            Text("${(liveT * 100).toInt()}%", color = chrome.accent, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = liveT.coerceIn(0f, 1.3f),
                            onValueChange = { isScrubbing = true; scrubProgress = it },
                            valueRange = 0f..1f
                        )
                    }
                }

                // Live Spring Physics Curve
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = chrome.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SPRING PHYSICS CURVE", color = chrome.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "+${metrics.overshootPct}% overshoot · ~${metrics.settleMs}ms",
                                color = chrome.accent,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Canvas(modifier = Modifier.fillMaxWidth().height(76.dp)) {
                            val targetY = size.height * 0.30f
                            val baseY = size.height * 0.88f
                            drawLine(
                                color = chrome.hairline,
                                start = Offset(0f, targetY),
                                end = Offset(size.width, targetY),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                            val path = Path()
                            samples.forEachIndexed { idx, pt ->
                                val x = (idx.toFloat() / (samples.size - 1).coerceAtLeast(1)) * size.width
                                val y = baseY - pt.value * (baseY - targetY)
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = chrome.accent, style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
                        }
                    }
                }

                // Stiffness & Damping Sliders
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = chrome.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("STIFFNESS", color = chrome.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                            Text("${stiffness.toInt()}", color = chrome.textPrimary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(value = stiffness, onValueChange = { stiffness = it }, valueRange = 100f..1200f)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("DAMPING RATIO", color = chrome.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                            Text("${"%.2f".format(damping)}", color = chrome.textPrimary, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(value = damping, onValueChange = { damping = it }, valueRange = 0.30f..1.00f)
                    }
                }

                // Apply Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { onApplyToElement(preset, stiffness, damping) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (hasSelectedNode) chrome.accent else chrome.chipUnselectedBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "✦ Apply to Element",
                                color = if (hasSelectedNode) chrome.onAccent else chrome.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        onClick = { onSetScreenTransition(preset) },
                        shape = RoundedCornerShape(999.dp),
                        color = chrome.tertiaryContainer,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "⇄ Set [${preset.screenTransition.code}]",
                                color = chrome.onTertiaryContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Live Code Preview
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF141218),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Compose", "CSS", "SwiftUI").forEach { lang ->
                                    Surface(
                                        onClick = { codeLang = lang },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (codeLang == lang) Color.White.copy(alpha = 0.18f) else Color.Transparent
                                    ) {
                                        Text(
                                            lang,
                                            color = if (codeLang == lang) Color.White else Color.White.copy(alpha = 0.6f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = { onCopyCode(codeSnippet) },
                                shape = RoundedCornerShape(999.dp),
                                color = chrome.accent
                            ) {
                                Text(
                                    "Copy",
                                    color = chrome.onAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = codeSnippet,
                            color = Color(0xFF6EE7B7),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
