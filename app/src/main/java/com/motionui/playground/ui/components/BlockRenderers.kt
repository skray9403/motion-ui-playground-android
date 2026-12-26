package com.motionui.playground.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.TransitionPreset
import kotlinx.coroutines.delay

@Composable
fun AnimatedCanvasNodeContent(
    node: CanvasNode,
    replayTick: Int,
    speedMultiplier: Float,
    isPressed: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember(node.id) { Animatable(1f) }
    val pressAnim = remember(node.id) { Animatable(1f) }

    LaunchedEffect(replayTick, node.enterTransition, node.spring, speedMultiplier) {
        progress.snapTo(0f)
        val scaledDelay = (node.spring.delayMs / speedMultiplier.coerceAtLeast(0.1f)).toLong()
        if (scaledDelay > 0L) delay(scaledDelay)
        val effectiveStiffness = (node.spring.stiffness * speedMultiplier * speedMultiplier)
            .coerceIn(40f, 1600f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = node.spring.dampingRatio.coerceIn(0.3f, 1.3f),
                stiffness = effectiveStiffness
            )
        )
    }

    LaunchedEffect(isPressed, node.pressScale) {
        pressAnim.animateTo(
            targetValue = if (isPressed) node.pressScale else 1f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val p = progress.value
    val pClamped = p.coerceIn(0f, 1f)

    Box(
        modifier = modifier.graphicsLayer {
            val scalePress = pressAnim.value
            when (node.enterTransition) {
                TransitionPreset.SPRING_SLIDE_UP -> {
                    translationY = (1f - p) * 44f * density
                    alpha = pClamped
                    scaleX = scalePress
                    scaleY = scalePress
                }
                TransitionPreset.SPRING_SCALE_FADE -> {
                    val s = (0.88f + 0.12f * p) * scalePress
                    scaleX = s
                    scaleY = s
                    alpha = pClamped
                }
                TransitionPreset.SLIDE_PUSH -> {
                    translationX = (1f - p) * 64f * density
                    alpha = pClamped
                    scaleX = scalePress
                    scaleY = scalePress
                }
                TransitionPreset.SHARED_AXIS_X -> {
                    translationX = (1f - p) * 32f * density
                    alpha = pClamped
                    scaleX = (0.95f + 0.05f * p) * scalePress
                    scaleY = (0.95f + 0.05f * p) * scalePress
                }
                TransitionPreset.MORPH_EXPAND -> {
                    val s = (0.78f + 0.22f * p) * scalePress
                    scaleX = s
                    scaleY = s
                    alpha = pClamped
                }
                TransitionPreset.ELASTIC_POP -> {
                    val s = (0.68f + 0.32f * p) * scalePress
                    scaleX = s
                    scaleY = s
                    alpha = pClamped
                }
                TransitionPreset.FADE_THROUGH -> {
                    alpha = pClamped
                    scaleX = scalePress
                    scaleY = scalePress
                }
            }
        }
    ) {
        NodeSurfaceRenderer(node = node)
    }
}

@Composable
private fun NodeSurfaceRenderer(node: CanvasNode) {
    val tokens = DesignLanguages.get(node.languageId)
    val radius = (node.cornerRadiusOverrideDp ?: tokens.radiusDp.toFloat()).dp
    val border = if (tokens.borderWidthDp > 0f) {
        BorderStroke(tokens.borderWidthDp.dp, tokens.surfaceBorder)
    } else null

    when (node.type) {
        ElementType.HEADER_BAR -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = tokens.surfaceElevated,
                border = border
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = node.title,
                            color = tokens.surfaceText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (node.subtitle.isNotBlank()) {
                            Text(
                                text = node.subtitle,
                                color = tokens.surfaceMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(tokens.accent)
                    )
                }
            }
        }

        ElementType.HERO_CARD -> {
            val shape = RoundedCornerShape(radius)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(tokens.surfaceElevated, tokens.surfaceBg)
                        )
                    )
                    .then(
                        if (border != null) Modifier.border(border, shape) else Modifier
                    )
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.pillRadiusDp.dp))
                            .background(tokens.accent.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = node.languageId.shortName,
                            color = tokens.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text(
                            text = node.title,
                            color = tokens.surfaceText,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (node.subtitle.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = node.subtitle,
                                color = tokens.surfaceMuted,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        ElementType.FEATURE_CARD -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = tokens.surfaceElevated,
                border = border
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape((radius.value * 0.55f).coerceAtLeast(6f).dp))
                            .background(tokens.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = node.title.take(1).uppercase(),
                            color = tokens.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = node.title,
                            color = tokens.surfaceText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (node.subtitle.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = node.subtitle,
                                color = tokens.surfaceMuted,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        ElementType.METRIC_TILE -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = tokens.surfaceElevated,
                border = border
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = node.subtitle.ifBlank { "METRIC" },
                        color = tokens.surfaceMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = node.title,
                        color = tokens.surfaceText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        ElementType.ACTION_BUTTON -> {
            val pillRadius = (node.cornerRadiusOverrideDp ?: tokens.pillRadiusDp.toFloat()).dp
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(pillRadius),
                color = if (node.isToggled) tokens.accentBg else tokens.surfaceElevated,
                border = if (node.isToggled) null else border
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = node.title,
                        color = if (node.isToggled) tokens.accentText else tokens.surfaceText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        ElementType.FLOATING_FAB -> {
            val fabRadius = (node.cornerRadiusOverrideDp ?: (tokens.radiusDp.coerceAtMost(20)).toFloat()).dp
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(fabRadius),
                color = tokens.accentBg,
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = node.title,
                        tint = tokens.accentText,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        ElementType.TOGGLE_ROW -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = tokens.surfaceElevated,
                border = border
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = node.title,
                            color = tokens.surfaceText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (node.subtitle.isNotBlank()) {
                            Text(
                                text = node.subtitle,
                                color = tokens.surfaceMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Switch(
                        checked = node.isToggled,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = tokens.accentText,
                            checkedTrackColor = tokens.accentBg
                        )
                    )
                }
            }
        }

        ElementType.PILL_CHIP -> {
            val chipRadius = (node.cornerRadiusOverrideDp ?: tokens.pillRadiusDp.toFloat()).dp
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(chipRadius),
                color = if (node.isToggled) tokens.accentBg else tokens.surfaceElevated,
                border = if (node.isToggled) null else border
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = node.title,
                        color = if (node.isToggled) tokens.accentText else tokens.surfaceText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        ElementType.CHAT_BUBBLE -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(
                    topStart = radius,
                    topEnd = radius,
                    bottomStart = if (node.isToggled) radius else 6.dp,
                    bottomEnd = if (node.isToggled) 6.dp else radius
                ),
                color = if (node.isToggled) tokens.accentBg else tokens.surfaceElevated,
                border = if (node.isToggled) null else border
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = node.title,
                        color = if (node.isToggled) tokens.accentText else tokens.surfaceText,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (node.subtitle.isNotBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = node.subtitle,
                            color = (if (node.isToggled) tokens.accentText else tokens.surfaceMuted).copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        ElementType.MEDIA_PLAYER -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = tokens.surfaceElevated,
                border = border
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.accentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (node.isToggled) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            tint = tokens.accentText
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = node.title,
                            color = tokens.surfaceText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (node.subtitle.isNotBlank()) {
                            Text(
                                text = node.subtitle,
                                color = tokens.surfaceMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(tokens.surfaceBorder.copy(alpha = 0.6f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (node.isToggled) 0.62f else 0.34f)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accent)
                            )
                        }
                    }
                }
            }
        }

        ElementType.TAB_BAR -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = tokens.surfaceElevated,
                border = border
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val items = listOf(
                        Icons.Rounded.Home to "Home",
                        Icons.Rounded.Search to "Explore",
                        Icons.Rounded.Person to "Profile"
                    )
                    items.forEachIndexed { idx, (icon, label) ->
                        val active = idx == 0
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (active) tokens.accent else tokens.surfaceMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                color = if (active) tokens.accent else tokens.surfaceMuted,
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        ElementType.MODAL_SHEET -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = tokens.surfaceElevated,
                border = border
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(tokens.surfaceMuted.copy(alpha = 0.45f))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = node.title,
                        color = tokens.surfaceText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (node.subtitle.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = node.subtitle,
                            color = tokens.surfaceMuted,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
