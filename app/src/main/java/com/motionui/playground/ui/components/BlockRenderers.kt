package com.motionui.playground.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.model.BlockType
import com.motionui.playground.model.PlaygroundBlock
import com.motionui.playground.model.TapActionType
import com.motionui.playground.model.TransitionId
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun AnimatedPlaygroundBlock(
    block: PlaygroundBlock,
    speedFactor: Float,
    replayNonce: Int,
    playMode: Boolean,
    onTriggerAction: (PlaygroundBlock) -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember(block.uid, block.enterTransition, block.delayMs, replayNonce) {
        mutableStateOf(false)
    }

    LaunchedEffect(block.uid, block.enterTransition, block.delayMs, replayNonce) {
        if (block.delayMs > 0) {
            delay((block.delayMs / speedFactor).toLong())
        }
        visible = true
    }

    val motionTokens = DesignLanguages.get(block.motionId ?: block.visualId)
    val stiffness = (block.customSpring?.stiffness ?: motionTokens.defaultStiffness) * speedFactor * speedFactor
    val damping = block.customSpring?.dampingRatio ?: motionTokens.defaultDampingRatio

    val enterSpec = when (block.enterTransition) {
        TransitionId.FADE_SCALE -> fadeIn(spring(damping, stiffness)) + scaleIn(spring(damping, stiffness), initialScale = 0.90f)
        TransitionId.SLIDE_PUSH -> fadeIn(spring(damping, stiffness)) + slideInHorizontally(spring(damping, stiffness)) { it / 3 }
        TransitionId.SHEET_RISE -> fadeIn(spring(damping, stiffness)) + slideInVertically(spring(damping, stiffness)) { it / 2 }
        TransitionId.CONTAINER_MORPH -> fadeIn(spring(damping, stiffness)) + scaleIn(spring(damping, stiffness), initialScale = 0.80f)
        TransitionId.CLIP_REVEAL -> fadeIn(spring(damping, stiffness)) + expandVertically(spring(damping, stiffness))
        TransitionId.STAGGER_CASCADE -> fadeIn(spring(damping, stiffness)) + slideInVertically(spring(damping, stiffness)) { it / 4 }
        TransitionId.HARD_CUT -> fadeIn(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessHigh))
    }

    val exitTr = block.exitTransition ?: block.enterTransition
    val exitSpec = when (exitTr) {
        TransitionId.FADE_SCALE -> fadeOut() + scaleOut(targetScale = 0.92f)
        TransitionId.SLIDE_PUSH -> fadeOut() + slideOutHorizontally { -it / 3 }
        TransitionId.SHEET_RISE -> fadeOut() + slideOutVertically { it / 2 }
        TransitionId.CONTAINER_MORPH -> fadeOut() + scaleOut(targetScale = 0.85f)
        TransitionId.CLIP_REVEAL -> fadeOut() + shrinkVertically()
        TransitionId.STAGGER_CASCADE -> fadeOut() + slideOutVertically { -it / 4 }
        TransitionId.HARD_CUT -> fadeOut()
    }

    AnimatedVisibility(
        visible = visible,
        enter = enterSpec,
        exit = exitSpec,
        modifier = modifier.fillMaxWidth()
    ) {
        NativeBlockContent(
            block = block,
            speedFactor = speedFactor,
            playMode = playMode,
            onTriggerAction = onTriggerAction
        )
    }
}

