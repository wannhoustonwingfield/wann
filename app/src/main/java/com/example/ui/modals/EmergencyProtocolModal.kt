package com.example.ui.modals

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.AiUiState
import com.example.data.MasterMapData
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionLabel
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoFont
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StoicRust
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmergencyProtocolModal(
    fastAiState: AiUiState,
    onRequestGrounding: (String) -> Unit,
    onComplete: (actionTaken: String, triggerTag: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedAction by remember { mutableStateOf(MasterMapData.physicalActions.first()) }
    var selectedTrigger by remember { mutableStateOf("") }

    // Breathing cycle state for step 2: 4s inhale, 4s hold, 6s exhale x 3 cycles
    var breathingRunning by remember { mutableStateOf(false) }
    var breathCycle by remember { mutableIntStateOf(1) }
    var breathPhase by remember { mutableStateOf("Siap") }
    var breathSecLeft by remember { mutableIntStateOf(0) }
    var breathTargetScale by remember { mutableStateOf(0.55f) }
    var breathDurationMs by remember { mutableIntStateOf(500) }
    var breathFinished by remember { mutableStateOf(false) }

    LaunchedEffect(breathingRunning, step) {
        if (step == 2 && breathingRunning && !breathFinished) {
            for (cycle in 1..3) {
                breathCycle = cycle
                // Inhale 4s
                breathPhase = "Tarik napas"
                breathDurationMs = 4000
                breathTargetScale = 1.0f
                for (s in 4 downTo 1) {
                    breathSecLeft = s
                    delay(1000L)
                }
                // Hold 4s
                breathPhase = "Tahan"
                breathDurationMs = 4000
                breathTargetScale = 1.0f
                for (s in 4 downTo 1) {
                    breathSecLeft = s
                    delay(1000L)
                }
                // Exhale 6s
                breathPhase = "Hembus pelan"
                breathDurationMs = 6000
                breathTargetScale = 0.50f
                for (s in 6 downTo 1) {
                    breathSecLeft = s
                    delay(1000L)
                }
            }
            breathPhase = "Selesai"
            breathSecLeft = 0
            breathFinished = true
            breathingRunning = false
        }
    }

    val circleScale by animateFloatAsState(
        targetValue = breathTargetScale,
        animationSpec = tween(durationMillis = breathDurationMs, easing = LinearEasing),
        label = "breath_circle_scale",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    SectionLabel(text = "Protokol Darurat")
                    Text(
                        text = "Putus Dorongan • Langkah $step / 3",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("emergency_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup protokol darurat",
                        tint = InkSecondary,
                    )
                }
            }

            // Minimal step progress bar
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (i in 1..3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (i <= step) InkPrimary else ObsidianBorder),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnimatedContent(targetState = step, label = "emergency_step") { currentStep ->
                    when (currentStep) {
                        1 -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                ObsidianCard(
                                    containerColor = ObsidianSurfaceElevated,
                                    borderColor = ObsidianBorderStrong,
                                ) {
                                    SectionLabel(text = "Langkah 1 • Ubah Posisi")
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "Berdiri & pindah tempat sekarang (putus posisi rebahan).",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = InkPrimary,
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "Dorongan paling kuat saat tubuh diam di posisi yang sama. Berdiri, keluar dari ruangan, atau cuci muka dengan air dingin.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                    )
                                }
                                Button(
                                    onClick = {
                                        step = 2
                                        breathingRunning = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("emergency_step1_done"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = InkPrimary,
                                        contentColor = ObsidianBackground,
                                    ),
                                ) {
                                    Text(
                                        text = "Sudah Pindah",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                }
                            }
                        }

                        2 -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                            ) {
                                Text(
                                    text = "Minum air putih + tarik napas pelan 3 kali.",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = "Tarik 4 dtk • Tahan 4 dtk • Hembus 6 dtk × 3 putaran",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkMuted,
                                )

                                // Minimalist expanding breathing circle
                                Box(
                                    modifier = Modifier.size(210.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val maxR = size.minDimension / 2f - 8f
                                        drawCircle(
                                            color = ObsidianBorder,
                                            radius = maxR,
                                            style = Stroke(width = 2f),
                                        )
                                        drawCircle(
                                            color = ObsidianSurfaceElevated,
                                            radius = maxR * circleScale,
                                        )
                                        drawCircle(
                                            color = InkPrimary.copy(alpha = 0.85f),
                                            radius = maxR * circleScale,
                                            style = Stroke(width = 3f),
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = breathPhase,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkPrimary,
                                        )
                                        if (breathSecLeft > 0) {
                                            Text(
                                                text = "${breathSecLeft}",
                                                style = MaterialTheme.typography.displayLarge.copy(
                                                    fontFamily = MonoFont,
                                                ),
                                                color = InkPrimary,
                                            )
                                        }
                                        Text(
                                            text = "Putaran $breathCycle / 3",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted,
                                        )
                                    }
                                }

                                if (!breathingRunning && !breathFinished) {
                                    OutlinedButton(
                                        onClick = { breathingRunning = true },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                                    ) {
                                        Text("Mulai Panduan Napas", color = InkPrimary)
                                    }
                                }

                                Button(
                                    onClick = {
                                        breathingRunning = false
                                        step = 3
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("emergency_step2_done"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (breathFinished) InkPrimary else ObsidianSurfaceElevated,
                                        contentColor = if (breathFinished) ObsidianBackground else InkPrimary,
                                    ),
                                    border = if (breathFinished) null else BorderStroke(1.dp, ObsidianBorderStrong),
                                ) {
                                    Text(
                                        text = if (breathFinished) "Lanjut ke Langkah 3" else "Selesai Napas / Lanjut",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                            }
                        }

                        else -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                ObsidianCard {
                                    SectionLabel(text = "Langkah 3 • Pilih 1 Aksi Fisik Singkat")
                                    Spacer(Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        MasterMapData.physicalActions.forEach { action ->
                                            val selected = selectedAction == action
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { selectedAction = action },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (selected) InkPrimary else ObsidianBackground,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) InkPrimary else ObsidianBorderStrong,
                                                ),
                                            ) {
                                                Text(
                                                    text = action,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) ObsidianBackground else InkSecondary,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(16.dp))
                                    SectionLabel(text = "Pemicu (Opsional)")
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        MasterMapData.triggerTags.forEach { tag ->
                                            val selected = selectedTrigger == tag
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        selectedTrigger = if (selected) "" else tag
                                                    },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) ObsidianSurfaceElevated else Color.Transparent,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) InkPrimary else ObsidianBorder,
                                                ),
                                            ) {
                                                Text(
                                                    text = tag,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (selected) InkPrimary else InkMuted,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                // Fast Gemini Grounding Note (gemini-3.5-flash-lite)
                                ObsidianCard(containerColor = ObsidianSurface) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = InkMuted,
                                                modifier = Modifier.size(15.dp),
                                            )
                                            SectionLabel(text = "Pengingat Stoik Cepat")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onRequestGrounding(selectedTrigger.ifBlank { "Refleks" })
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, ObsidianBorderStrong),
                                        ) {
                                            Text(
                                                text = if (fastAiState is AiUiState.Loading) "Memuat..." else "Minta",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = InkPrimary,
                                            )
                                        }
                                    }
                                    when (fastAiState) {
                                        is AiUiState.Loading -> {
                                            Spacer(Modifier.height(8.dp))
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = InkSecondary,
                                            )
                                        }
                                        is AiUiState.Streaming -> {
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = fastAiState.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = InkSecondary,
                                            )
                                        }
                                        is AiUiState.Success -> {
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = fastAiState.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = InkPrimary,
                                            )
                                        }
                                        is AiUiState.Error -> {
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = fastAiState.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = StoicRust,
                                            )
                                        }
                                        AiUiState.Idle -> {}
                                    }
                                }

                                Button(
                                    onClick = {
                                        onComplete(selectedAction, selectedTrigger.ifBlank { "Umum" })
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("emergency_complete_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = InkPrimary,
                                        contentColor = ObsidianBackground,
                                    ),
                                ) {
                                    Text(
                                        text = "Catat Dorongan Berhasil Ditahan (+1)",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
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
