package com.motionui.playground.ui.views

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.ElementType
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.ui.theme.LocalStudioChrome

enum class CatalogSectionId(
    val title: String,
    val description: String,
    val defaultElement: ElementType,
    val sampleCode: String
) {
    BUTTONS(
        title = "Buttons",
        description = "Filled, Tonal, Outlined, Elevated, Icon, and Segmented Toggle buttons.",
        defaultElement = ElementType.ACTION_BUTTON,
        sampleCode = """
            FilledTonalButton(onClick = { /* action */ }) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Filled Tonal Button")
            }
        """.trimIndent()
    ),
    CARDS(
        title = "Cards & Surfaces",
        description = "Elevated, Filled, Outlined, Hero, Metric, and Frosted Blur cards.",
        defaultElement = ElementType.HERO_CARD,
        sampleCode = """
            Surface(
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Hero Card", style = MaterialTheme.typography.titleMedium)
                    Text("Material 3 tonal surface container")
                }
            }
        """.trimIndent()
    ),
    NAVIGATION(
        title = "Navigation & Bars",
        description = "Top App Bar, Bottom Navigation, Floating Tab Bar, and Search Pill.",
        defaultElement = ElementType.TAB_BAR,
        sampleCode = """
            NavigationBar {
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("Home") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Rounded.Search, null) }, label = { Text("Explore") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Rounded.Person, null) }, label = { Text("Profile") })
            }
        """.trimIndent()
    ),
    TRANSITIONS(
        title = "Navigation Transitions",
        description = "Live interactive full-screen Material transitions between screens.",
        defaultElement = ElementType.FEATURE_CARD,
        sampleCode = """
            AnimatedContent(
                targetState = screenId,
                transitionSpec = {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut())
                }
            ) { target -> ScreenBody(target) }
        """.trimIndent()
    ),
    SHEETS_DIALOGS(
        title = "Bottom Sheets & Dialogs",
        description = "Modal Bottom Sheets, Confirm Alerts, and contextual popovers.",
        defaultElement = ElementType.MODAL_SHEET,
        sampleCode = """
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Sheet Title", fontWeight = FontWeight.Bold)
                }
            }
        """.trimIndent()
    ),
    CONTROLS_CHIPS(
        title = "Chips & Inputs",
        description = "Filter chips, Text Fields, Toggle Switches, Sliders, and Steppers.",
        defaultElement = ElementType.PILL_CHIP,
        sampleCode = """
            var checked by remember { mutableStateOf(true) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enable Haptics", Modifier.weight(1f))
                Switch(checked = checked, onCheckedChange = { checked = it })
            }
        """.trimIndent()
    ),
    LISTS_GRIDS(
        title = "Lists & Grids",
        description = "Linear settings rows, Swipe Action rows, and adaptive bento grids.",
        defaultElement = ElementType.SWIPE_ROW,
        sampleCode = """
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rows) { item ->
                    ListItem(headlineContent = { Text(item.title) }, supportingContent = { Text(item.subtitle) })
                }
            }
        """.trimIndent()
    ),
    FEEDBACK_STATES(
        title = "Banners, Toasts & States",
        description = "Sonner Toasts, Inline Banners, Empty States, and Shimmer Skeletons.",
        defaultElement = ElementType.SONNER_TOAST,
        sampleCode = """
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.inverseSurface) {
                Text("Saved to cloud", color = MaterialTheme.colorScheme.inverseOnSurface, modifier = Modifier.padding(14.dp))
            }
        """.trimIndent()
    )
}

/**
 * 2-Column Illustrated Material Component Catalog Grid (modeled on the Material Showcase catalog).
 */
