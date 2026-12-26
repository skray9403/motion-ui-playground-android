package com.motionui.playground.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.model.DriveDesignKit
import com.motionui.playground.model.DriveKitTemplate
import com.motionui.playground.ui.theme.LocalStudioChrome

@Composable
fun DriveKitsSheetContent(
    syncedKits: List<DriveDesignKit>,
    disabledKitIds: Set<String>,
    manifestUrl: String,
    isSyncing: Boolean,
    statusMessage: String,
    onUpdateManifestUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onImportSingleUrl: (String) -> Unit,
    onToggleKitEnabled: (String) -> Unit,
    onApplyKitTheme: (DriveDesignKit) -> Unit,
    onAddTemplateToCanvas: (DriveDesignKit, DriveKitTemplate) -> Unit,
    onDeleteKit: (String) -> Unit
) {
    val chrome = LocalStudioChrome.current
    var singleKitUrl by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Google Drive Kits",
                    color = chrome.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add or remove .kit.json packs in Drive, then tap Sync",
                    color = chrome.textSecondary,
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onSyncNow,
                enabled = !isSyncing,
                shape = RoundedCornerShape(chrome.pillRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = chrome.accent,
                    contentColor = chrome.onAccent
                )
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = chrome.onAccent
                    )
                } else {
                    Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.size(6.dp))
                Text(if (isSyncing) "Syncing" else "Sync", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (statusMessage.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = chrome.floatingChromeElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = chrome.secondaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(statusMessage, color = chrome.textPrimary, fontSize = 12.sp)
                }
            }
        }

        // Manifest URL (pre-filled with user's Google Drive manifest.json)
        OutlinedTextField(
            value = manifestUrl,
            onValueChange = onUpdateManifestUrl,
            singleLine = true,
            label = { Text("Drive manifest.json URL or File ID", fontSize = 11.sp) },
            textStyle = androidx.compose.ui.text.TextStyle(
                color = chrome.textPrimary,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = chrome.accent,
                unfocusedBorderColor = chrome.hairline,
                focusedTextColor = chrome.textPrimary,
                unfocusedTextColor = chrome.textPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Add Single Kit by Drive Share Link
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = singleKitUrl,
                onValueChange = { singleKitUrl = it },
                singleLine = true,
                label = { Text("Paste single Drive .kit.json link", fontSize = 11.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = chrome.textPrimary,
                    fontSize = 12.sp
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = chrome.accent,
                    unfocusedBorderColor = chrome.hairline,
                    focusedTextColor = chrome.textPrimary,
                    unfocusedTextColor = chrome.textPrimary
                ),
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = {
                    if (singleKitUrl.isNotBlank()) {
                        onImportSingleUrl(singleKitUrl)
                        singleKitUrl = ""
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = chrome.accentContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Kit", tint = chrome.onAccentContainer, modifier = Modifier.size(18.dp))
                }
            }
        }

        Text(
            text = "SYNCED KITS (${syncedKits.size})",
            color = chrome.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        if (syncedKits.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = chrome.floatingChromeElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No kits synced yet. Tap Sync above to pull shadcn/ui, IBM Carbon v11, Skyscanner Backpack, and Motion FX kits from your Drive folder.",
                    color = chrome.textSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            syncedKits.forEach { kit ->
                val enabled = kit.id !in disabledKitIds
                val accentColor = parseHexColorOrNull(kit.theme.accentHex) ?: chrome.accent
                val cardColor = parseHexColorOrNull(kit.theme.cardHex) ?: chrome.floatingChromeElevated

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(chrome.floatingChromeElevated, RoundedCornerShape(20.dp))
                        .border(1.dp, if (enabled) accentColor.copy(alpha = 0.45f) else chrome.hairline, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(cardColor)
                                .border(2.dp, accentColor, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = kit.name,
                                color = chrome.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${kit.category} · ${kit.templates.size} blocks · r=${kit.theme.cornerRadiusDp}dp",
                                color = chrome.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { onToggleKitEnabled(kit.id) }
                        )
                        IconButton(onClick = { onDeleteKit(kit.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove Kit",
                                tint = chrome.danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (kit.description.isNotBlank()) {
                        Text(kit.description, color = chrome.textSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                    }

                    if (enabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { onApplyKitTheme(kit) },
                                shape = RoundedCornerShape(chrome.pillRadius),
                                color = chrome.accentContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Palette,
                                        contentDescription = null,
                                        tint = chrome.onAccentContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Apply Theme to Artboard",
                                        color = chrome.onAccentContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (kit.templates.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                kit.templates.forEach { tpl ->
                                    Surface(
                                        onClick = { onAddTemplateToCanvas(kit, tpl) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = chrome.chipUnselectedBg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = tpl.name,
                                                color = chrome.textPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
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

        Spacer(Modifier.height(14.dp))
    }
}
