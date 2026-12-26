package com.motionui.playground.ui.views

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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.CanvasNode
import com.motionui.playground.model.LayoutMode
import com.motionui.playground.model.PlaygroundScreenModel
import com.motionui.playground.model.ScreenTransitionType
import com.motionui.playground.ui.components.AdaptiveCanvas
import com.motionui.playground.ui.components.FreeformCanvas

@Composable
fun PrototypePlayerView(
    screens: List<PlaygroundScreenModel>,
    activeScreenId: String,
    replayTick: Int,
    speedMultiplier: Float,
    onPlayTap: (CanvasNode) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    val activeScreen = screens.firstOrNull { it.id == activeScreenId } ?: screens.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0C))
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onClose,
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.12f)
            ) {
                Text("✕ Close", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(activeScreen.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    "[${activeScreen.screenTransition.code}] ${activeScreen.screenTransition.label}",
                    color = Color.White.copy(alpha = 0.6f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }
            Surface(
                onClick = onReset,
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.12f)
            ) {
                Text("↻ Reset", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = activeScreenId,
                transitionSpec = {
                    val targetScreen = screens.firstOrNull { it.id == targetState } ?: activeScreen
                    when (targetScreen.screenTransition) {
                        ScreenTransitionType.SLIDE_HORIZONTAL, ScreenTransitionType.PUSH_PARALLAX ->
                            (slideInHorizontally { it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 3 } + fadeOut())
                        ScreenTransitionType.SHARED_AXIS ->
                            (slideInHorizontally { it / 4 } + scaleIn(initialScale = 0.94f) + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 4 } + scaleOut(targetScale = 0.96f) + fadeOut())
                        ScreenTransitionType.MODAL_SHEET ->
                            (slideInVertically { it / 2 } + fadeIn()) togetherWith fadeOut()
                        ScreenTransitionType.MORPH_ZOOM, ScreenTransitionType.SPRING_POP ->
                            (scaleIn(initialScale = 0.86f, animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) + fadeIn()) togetherWith
                                (scaleOut(targetScale = 1.05f) + fadeOut())
                        ScreenTransitionType.FADE_THROUGH, ScreenTransitionType.DISSOLVE ->
                            fadeIn() togetherWith fadeOut()
                    }
                },
                label = "PlayerScreenTransition"
            ) { screenId ->
                val scr = screens.firstOrNull { it.id == screenId } ?: activeScreen
                if (scr.layoutMode != LayoutMode.FREEFORM) {
                    AdaptiveCanvas(
                        nodes = scr.nodes,
                        selectedNodeId = null,
                        deviceFrame = scr.deviceFrame,
                        layoutMode = scr.layoutMode,
                        zoom = 1f,
                        isPlayMode = true,
                        replayTick = replayTick,
                        speedMultiplier = speedMultiplier,
                        onSelectNode = {},
                        onPlayTap = onPlayTap
                    )
                } else {
                    FreeformCanvas(
                        nodes = scr.nodes,
                        selectedNodeId = null,
                        draggingNodeId = null,
                        activeGuides = emptyList(),
                        spacingGuides = emptyList(),
                        canvasWidthDp = scr.deviceFrame.widthDp,
                        canvasHeightDp = scr.deviceFrame.heightDp,
                        isPlayMode = true,
                        showDotGrid = false,
                        replayTick = replayTick,
                        speedMultiplier = speedMultiplier,
                        onSelectNode = {},
                        onMoveNode = { _, _, _ -> },
                        onFinishDrag = {},
                        onResizeNode = { _, _, _ -> },
                        onPlayTap = onPlayTap,
                        onOpenDesignInspector = {},
                        onOpenMotionInspector = {},
                        onDuplicateNode = {},
                        onDeleteNode = {}
                    )
                }
            }
        }

        Text(
            text = "Tap linked elements to navigate · Real Compose spring physics",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 10.dp)
        )
    }
}