@Composable
fun ComponentCatalogGrid(
    onOpenSection: (CatalogSectionId) -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val sections = CatalogSectionId.entries

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Component Catalog", color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Tap any category to test live variants & copy Compose code", color = chrome.textSecondary, fontSize = 11.sp)
                }
                Surface(shape = RoundedCornerShape(999.dp), color = chrome.accentContainer) {
                    Text(
                        "${sections.size} SETS",
                        color = chrome.onAccentContainer,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        items(sections.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { sec ->
                    Surface(
                        onClick = { onOpenSection(sec) },
                        shape = RoundedCornerShape(22.dp),
                        color = chrome.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, chrome.hairline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    ) {
                        Column {
                            CatalogHeroIllustration(
                                section = sec,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                            )
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = sec.title,
                                    color = chrome.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sec.description,
                                    color = chrome.textSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CatalogHeroIllustration(
    section: CatalogSectionId,
    modifier: Modifier = Modifier
) {
    val chrome = LocalStudioChrome.current
    val primary = chrome.accent
    val onPrimary = chrome.onAccent
    val container = chrome.accentContainer
    val ink = chrome.textPrimary
    val bg = chrome.floatingChromeElevated

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(container.copy(alpha = 0.55f))
    ) {
        val w = size.width
        val h = size.height
        when (section) {
            CatalogSectionId.BUTTONS -> {
                drawRoundRect(color = primary, topLeft = Offset(w * 0.14f, h * 0.22f), size = Size(w * 0.72f, h * 0.28f), cornerRadius = CornerRadius(40f, 40f))
                drawRoundRect(color = ink.copy(alpha = 0.85f), topLeft = Offset(w * 0.22f, h * 0.60f), size = Size(w * 0.56f, h * 0.24f), cornerRadius = CornerRadius(40f, 40f), style = Stroke(width = 3f))
            }
            CatalogSectionId.CARDS -> {
                drawCircle(color = primary, radius = h * 0.26f, center = Offset(w * 0.28f, h * 0.36f))
                drawCircle(color = primary, radius = h * 0.26f, center = Offset(w * 0.72f, h * 0.36f))
                drawCircle(color = ink, radius = h * 0.22f, center = Offset(w * 0.28f, h * 0.82f))
                drawCircle(color = ink, radius = h * 0.26f, center = Offset(w * 0.72f, h * 0.82f), style = Stroke(width = 8f))
            }
            CatalogSectionId.NAVIGATION -> {
                drawRect(color = primary, topLeft = Offset(0f, 0f), size = Size(w, h * 0.34f))
                drawRoundRect(color = bg, topLeft = Offset(w * 0.12f, h * 0.58f), size = Size(w * 0.76f, h * 0.28f), cornerRadius = CornerRadius(32f, 32f))
                drawCircle(color = primary, radius = h * 0.08f, center = Offset(w * 0.28f, h * 0.72f))
                drawCircle(color = ink.copy(alpha = 0.4f), radius = h * 0.07f, center = Offset(w * 0.50f, h * 0.72f))
                drawCircle(color = ink.copy(alpha = 0.4f), radius = h * 0.07f, center = Offset(w * 0.72f, h * 0.72f))
            }
            CatalogSectionId.TRANSITIONS -> {
                drawRoundRect(color = bg, topLeft = Offset(w * 0.12f, h * 0.18f), size = Size(w * 0.44f, h * 0.64f), cornerRadius = CornerRadius(14f, 14f))
                drawRoundRect(color = primary, topLeft = Offset(w * 0.44f, h * 0.14f), size = Size(w * 0.44f, h * 0.70f), cornerRadius = CornerRadius(14f, 14f))
            }
            CatalogSectionId.SHEETS_DIALOGS -> {
                drawRoundRect(color = primary, topLeft = Offset(w * 0.18f, h * 0.36f), size = Size(w * 0.64f, h * 0.68f), cornerRadius = CornerRadius(24f, 24f))
                drawRoundRect(color = onPrimary.copy(alpha = 0.7f), topLeft = Offset(w * 0.40f, h * 0.46f), size = Size(w * 0.20f, h * 0.06f), cornerRadius = CornerRadius(8f, 8f))
            }
            CatalogSectionId.CONTROLS_CHIPS -> {
                drawRoundRect(color = primary, topLeft = Offset(w * 0.10f, h * 0.34f), size = Size(w * 0.36f, h * 0.32f), cornerRadius = CornerRadius(28f, 28f))
                drawRoundRect(color = bg, topLeft = Offset(w * 0.52f, h * 0.34f), size = Size(w * 0.38f, h * 0.32f), cornerRadius = CornerRadius(28f, 28f))
                drawCircle(color = primary, radius = h * 0.12f, center = Offset(w * 0.78f, h * 0.50f))
            }
            CatalogSectionId.LISTS_GRIDS -> {
                repeat(3) { idx ->
                    val y = h * (0.14f + idx * 0.27f)
                    drawRoundRect(color = if (idx == 0) primary else bg, topLeft = Offset(w * 0.10f, y), size = Size(w * 0.80f, h * 0.20f), cornerRadius = CornerRadius(10f, 10f))
                }
            }
            CatalogSectionId.FEEDBACK_STATES -> {
                drawCircle(color = primary.copy(alpha = 0.25f), radius = h * 0.36f, center = Offset(w * 0.5f, h * 0.5f))
                drawCircle(color = primary, radius = h * 0.22f, center = Offset(w * 0.5f, h * 0.5f))
                drawRoundRect(color = onPrimary, topLeft = Offset(w * 0.47f, h * 0.38f), size = Size(w * 0.06f, h * 0.16f), cornerRadius = CornerRadius(4f, 4f))
            }
        }
    }
}

/**
 * Full-Screen Interactive Component Showcase (modeled on the "All Buttons" & "Transitions" screens).
 * Includes real interactive Material 3 Compose components, "+ Add to Canvas", and floating "<>" Code FAB.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentCatalogDetailView(
    section: CatalogSectionId,
    onBack: () -> Unit,
    onAddElementToCanvas: (ElementType) -> Unit,
    onCopyCode: (String, String) -> Unit
) {
    val chrome = LocalStudioChrome.current
    var showCodeSheet by remember { mutableStateOf(false) }

    // Interactive state for live component demos
    var toggleIndex by remember { mutableIntStateOf(0) }
    var switchChecked by remember { mutableStateOf(true) }
    var sliderVal by remember { mutableFloatStateOf(0.62f) }
    var textInput by remember { mutableStateOf("Forma M3 Expressive") }
    var activeTransitionDemo by remember { mutableStateOf<ScreenTransitionType?>(null) }
    var transitionFlipped by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showCodeSheet -> showCodeSheet = false
            activeTransitionDemo != null -> activeTransitionDemo = null
            else -> onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(chrome.floatingChromeBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar with proper status bar padding
            Surface(color = chrome.floatingChromeBg, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            if (activeTransitionDemo != null) activeTransitionDemo = null else onBack()
                        }) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = chrome.textPrimary)
                        }
                        Text(
                            text = activeTransitionDemo?.let { "${it.code} · ${it.label}" } ?: "All ${section.title}",
                            color = chrome.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Surface(
                        onClick = { onAddElementToCanvas(section.defaultElement) },
                        shape = RoundedCornerShape(999.dp),
                        color = chrome.accentContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = chrome.onAccentContainer, modifier = Modifier.size(15.dp))
                            Text("Canvas", color = chrome.onAccentContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            HorizontalDivider(color = chrome.hairline.copy(alpha = 0.5f))

            if (section == CatalogSectionId.TRANSITIONS) {
                if (activeTransitionDemo != null) {
                    // Live Full-Screen Interactive Transition Playground!
                    val tr = activeTransitionDemo!!
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimatedContent(
                            targetState = transitionFlipped,
                            transitionSpec = {
                                when (tr) {
                                    ScreenTransitionType.SLIDE_HORIZONTAL, ScreenTransitionType.PUSH_PARALLAX ->
                                        (slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn()) togetherWith
                                            (slideOutHorizontally { -it / 3 } + fadeOut())
                                    ScreenTransitionType.SHARED_AXIS ->
                                        (slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it / 2 } + fadeIn()) togetherWith
                                            (slideOutVertically { -it / 3 } + fadeOut())
                                    ScreenTransitionType.MODAL_SHEET ->
                                        (slideInVertically(spring(dampingRatio = 0.72f)) { it } + fadeIn()) togetherWith fadeOut()
                                    ScreenTransitionType.MORPH_ZOOM, ScreenTransitionType.SPRING_POP ->
                                        (scaleIn(spring(dampingRatio = 0.62f, stiffness = 360f), initialScale = 0.72f) + fadeIn()) togetherWith
                                            (scaleOut(targetScale = 1.08f) + fadeOut())
                                    ScreenTransitionType.FADE_THROUGH, ScreenTransitionType.DISSOLVE ->
                                        (scaleIn(initialScale = 0.92f) + fadeIn()) togetherWith fadeOut()
                                }
                            },
                            label = "live_transition_demo",
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) { flipped ->
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = if (flipped) chrome.accentContainer else chrome.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(1.dp, chrome.hairline.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (flipped) "Screen B (Destination)" else "Screen A (Origin)",
                                        color = if (flipped) chrome.onAccentContainer else chrome.textPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "Running ${tr.code} · ${tr.label}",
                                        color = if (flipped) chrome.onAccentContainer.copy(alpha = 0.8f) else chrome.textSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    Button(
                                        onClick = { transitionFlipped = !transitionFlipped },
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(if (flipped) "← Transition Back to A" else "Run Transition to B →")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Full-width tactile Transition Cards (modeled on the Transitions showcase screen)
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(ScreenTransitionType.entries) { tr ->
                            Surface(
                                onClick = {
                                    transitionFlipped = false
                                    activeTransitionDemo = tr
                                },
                                shape = RoundedCornerShape(22.dp),
                                color = chrome.accentContainer.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, chrome.accent.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(tr.label, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Surface(shape = RoundedCornerShape(8.dp), color = chrome.accent) {
                                            Text(
                                                tr.code,
                                                color = chrome.onAccent,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "Tap to preview this live full-screen Material transition between Screen A and Screen B.",
                                        color = chrome.textSecondary,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                        Text("Preview Live", color = chrome.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            "Copy Code",
                                            color = chrome.accent,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.clickable {
                                                onCopyCode(section.sampleCode, "${tr.code} code copied")
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Interactive Component Showcase Body (modeled on "All Buttons" screen)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 104.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (section) {
                        CatalogSectionId.BUTTONS -> {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = chrome.accent, modifier = Modifier.size(28.dp))
                            Surface(shape = CircleShape, color = chrome.accent, modifier = Modifier.size(48.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = chrome.onAccent, modifier = Modifier.size(22.dp))
                                }
                            }
                            TextButton(onClick = {}) { Text("Text button") }
                            TextButton(onClick = {}) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Adding an icon to a text button")
                            }
                            OutlinedButton(onClick = {}) { Text("Outlined button") }
                            OutlinedButton(onClick = {}) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Adding an icon to an Outlined button")
                            }
                            Button(onClick = {}) { Text("Filled button") }
                            Button(onClick = {}) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Adding an icon to a Filled button")
                            }
                            FilledTonalButton(onClick = {}) { Text("Filled button Tonal style") }
                            FilledTonalButton(onClick = {}) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Adding an icon to a Tonal button")
                            }
                            ElevatedButton(onClick = {}) { Text("Elevated button") }
                            ElevatedButton(onClick = {}) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Adding an icon to an elevated button")
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Text("Toggle button", color = chrome.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .border(1.dp, chrome.hairline, RoundedCornerShape(999.dp))
                            ) {
                                listOf("Button 1", "Button 2", "Button 3").forEachIndexed { idx, label ->
                                    val sel = toggleIndex == idx
                                    Box(
                                        modifier = Modifier
                                            .background(if (sel) chrome.accentContainer else Color.Transparent)
                                            .clickable { toggleIndex = idx }
                                            .padding(horizontal = 18.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            label,
                                            color = if (sel) chrome.onAccentContainer else chrome.textPrimary,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        CatalogSectionId.CARDS -> {
                            listOf(
                                Triple("Elevated Hero Card", "High-emphasis tonal surface with 24dp expressive corners", ElementType.HERO_CARD),
                                Triple("Filled Content Card", "Balanced card container for feed articles and dashboards", ElementType.FEATURE_CARD),
                                Triple("Metric KPI Tile", "Compact numeric figure with delta pill and icon badge", ElementType.METRIC_TILE),
                                Triple("Frosted Blur Card", "Translucent glassmorphic surface for overlays", ElementType.FROSTED_GLASS_CARD)
                            ).forEach { (title, desc, type) ->
                                Surface(
                                    onClick = { onAddElementToCanvas(type) },
                                    shape = RoundedCornerShape(22.dp),
                                    color = chrome.surfaceContainerHigh,
                                    tonalElevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, chrome.hairline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(title, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text(desc, color = chrome.textSecondary, fontSize = 12.sp)
                                        }
                                        Text("+ Add", color = chrome.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        CatalogSectionId.NAVIGATION -> {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = chrome.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Top App Bar", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Icon(Icons.Rounded.Search, contentDescription = null, tint = chrome.textPrimary)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = chrome.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth().border(1.dp, chrome.hairline.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    listOf(Icons.Rounded.Home to "Home", Icons.Rounded.Search to "Search", Icons.Rounded.Person to "Profile").forEachIndexed { idx, (icon, label) ->
                                        val active = toggleIndex == idx
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.clickable { toggleIndex = idx }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(if (active) chrome.accentContainer else Color.Transparent)
                                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                            ) {
                                                Icon(icon, contentDescription = label, tint = if (active) chrome.onAccentContainer else chrome.textSecondary, modifier = Modifier.size(18.dp))
                                            }
                                            Text(label, color = if (active) chrome.textPrimary else chrome.textSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilledTonalButton(onClick = { onAddElementToCanvas(ElementType.HEADER_BAR) }) { Text("+ Top Header") }
                                FilledTonalButton(onClick = { onAddElementToCanvas(ElementType.FLOATING_TAB_BAR) }) { Text("+ Floating Bar") }
                            }
                        }

                        CatalogSectionId.CONTROLS_CHIPS -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("All", "M3 Expressive", "Active", "Pinned").forEachIndexed { idx, chip ->
                                    val sel = toggleIndex == idx
                                    Surface(
                                        onClick = { toggleIndex = idx },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (sel) chrome.accent else chrome.surfaceContainerHigh
                                    ) {
                                        Text(
                                            chip,
                                            color = if (sel) chrome.onAccent else chrome.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                label = { Text("Outlined Text Input") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = chrome.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Expressive Haptics", color = chrome.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Switch(checked = switchChecked, onCheckedChange = { switchChecked = it })
                                }
                            }
                            Column(Modifier.fillMaxWidth()) {
                                Text("Continuous Slider (${(sliderVal * 100).toInt()}%)", color = chrome.textSecondary, fontSize = 12.sp)
                                Slider(value = sliderVal, onValueChange = { sliderVal = it })
                            }
                        }

                        else -> {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = chrome.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth().border(1.dp, chrome.hairline.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                            ) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(section.title, color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(section.description, color = chrome.textSecondary, fontSize = 13.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(onClick = { onAddElementToCanvas(section.defaultElement) }) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add to Canvas")
                                        }
                                        OutlinedButton(onClick = { showCodeSheet = true }) {
                                            Text("View Code")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating "<>" Code Inspection FAB at bottom-center (just like the Material Showcase reference)
        FloatingActionButton(
            onClick = { showCodeSheet = true },
            containerColor = chrome.accent,
            contentColor = chrome.onAccent,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 18.dp)
        ) {
            Icon(Icons.Rounded.Code, contentDescription = "View Compose Code")
        }

        if (showCodeSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCodeSheet = false },
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = chrome.floatingChromeBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${section.title} · Compose Code", color = chrome.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Surface(
                            onClick = { onCopyCode(section.sampleCode, "${section.title} code copied") },
                            shape = RoundedCornerShape(999.dp),
                            color = chrome.accentContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = chrome.onAccentContainer, modifier = Modifier.size(14.dp))
                                Text("Copy", color = chrome.onAccentContainer, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = chrome.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = section.sampleCode,
                            color = chrome.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
