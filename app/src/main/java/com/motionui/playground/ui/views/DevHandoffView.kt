package com.motionui.playground.ui.views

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.model.PlaygroundSnapshot
import com.motionui.playground.ui.theme.LocalStudioChrome

@Composable
fun DevHandoffView(
    snapshot: PlaygroundSnapshot,
    optionalApiKey: String,
    onBack: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareMockupJson: (String) -> Unit,
    onSaveApiKey: (String) -> Unit
) {
    val chrome = LocalStudioChrome.current
    var activeTab by remember { mutableStateOf("Compose .kt") }
    var apiKeyDraft by remember(optionalApiKey) { mutableStateOf(optionalApiKey) }

    val codeOutput = remember(activeTab, snapshot) {
        when (activeTab) {
            "Compose .kt" -> ExportGenerator.toComposeKotlin(snapshot)
            "JSON (.mockup)" -> ExportGenerator.toJson(snapshot)
            else -> ExportGenerator.toGeminiHandoffMarkdown(snapshot)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(chrome.floatingChromeBg)
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(999.dp),
                color = chrome.chipUnselectedBg
            ) {
                Text("← Studio", color = chrome.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
            }
            Text("Dev Handoff & Export", color = chrome.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            Surface(
                onClick = { onCopyText(codeOutput, "Copied $activeTab") },
                shape = RoundedCornerShape(999.dp),
                color = chrome.accent
            ) {
                Text("Copy", color = chrome.onAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick Action Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { onShareMockupJson(ExportGenerator.toJson(snapshot)) },
                    shape = RoundedCornerShape(16.dp),
                    color = chrome.accentContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text("✦ Share to Gemini", color = chrome.onAccentContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = { onCopyText(ExportGenerator.toGeminiHandoffMarkdown(snapshot), "Gemini spec copied") },
                    shape = RoundedCornerShape(16.dp),
                    color = chrome.tertiaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text("Copy Full Spec", color = chrome.onTertiaryContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Connected Tab Bar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Compose .kt", "JSON (.mockup)", "Gemini MD").forEach { tab ->
                    val selected = tab == activeTab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) chrome.accent else chrome.chipUnselectedBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                tab,
                                color = if (selected) chrome.onAccent else chrome.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Code Output
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF141218),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = codeOutput,
                    color = Color(0xFF6EE7B7),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }

            // Optional AI Studio Key (Local-Only, Zero Key Required for Bridge)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = chrome.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "OPTIONAL IN-APP GEMINI API KEY (STORED LOCALLY)",
                        color = chrome.accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Not required for zero-key Gemini + Drive Bridge. Paste a free Google AI Studio key only if you want direct in-app live edits.",
                        color = chrome.textSecondary,
                        fontSize = 11.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            singleLine = true,
                            placeholder = { Text("AIza... (optional)", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = { onSaveApiKey(apiKeyDraft) },
                            shape = RoundedCornerShape(14.dp),
                            color = chrome.accent
                        ) {
                            Text("Save", color = chrome.onAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp))
                        }
                    }
                }
            }
        }
    }
}
