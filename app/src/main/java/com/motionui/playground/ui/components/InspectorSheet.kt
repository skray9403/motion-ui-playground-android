package com.motionui.playground.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.LayoutWidth
import com.motionui.playground.model.PlaygroundBlock
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.TapAction
import com.motionui.playground.model.TapActionType
import com.motionui.playground.model.TransitionId
import com.motionui.playground.ui.theme.LocalShellTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElementInspectorSheet(
    block: PlaygroundBlock,
    screens: List<PlaygroundScreenModel>,
    activeScreenId: String,
    defaultScreenTransition: TransitionId,
    onUpdate: ((PlaygroundBlock) -> PlaygroundBlock) -> Unit,
    onTestAction: () -> Unit,
    onDismiss: () -> Unit
) {
    val shell = LocalShellTokens.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val motionTokens = DesignLanguages.get(block.motionId ?: block.visualId)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = shell.surface,
        contentColor = shell.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "INSPECT: ${block.type.label.uppercase()}",
                color = shell.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = shell.text,
                unfocusedTextColor = shell.text,
                focusedBorderColor = shell.primary,
                unfocusedBorderColor = shell.outline,
                focusedLabelColor = shell.primary,
                unfocusedLabelColor = shell.textMuted
            )

            OutlinedTextField(
                value = block.label,
                onValueChange = { v -> onUpdate { it.copy(label = v) } },
                label = { Text("Label / Title") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = block.subtitle ?: "",
                onValueChange = { v -> onUpdate { it.copy(subtitle = v.ifBlank { null }) } },
                label = { Text("Subtitle (optional)") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            // Grid Width
            SectionLabel("GRID SPAN")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipChoice(
                    label = "Full (1 Col)",
                    selected = block.layoutWidth == LayoutWidth.FULL,
                    onClick = { onUpdate { it.copy(layoutWidth = LayoutWidth.FULL) } }
                )
                ChipChoice(
                    label = "Half (2 Col)",
                    selected = block.layoutWidth == LayoutWidth.HALF,
                    onClick = { onUpdate { it.copy(layoutWidth = LayoutWidth.HALF) } }
                )
            }

            // Visual Language
            SectionLabel("VISUAL LANGUAGE (9)")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LanguageId.entries.forEach { lang ->
                    ChipChoice(
                        label = lang.shortName,
                        selected = block.visualId == lang,
                        onClick = { onUpdate { it.copy(visualId = lang) } }
                    )
                }
            }

            // Motion Physics
            SectionLabel("MOTION PHYSICS")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChipChoice(
                    label = "Match Visual",
                    selected = block.motionId == null,
                    onClick = { onUpdate { it.copy(motionId = null, customSpring = null) } }
                )
                LanguageId.entries.forEach { lang ->
                    ChipChoice(
                        label = lang.shortName,
                        selected = block.motionId == lang,
                        onClick = { onUpdate { it.copy(motionId = lang, customSpring = null) } }
                    )
                }
            }

            // Enter Transition
            SectionLabel("ENTER TRANSITION")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransitionId.entries.forEach { tr ->
                    ChipChoice(
                        label = tr.label,
                        selected = block.enterTransition == tr,
                        onClick = { onUpdate { it.copy(enterTransition = tr) } }
                    )
                }
            }

            // Exit Transition
            SectionLabel("EXIT TRANSITION")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransitionId.entries.forEach { tr ->
                    val effectiveExit = block.exitTransition ?: block.enterTransition
                    ChipChoice(
                        label = tr.label,
                        selected = effectiveExit == tr,
                        onClick = { onUpdate { it.copy(exitTransition = tr) } }
                    )
                }
            }

            // Enter Stagger Delay
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel("ENTER DELAY (STAGGER)")
                    Text("${block.delayMs}ms", color = shell.text, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
                Slider(
                    value = block.delayMs.toFloat(),
                    onValueChange = { ms -> onUpdate { it.copy(delayMs = (ms / 20f).toInt() * 20) } },
                    valueRange = 0f..600f,
                    colors = SliderDefaults.colors(
                        thumbColor = shell.primary,
                        activeTrackColor = shell.primary,
                        inactiveTrackColor = shell.surfaceHigh
                    )
                )
            }

            // On Tap Action
            val currentAction = block.tapAction ?: TapAction(TapActionType.NONE)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("ON TAP ACTION (PLAY MODE)")
                if (currentAction.type != TapActionType.NONE) {
                    Text(
                        text = "Test now",
                        color = shell.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            onDismiss()
                            onTestAction()
                        }
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TapActionType.entries.forEach { actType ->
                    ChipChoice(
                        label = actType.label.substringBefore(" ("),
                        selected = currentAction.type == actType,
                        onClick = {
                            val fallbackTarget = screens.firstOrNull { it.id != activeScreenId }?.id ?: screens.firstOrNull()?.id
                            onUpdate {
                                it.copy(
                                    tapAction = if (actType == TapActionType.NONE) null else currentAction.copy(
                                        type = actType,
                                        targetScreenId = if (actType == TapActionType.NAVIGATE) {
                                            currentAction.targetScreenId ?: fallbackTarget
                                        } else null
                                    )
                                )
                            }
                        }
                    )
                }
            }

            if (currentAction.type == TapActionType.NAVIGATE) {
                SectionLabel("TARGET SCREEN")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    screens.forEach { scr ->
                        ChipChoice(
                            label = scr.name,
                            selected = currentAction.targetScreenId == scr.id,
                            onClick = {
                                onUpdate { it.copy(tapAction = currentAction.copy(targetScreenId = scr.id)) }
                            }
                        )
                    }
                }
                SectionLabel("NAVIGATION TRANSITION OVERRIDE")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TransitionId.entries.forEach { tr ->
                        val activeTr = currentAction.transitionOverride ?: defaultScreenTransition
                        ChipChoice(
                            label = tr.label,
                            selected = activeTr == tr,
                            onClick = {
                                onUpdate { it.copy(tapAction = currentAction.copy(transitionOverride = tr)) }
                            }
                        )
                    }
                }
            }

            if (currentAction.type == TapActionType.TOAST) {
                OutlinedTextField(
                    value = currentAction.toastMessage ?: "",
                    onValueChange = { v -> onUpdate { it.copy(tapAction = currentAction.copy(toastMessage = v)) } },
                    label = { Text("Toast message") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (currentAction.type == TapActionType.SHEET) {
                OutlinedTextField(
                    value = currentAction.sheetTitle ?: "",
                    onValueChange = { v -> onUpdate { it.copy(tapAction = currentAction.copy(sheetTitle = v)) } },
                    label = { Text("Bottom sheet title") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Live Spring Physics Tuner
            LivePhysicsTuner(
                stiffness = block.customSpring?.stiffness ?: motionTokens.defaultStiffness,
                dampingRatio = block.customSpring?.dampingRatio ?: motionTokens.defaultDampingRatio,
                mass = block.customSpring?.mass ?: 1f,
                isCustom = block.customSpring != null,
                onTune = { tuned -> onUpdate { it.copy(customSpring = tuned) } },
                onReset = { onUpdate { it.copy(customSpring = null) } }
            )

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = shell.primary,
                    contentColor = shell.onPrimary
                ),
                shape = RoundedCornerShape(shell.controlRadius),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Done")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val shell = LocalShellTokens.current
    Text(
        text = text,
        color = shell.textMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace
    )
}

@Composable
private fun ChipChoice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shell = LocalShellTokens.current
    Surface(
        color = if (selected) shell.primaryContainer else shell.surfaceHigh,
        shape = RoundedCornerShape(shell.controlRadius),
        modifier = Modifier
            .clip(RoundedCornerShape(shell.controlRadius))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) shell.onPrimaryContainer else shell.text,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
