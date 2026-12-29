package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AiUiState
import com.example.core.WibClock
import com.example.data.MasterMapData
import com.example.data.Reset90State
import com.example.ui.components.MinimalCheckRow
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusBadge
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoFont
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.StoicRust
import com.example.ui.theme.StoicSage

@Composable
fun AturanScreen(
    state: Reset90State,
    fastAiState: AiUiState,
    onLogSlip: (whatSlipped: String, reflection: String, triggerPenalty: Boolean) -> Unit,
    onRequestSlipGrounding: (String) -> Unit,
) {
    var showGreen by remember { mutableStateOf(true) }
    var showSlipForm by remember { mutableStateOf(false) }
    var slipWhat by remember { mutableStateOf("") }
    var slipReflection by remember { mutableStateOf("") }
    var slipTriggerPenalty by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Pinned Core Rule Callout Card
        item {
            ObsidianCard(
                containerColor = ObsidianSurfaceElevated,
                borderColor = ObsidianBorderStrong,
            ) {
                SectionLabel(text = "Aturan Kunci")
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Mulai Selasa, 29 Des 2026 pukul 17:00 WIB. Tahan 0 jam hiburan layar sampai Jumat, 1 Jan 2027 pukul 17:00 WIB. Di luar 4 slot musik khusus, biarkan hari tetap hening agar otak cepat pulih.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = InkPrimary,
                )
            }
        }

        // Segmented Toggle: Daftar Hijau vs Daftar Merah
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianSurface)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (showGreen) ObsidianSurfaceHigh else Color.Transparent)
                        .testTag("rules_green_tab")
                        .clickable { showGreen = true }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Daftar Hijau (Boleh)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (showGreen) InkPrimary else InkMuted,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!showGreen) ObsidianSurfaceHigh else Color.Transparent)
                        .testTag("rules_red_tab")
                        .clickable { showGreen = false }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Daftar Merah (Coret)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!showGreen) InkPrimary else InkMuted,
                    )
                }
            }
        }

        val activeList = if (showGreen) MasterMapData.greenList else MasterMapData.redList
        items(activeList) { (title, desc) ->
            ObsidianCard {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (showGreen) Icons.Rounded.CheckCircleOutline else Icons.Rounded.DoNotDisturbOn,
                        contentDescription = null,
                        tint = if (showGreen) StoicSage else StoicRust,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }
            }
        }

        // Honest Slip / Violation Logger
        item {
            Spacer(Modifier.height(4.dp))
            ObsidianCard(borderColor = ObsidianBorderStrong) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SectionLabel(text = "Catatan Jujur")
                        Text(
                            text = "Pelanggaran / Slip",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                    }
                    OutlinedButton(
                        onClick = { showSlipForm = !showSlipForm },
                        modifier = Modifier.testTag("toggle_slip_form_btn"),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        Text(
                            text = if (showSlipForm) "Tutup" else "Catat Slip",
                            color = InkPrimary,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tanpa menghakimi diri. Akui, catat pemicunya, lalu kembali ke blok berikutnya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )

                AnimatedVisibility(visible = showSlipForm) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = slipWhat,
                            onValueChange = { slipWhat = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Apa yang bocor?", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InkPrimary,
                                unfocusedBorderColor = ObsidianBorder,
                                focusedContainerColor = ObsidianBackground,
                                unfocusedContainerColor = ObsidianBackground,
                            ),
                        )
                        OutlinedTextField(
                            value = slipReflection,
                            onValueChange = { slipReflection = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Refleksi singkat (apa pemicunya?)", style = MaterialTheme.typography.bodySmall) },
                            minLines = 2,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InkPrimary,
                                unfocusedBorderColor = ObsidianBorder,
                                focusedContainerColor = ObsidianBackground,
                                unfocusedContainerColor = ObsidianBackground,
                            ),
                        )
                        MinimalCheckRow(
                            title = "Aktifkan Penalti Grayscale 3 Hari (72 jam)",
                            checked = slipTriggerPenalty,
                            onToggle = { slipTriggerPenalty = !slipTriggerPenalty },
                        )

                        // Optional calm Gemini grounding note
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onRequestSlipGrounding(slipWhat.ifBlank { "pelanggaran kecil" })
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ObsidianBorderStrong),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Perspektif Tenang", color = InkSecondary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        when (fastAiState) {
                            is AiUiState.Loading -> CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = InkPrimary,
                            )
                            is AiUiState.Streaming -> Text(fastAiState.text, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            is AiUiState.Success -> Text(fastAiState.text, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                            is AiUiState.Error -> Text(fastAiState.message, style = MaterialTheme.typography.bodySmall, color = StoicRust)
                            AiUiState.Idle -> {}
                        }

                        Button(
                            onClick = {
                                onLogSlip(slipWhat, slipReflection, slipTriggerPenalty)
                                slipWhat = ""
                                slipReflection = ""
                                slipTriggerPenalty = false
                                showSlipForm = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_slip_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InkPrimary,
                                contentColor = ObsidianBackground,
                            ),
                        ) {
                            Text("Simpan Catatan Slip", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (state.slipLogs.isNotEmpty()) {
            item {
                SectionLabel(text = "Riwayat Slip (${state.slipLogs.size})")
            }
            items(state.slipLogs.take(15), key = { it.id }) { s ->
                ObsidianCard(containerColor = ObsidianSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Hari ${s.dayNumber} • ${WibClock.formatWibClockShort(s.timestampMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFont),
                            color = InkMuted,
                        )
                        if (s.triggeredPenalty) {
                            StatusBadge(text = "PENALTI 72J", textColor = StoicRust)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.whatSlipped,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                    )
                    if (s.reflection.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = s.reflection,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