@Composable
private fun NativeBlockContent(
    block: PlaygroundBlock,
    speedFactor: Float,
    playMode: Boolean,
    onTriggerAction: (PlaygroundBlock) -> Unit
) {
    val vis = DesignLanguages.get(block.visualId)
    val mot = DesignLanguages.get(block.motionId ?: block.visualId)
    val stiffness = (block.customSpring?.stiffness ?: mot.defaultStiffness) * speedFactor * speedFactor
    val damping = block.customSpring?.dampingRatio ?: mot.defaultDampingRatio
    val shape = RoundedCornerShape(vis.radiusDp.dp)
    val pillShape = RoundedCornerShape(vis.pillRadiusDp.coerceAtMost(50).dp)
    val border = if (vis.borderWidthDp > 0f) BorderStroke(vis.borderWidthDp.dp, vis.surfaceBorder) else null
    val hasAction = block.tapAction != null && block.tapAction.type != TapActionType.NONE

    when (block.type) {
        BlockType.TOP_BAR -> {
            Surface(
                shape = shape,
                color = vis.surfaceElevated,
                border = border,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (playMode && hasAction) Modifier.clickable { onTriggerAction(block) } else Modifier
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = block.label,
                            color = vis.surfaceText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!block.subtitle.isNullOrBlank()) {
                            Text(
                                text = block.subtitle,
                                color = vis.surfaceMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(vis.accent)
                    )
                }
            }
        }

        BlockType.SEARCH_BAR -> {
            var query by remember(block.uid) { mutableStateOf("") }
            Surface(
                shape = pillShape,
                color = vis.surfaceBg,
                border = BorderStroke(1.dp, vis.surfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = vis.surfaceMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    if (playMode) {
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = vis.surfaceText, fontSize = 13.sp),
                            cursorBrush = SolidColor(vis.accent),
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                if (query.isEmpty()) {
                                    Text(block.label, color = vis.surfaceMuted, fontSize = 13.sp)
                                }
                                inner()
                            }
                        )
                    } else {
                        Text(
                            text = block.label,
                            color = vis.surfaceMuted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        BlockType.SEGMENTED_TABS -> {
            val labels = remember(block.label) {
                block.label.split("/").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty {
                    listOf("All", "Unread", "Saved")
                }
            }
            var activeTab by remember(block.uid) { mutableIntStateOf(0) }
            Surface(
                shape = pillShape,
                color = vis.surfaceBg,
                border = border,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    labels.take(4).forEachIndexed { idx, tabLabel ->
                        val selected = idx == activeTab
                        val scale by animateFloatAsState(
                            targetValue = if (selected) 1f else 0.96f,
                            animationSpec = spring(damping, stiffness),
                            label = "tabScale"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .scale(scale)
                                .clip(pillShape)
                                .background(if (selected) vis.accentBg else vis.surfaceBg)
                                .clickable {
                                    activeTab = idx
                                    if (playMode && hasAction) onTriggerAction(block)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabLabel,
                                color = if (selected) vis.accentText else vis.surfaceMuted,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        BlockType.HERO_CARD -> {
            var expanded by remember(block.uid) { mutableStateOf(false) }
            val pad by animateDpAsState(
                targetValue = if (expanded) 18.dp else 14.dp,
                animationSpec = spring(damping, stiffness),
                label = "cardPad"
            )
            Surface(
                shape = shape,
                color = vis.surfaceElevated,
                border = border,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (playMode && hasAction) {
                            onTriggerAction(block)
                        } else {
                            expanded = !expanded
                        }
                    }
            ) {
                Column(
                    modifier = Modifier.padding(pad),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = block.label,
                            color = vis.surfaceText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(shape = pillShape, color = vis.accentBg) {
                            Text(
                                text = if (playMode && hasAction) "Open" else if (expanded) "Less" else "More",
                                color = vis.accentText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (!block.subtitle.isNullOrBlank()) {
                        Text(
                            text = block.subtitle,
                            color = vis.surfaceMuted,
                            fontSize = 12.sp,
                            maxLines = if (expanded) 4 else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = "Spring physics: stiffness=${stiffness.toInt()}, damping=${"%.2f".format(damping)}. Tap again to collapse.",
                            color = vis.accent,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        BlockType.TOGGLE_ROW -> {
            var checked by remember(block.uid) { mutableStateOf(true) }
            Surface(
                shape = shape,
                color = vis.surfaceElevated,
                border = border,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        checked = !checked
                        if (playMode && hasAction) onTriggerAction(block)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = block.label,
                            color = vis.surfaceText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!block.subtitle.isNullOrBlank()) {
                            Text(
                                text = block.subtitle,
                                color = vis.surfaceMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Switch(
                        checked = checked,
                        onCheckedChange = {
                            checked = it
                            if (playMode && hasAction) onTriggerAction(block)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = vis.accentText,
                            checkedTrackColor = vis.accentBg,
                            uncheckedTrackColor = vis.surfaceBg
                        )
                    )
                }
            }
        }

        BlockType.BUTTON_GROUP -> {
            var pressed by remember(block.uid) { mutableStateOf(false) }
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.94f else 1f,
                animationSpec = spring(damping, stiffness),
                label = "btnScale"
            )
            LaunchedEffect(pressed) {
                if (pressed) {
                    delay(140)
                    pressed = false
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = pillShape,
                    color = vis.accentBg,
                    modifier = Modifier
                        .weight(1f)
                        .scale(scale)
                        .clickable {
                            pressed = true
                            if (playMode && hasAction) onTriggerAction(block)
                        }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = block.label,
                            color = vis.accentText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!block.subtitle.isNullOrBlank()) {
                    Surface(
                        shape = pillShape,
                        color = vis.surfaceElevated,
                        border = BorderStroke(1.dp, vis.surfaceBorder),
                        modifier = Modifier
                            .clickable {
                                if (playMode && hasAction) onTriggerAction(block)
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = block.subtitle,
                                color = vis.surfaceText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        BlockType.SWIPE_ROW -> {
            var rawOffset by remember(block.uid) { mutableFloatStateOf(0f) }
            var archived by remember(block.uid) { mutableStateOf(false) }
            val animatedX by animateFloatAsState(
                targetValue = rawOffset,
                animationSpec = spring(damping, stiffness),
                label = "swipeX"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(vis.accentBg)
            ) {
                Text(
                    text = if (archived) "Archived! Tap to undo" else "Archive →",
                    color = vis.accentText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 16.dp)
                )
                Surface(
                    shape = shape,
                    color = vis.surfaceElevated,
                    border = border,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(animatedX.roundToInt(), 0) }
                        .pointerInput(block.uid) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (rawOffset > 140f) {
                                        archived = !archived
                                        if (playMode && hasAction) onTriggerAction(block)
                                    }
                                    rawOffset = 0f
                                },
                                onHorizontalDrag = { _, dragAmount ->
                                    rawOffset = (rawOffset + dragAmount).coerceIn(0f, 240f)
                                }
                            )
                        }
                        .clickable {
                            if (archived) archived = false
                            else if (playMode && hasAction) onTriggerAction(block)
                        }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text(
                            text = if (archived) "${block.label} (Archived)" else block.label,
                            color = vis.surfaceText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!block.subtitle.isNullOrBlank()) {
                            Text(block.subtitle, color = vis.surfaceMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        BlockType.ACCORDION -> {
            var open by remember(block.uid) { mutableStateOf(false) }
            Surface(
                shape = shape,
                color = vis.surfaceElevated,
                border = border,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        open = !open
                        if (playMode && hasAction) onTriggerAction(block)
                    }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = block.label,
                            color = vis.surfaceText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = vis.surfaceMuted
                        )
                    }
                    AnimatedVisibility(visible = open) {
                        Text(
                            text = block.subtitle ?: "Expanded details animated with native spring physics.",
                            color = vis.surfaceMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        BlockType.POPOVER -> {
            var expanded by remember(block.uid) { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = shape,
                    color = vis.surfaceElevated,
                    border = border,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expanded = true
                            if (playMode && hasAction) onTriggerAction(block)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(block.label, color = vis.surfaceText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Rounded.MoreVert, contentDescription = null, tint = vis.surfaceMuted, modifier = Modifier.size(16.dp))
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Pin to top", "Mute notifications", "Export spec").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { expanded = false }
                        )
                    }
                }
            }
        }

        BlockType.BOTTOM_SHEET -> {
            Surface(
                shape = shape,
                color = vis.surfaceElevated,
                border = BorderStroke(1.dp, vis.surfaceBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTriggerAction(block) }
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = block.label,
                        color = vis.surfaceText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        BlockType.TOAST -> {
            Surface(
                shape = pillShape,
                color = vis.accentBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTriggerAction(block) }
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = null,
                        tint = vis.accentText,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = " ${block.label}",
                        color = vis.accentText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        BlockType.FAB -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = vis.accentBg,
                    modifier = Modifier
                        .height(50.dp)
                        .clickable { onTriggerAction(block) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = vis.accentText,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = block.label,
                            color = vis.accentText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
