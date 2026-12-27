package com.motionui.playground.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.MotionPresetId
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.ui.theme.LocalStudioChrome
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Evaluates a damped harmonic spring curve at normalized time u in [0, 1]
 * so miniature looping card previews reflect each preset's actual stiffness/damping feel.
 */
private fun evalSpringProgress(u: Float, damping: Float): Float {
    val t = u.coerceIn(0f, 1f)
    if (t <= 0f) return 0f
    if (t >= 0.96f) return 1f
    val zeta = damping.coerceIn(0.32f, 0.98f)
    val omega = 10.5f
    val decay = exp(-zeta * omega * t)
    val oscillation = sin(omega * kotlin.math.sqrt(1f - zeta * zeta) * t + 1.15f)
    return (1f - decay * oscillation).coerceIn(0f, 1.28f)
}

/**
 * Auto-looping driver for inline Motion Library cards so users can visually compare
 * all 10 Motion Presets (M-01..M-10) before tapping into the Physics Lab.
 */
@Composable
fun AutoLoopMotionPresetStage(
    preset: MotionPresetId,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "loop_${preset.code}")
    val rawPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_${preset.code}"
    )
    // Hold briefly at 0 and 1 so the start/end state is readable
    val u = ((rawPhase - 0.10f) / 0.65f).coerceIn(0f, 1f)
    val t = evalSpringProgress(u, preset.defaultDamping)

    MotionPresetLiveStage(
        preset = preset,
        progress = t,
        compact = true,
        modifier = modifier
    )
}

/**
 * Distinct, choreographed live stage for each of the 10 Motion Presets (M-01..M-10).
 * Used both at compact scale inside Motion Library cards and full-size inside MotionLabModal.
 */
