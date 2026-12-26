package com.motionui.playground.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.data.DesignLanguages
import com.motionui.playground.model.AppShell
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.model.StarterTemplate
import com.motionui.playground.model.TapActionType
import com.motionui.playground.model.TransitionPreset
import com.motionui.playground.ui.theme.LocalStudioChrome

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddElementSheetContent(
    onAdd: (ElementType) -> Unit
) {
    val chrome = LocalStudioChrome.current
    val grouped = remember { ElementType.entries.groupBy { it.category } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add to Canvas",
            color = chrome.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        grouped.forEach { (category, types) ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = category.uppercase(),
                    color = chrome.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { type ->
                        Surface(
                            modifier = Modifier.clickable { onAdd(type) },
                            shape = RoundedCornerShape(14.dp),
                            color = chrome.floatingChromeElevated,
                            border = if (chrome.hairlineWidth > 0.dp) BorderStroke(chrome.hairlineWidth, chrome.hairline) else null
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = type.label,
                                    color = chrome.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${type.defaultW.toInt()}×${type.defaultH.toInt()}dp",
                                    color = chrome.textSecondary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MotionInspectorSheetContent(
    node: CanvasNode,
    screens: List<PlaygroundScreenModel>,
    onUpdate: ((CanvasNode) -> CanvasNode) -> Unit,
    onReplay: () -> Unit
) {
    val chrome = LocalStudioChrome.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Motion & Physics",
                    color = chrome.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${node.title} · ${node.type.label}",
                    color = chrome.textSecondary,
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onReplay,
                shape = RoundedCornerShape(chrome.pillRadius),
                colors = ButtonDefaults.buttonColors(containerColor = chrome.accent, contentColor = chrome.onAccent)
            ) {
                Text("Preview", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        LivePhysicsTuner(
            spring = node.spring,
            onChange = { newSpring -> onUpdate { it.copy(spring = newSpring) } }
        )

        SectionLabel("ENTER TRANSITION")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TransitionPreset.entries.forEach { preset ->
                SelectChip(
                    label = preset.label,
                    selected = node.enterTransition == preset,
                    onClick = { onUpdate { it.copy(enterTransition = preset) } }
                )
            }
        }

        SectionLabel("EXIT TRANSITION")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TransitionPreset.entries.forEach { preset ->
                SelectChip(
                    label = preset.label,
                    selected = node.exitTransition == preset,
                    onClick = { onUpdate { it.copy(exitTransition = preset) } }
                )
            }
        }

        TunerSlider(
            label = "Interactive Press Scale",
            valueText = "%.2f×".format(node.pressScale),
            value = node.pressScale,
            range = 0.88f..1.00f,
            onValueChange = { scale -> onUpdate { it.copy(pressScale = scale) } }
        )

        SectionLabel("ON TAP (PLAY MODE)")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TapActionType.entries.forEach { action ->
                SelectChip(
                    label = action.label,
                    selected = node.tapAction == action,
                    onClick = { onUpdate { it.copy(tapAction = action) } }
                )
            }
        }

        if (node.tapAction == TapActionType.NAVIGATE_SCREEN) {
            SectionLabel("TARGET SCREEN")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                screens.forEach { screen ->
                    SelectChip(
                        label = screen.name,
                        selected = node.targetScreenId == screen.id,
                        onClick = { onUpdate { it.copy(targetScreenId = screen.id) } }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleInspectorSheetContent(
    node: CanvasNode,
    onApplyLanguage: (LanguageId) -> Unit,
    onUpdate: ((CanvasNode) -> CanvasNode) -> Unit
) {
    val chrome = LocalStudioChrome.current
    val tokens = DesignLanguages.get(node.languageId)
    val effectiveRadius = node.cornerRadiusOverrideDp ?: tokens.radiusDp.toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Style & Content",
                color = chrome.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "x:${node.xDp.toInt()} y:${node.yDp.toInt()} · ${node.widthDp.toInt()}×${node.heightDp.toInt()}",
                color = chrome.textSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        OutlinedTextField(
            value = node.title,
            onValueChange = { v -> onUpdate { it.copy(title = v) } },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = chrome.textPrimary,
                unfocusedTextColor = chrome.textPrimary,
                focusedBorderColor = chrome.accent,
                unfocusedBorderColor = chrome.hairline
            )
        )

        OutlinedTextField(
            value = node.subtitle,
            onValueChange = { v -> onUpdate { it.copy(subtitle = v) } },
            label = { Text("Subtitle") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = chrome.textPrimary,
                unfocusedTextColor = chrome.textPrimary,
                focusedBorderColor = chrome.accent,
                unfocusedBorderColor = chrome.hairline
            )
        )

        SectionLabel("DESIGN LANGUAGE (9 SYSTEMS)")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LanguageId.entries.forEach { langId ->
                val langTokens = DesignLanguages.get(langId)
                val selected = node.languageId == langId
                Surface(
                    modifier = Modifier.clickable { onApplyLanguage(langId) },
                    shape = RoundedCornerShape(chrome.pillRadius),
                    color = if (selected) chrome.accent else chrome.chipUnselectedBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (selected) chrome.onAccent else langTokens.accent)
                        )
                        Text(
                            text = langId.shortName,
                            color = if (selected) chrome.onAccent else chrome.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        TunerSlider(
            label = "Corner Radius",
            valueText = "${effectiveRadius.toInt()} dp",
            value = effectiveRadius,
            range = 0f..36f,
            onValueChange = { r -> onUpdate { it.copy(cornerRadiusOverrideDp = r) } }
        )

        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreensManagerSheetContent(
    screens: List<PlaygroundScreenModel>,
    activeScreenId: String,
    onSelectScreen: (String) -> Unit,
    onAddScreen: (String) -> Unit,
    onDeleteScreen: (String) -> Unit,
    onChangeTransition: (String, ScreenTransitionType) -> Unit
) {
    val chrome = LocalStudioChrome.current
    var newName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Screens & Transitions",
            color = chrome.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        screens.forEach { screen ->
            val active = screen.id == activeScreenId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectScreen(screen.id) },
                shape = RoundedCornerShape(16.dp),
                color = if (active) chrome.accent.copy(alpha = 0.14f) else chrome.floatingChromeElevated,
                border = if (active) BorderStroke(1.25.dp, chrome.accent) else null
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = screen.name,
                                color = chrome.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${screen.nodes.size} elements · ${screen.screenTransition.label}",
                                color = chrome.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (screens.size > 1) {
                            IconButton(onClick = { onDeleteScreen(screen.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete screen",
                                    tint = Color(0xFFFF6B6B)
                                )
                            }
                        }
                    }

                    if (active) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ScreenTransitionType.entries.forEach { tr ->
                                SelectChip(
                                    label = tr.label,
                                    selected = screen.screenTransition == tr,
                                    onClick = { onChangeTransition(screen.id, tr) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                placeholder = { Text("New screen name") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = chrome.textPrimary,
                    unfocusedTextColor = chrome.textPrimary,
                    focusedBorderColor = chrome.accent,
                    unfocusedBorderColor = chrome.hairline
                )
            )
            Button(
                onClick = {
                    onAddScreen(newName.trim())
                    newName = ""
                },
                shape = RoundedCornerShape(chrome.pillRadius),
                colors = ButtonDefaults.buttonColors(containerColor = chrome.accent, contentColor = chrome.onAccent)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioSettingsSheetContent(
    shell: AppShell,
    speedMultiplier: Float,
    snapToGrid: Boolean,
    showDotGrid: Boolean,
    activeTemplate: StarterTemplate,
    onSetShell: (AppShell) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onToggleSnap: () -> Unit,
    onToggleDotGrid: () -> Unit,
    onLoadTemplate: (StarterTemplate) -> Unit
) {
    val chrome = LocalStudioChrome.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Studio Settings",
            color = chrome.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        SectionLabel("APP SHELL THEME")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppShell.entries.forEach { option ->
                SelectChip(
                    label = option.shortLabel,
                    selected = shell == option,
                    onClick = { onSetShell(option) }
                )
            }
        }

        SectionLabel("ANIMATION SPEED")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1.0f to "1.0×", 0.5f to "0.5×", 0.25f to "0.25×").forEach { (spd, lbl) ->
                SelectChip(
                    label = lbl,
                    selected = speedMultiplier == spd,
                    onClick = { onSetSpeed(spd) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Magnetic 8dp Grid Snap", color = chrome.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Aligns smoothly to grid & sibling edges", color = chrome.textSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = snapToGrid,
                onCheckedChange = { onToggleSnap() },
                colors = SwitchDefaults.colors(checkedThumbColor = chrome.onAccent, checkedTrackColor = chrome.accent)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Artboard Dot Grid", color = chrome.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Visible in Edit Mode only", color = chrome.textSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = showDotGrid,
                onCheckedChange = { onToggleDotGrid() },
                colors = SwitchDefaults.colors(checkedThumbColor = chrome.onAccent, checkedTrackColor = chrome.accent)
            )
        }

        SectionLabel("STARTER TEMPLATES")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StarterTemplate.entries.forEach { tpl ->
                val selected = tpl == activeTemplate
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLoadTemplate(tpl) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) chrome.accent.copy(alpha = 0.14f) else chrome.floatingChromeElevated,
                    border = if (selected) BorderStroke(1.dp, chrome.accent) else null
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(tpl.label, color = chrome.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(tpl.subtitle, color = chrome.textSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    val chrome = LocalStudioChrome.current
    Text(
        text = text,
        color = chrome.textSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun SelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(chrome.pillRadius),
        color = if (selected) chrome.accent else chrome.chipUnselectedBg
    ) {
        Text(
            text = label,
            color = if (selected) chrome.onAccent else chrome.textPrimary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
