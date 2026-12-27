package com.motionui.playground.ui.views

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.data.CloudAwesomeItem
import com.motionui.playground.data.CloudComposeCatalogRepository
import com.motionui.playground.data.CloudComposablesItem
import com.motionui.playground.model.ElementType
import com.motionui.playground.ui.theme.LocalStudioChrome
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CloudComposeCatalogView(
    onAddElementToCanvas: (ElementType) -> Unit,
    onCopySnippet: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceTab by remember { mutableIntStateOf(0) } // 0 = Composables UI, 1 = Awesome Compose
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var isTouchDensity by remember { mutableStateOf(true) }

    val initialData = remember { CloudComposeCatalogRepository.loadCachedOrStarter(context) }
    var composablesItems by remember { mutableStateOf(initialData.composablesItems) }
    var awesomeItems by remember { mutableStateOf(initialData.awesomeItems) }
    var syncStatus by remember { mutableStateOf(initialData.statusLabel) }
    var isSyncing by remember { mutableStateOf(false) }
    var isCloudSynced by remember { mutableStateOf(initialData.fromCloud) }

    fun triggerCloudSync() {
        if (isSyncing) return
        scope.launch {
            isSyncing = true
            syncStatus = "Streaming cloud catalogs..."
            val result = CloudComposeCatalogRepository.syncFromCloud(context)
            composablesItems = result.composablesItems
            awesomeItems = result.awesomeItems
            syncStatus = result.statusLabel
            isCloudSynced = result.fromCloud
            isSyncing = false
        }
    }

    LaunchedEffect(Unit) {
        triggerCloudSync()
    }

    val categories = remember(sourceTab, composablesItems, awesomeItems) {
        if (sourceTab == 0) {
            listOf("All") + composablesItems.map { it.category }.distinct()
        } else {
            listOf("All") + awesomeItems.map { it.category }.distinct()
        }
    }

    val filteredComposables = remember(composablesItems, searchQuery, selectedCategory) {
        composablesItems.filter { item ->
            val catOk = selectedCategory == "All" || item.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.summary.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    val filteredAwesome = remember(awesomeItems, searchQuery, selectedCategory) {
        awesomeItems.filter { item ->
            val catOk = selectedCategory == "All" || item.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.summary.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    fun openExternalUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    fun resolveElementType(name: String): ElementType {
        return ElementType.entries.find { it.name == name } ?: ElementType.FEATURE_CARD
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Cloud Sync status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Cloud Compose Hub",
                    color = chrome.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Text(
                    syncStatus,
                    color = chrome.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = { triggerCloudSync() },
                shape = RoundedCornerShape(999.dp),
                color = if (isCloudSynced) chrome.accentContainer else chrome.accent
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 2.dp,
                            color = if (isCloudSynced) chrome.onAccentContainer else chrome.onAccent
                        )
                    } else {
                        Icon(
                            if (isCloudSynced) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = if (isCloudSynced) chrome.onAccentContainer else chrome.onAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        if (isSyncing) "Syncing" else "Sync",
                        color = if (isCloudSynced) chrome.onAccentContainer else chrome.onAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Source Switcher: Composables UI vs Awesome Compose
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Composables UI (${composablesItems.size})",
                "Awesome Compose (${awesomeItems.size})"
            ).forEachIndexed { idx, title ->
                val active = sourceTab == idx
                Surface(
                    onClick = {
                        sourceTab = idx
                        selectedCategory = "All"
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) chrome.accent else chrome.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            1.dp,
                            if (active) chrome.accent else chrome.hairline.copy(alpha = 0.4f),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp)
                    ) {
                        Text(
                            title,
                            color = if (active) chrome.onAccent else chrome.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Search input + Touch/Pointer toggle (for Composables UI)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = chrome.surfaceContainerHigh,
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, chrome.hairline.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = chrome.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                if (sourceTab == 0) "Search 20 Composables UI..." else "Search 67 Awesome Compose...",
                                color = chrome.textSecondary.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = chrome.textPrimary, fontSize = 12.sp),
                            cursorBrush = SolidColor(chrome.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = chrome.textSecondary,
                            modifier = Modifier
                                .size(15.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }
            }

            if (sourceTab == 0) {
                Surface(
                    onClick = { isTouchDensity = !isTouchDensity },
                    shape = RoundedCornerShape(14.dp),
                    color = chrome.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = chrome.onTertiaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            if (isTouchDensity) "Touch" else "Pointer",
                            color = chrome.onTertiaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                val active = selectedCategory == cat
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) chrome.accentContainer else chrome.chipUnselectedBg
                ) {
                    Text(
                        cat,
                        color = if (active) chrome.onAccentContainer else chrome.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Catalog Feed
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sourceTab == 0) {
                items(filteredComposables, key = { it.id }) { item ->
                    ComposablesUiCatalogCard(
                        item = item,
                        isTouchDensity = isTouchDensity,
                        onAddToCanvas = { onAddElementToCanvas(resolveElementType(item.elementType)) },
                        onCopyCode = { onCopySnippet(item.composeCode, "${item.name} Compose code copied") },
                        onOpenDocs = { openExternalUrl(item.docsUrl) }
                    )
                }
            } else {
                items(filteredAwesome, key = { it.id }) { item ->
                    AwesomeComposeCatalogCard(
                        item = item,
                        onAddToCanvas = { onAddElementToCanvas(resolveElementType(item.elementType)) },
                        onCopyCode = { onCopySnippet(item.snippet, "${item.name} snippet copied") },
                        onOpenRepo = { openExternalUrl(item.repoUrl) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ComposablesUiCatalogCard(
    item: CloudComposablesItem,
    isTouchDensity: Boolean,
    onAddToCanvas: () -> Unit,
    onCopyCode: () -> Unit,
    onOpenDocs: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = chrome.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, chrome.hairline.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(item.summary, color = chrome.textSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = chrome.accentContainer) {
                    Text(
                        item.category,
                        color = chrome.onAccentContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Live Interactive Compose Preview Stage
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = chrome.artboardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, chrome.hairline.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    ComposablesUiLiveStage(
                        previewKind = item.previewKind,
                        isTouchDensity = isTouchDensity
                    )
                }
            }

            // Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onAddToCanvas,
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.accent,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = chrome.onAccent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add to Canvas", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = onCopyCode,
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.chipUnselectedBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = chrome.textPrimary, modifier = Modifier.size(14.dp))
                        Text("Code", color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = onOpenDocs,
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.chipUnselectedBg
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = "Docs", tint = chrome.textSecondary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AwesomeComposeCatalogCard(
    item: CloudAwesomeItem,
    onAddToCanvas: () -> Unit,
    onCopyCode: () -> Unit,
    onOpenRepo: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = chrome.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, chrome.hairline.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(item.summary, color = chrome.textSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = chrome.tertiaryContainer) {
                    Text(
                        item.category,
                        color = chrome.onTertiaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (item.category == "UI Widgets") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = chrome.artboardSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, chrome.hairline.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        AwesomeComposeLiveStage(previewKind = item.previewKind)
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = chrome.artboardSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        item.snippet,
                        color = chrome.accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onAddToCanvas,
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.accent,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = chrome.onAccent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add to Canvas", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = onCopyCode,
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.chipUnselectedBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = chrome.textPrimary, modifier = Modifier.size(14.dp))
                        Text("Snippet", color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = onOpenRepo,
                    shape = RoundedCornerShape(999.dp),
                    color = chrome.chipUnselectedBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = "GitHub", tint = chrome.textSecondary, modifier = Modifier.size(13.dp))
                        Text("GitHub", color = chrome.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposablesUiLiveStage(previewKind: String, isTouchDensity: Boolean) {
    val chrome = LocalStudioChrome.current
    val corner by animateDpAsState(if (isTouchDensity) 14.dp else 7.dp, label = "cuiCorner")
    val vPad by animateDpAsState(if (isTouchDensity) 10.dp else 6.dp, label = "cuiPad")

    when (previewKind) {
        "CUI_BUTTONS" -> {
            var count by remember { mutableIntStateOf(0) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = { count++ },
                    shape = RoundedCornerShape(corner),
                    color = chrome.accent
                ) {
                    Text(
                        if (count == 0) "Primary" else "Tapped ($count)",
                        color = chrome.onAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = vPad)
                    )
                }
                Surface(
                    onClick = { count = 0 },
                    shape = RoundedCornerShape(corner),
                    color = chrome.surfaceContainerHigh,
                    modifier = Modifier.border(1.dp, chrome.hairline, RoundedCornerShape(corner))
                ) {
                    Text(
                        "Secondary",
                        color = chrome.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = vPad)
                    )
                }
                Surface(
                    onClick = { count++ },
                    shape = RoundedCornerShape(corner),
                    color = chrome.danger.copy(alpha = 0.16f)
                ) {
                    Text(
                        "Delete",
                        color = chrome.danger,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = vPad)
                    )
                }
            }
        }

        "CUI_ALERT_DIALOG" -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = chrome.floatingChromeElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, chrome.hairline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Archive Prototype?", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("You can restore it anytime from cloud history.", color = chrome.textSecondary, fontSize = 11.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text("Cancel", color = chrome.textSecondary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        Surface(shape = RoundedCornerShape(corner), color = chrome.accent) {
                            Text("Archive", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        }

        "CUI_BOTTOM_SHEET" -> {
            var expanded by remember { mutableStateOf(false) }
            val sheetH by animateDpAsState(if (expanded) 92.dp else 58.dp, label = "sheetH")
            Surface(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                color = chrome.floatingChromeElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sheetH)
                    .border(1.dp, chrome.hairline.copy(alpha = 0.45f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(Modifier.width(34.dp).height(4.dp).clip(CircleShape).background(chrome.hairline))
                    Text(if (expanded) "Expanded Detent (Tap to collapse)" else "Half Detent Sheet (Tap to expand)", color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        "CUI_CHECKBOX" -> {
            var checked by remember { mutableStateOf(true) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { checked = !checked }
            ) {
                Checkbox(checked = checked, onCheckedChange = { checked = it })
                Text("Adaptive touch target (${if (isTouchDensity) "48dp" else "32dp"})", color = chrome.textPrimary, fontSize = 12.sp)
            }
        }

        "CUI_TRISTATE_CHECKBOX" -> {
            var state by remember { mutableStateOf(ToggleableState.Indeterminate) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable {
                    state = when (state) {
                        ToggleableState.Off -> ToggleableState.Indeterminate
                        ToggleableState.Indeterminate -> ToggleableState.On
                        ToggleableState.On -> ToggleableState.Off
                    }
                }
            ) {
                TriStateCheckbox(
                    state = state,
                    onClick = {
                        state = when (state) {
                            ToggleableState.Off -> ToggleableState.Indeterminate
                            ToggleableState.Indeterminate -> ToggleableState.On
                            ToggleableState.On -> ToggleableState.Off
                        }
                    }
                )
                Text("Select all layers (${state.name})", color = chrome.textPrimary, fontSize = 12.sp)
            }
        }

        "CUI_DISCLOSURE" -> {
            var open by remember { mutableStateOf(false) }
            val rot by animateFloatAsState(if (open) 180f else 0f, label = "discRot")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(corner))
                    .background(chrome.floatingChromeElevated)
                    .clickable { open = !open }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Spring Physics Tokens", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = chrome.accent, modifier = Modifier.rotate(rot))
                }
                AnimatedVisibility(visible = open) {
                    Text(
                        "stiffness = 420f · dampingRatio = 0.68f · adaptive pointer-ready",
                        color = chrome.textSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }

        "CUI_DROPDOWN_MENU" -> {
            var selected by remember { mutableStateOf("Duplicate Layer") }
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(chrome.floatingChromeElevated)
                    .border(1.dp, chrome.hairline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf("Duplicate Layer", "Wrap in Frame", "Export Kotlin").forEach { opt ->
                    val active = opt == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) chrome.accentContainer else Color.Transparent)
                            .clickable { selected = opt }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(opt, color = if (active) chrome.onAccentContainer else chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        if (active) Icon(Icons.Rounded.Check, contentDescription = null, tint = chrome.onAccentContainer, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        "CUI_ICON" -> {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(chrome.accent, chrome.secondaryAccent, chrome.guideCyan, chrome.textPrimary).forEach { tint ->
                    Surface(shape = RoundedCornerShape(corner), color = tint.copy(alpha = 0.14f)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tint, modifier = Modifier.padding(8.dp).size(20.dp))
                    }
                }
            }
        }

        "CUI_NAV_BAR" -> {
            var idx by remember { mutableIntStateOf(0) }
            val items = listOf("Home" to Icons.Rounded.Home, "Search" to Icons.Rounded.Search, "Settings" to Icons.Rounded.Settings)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(chrome.floatingChromeElevated)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEachIndexed { i, (label, icon) ->
                    val active = idx == i
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) chrome.accentContainer else Color.Transparent)
                            .clickable { idx = i }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = if (active) chrome.onAccentContainer else chrome.textSecondary, modifier = Modifier.size(16.dp))
                        if (active) Text(label, color = chrome.onAccentContainer, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        "CUI_PROGRESS" -> {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LinearProgressIndicator(progress = { 0.72f }, modifier = Modifier.weight(1f).height(7.dp).clip(CircleShape), color = chrome.accent)
                CircularProgressIndicator(progress = { 0.72f }, modifier = Modifier.size(26.dp), strokeWidth = 3.dp, color = chrome.accent)
            }
        }

        "CUI_RADIO_GROUP" -> {
            var chosen by remember { mutableIntStateOf(0) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("Touch", "Pointer").forEachIndexed { i, label ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { chosen = i }) {
                        RadioButton(selected = chosen == i, onClick = { chosen = i })
                        Text(label, color = chrome.textPrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        "CUI_SCROLLBARS" -> {
            var pos by remember { mutableFloatStateOf(0.35f) }
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(chrome.chipUnselectedBg)
                        .clickable { pos = if (pos > 0.6f) 0.1f else pos + 0.25f }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.32f)
                            .height(10.dp)
                            .offset(x = (160 * pos).dp)
                            .clip(CircleShape)
                            .background(chrome.accent)
                    )
                }
                Text("Tap track to preview thumb glide", color = chrome.textSecondary, fontSize = 10.sp)
            }
        }

        "CUI_SEPARATORS" -> {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Section Header", color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = chrome.hairline)
                Text("Hairline 1dp borderColor separator", color = chrome.textSecondary, fontSize = 11.sp)
            }
        }

        "CUI_SLIDER" -> {
            var v by remember { mutableFloatStateOf(0.62f) }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Slider(value = v, onValueChange = { v = it }, modifier = Modifier.weight(1f))
                Text("${(v * 100).toInt()}%", color = chrome.accent, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        "CUI_SWITCH" -> {
            var on by remember { mutableStateOf(true) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enable Adaptive Motion", color = chrome.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Switch(checked = on, onCheckedChange = { on = it })
            }
        }

        "CUI_TABS" -> {
            var tab by remember { mutableIntStateOf(0) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(corner))
                    .background(chrome.floatingChromeElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Design", "Motion", "Code").forEachIndexed { i, title ->
                    val active = tab == i
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(corner - 2.dp))
                            .background(if (active) chrome.accent else Color.Transparent)
                            .clickable { tab = i }
                            .padding(vertical = 7.dp)
                    ) {
                        Text(title, color = if (active) chrome.onAccent else chrome.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        "CUI_TEXT" -> {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Display Title · Bold", color = chrome.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text("Body copy with automatic surface contrast", color = chrome.textSecondary, fontSize = 11.sp)
            }
        }

        "CUI_TEXT_FIELD" -> {
            var txt by remember { mutableStateOf("Forma M3E") }
            Surface(
                shape = RoundedCornerShape(corner),
                color = chrome.floatingChromeElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, chrome.accent, RoundedCornerShape(corner))
            ) {
                BasicTextField(
                    value = txt,
                    onValueChange = { txt = it },
                    singleLine = true,
                    textStyle = TextStyle(color = chrome.textPrimary, fontSize = 12.sp),
                    cursorBrush = SolidColor(chrome.accent),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = vPad)
                )
            }
        }

        "CUI_TOOLBAR" -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(chrome.floatingChromeElevated)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Menu, contentDescription = null, tint = chrome.textPrimary, modifier = Modifier.size(18.dp))
                    Text("Composables Toolbar", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = chrome.accent, modifier = Modifier.size(18.dp))
            }
        }

        "CUI_TOOLTIP" -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = chrome.textPrimary) {
                    Text("Duplicate Layer (Ctrl+D)", color = chrome.artboardSurface, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
                Surface(shape = RoundedCornerShape(corner), color = chrome.accentContainer) {
                    Text("Hover / Long-Press Target", color = chrome.onAccentContainer, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }

        else -> {
            Text(previewKind, color = chrome.textSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AwesomeComposeLiveStage(previewKind: String) {
    val chrome = LocalStudioChrome.current

    when (previewKind) {
        "AW_RATINGBAR" -> {
            var stars by remember { mutableIntStateOf(4) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                (1..5).forEach { i ->
                    Icon(
                        if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = null,
                        tint = if (i <= stars) Color(0xFFFFC107) else chrome.textSecondary,
                        modifier = Modifier
                            .size(26.dp)
                            .clickable { stars = i }
                    )
                }
                Text("$stars.0", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        "AW_HEART_SWITCH" -> {
            var liked by remember { mutableStateOf(true) }
            val scale by animateFloatAsState(
                if (liked) 1.18f else 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "heartScale"
            )
            Surface(
                onClick = { liked = !liked },
                shape = RoundedCornerShape(999.dp),
                color = if (liked) Color(0xFFE91E63).copy(alpha = 0.2f) else chrome.chipUnselectedBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (liked) Color(0xFFE91E63) else chrome.textSecondary,
                        modifier = Modifier.size(22.dp).scale(scale)
                    )
                    Text(if (liked) "Liked" else "Tap Heart", color = chrome.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        "AW_DARK_TOGGLE" -> {
            var dark by remember { mutableStateOf(true) }
            Surface(
                onClick = { dark = !dark },
                shape = RoundedCornerShape(999.dp),
                color = if (dark) Color(0xFF1F1B2E) else Color(0xFFFFF3CD),
                modifier = Modifier.border(1.dp, chrome.hairline, RoundedCornerShape(999.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        if (dark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = if (dark) Color(0xFFD0BCFF) else Color(0xFFE69500),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(if (dark) "Night Mode" else "Day Mode", color = if (dark) Color.White else Color(0xFF3A2A00), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        "AW_PROGRESS_BTN" -> {
            var state by remember { mutableIntStateOf(0) } // 0 idle, 1 loading, 2 done
            LaunchedEffect(state) {
                if (state == 1) {
                    delay(1100)
                    state = 2
                }
            }
            val w by animateDpAsState(if (state == 1) 46.dp else 156.dp, label = "progBtnW")
            Surface(
                onClick = { state = if (state == 0) 1 else 0 },
                shape = RoundedCornerShape(999.dp),
                color = if (state == 2) Color(0xFF2E7D32) else chrome.accent,
                modifier = Modifier.width(w).height(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when (state) {
                        0 -> Text("Tap to Morph CTA", color = chrome.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        1 -> CircularProgressIndicator(color = chrome.onAccent, strokeWidth = 2.5.dp, modifier = Modifier.size(18.dp))
                        else -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Completed", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        "AW_SHIMMER" -> {
            val inf = rememberInfiniteTransition(label = "awShimmer")
            val x by inf.animateFloat(
                initialValue = -200f,
                targetValue = 600f,
                animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
                label = "shimmerX"
            )
            val brush = Brush.linearGradient(
                colors = listOf(chrome.chipUnselectedBg, chrome.accent.copy(alpha = 0.25f), chrome.chipUnselectedBg),
                start = Offset(x, 0f),
                end = Offset(x + 180f, 60f)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(brush))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.fillMaxWidth(0.75f).height(10.dp).clip(CircleShape).background(brush))
                    Box(Modifier.fillMaxWidth(0.5f).height(8.dp).clip(CircleShape).background(brush))
                }
            }
        }

        "AW_CHARTS" -> {
            val lineColor = chrome.accent
            val fillColor = chrome.accent.copy(alpha = 0.18f)
            Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                val pts = listOf(0.72f, 0.45f, 0.58f, 0.22f, 0.35f, 0.12f, 0.28f)
                val step = size.width / (pts.size - 1)
                val path = Path().apply {
                    pts.forEachIndexed { idx, py ->
                        val px = idx * step
                        val y = py * size.height
                        if (idx == 0) moveTo(px, y) else lineTo(px, y)
                    }
                }
                val fill = Path().apply {
                    addPath(path)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(fill, color = fillColor)
                drawPath(path, color = lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
            }
        }

        "AW_KONFETTI", "AW_EXPLODING" -> {
            var burst by remember { mutableStateOf(false) }
            val spread by animateFloatAsState(
                if (burst) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 220f),
                label = "konfettiSpread"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clickable { burst = !burst }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val colors = listOf(Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF69F0AE), Color(0xFF40C4FF), Color(0xFFE040FB))
                    repeat(12) { i ->
                        val angle = (i * 30.0) * Math.PI / 180.0
                        val r = 14f + spread * 72f
                        drawCircle(
                            color = colors[i % colors.size].copy(alpha = 1f - spread * 0.35f),
                            radius = 6f,
                            center = Offset(cx + (kotlin.math.cos(angle) * r).toFloat(), cy + (kotlin.math.sin(angle) * r * 0.45f).toFloat())
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(999.dp), color = chrome.accentContainer) {
                    Text(
                        if (previewKind == "AW_KONFETTI") "Tap to Burst Confetti" else "Tap to Explode",
                        color = chrome.onAccentContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        "AW_SPEEDDIAL" -> {
            var open by remember { mutableStateOf(true) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedVisibility(visible = open) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Card", "Flow").forEach { label ->
                            Surface(shape = RoundedCornerShape(999.dp), color = chrome.accentContainer) {
                                Text(label, color = chrome.onAccentContainer, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
                Surface(
                    onClick = { open = !open },
                    shape = CircleShape,
                    color = chrome.accent,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (open) Icons.Rounded.Close else Icons.Rounded.Add, contentDescription = null, tint = chrome.onAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        "AW_SWIPEABLE" -> {
            var swiped by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(chrome.floatingChromeElevated)
                    .clickable { swiped = !swiped }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (swiped) "Swipe actions revealed" else "Tap row to reveal swipe actions", color = chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                if (swiped) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = chrome.accent, modifier = Modifier.size(18.dp))
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = chrome.danger, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        "AW_BLUEPRINT" -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, chrome.guideCyan, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("16dp", color = chrome.guideCyan, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Surface(shape = RoundedCornerShape(8.dp), color = chrome.accentContainer) {
                        Text("312 × 64 dp", color = chrome.onAccentContainer, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                    Text("16dp", color = chrome.guideMagenta, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                }
            }
        }

        "AW_CALENDAR" -> {
            var day by remember { mutableIntStateOf(14) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (11..17).forEach { d ->
                    val active = d == day
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (active) chrome.accent else chrome.floatingChromeElevated)
                            .clickable { day = d }
                    ) {
                        Text("$d", color = if (active) chrome.onAccent else chrome.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        "AW_WHEEL_PICKER" -> {
            var idx by remember { mutableIntStateOf(1) }
            val slots = listOf("09:00 AM", "10:30 AM", "12:00 PM")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                slots.forEachIndexed { i, t ->
                    val active = i == idx
                    Surface(
                        onClick = { idx = i },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) chrome.accentContainer else Color.Transparent
                    ) {
                        Text(
                            t,
                            color = if (active) chrome.onAccentContainer else chrome.textSecondary.copy(alpha = 0.55f),
                            fontSize = if (active) 12.sp else 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        "AW_ANIM_NAVBAR", "AW_ANIM_BOTTOMBAR" -> {
            var tab by remember { mutableIntStateOf(1) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(chrome.floatingChromeElevated)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(Icons.Rounded.Home, Icons.Rounded.AutoAwesome, Icons.Rounded.Search, Icons.Rounded.Settings).forEachIndexed { i, ic ->
                    val active = tab == i
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (active) chrome.accent else Color.Transparent)
                            .clickable { tab = i }
                    ) {
                        Icon(ic, contentDescription = null, tint = if (active) chrome.onAccent else chrome.textSecondary, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }

        "AW_YOUTUBE" -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF18181B))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFFF0033))
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Compose Motion Preview", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("01:24 / 04:15 · 60fps", color = Color(0xFFA1A1AA), fontSize = 10.sp)
                }
            }
        }

        else -> {
            var active by remember { mutableStateOf(false) }
            Surface(
                onClick = { active = !active },
                shape = RoundedCornerShape(14.dp),
                color = if (active) chrome.accentContainer else chrome.floatingChromeElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, chrome.hairline.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (active) "Interactive state active" else "Tap to preview Compose widget",
                        color = if (active) chrome.onAccentContainer else chrome.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = chrome.accent, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