@Composable
fun MotionPresetLiveStage(
    preset: MotionPresetId,
    progress: Float,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val t = progress
    val tClamped = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 22.dp))
            .background(chrome.floatingChromeElevated),
        contentAlignment = Alignment.Center
    ) {
        when (preset) {
            MotionPresetId.SPRING_POP -> {
                // Squircle bounces up from bottom with corner morph + spring overshoot
                val sizeDp = if (compact) 36.dp else 64.dp
                Surface(
                    shape = RoundedCornerShape(((1f - tClamped) * 24f + 10f).dp),
                    color = chrome.accent,
                    modifier = Modifier
                        .size(sizeDp)
                        .graphicsLayer {
                            translationY = (1f - t) * (if (compact) 26f else 48f)
                            scaleX = 0.72f + 0.28f * t
                            scaleY = 0.72f + 0.28f * t
                            rotationZ = (1f - t) * -14f
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            if (compact) "M1" else "M3E",
                            color = chrome.onAccent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 10.sp else 14.sp
                        )
                    }
                }
            }

            MotionPresetId.SHARED_AXIS -> {
                // Outgoing card A slides left & fades while incoming card B slides in from right
                val travel = if (compact) 38f else 72f
                val cardW = if (compact) 54.dp else 96.dp
                val cardH = if (compact) 36.dp else 60.dp
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = chrome.surfaceContainerHigh,
                    modifier = Modifier
                        .width(cardW)
                        .height(cardH)
                        .graphicsLayer {
                            translationX = -t * travel
                            alpha = (1f - tClamped * 1.15f).coerceIn(0f, 1f)
                            scaleX = 1f - 0.08f * tClamped
                            scaleY = 1f - 0.08f * tClamped
                        }
                        .border(1.dp, chrome.hairline, RoundedCornerShape(10.dp))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("A", color = chrome.textSecondary, fontWeight = FontWeight.Bold, fontSize = if (compact) 11.sp else 16.sp)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = chrome.accent,
                    modifier = Modifier
                        .width(cardW)
                        .height(cardH)
                        .graphicsLayer {
                            translationX = (1f - t) * travel
                            alpha = (tClamped * 1.2f).coerceIn(0f, 1f)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("B", color = chrome.onAccent, fontWeight = FontWeight.ExtraBold, fontSize = if (compact) 11.sp else 16.sp)
                    }
                }
            }

            MotionPresetId.CONTAINER_TRANSFORM -> {
                // FAB smoothly morphs into an expanded full card
                val minW = if (compact) 28f else 48f
                val maxW = if (compact) 98f else 188f
                val minH = if (compact) 28f else 48f
                val maxH = if (compact) 52f else 92f
                val curW = (minW + (maxW - minW) * tClamped).dp
                val curH = (minH + (maxH - minH) * tClamped).dp
                val corner = (14f + (1f - tClamped) * 10f).dp
                Surface(
                    shape = RoundedCornerShape(corner),
                    color = if (tClamped > 0.55f) chrome.accentContainer else chrome.accent,
                    modifier = Modifier
                        .width(curW)
                        .height(curH)
                        .border(1.dp, chrome.accent.copy(alpha = 0.5f), RoundedCornerShape(corner))
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                        Text(
                            if (tClamped < 0.45f) "+" else "Expanded Card",
                            color = if (tClamped > 0.55f) chrome.onAccentContainer else chrome.onAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 9.sp else 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            MotionPresetId.SHAPE_MORPH -> {
                // Background card recedes & dims while hero foreground card pops forward
                val cardW = if (compact) 76.dp else 138.dp
                val cardH = if (compact) 44.dp else 72.dp
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = chrome.surfaceContainerHigh,
                    modifier = Modifier
                        .width(cardW)
                        .height(cardH)
                        .graphicsLayer {
                            val bgS = 1f - 0.14f * tClamped
                            scaleX = bgS
                            scaleY = bgS
                            alpha = (1f - 0.55f * tClamped).coerceIn(0.3f, 1f)
                        }
                ) {}
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = chrome.tertiaryContainer,
                    shadowElevation = (2f + 10f * tClamped).dp,
                    modifier = Modifier
                        .width(cardW * 0.82f)
                        .height(cardH * 0.78f)
                        .graphicsLayer {
                            val fgS = 0.65f + 0.38f * t
                            scaleX = fgS
                            scaleY = fgS
                            alpha = (0.25f + 0.75f * tClamped).coerceIn(0f, 1f)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Hero", color = chrome.onTertiaryContainer, fontWeight = FontWeight.Bold, fontSize = if (compact) 10.sp else 13.sp)
                    }
                }
            }

            MotionPresetId.WAVY_PULSE -> {
                // Concentric halo + elastic expanding pill
                val baseSize = if (compact) 42.dp else 72.dp
                Box(
                    modifier = Modifier
                        .size(baseSize)
                        .graphicsLayer {
                            val ringS = 0.75f + 0.55f * t
                            scaleX = ringS
                            scaleY = ringS
                            alpha = (0.55f * (1f - tClamped * 0.6f)).coerceIn(0f, 1f)
                        }
                        .clip(CircleShape)
                        .border(2.dp, chrome.accent, CircleShape)
                )
                Surface(
                    shape = CircleShape,
                    color = chrome.accent,
                    modifier = Modifier
                        .size(if (compact) 28.dp else 46.dp)
                        .graphicsLayer {
                            val s = 0.55f + 0.45f * t
                            scaleX = s
                            scaleY = s
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("●", color = chrome.onAccent, fontSize = if (compact) 9.sp else 14.sp)
                    }
                }
            }

            MotionPresetId.PREDICTIVE_BACK -> {
                // Foreground screen shrinks, rounds corners, and peels right to reveal previous screen
                val w = if (compact) 74.dp else 132.dp
                val h = if (compact) 48.dp else 86.dp
                // Underneath "Back" screen
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = chrome.surfaceContainerHigh,
                    modifier = Modifier
                        .width(w)
                        .height(h)
                        .border(1.dp, chrome.hairline, RoundedCornerShape(12.dp))
                ) {
                    Box(modifier = Modifier.padding(6.dp), contentAlignment = Alignment.CenterStart) {
                        Text("← Prev", color = chrome.textSecondary, fontSize = if (compact) 8.sp else 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                // Peeling foreground screen
                Surface(
                    shape = RoundedCornerShape((4f + 14f * tClamped).dp),
                    color = chrome.accent,
                    shadowElevation = (6f * tClamped).dp,
                    modifier = Modifier
                        .width(w)
                        .height(h)
                        .graphicsLayer {
                            val s = 1f - 0.16f * tClamped
                            scaleX = s
                            scaleY = s
                            translationX = t * (if (compact) 22f else 44f)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Current", color = chrome.onAccent, fontSize = if (compact) 9.sp else 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            MotionPresetId.SHEET_DETENT -> {
                // Sheet rises cleanly from bottom edge with drag handle & backdrop dim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f * tClamped)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        color = chrome.accentContainer,
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(if (compact) 40.dp else 76.dp)
                            .graphicsLayer {
                                translationY = (1f - t) * (if (compact) 38f else 74f)
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (compact) 22.dp else 36.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(chrome.onAccentContainer.copy(alpha = 0.55f))
                            )
                            Text(
                                "Sheet Detent",
                                color = chrome.onAccentContainer,
                                fontSize = if (compact) 8.sp else 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            MotionPresetId.MAGNETIC_PRESS -> {
                // Button compresses inward at mid-phase then rebounds with magnetic pop
                val pulse = sin(tClamped * PI).toFloat()
                val scale = 1f - 0.16f * pulse + (t - tClamped) * 0.25f
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.accent,
                    shadowElevation = (8f * (1f - pulse)).coerceAtLeast(1f).dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                ) {
                    Text(
                        if (compact) "Press" else "Magnetic Press",
                        color = chrome.onAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 10.sp else 13.sp,
                        modifier = Modifier.padding(horizontal = if (compact) 14.dp else 22.dp, vertical = if (compact) 7.dp else 11.dp)
                    )
                }
            }

            MotionPresetId.PUSH_PARALLAX -> {
                // Tethered puck stretches out right then snaps back elastically to anchor
                val stretch = sin(tClamped * PI).toFloat() * (if (compact) 30f else 64f)
                val accentColor = chrome.accent
                val lineColor = chrome.hairline
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cy = size.height / 2f
                    val anchorX = size.width * 0.34f
                    val puckX = anchorX + stretch
                    drawLine(
                        color = lineColor,
                        start = Offset(anchorX, cy),
                        end = Offset(puckX, cy),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(anchorX, cy))
                    drawCircle(color = accentColor, radius = (if (compact) 10.dp else 16.dp).toPx(), center = Offset(puckX, cy))
                }
            }

            MotionPresetId.STAGGER_CASCADE -> {
                // Three stacked rows cascading sequentially with staggered delays
                Column(
                    modifier = Modifier.fillMaxWidth(0.76f),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 7.dp)
                ) {
                    repeat(3) { idx ->
                        val localT = ((t - idx * 0.18f) / 0.64f).coerceIn(0f, 1.15f)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (idx == 0) chrome.accent else chrome.accentContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (compact) 11.dp else 20.dp)
                                .graphicsLayer {
                                    translationX = (1f - localT) * (if (compact) 26f else 48f)
                                    alpha = localT.coerceIn(0f, 1f)
                                }
                        ) {}
                    }
                }
            }
        }
    }
}

