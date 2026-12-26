package com.motionui.playground.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.NodeTextAlign
import com.motionui.playground.model.TransitionPreset
import kotlinx.coroutines.delay

fun parseHexColorOrNull(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return try {
        val cleaned = hex.removePrefix("#")
        val parsed = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000 or parsed)
            8 -> Color(parsed)
            else -> null
        }
    } catch (_: Throwable) {
        null
    }
}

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
            rotationZ = node.rotationDeg
            when (node.enterTransition) {
                TransitionPreset.SPRING_SLIDE_UP -> {
                    translationY = (1f - p) * 44f * density
                    alpha = pClamped * node.opacity
                    scaleX = scalePress
                    scaleY = scalePress
                }
                TransitionPreset.SPRING_SCALE_FADE -> {
                    val s = (0.88f + 0.12f * p) * scalePress
                    scaleX = s
                    scaleY = s
                    alpha = pClamped * node.opacity
                }
                TransitionPreset.SLIDE_PUSH -> {
                    translationX = (1f - p) * 64f * density
                    alpha = pClamped * node.opacity
                    scaleX = scalePress
                    scaleY = scalePress
                }
                TransitionPreset.SHARED_AXIS_X -> {
                    translationX = (1f - p) * 32f * density
                    alpha = pClamped * node.opacity
                    scaleX = (0.95f + 0.05f * p) * scalePress
                    scaleY = (0.95f + 0.05f * p) * scalePress
                }
                TransitionPreset.MORPH_EXPAND -> {
                    val s = (0.78f + 0.22f * p) * scalePress
                    scaleX = s
                    scaleY = s
                    alpha = pClamped * node.opacity
                }
                TransitionPreset.ELASTIC_POP -> {
                    val s = (0.68f + 0.32f * p) * scalePress
                    scaleX = s
                    scaleY = s
                    alpha = pClamped * node.opacity
                }
                TransitionPreset.FADE_THROUGH -> {
                    alpha = pClamped * node.opacity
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
fun NodeSurfaceRenderer(node: CanvasNode) {
    val tokens = DesignLanguages.get(node.languageId)
    val radius = (node.cornerRadiusOverrideDp ?: tokens.radiusDp.toFloat()).dp
    val fillOverride = parseHexColorOrNull(node.fillHex)
    val strokeOverride = parseHexColorOrNull(node.strokeHex)
    val effectiveStrokeWidth = if (node.strokeWidthDp > 0f) node.strokeWidthDp else tokens.borderWidthDp
    val border = if (effectiveStrokeWidth > 0f) {
        BorderStroke(effectiveStrokeWidth.dp, strokeOverride ?: tokens.surfaceBorder)
    } else null
    val surfaceColor = fillOverride ?: tokens.surfaceElevated
    val shape = RoundedCornerShape(radius)
    val cardSurfaceModifier = Modifier
        .fillMaxSize()
        .clip(shape)
        .background(surfaceColor)
        .then(
            if (effectiveStrokeWidth > 0f) {
                Modifier.border(effectiveStrokeWidth.dp, strokeOverride ?: tokens.surfaceBorder, shape)
            } else {
                Modifier
            }
        )
    val weight = if (node.isBold) FontWeight.SemiBold else FontWeight.Normal
    val align = when (node.textAlign) {
        NodeTextAlign.START -> TextAlign.Start
        NodeTextAlign.CENTER -> TextAlign.Center
        NodeTextAlign.END -> TextAlign.End
    }

    when (node.type) {
        ElementType.FRAME_CONTAINER -> {
            val shape = RoundedCornerShape(radius)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(fillOverride ?: tokens.surfaceBg.copy(alpha = 0.85f))
                    .border(
                        width = if (effectiveStrokeWidth > 0f) effectiveStrokeWidth.dp else 1.dp,
                        color = strokeOverride ?: tokens.surfaceBorder.copy(alpha = 0.7f),
                        shape = shape
                    )
                    .padding(12.dp)
            ) {
                if (node.title.isNotBlank()) {
                    Text(
                        text = node.title,
                        color = tokens.surfaceMuted,
                        fontSize = (node.fontSizeSp ?: 11f).sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        ElementType.RECTANGLE -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = fillOverride ?: tokens.accent.copy(alpha = 0.22f),
                border = border
            ) {}
        }

        ElementType.TEXT_BLOCK -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                contentAlignment = when (node.textAlign) {
                    NodeTextAlign.START -> Alignment.CenterStart
                    NodeTextAlign.CENTER -> Alignment.Center
                    NodeTextAlign.END -> Alignment.CenterEnd
                }
            ) {
                Text(
                    text = node.title.ifBlank { "Text" },
                    color = fillOverride ?: tokens.surfaceText,
                    fontSize = (node.fontSizeSp ?: 20f).sp,
                    fontWeight = if (node.isBold) FontWeight.Bold else FontWeight.Normal,
                    textAlign = align,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        ElementType.AVATAR_CIRCLE -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                color = fillOverride ?: tokens.accentBg,
                border = border
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = node.title.take(2).uppercase(),
                        color = tokens.accentText,
                        fontSize = (node.fontSizeSp ?: 18f).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        ElementType.IMAGE_FRAME -> {
            val shape = RoundedCornerShape(radius)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        if (fillOverride != null) Brush.linearGradient(listOf(fillOverride, fillOverride.copy(alpha = 0.7f)))
                        else Brush.linearGradient(listOf(tokens.accentBg.copy(alpha = 0.65f), tokens.surfaceElevated))
                    )
                    .then(if (border != null) Modifier.border(border, shape) else Modifier)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = null,
                    tint = tokens.accent.copy(alpha = 0.45f),
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                )
                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    if (node.title.isNotBlank()) {
                        Text(node.title, color = tokens.surfaceText, fontSize = (node.fontSizeSp ?: 16f).sp, fontWeight = FontWeight.Bold)
                    }
                    if (node.subtitle.isNotBlank()) {
                        Text(node.subtitle, color = tokens.surfaceMuted, fontSize = 12.sp)
                    }
                }
            }
        }

        ElementType.DIVIDER_LINE -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (effectiveStrokeWidth > 0f) effectiveStrokeWidth.dp else 1.5.dp)
                        .background(fillOverride ?: tokens.surfaceBorder)
                )
            }
        }

        ElementType.INPUT_FIELD -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = fillOverride ?: tokens.surfaceBg,
                border = border ?: BorderStroke(1.dp, tokens.surfaceBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = tokens.surfaceMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = node.title,
                        color = tokens.surfaceMuted,
                        fontSize = (node.fontSizeSp ?: 14f).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        ElementType.ICON_BADGE -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = fillOverride ?: tokens.accentBg,
                border = border
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = node.title,
                        tint = tokens.accentText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        ElementType.HEADER_BAR -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(radius),
                color = surfaceColor,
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
                            fontSize = (node.fontSizeSp ?: 17f).sp,
                            fontWeight = weight,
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
                        if (fillOverride != null) Brush.linearGradient(listOf(fillOverride, fillOverride.copy(alpha = 0.8f)))
                        else Brush.linearGradient(listOf(tokens.surfaceElevated, tokens.surfaceBg))
                    )
                    .then(if (border != null) Modifier.border(border, shape) else Modifier)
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
                            fontSize = (node.fontSizeSp ?: 22f).sp,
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
                color = surfaceColor,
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
                            fontSize = (node.fontSizeSp ?: 15f).sp,
                            fontWeight = weight,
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
                color = surfaceColor,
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
                        fontSize = (node.fontSizeSp ?: 24f).sp,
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
                color = fillOverride ?: if (node.isToggled) tokens.accentBg else tokens.surfaceElevated,
                border = if (node.isToggled && fillOverride == null) null else border
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = node.title,
                        color = if (node.isToggled) tokens.accentText else tokens.surfaceText,
                        fontSize = (node.fontSizeSp ?: 14f).sp,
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
                color = fillOverride ?: tokens.accentBg,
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
                color = surfaceColor,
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
                            fontSize = (node.fontSizeSp ?: 14f).sp,
                            fontWeight = weight,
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
                color = fillOverride ?: if (node.isToggled) tokens.accentBg else tokens.surfaceElevated,
                border = if (node.isToggled && fillOverride == null) null else border
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = node.title,
                        color = if (node.isToggled) tokens.accentText else tokens.surfaceText,
                        fontSize = (node.fontSizeSp ?: 13f).sp,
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
                color = fillOverride ?: if (node.isToggled) tokens.accentBg else tokens.surfaceElevated,
                border = if (node.isToggled && fillOverride == null) null else border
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
                        fontSize = (node.fontSizeSp ?: 14f).sp,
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
                color = surfaceColor,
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
                            .clip(RoundedCornerShape(12.dp))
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
                            fontSize = (node.fontSizeSp ?: 14f).sp,
                            fontWeight = weight,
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
                color = surfaceColor,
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
                color = surfaceColor,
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
                        fontSize = (node.fontSizeSp ?: 15f).sp,
                        fontWeight = weight,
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

        ElementType.SHIMMER_SKELETON -> {
            val transition = rememberInfiniteTransition(label = "shimmer")
            val shift by transition.animateFloat(
                initialValue = 0f,
                targetValue = 700f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1250, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "shimmerShift"
            )
            val shimmerBrush = Brush.linearGradient(
                colors = listOf(
                    tokens.surfaceMuted.copy(alpha = 0.16f),
                    tokens.accent.copy(alpha = 0.34f),
                    tokens.surfaceMuted.copy(alpha = 0.16f)
                ),
                start = Offset(shift - 260f, 0f),
                end = Offset(shift, 140f)
            )
            Box(modifier = cardSurfaceModifier.padding(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(shimmerBrush)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(shimmerBrush)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.45f)
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(shimmerBrush)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(shimmerBrush)
                    )
                }
            }
        }

        ElementType.FROSTED_GLASS_CARD -> {
            val frostBg = (fillOverride ?: tokens.surfaceElevated).copy(alpha = 0.74f)
            val frostBorder = (strokeOverride ?: tokens.accent).copy(alpha = 0.45f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                frostBg,
                                tokens.accent.copy(alpha = 0.14f),
                                frostBg.copy(alpha = 0.82f)
                            )
                        )
                    )
                    .border(1.2.dp, frostBorder, shape)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = node.title,
                        color = tokens.surfaceText,
                        fontSize = (node.fontSizeSp ?: 15f).sp,
                        fontWeight = weight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (node.subtitle.isNotBlank()) {
                        Text(
                            text = node.subtitle,
                            color = tokens.surfaceMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        ElementType.SONNER_TOAST -> {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(0.92f)
                        .height(16.dp)
                        .clip(shape)
                        .background((fillOverride ?: tokens.surfaceElevated).copy(alpha = 0.5f))
                )
                Row(
                    modifier = cardSurfaceModifier
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = node.title,
                            color = tokens.surfaceText,
                            fontSize = (node.fontSizeSp ?: 13f).sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (node.subtitle.isNotBlank()) {
                            Text(
                                text = node.subtitle,
                                color = tokens.surfaceMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(tokens.accent)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("Undo", color = tokens.accentText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        ElementType.ELASTIC_SCRUBBER -> {
            val fillPct = if (node.isToggled) 0.78f else 0.42f
            Box(
                modifier = cardSurfaceModifier.padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(node.title, color = tokens.surfaceText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(node.subtitle, color = tokens.surfaceMuted, fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(tokens.surfaceMuted.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fillPct)
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(tokens.accent)
                        )
                    }
                }
            }
        }

        ElementType.CHART_CARD -> {
            val bars = listOf(0.42f, 0.68f, 0.52f, 0.88f, 0.74f, 0.96f, 0.64f)
            Column(
                modifier = cardSurfaceModifier.padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = node.title,
                        color = tokens.surfaceText,
                        fontSize = (node.fontSizeSp ?: 14f).sp,
                        fontWeight = weight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (node.subtitle.isNotBlank()) {
                        Text(node.subtitle, color = tokens.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    bars.forEachIndexed { idx, ratio ->
                        val barColor = if (idx == 5) tokens.accent else tokens.accent.copy(alpha = 0.38f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height((58f * ratio).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(barColor)
                        )
                    }
                }
            }
        }

        ElementType.SWIPE_ROW -> {
            Row(
                modifier = cardSurfaceModifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(34.dp)
                        .clip(CircleShape)
                        .background(tokens.accent)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = node.title,
                        color = tokens.surfaceText,
                        fontSize = (node.fontSizeSp ?: 14f).sp,
                        fontWeight = weight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (node.subtitle.isNotBlank()) {
                        Text(node.subtitle, color = tokens.surfaceMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(tokens.accent.copy(alpha = 0.18f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Swipe", color = tokens.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        ElementType.FLOATING_TAB_BAR -> {
            Row(
                modifier = cardSurfaceModifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Home", "Explore", "Library").forEachIndexed { idx, label ->
                    val active = (idx == 0 && !node.isToggled) || (idx == 1 && node.isToggled)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) tokens.accent else Color.Transparent)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (active) tokens.accentText else tokens.surfaceMuted,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
