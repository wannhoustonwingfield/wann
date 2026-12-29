package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PreviewMode
import com.example.ui.components.SectionLabel
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.StoicRust

@Composable
fun SettingsModal(
    currentPreviewMode: PreviewMode,
    onSelectPreviewMode: (PreviewMode) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(1.dp, ObsidianBorderStrong),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        SectionLabel(text = "Pengaturan")
                        Text(
                            text = "RESET 90 • Lokal & Uji Fase",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup pengaturan", tint = InkMuted)
                    }
                }

                // Preview Mode Switcher
                SectionLabel(text = "Mode Uji / Pratinjau Fase")
                Text(
                    text = "Pratinjau tampilan fase lain tanpa mengubah data catatan asli yang tersimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PreviewMode.entries.forEach { mode ->
                        val selected = currentPreviewMode == mode
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) ObsidianSurfaceHigh else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selected) InkPrimary else ObsidianBorder,
                                    RoundedCornerShape(10.dp),
                                )
                                .testTag("preview_mode_${mode.name.lowercase()}")
                                .clickable { onSelectPreviewMode(mode) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    color = if (selected) InkPrimary else InkSecondary,
                                )
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = ObsidianBorder)

                // JSON Backup Export / Import
                SectionLabel(text = "Cadangan Data Lokal (JSON)")
                Text(
                    text = "Semua data disimpan lokal di perangkat (kunci reset90_state_v2).",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportJson,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_json_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, tint = InkPrimary)
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor", color = InkPrimary)
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_json_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = InkPrimary)
                        Spacer(Modifier.width(6.dp))
                        Text("Impor", color = InkPrimary)
                    }
                }

                HorizontalDivider(color = ObsidianBorder)

                OutlinedButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_data_btn"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StoicRust.copy(alpha = 0.6f)),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = StoicRust)
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Semua Data Lokal", color = InkPrimary)
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Reset Semua Data?", color = InkPrimary) },
            text = {
                Text(
                    "Semua log harian, arsip kalimat tajam, dan riwayat slip lokal akan dihapus permanen. Pastikan sudah mengekspor JSON jika masih diperlukan.",
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetAll()
                        onDismiss()
                    },
                ) {
                    Text("Ya, Reset", color = StoicRust, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Batal", color = InkPrimary)
                }
            },
        )
    }
}