/**
 * Auto-looping preview stage for Screen Transitions (T-01..T-08) on the Motion Hub tab.
 */
@Composable
fun AutoLoopScreenTransitionStage(
    transition: ScreenTransitionType,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "loop_${transition.code}")
    val rawPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tphase_${transition.code}"
    )
    val u = ((rawPhase - 0.12f) / 0.62f).coerceIn(0f, 1f)
    val t = evalSpringProgress(u, 0.72f)
    val tC = t.coerceIn(0f, 1f)
    val chrome = LocalStudioChrome.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(chrome.floatingChromeElevated),
        contentAlignment = Alignment.Center
    ) {
        val w = 68.dp
        val h = 44.dp

        // Screen A (Outgoing)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = chrome.surfaceContainerHigh,
            modifier = Modifier
                .width(w)
                .height(h)
                .graphicsLayer {
                    when (transition) {
                        ScreenTransitionType.SLIDE_HORIZONTAL -> {
                            translationX = -tC * 42f
                            alpha = (1f - tC).coerceIn(0f, 1f)
                        }
                        ScreenTransitionType.SHARED_AXIS -> {
                            translationY = -tC * 28f
                            alpha = (1f - tC).coerceIn(0f, 1f)
                        }
                        ScreenTransitionType.MORPH_ZOOM -> {
                            scaleX = 1f - 0.08f * tC
                            scaleY = 1f - 0.08f * tC
                            alpha = (1f - tC * 0.7f).coerceIn(0.2f, 1f)
                        }
                        ScreenTransitionType.MODAL_SHEET -> {
                            scaleX = 1f - 0.06f * tC
                            scaleY = 1f - 0.06f * tC
                            alpha = (1f - 0.4f * tC).coerceIn(0.4f, 1f)
                        }
                        ScreenTransitionType.FADE_THROUGH -> {
                            alpha = (1f - tC * 1.8f).coerceIn(0f, 1f)
                        }
                        ScreenTransitionType.DISSOLVE -> {
                            scaleX = 1f - 0.18f * tC
                            scaleY = 1f - 0.18f * tC
                            alpha = (1f - tC).coerceIn(0f, 1f)
                        }
                        ScreenTransitionType.PUSH_PARALLAX -> {
                            translationX = -tC * 20f
                            alpha = (1f - 0.45f * tC).coerceIn(0.35f, 1f)
                        }
                        ScreenTransitionType.SPRING_POP -> {
                            alpha = (1f - tC).coerceIn(0f, 1f)
                        }
                    }
                }
                .border(1.dp, chrome.hairline, RoundedCornerShape(10.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("Screen A", color = chrome.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Screen B (Incoming)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = chrome.accent,
            modifier = Modifier
                .width(w)
                .height(h)
                .graphicsLayer {
                    when (transition) {
                        ScreenTransitionType.SLIDE_HORIZONTAL -> {
                            translationX = (1f - t) * 44f
                            alpha = tC
                        }
                        ScreenTransitionType.SHARED_AXIS -> {
                            translationY = (1f - t) * 30f
                            alpha = tC
                        }
                        ScreenTransitionType.MORPH_ZOOM -> {
                            scaleX = 0.35f + 0.65f * t
                            scaleY = 0.35f + 0.65f * t
                            alpha = (0.3f + 0.7f * tC).coerceIn(0f, 1f)
                        }
                        ScreenTransitionType.MODAL_SHEET -> {
                            translationY = (1f - t) * 42f
                            alpha = (0.4f + 0.6f * tC).coerceIn(0f, 1f)
                        }
                        ScreenTransitionType.FADE_THROUGH -> {
                            val fadeIn = ((tC - 0.35f) / 0.65f).coerceIn(0f, 1f)
                            scaleX = 0.92f + 0.08f * fadeIn
                            scaleY = 0.92f + 0.08f * fadeIn
                            alpha = fadeIn
                        }
                        ScreenTransitionType.DISSOLVE -> {
                            scaleX = 1.24f - 0.24f * t
                            scaleY = 1.24f - 0.24f * t
                            alpha = tC
                        }
                        ScreenTransitionType.PUSH_PARALLAX -> {
                            translationX = (1f - t) * 56f
                            alpha = 1f
                        }
                        ScreenTransitionType.SPRING_POP -> {
                            scaleX = 0.55f + 0.45f * t
                            scaleY = 0.55f + 0.45f * t
                            alpha = tC
                        }
                    }
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("Screen B", color = chrome.onAccent, fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
