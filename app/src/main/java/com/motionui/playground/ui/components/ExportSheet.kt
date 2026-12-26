package com.motionui.playground.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.model.PlaygroundSnapshot
import com.motionui.playground.ui.theme.LocalStudioChrome

@Composable
fun GeminiExportDialog(
    snapshot: PlaygroundSnapshot,
    onDismiss: () -> Unit
) {
    val chrome = LocalStudioChrome.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var showJsonOnly by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }

    val content = remember(snapshot, showJsonOnly) {
        if (showJsonOnly) ExportGenerator.toJson(snapshot)
        else ExportGenerator.toGeminiHandoffMarkdown(snapshot)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(chrome.canvasBackdrop)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Gemini Handoff Spec",
                        color = chrome.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Copy or share straight into Gemini chat",
                        color = chrome.textSecondary,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = chrome.textPrimary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { showJsonOnly = false; copied = false },
                    shape = RoundedCornerShape(chrome.pillRadius),
                    color = if (!showJsonOnly) chrome.accent else chrome.chipUnselectedBg
                ) {
                    Text(
                        text = "Markdown + JSON",
                        color = if (!showJsonOnly) chrome.onAccent else chrome.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                Surface(
                    onClick = { showJsonOnly = true; copied = false },
                    shape = RoundedCornerShape(chrome.pillRadius),
                    color = if (showJsonOnly) chrome.accent else chrome.chipUnselectedBg
                ) {
                    Text(
                        text = "Raw JSON",
                        color = if (showJsonOnly) chrome.onAccent else chrome.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = chrome.artboardSurface
            ) {
                Text(
                    text = content,
                    color = chrome.textPrimary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(content))
                        copied = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(chrome.pillRadius),
                    colors = ButtonDefaults.buttonColors(containerColor = chrome.accent, contentColor = chrome.onAccent)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                    Spacer(Modifier.height(0.dp).padding(horizontal = 4.dp))
                    Text(if (copied) "Copied!" else "Copy Spec")
                }

                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, content)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Send Motion Spec to Gemini"))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(chrome.pillRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = chrome.floatingChromeElevated,
                        contentColor = chrome.textPrimary
                    )
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.height(0.dp).padding(horizontal = 4.dp))
                    Text("Share")
                }
            }
        }
    }
}
