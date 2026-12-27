package com.motionui.playground.ui.views

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.data.CatalogRegistry
import com.motionui.playground.model.DriveDesignKit
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.MotionPresetId
import com.motionui.playground.ui.components.AutoLoopScreenTransitionStage
import com.motionui.playground.ui.components.AutoLoopMotionPresetStage
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.model.StarterTemplate
import com.motionui.playground.model.StudioPaletteId
import com.motionui.playground.model.StudioProjectRecord
import com.motionui.playground.ui.theme.LocalStudioChrome

private enum class HubTab(val label: String, val icon: ImageVector) {
    PROJECTS("Projects", Icons.Rounded.GridView),
    KITS("Kits", Icons.Rounded.Style),
    MOTION("Motion", Icons.Rounded.Waves),
    TOKENS("Tokens", Icons.Rounded.Tune)
}

@Composable
fun ProjectsHubView(
    projects: List<StudioProjectRecord>,
    syncedKits: List<DriveDesignKit>,
    paletteId: StudioPaletteId,
    isDarkMode: Boolean,
    onOpenProject: (String) -> Unit,
    onCreateProject: (String, StarterTemplate) -> Unit,
    onOpenMockupImport: () -> Unit,
    onOpenDriveKits: () -> Unit,
    onOpenGeminiBridge: () -> Unit,
    onOpenMotionLab: (MotionPresetId) -> Unit,
    onOpenCatalogSection: (CatalogSectionId) -> Unit,
    onAddElementFromCloud: (ElementType) -> Unit,
    onCopyCloudSnippet: (String, String) -> Unit,
    onCyclePalette: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onCopyTokensCss: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    var activeTab by remember { mutableStateOf(HubTab.PROJECTS) }
    var searchQuery by remember { mutableStateOf("") }
    var motionCategory by remember { mutableStateOf("All") }
    var motionSubTab by remember { mutableStateOf(0) }
    var kitsSubTab by remember { mutableStateOf(0) }

    BackHandler(enabled = activeTab != HubTab.PROJECTS) {
        activeTab = HubTab.PROJECTS
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(chrome.floatingChromeBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Forma Top Bar
            Surface(
                color = chrome.floatingChromeBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = chrome.accent,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "F",
                                    color = chrome.onAccent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Forma",
                                color = chrome.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "M3 EXPRESSIVE · v4",
                                color = chrome.textSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = onOpenMockupImport,
                            shape = RoundedCornerShape(999.dp),
                            color = chrome.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.UploadFile,
                                    contentDescription = "Import Mockup",
                                    tint = chrome.onTertiaryContainer,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = ".json",
                                    color = chrome.onTertiaryContainer,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            onClick = onCyclePalette,
                            shape = CircleShape,
                            color = chrome.accentContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Palette,
                                    contentDescription = "Switch Palette",
                                    tint = chrome.onAccentContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = onToggleDarkMode,
                            shape = CircleShape,
                            color = chrome.chipUnselectedBg,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = "Toggle Light/Dark",
                                    tint = chrome.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(chrome.hairline.copy(alpha = 0.5f)))

            // Main Hub Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    HubTab.PROJECTS -> {
                        val filtered = remember(projects, searchQuery) {
                            val q = searchQuery.trim().lowercase()
                            if (q.isBlank()) projects
                            else projects.filter { p ->
                                p.name.lowercase().contains(q) ||
                                    p.pages.any { pg -> pg.screens.any { it.name.lowercase().contains(q) } }
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        placeholder = { Text("Search projects or E/K/M/T codes...", fontSize = 12.sp) },
                                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = chrome.accent,
                                            unfocusedBorderColor = chrome.hairline,
                                            focusedTextColor = chrome.textPrimary,
                                            unfocusedTextColor = chrome.textPrimary
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        onClick = onOpenGeminiBridge,
                                        shape = RoundedCornerShape(999.dp),
                                        color = chrome.accentContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = chrome.onAccentContainer, modifier = Modifier.size(16.dp))
                                            Text("AI", color = chrome.onAccentContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            items(filtered, key = { it.id }) { proj ->
                                val screenCount = proj.pages.sumOf { it.screens.size }
                                Surface(
                                    onClick = { onOpenProject(proj.id) },
                                    shape = RoundedCornerShape(24.dp),
                                    color = chrome.surfaceContainerHigh,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, chrome.hairline.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = proj.name,
                                                    color = chrome.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "$screenCount linked screens · ${proj.updatedAt}",
                                                    color = chrome.textSecondary,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = chrome.accentContainer
                                            ) {
                                                Text(
                                                    text = "Open →",
                                                    color = chrome.onAccentContainer,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            proj.pages.flatMap { it.screens }.take(5).forEach { scr ->
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = chrome.floatingChromeElevated,
                                                    modifier = Modifier
                                                        .width(74.dp)
                                                        .height(92.dp)
                                                        .border(1.dp, chrome.hairline.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                                ) {
                                                    Column(
                                                        modifier = Modifier.fillMaxSize().padding(6.dp),
                                                        verticalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            repeat(scr.nodes.size.coerceIn(1, 3)) { idx ->
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth(if (idx == 0) 1f else 0.78f)
                                                                        .height(if (idx == 0) 16.dp else 10.dp)
                                                                        .clip(RoundedCornerShape(4.dp))
                                                                        .background(if (idx == 0) chrome.accent.copy(alpha = 0.65f) else chrome.hairline.copy(alpha = 0.6f))
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = scr.name,
                                                            color = chrome.textPrimary,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                        }
                        }
                    }

                    HubTab.KITS -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = chrome.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("Material", "Cloud Compose", "Drive Kits").forEachIndexed { idx, label ->
                                        val active = kitsSubTab == idx
                                        Surface(
                                            onClick = { kitsSubTab = idx },
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (active) chrome.accent else Color.Transparent,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                                Text(
                                                    label,
                                                    color = if (active) chrome.onAccent else chrome.textSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (kitsSubTab == 0) {
                                ComponentCatalogGrid(
                                    onOpenSection = onOpenCatalogSection,
                                    modifier = Modifier.weight(1f)
                                )
                            } else if (kitsSubTab == 1) {
                                CloudComposeCatalogView(
                                    onAddElementToCanvas = onAddElementFromCloud,
                                    onCopySnippet = onCopyCloudSnippet,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Design Kits (K-01–K-17)", color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                        Text("${syncedKits.size} synced from Drive · Starter flows below", color = chrome.textSecondary, fontSize = 11.sp)
                                    }
                                    Surface(
                                        onClick = onOpenDriveKits,
                                        shape = RoundedCornerShape(999.dp),
                                        color = chrome.accent
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = chrome.onAccent, modifier = Modifier.size(15.dp))
                                            Text("Sync", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                Text("STARTER TEMPLATES", color = chrome.accent, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            items(StarterTemplate.entries.chunked(2)) { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { tpl ->
                                        Surface(
                                            onClick = { onCreateProject(tpl.label, tpl) },
                                            shape = RoundedCornerShape(20.dp),
                                            color = chrome.surfaceContainerHigh,
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(1.dp, chrome.hairline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(tpl.label, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(tpl.subtitle, color = chrome.textSecondary, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(Modifier.height(4.dp))
                                Text("NUMBERED DRIVE KIT CATALOG", color = chrome.accent, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            items(CatalogRegistry.builtInKits, key = { it.code }) { entry ->
                                val isSynced = syncedKits.any { it.id == entry.kitId }
                                Surface(
                                    onClick = onOpenDriveKits,
                                    shape = RoundedCornerShape(18.dp),
                                    color = chrome.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = chrome.accentContainer) {
                                                Text(
                                                    text = entry.code,
                                                    color = chrome.onAccentContainer,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                            Column {
                                                Text(entry.name, color = chrome.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                Text(entry.category, color = chrome.textSecondary, fontSize = 10.sp)
                                            }
                                        }
                                        Text(
                                            text = if (isSynced) "SYNCED" else "DRIVE",
                                            color = if (isSynced) chrome.accent else chrome.textSecondary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                            }
                        }
                    }

                    HubTab.MOTION -> {
                        val categories = listOf("All", "Expressive", "Transitions", "Micro", "Gestures")
                        val items = remember(motionCategory) {
                            if (motionCategory == "All") MotionPresetId.entries
                            else MotionPresetId.entries.filter { it.category == motionCategory }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            if (motionSubTab == 0) "Motion Library (M-01–M-10)" else "Screen Transitions (T-01–T-08)",
                                            color = chrome.textPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            if (motionSubTab == 0) "Live looping previews · tap any preset for Physics Lab" else "Live Screen A → B transition previews",
                                            color = chrome.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(999.dp), color = chrome.tertiaryContainer) {
                                        Text(
                                            if (motionSubTab == 0) "10 LIVE" else "8 LIVE",
                                            color = chrome.onTertiaryContainer,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            // Segmented toggle: Motion Presets (M-01..M-10) vs Screen Transitions (T-01..T-08)
                            item {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = chrome.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf("Motion (M-01–10)", "Transitions (T-01–08)").forEachIndexed { idx, label ->
                                            val active = motionSubTab == idx
                                            Surface(
                                                onClick = { motionSubTab = idx },
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (active) chrome.accent else Color.Transparent,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                                    Text(
                                                        label,
                                                        color = if (active) chrome.onAccent else chrome.textSecondary,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (motionSubTab == 0) {
                                item {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        categories.forEach { cat ->
                                            val selected = cat == motionCategory
                                            Surface(
                                                onClick = { motionCategory = cat },
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (selected) chrome.accent else chrome.chipUnselectedBg
                                            ) {
                                                Text(
                                                    text = cat,
                                                    color = if (selected) chrome.onAccent else chrome.textPrimary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                items(items.chunked(2)) { pair ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        pair.forEach { preset ->
                                            Surface(
                                                onClick = { onOpenMotionLab(preset) },
                                                shape = RoundedCornerShape(22.dp),
                                                color = chrome.surfaceContainerHigh,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .border(1.dp, chrome.hairline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                                            ) {
                                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(shape = RoundedCornerShape(7.dp), color = chrome.accentContainer) {
                                                            Text(
                                                                preset.code,
                                                                color = chrome.onAccentContainer,
                                                                fontFamily = FontFamily.Monospace,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        Text(preset.category, color = chrome.textSecondary, fontSize = 10.sp)
                                                    }
                                                    // Live inline looping animation preview!
                                                    AutoLoopMotionPresetStage(
                                                        preset = preset,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(72.dp)
                                                            .border(1.dp, chrome.hairline.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                                    )
                                                    Text(preset.label, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        "k=${preset.defaultStiffness.toInt()} · ζ=${"%.2f".format(preset.defaultDamping)} · Lab ↗",
                                                        color = chrome.accent,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                // Screen Transitions Library (T-01..T-08) with live looping A -> B previews
                                item {
                                    Surface(
                                        onClick = { onOpenCatalogSection(CatalogSectionId.TRANSITIONS) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = chrome.accentContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(Modifier.weight(1f)) {
                                                Text("Interactive Full-Screen Transitions", color = chrome.onAccentContainer, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("Tap to test real Screen A → Screen B transitions full-screen", color = chrome.onAccentContainer.copy(alpha = 0.8f), fontSize = 11.sp)
                                            }
                                            Text("Open ↗", color = chrome.onAccentContainer, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                        }
                                    }
                                }
                                items(ScreenTransitionType.entries.chunked(2)) { pair ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        pair.forEach { transition ->
                                            val linkedPreset = MotionPresetId.entries.firstOrNull { it.linkedTransition == transition }
                                                ?: MotionPresetId.SHARED_AXIS
                                            Surface(
                                                onClick = { onOpenMotionLab(linkedPreset) },
                                                shape = RoundedCornerShape(22.dp),
                                                color = chrome.surfaceContainerHigh,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .border(1.dp, chrome.hairline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                                            ) {
                                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(shape = RoundedCornerShape(7.dp), color = chrome.tertiaryContainer) {
                                                            Text(
                                                                transition.code,
                                                                color = chrome.onTertiaryContainer,
                                                                fontFamily = FontFamily.Monospace,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        Text("A → B", color = chrome.textSecondary, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                                                    }
                                                    AutoLoopScreenTransitionStage(
                                                        transition = transition,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(72.dp)
                                                            .border(1.dp, chrome.hairline.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                                    )
                                                    Text(transition.label, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        "Open in Lab (${linkedPreset.code}) ↗",
                                                        color = chrome.accent,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    HubTab.TOKENS -> {
                        val swatches = listOf(
                            "Primary" to chrome.accent,
                            "Primary Container" to chrome.accentContainer,
                            "Secondary" to chrome.secondaryAccent,
                            "Tertiary Container" to chrome.tertiaryContainer,
                            "Surface" to chrome.floatingChromeBg,
                            "Canvas Backdrop" to chrome.canvasBackdrop
                        )
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Expressive Tokens", color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                        Text(
                                            "${paletteId.displayName} · ${if (isDarkMode) "Dark" else "Light"}",
                                            color = chrome.textSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Surface(
                                        onClick = onCopyTokensCss,
                                        shape = RoundedCornerShape(999.dp),
                                        color = chrome.accent
                                    ) {
                                        Text(
                                            "Copy Tokens",
                                            color = chrome.onAccent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            items(swatches.chunked(2)) { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { (name, color) ->
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = chrome.surfaceContainerHigh,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(color)
                                                        .border(1.dp, chrome.hairline, RoundedCornerShape(10.dp))
                                                )
                                                Column {
                                                    Text(name, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        "#${(color.value shr 32).toInt().and(0xFFFFFF).toString(16).uppercase().padStart(6, '0')}",
                                                        color = chrome.textSecondary,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Squircle + New FAB
                Surface(
                    onClick = { onCreateProject("Untitled Design", StarterTemplate.BLANK_CANVAS) },
                    shape = RoundedCornerShape(18.dp),
                    color = chrome.accent,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New Project", tint = chrome.onAccent, modifier = Modifier.size(18.dp))
                        Text("New", color = chrome.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Edge-to-Edge Connected M3 Bottom Bar (4 Hub Tabs)
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(chrome.hairline.copy(alpha = 0.55f)))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(chrome.chipUnselectedBg)
                    .navigationBarsPadding()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                HubTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeTab = tab }
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(if (selected) 56.dp else 44.dp)
                                .height(28.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) chrome.accentContainer else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) chrome.onAccentContainer else chrome.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = tab.label,
                            color = if (selected) chrome.textPrimary else chrome.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
