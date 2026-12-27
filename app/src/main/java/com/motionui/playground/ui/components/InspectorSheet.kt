package com.motionui.playground.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import com.motionui.playground.model.AlignMode
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.DesignPage
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.LanguageId
import com.motionui.playground.model.NodeTextAlign
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.model.StarterTemplate
import com.motionui.playground.model.TapActionType
import com.motionui.playground.model.TransitionPreset
import com.motionui.playground.ui.theme.LocalStudioChrome

private val StudioColorSwatches = listOf(
    null to "Auto",
    "#1E222B" to "Surface",
    "#2B3140" to "Elevated",
    "#004A77" to "M3 Blue",
    "#A8C7FA" to "Sky",
    "#386A20" to "Forest",
    "#80DA88" to "Mint",
    "#6F43C0" to "Violet",
    "#D71921" to "Crimson",
    "#FF5A1F" to "Amber",
    "#FDE047" to "Yellow",
    "#FFFFFF" to "White"
)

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
            text = "Insert Primitive or Component",
            color = chrome.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        grouped.forEach { (category, types) ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel(category.uppercase())
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    types.forEach { type ->
                        Surface(
                            modifier = Modifier.clickable { onAdd(type) },
                            shape = RoundedCornerShape(16.dp),
                            color = chrome.floatingChromeElevated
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

@Composable
fun LayersSheetContent(
    nodes: List<CanvasNode>,
    selectedNodeId: String?,
    onSelect: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onMoveZ: (String, Boolean) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val chrome = LocalStudioChrome.current
    // Top-most z-index first, just like Figma's layer tree
    val ordered = remember(nodes) { nodes.sortedByDescending { it.zIndex } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Layers (${nodes.size})",
                color = chrome.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Top to bottom z-order",
                color = chrome.textSecondary,
                fontSize = 12.sp
            )
        }

        if (ordered.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = chrome.floatingChromeElevated
            ) {
                Text(
                    text = "No layers yet. Tap + Add in the dock to place frames, text, or UI components.",
                    color = chrome.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        ordered.forEach { node ->
            val selected = node.id == selectedNodeId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(node.id) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) chrome.accentContainer else chrome.floatingChromeElevated
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = node.layerName,
                            color = if (selected) chrome.onAccentContainer else chrome.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${node.type.label} · z${node.zIndex} · ${node.xDp.toInt()},${node.yDp.toInt()}",
                            color = if (selected) chrome.onAccentContainer.copy(alpha = 0.78f) else chrome.textSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(onClick = { onMoveZ(node.id, true) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", tint = chrome.textPrimary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { onMoveZ(node.id, false) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", tint = chrome.textPrimary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { onToggleVisibility(node.id) }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (node.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle visibility",
                            tint = if (node.isVisible) chrome.accent else chrome.textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = { onToggleLock(node.id) }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (node.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = "Toggle lock",
                            tint = if (node.isLocked) chrome.danger else chrome.textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = { onDuplicate(node.id) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate", tint = chrome.textPrimary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { onDelete(node.id) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = chrome.danger, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignInspectorSheetContent(
    node: CanvasNode,
    onAlign: (AlignMode) -> Unit,
    onApplyLanguage: (LanguageId) -> Unit,
    onUpdate: ((CanvasNode) -> CanvasNode) -> Unit,
    scrollable: Boolean = true
) {
    val chrome = LocalStudioChrome.current
    val tokens = DesignLanguages.get(node.languageId)
    val effectiveRadius = node.cornerRadiusOverrideDp ?: tokens.radiusDp.toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Design Inspector",
                color = chrome.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${node.xDp.toInt()},${node.yDp.toInt()} · ${node.widthDp.toInt()}×${node.heightDp.toInt()}",
                color = chrome.textSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        SectionLabel("ALIGN TO ARTBOARD")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AlignMode.entries.forEach { mode ->
                SelectChip(label = mode.label, selected = false, onClick = { onAlign(mode) })
            }
        }

        OutlinedTextField(
            value = node.layerName,
            onValueChange = { v -> onUpdate { it.copy(layerName = v) } },
            label = { Text("Layer Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )
        OutlinedTextField(
            value = node.title,
            onValueChange = { v -> onUpdate { it.copy(title = v) } },
            label = { Text("Title / Text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )
        OutlinedTextField(
            value = node.subtitle,
            onValueChange = { v -> onUpdate { it.copy(subtitle = v) } },
            label = { Text("Subtitle") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )

        var showHsvFillPicker by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("FILL COLOR")
            Surface(
                onClick = { showHsvFillPicker = !showHsvFillPicker },
                shape = RoundedCornerShape(chrome.pillRadius),
                color = if (showHsvFillPicker) chrome.accentContainer else chrome.chipUnselectedBg
            ) {
                Text(
                    text = if (showHsvFillPicker) "Hide HSV Wheel" else "HSV / Hex Picker",
                    color = if (showHsvFillPicker) chrome.onAccentContainer else chrome.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        if (showHsvFillPicker) {
            HsvColorPickerPanel(
                currentHex = node.fillHex ?: "",
                onHexSelected = { hex -> onUpdate { it.copy(fillHex = hex) } }
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioColorSwatches.forEach { (hex, label) ->
                val selected = node.fillHex == hex
                val swatchColor = parseHexColorOrNull(hex) ?: chrome.floatingChromeElevated
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) chrome.accent else chrome.hairline,
                            shape = CircleShape
                        )
                        .clickable { onUpdate { it.copy(fillHex = hex) } },
                    contentAlignment = Alignment.Center
                ) {
                    if (hex == null) {
                        Text("A", color = chrome.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        SectionLabel("STROKE COLOR & WIDTH")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudioColorSwatches.take(8).forEach { (hex, _) ->
                val selected = node.strokeHex == hex
                val swatchColor = parseHexColorOrNull(hex) ?: chrome.floatingChromeElevated
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) chrome.accent else chrome.hairline,
                            shape = CircleShape
                        )
                        .clickable {
                            onUpdate {
                                it.copy(
                                    strokeHex = hex,
                                    strokeWidthDp = if (hex != null && it.strokeWidthDp == 0f) 1.5f else it.strokeWidthDp
                                )
                            }
                        }
                )
            }
        }

        TunerSlider(
            label = "Stroke Width",
            valueText = "%.1f dp".format(node.strokeWidthDp),
            value = node.strokeWidthDp,
            range = 0f..6f,
            onValueChange = { w -> onUpdate { it.copy(strokeWidthDp = w) } }
        )

        TunerSlider(
            label = "Corner Radius",
            valueText = "${effectiveRadius.toInt()} dp",
            value = effectiveRadius,
            range = 0f..48f,
            onValueChange = { r -> onUpdate { it.copy(cornerRadiusOverrideDp = r) } }
        )

        TunerSlider(
            label = "Opacity",
            valueText = "${(node.opacity * 100).toInt()}%",
            value = node.opacity,
            range = 0.1f..1.0f,
            onValueChange = { o -> onUpdate { it.copy(opacity = o) } }
        )

        TunerSlider(
            label = "Rotation",
            valueText = "${node.rotationDeg.toInt()}°",
            value = node.rotationDeg,
            range = -180f..180f,
            onValueChange = { deg -> onUpdate { it.copy(rotationDeg = deg) } }
        )

        TunerSlider(
            label = "Font Size",
            valueText = "${(node.fontSizeSp ?: 16f).toInt()} sp",
            value = node.fontSizeSp ?: 16f,
            range = 11f..36f,
            onValueChange = { sp -> onUpdate { it.copy(fontSizeSp = sp) } }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectChip(
                label = if (node.isBold) "Weight: Bold" else "Weight: Regular",
                selected = node.isBold,
                onClick = { onUpdate { it.copy(isBold = !it.isBold) } }
            )
            NodeTextAlign.entries.forEach { align ->
                SelectChip(
                    label = align.label,
                    selected = node.textAlign == align,
                    onClick = { onUpdate { it.copy(textAlign = align) } }
                )
            }
        }

        SectionLabel("COMPONENT DESIGN SYSTEM (9 SYSTEMS)")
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

        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MotionInspectorSheetContent(
    node: CanvasNode,
    screens: List<PlaygroundScreenModel>,
    onUpdate: ((CanvasNode) -> CanvasNode) -> Unit,
    onReplay: () -> Unit,
    scrollable: Boolean = true
) {
    val chrome = LocalStudioChrome.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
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
                    text = "Motion & Prototype",
                    color = chrome.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${node.layerName} · ${node.type.label}",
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

        SectionLabel("PROTOTYPE TAP ACTION")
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
            SectionLabel("DESTINATION ARTBOARD")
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
fun PagesAndArtboardsSheetContent(
    pages: List<DesignPage>,
    activePageId: String,
    activeScreenId: String,
    onSelectPage: (String) -> Unit,
    onAddPage: (String) -> Unit,
    onDeletePage: (String) -> Unit,
    onSelectScreen: (String) -> Unit,
    onAddScreen: (String) -> Unit,
    onDeleteScreen: (String) -> Unit,
    onChangeTransition: (String, ScreenTransitionType) -> Unit
) {
    val chrome = LocalStudioChrome.current
    var newPageName by remember { mutableStateOf("") }
    var newScreenName by remember { mutableStateOf("") }
    val activePage = pages.firstOrNull { it.id == activePageId } ?: pages.first()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Pages & Artboards",
            color = chrome.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        SectionLabel("PAGES (${pages.size})")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pages.forEach { page ->
                val selected = page.id == activePageId
                Surface(
                    modifier = Modifier.clickable { onSelectPage(page.id) },
                    shape = RoundedCornerShape(chrome.pillRadius),
                    color = if (selected) chrome.accent else chrome.chipUnselectedBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${page.name} (${page.screens.size})",
                            color = if (selected) chrome.onAccent else chrome.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (pages.size > 1 && selected) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete page",
                                tint = chrome.onAccent,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { onDeletePage(page.id) }
                            )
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
                value = newPageName,
                onValueChange = { newPageName = it },
                placeholder = { Text("New page (e.g. Onboarding)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = fieldColors()
            )
            Button(
                onClick = {
                    onAddPage(newPageName.trim())
                    newPageName = ""
                },
                shape = RoundedCornerShape(chrome.pillRadius),
                colors = ButtonDefaults.buttonColors(containerColor = chrome.accentContainer, contentColor = chrome.onAccentContainer)
            ) {
                Text("+ Page")
            }
        }

        SectionLabel("ARTBOARDS IN \"${activePage.name.uppercase()}\"")
        activePage.screens.forEach { screen ->
            val active = screen.id == activeScreenId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectScreen(screen.id) },
                shape = RoundedCornerShape(18.dp),
                color = if (active) chrome.accentContainer else chrome.floatingChromeElevated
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
                                color = if (active) chrome.onAccentContainer else chrome.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${screen.nodes.size} layers · ${screen.screenTransition.label}",
                                color = if (active) chrome.onAccentContainer.copy(alpha = 0.8f) else chrome.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (activePage.screens.size > 1) {
                            IconButton(onClick = { onDeleteScreen(screen.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete artboard", tint = chrome.danger)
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
                value = newScreenName,
                onValueChange = { newScreenName = it },
                placeholder = { Text("New artboard name") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = fieldColors()
            )
            Button(
                onClick = {
                    onAddScreen(newScreenName.trim())
                    newScreenName = ""
                },
                shape = RoundedCornerShape(chrome.pillRadius),
                colors = ButtonDefaults.buttonColors(containerColor = chrome.accent, contentColor = chrome.onAccent)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Artboard")
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun StudioSettingsSheetContent(
    speedMultiplier: Float,
    snapToGrid: Boolean,
    showDotGrid: Boolean,
    activeTemplate: StarterTemplate,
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
            text = "Studio Preferences",
            color = chrome.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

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
                Text("Smart guides + grid alignment", color = chrome.textSecondary, fontSize = 12.sp)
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
                Text("Visible in Edit Mode", color = chrome.textSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = showDotGrid,
                onCheckedChange = { onToggleDotGrid() },
                colors = SwitchDefaults.colors(checkedThumbColor = chrome.onAccent, checkedTrackColor = chrome.accent)
            )
        }

        SectionLabel("WORKSPACE TEMPLATES")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StarterTemplate.entries.forEach { tpl ->
                val selected = tpl == activeTemplate
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLoadTemplate(tpl) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) chrome.accentContainer else chrome.floatingChromeElevated
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = tpl.label,
                            color = if (selected) chrome.onAccentContainer else chrome.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tpl.subtitle,
                            color = if (selected) chrome.onAccentContainer.copy(alpha = 0.8f) else chrome.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = LocalStudioChrome.current.textPrimary,
    unfocusedTextColor = LocalStudioChrome.current.textPrimary,
    focusedBorderColor = LocalStudioChrome.current.accent,
    unfocusedBorderColor = LocalStudioChrome.current.hairline
)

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
