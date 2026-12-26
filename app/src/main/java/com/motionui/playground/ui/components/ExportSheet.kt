package com.motionui.playground.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionui.playground.engine.ExportGenerator
import com.motionui.playground.model.ExportFormat
import com.motionui.playground.model.PlaygroundAppState
import com.motionui.playground.ui.theme.LocalShellTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportAndImportSheet(
    state: PlaygroundAppState,
    onImportJson: (String) -> Boolean,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val shell = LocalShellTokens.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFormat by remember { mutableStateOf(ExportFormat.GEMINI) }
    var importMode by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

    val exportedText = remember(state, selectedFormat) {
        ExportGenerator.generate(state, selectedFormat)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = shell.surface,
        contentColor = shell.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (importMode) "IMPORT APP JSON" else "EXPORT FOR GEMINI & CODE",
                    color = shell.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = if (importMode) "Back to Export" else "Import JSON",
                    color = shell.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { importMode = !importMode }
                )
            }

            if (importMode) {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Paste exported JSON here") },
                    minLines = 6,
                    maxLines = 10,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = shell.text,
                        unfocusedTextColor = shell.text,
                        focusedBorderColor = shell.primary,
                        unfocusedBorderColor = shell.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (onImportJson(importText)) {
                            onNotify("Prototype JSON imported!")
                            onDismiss()
                        } else {
                            onNotify("Invalid prototype JSON")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = shell.primary,
                        contentColor = shell.onPrimary
                    ),
                    shape = RoundedCornerShape(shell.controlRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Load Prototype")
                }
            } else {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExportFormat.entries.forEach { fmt ->
                        val active = fmt == selectedFormat
                        Surface(
                            color = if (active) shell.primaryContainer else shell.surfaceHigh,
                            shape = RoundedCornerShape(shell.controlRadius),
                            modifier = Modifier
                                .clip(RoundedCornerShape(shell.controlRadius))
                                .clickable { selectedFormat = fmt }
                        ) {
                            Text(
                                text = fmt.label,
                                color = if (active) shell.onPrimaryContainer else shell.text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (selectedFormat == ExportFormat.GEMINI) {
                    Text(
                        text = "Copy or share this spec directly into Gemini so it can build every screen, spring curve, transition, and tap flow verbatim.",
                        color = shell.textMuted,
                        fontSize = 12.sp
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp, max = 320.dp)
                        .background(shell.surfaceLowest, RoundedCornerShape(14.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = exportedText,
                        color = shell.text,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(exportedText))
                            onNotify("Copied ${selectedFormat.label} to clipboard")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = shell.primary,
                            contentColor = shell.onPrimary
                        ),
                        shape = RoundedCornerShape(shell.controlRadius),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (selectedFormat == ExportFormat.GEMINI) "Copy for Gemini" else "Copy")
                    }

                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Motion UI Playground Spec")
                                putExtra(Intent.EXTRA_TEXT, exportedText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Spec to Gemini"))
                        },
                        shape = RoundedCornerShape(shell.controlRadius),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Share to App", color = shell.primary)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
