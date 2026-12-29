package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.core.AiUiState
import com.example.core.WibClock
import com.example.data.DayRating
import com.example.data.DayRecord
import com.example.data.MasterMapData
import com.example.data.PhaseId
import com.example.data.Reset90State
import com.example.ui.components.MinimalCheckRow
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusBadge
import com.example.ui.theme.HeatClean
import com.example.ui.theme.HeatEmpty
import com.example.ui.theme.HeatPartial
import com.example.ui.theme.HeatRelapse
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
import com.example.ui.theme.StoicAmber
import com.example.ui.theme.StoicRust
import com.example.ui.theme.StoicSage

@Composable
fun Peta90Screen(
    state: Reset90State,
    effectiveNowMs: Long,
    realNowMs: Long,
    deepAiState: AiUiState,
    onToggleControlGate: (Int) -> Unit,
    onActivatePenalty: () -> Unit,
    onClearPenalty: () -> Unit,
    onRunDeepAnalysis: (String) -> Unit,
    onResetDeepAi: () -> Unit,
) {
    val activePhase = remember(effectiveNowMs) { WibClock.activePhaseFor(effectiveNowMs) }
    val currentDay = remember(effectiveNowMs) { WibClock.dayNumberFor(effectiveNowMs).coerceIn(0, 90) }
    val penaltyActive = realNowMs < state.penaltyUntilMs

    var selectedTileDay by remember { mutableStateOf<Int?>(null) }
    var reflectionQuestion by remember { mutableStateOf("") }

    // Sober stats calculation
    val cleanDays = remember(state.days) {
        state.days.values.count { it.rating == DayRating.CLEAN }
    }
    val totalUrges = state.urgeLogs.size
    val totalWindDownMin = remember(state.days) {
        state.days.values.sumOf { it.windDownMinutes }
    }
    val currentStreak = remember(state.days, currentDay) {
        var streak = 0
        val start = if (currentDay > 0) currentDay else 1
        for (d in start downTo 1) {
            val r = state.days[d]
            if (r?.rating == DayRating.CLEAN) {
                streak++
            } else if (d == start && (r == null || r.rating == DayRating.EMPTY)) {
                continue
            } else {
                break
            }
        }
        streak
    }

    // Weekly urge counts (Weeks 1..4 relative to current week)
    val weeklyUrgeBins = remember(state.urgeLogs, currentDay) {
        val anchorWeek = ((currentDay.coerceAtLeast(1) - 1) / 7)
        val startWeek = (anchorWeek - 3).coerceAtLeast(0)
        (startWeek..startWeek + 3).map { w ->
            val lo = w * 7 + 1
            val hi = lo + 6
            val count = state.urgeLogs.count { it.dayNumber in lo..hi }
            "M${w + 1}" to count
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Sober Stats Strip
        item {
            Column {
                SectionLabel(text = "Ringkasan Pemulihan")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatTile(label = "Bersih 3/3", value = "$cleanDays", modifier = Modifier.weight(1f))
                    StatTile(label = "Dorongan", value = "$totalUrges", modifier = Modifier.weight(1f))
                    StatTile(label = "Wind-Down", value = "${totalWindDownMin}m", modifier = Modifier.weight(1f))
                    StatTile(label = "Streak", value = "$currentStreak", modifier = Modifier.weight(1f))
                }
            }
        }

        // 90-Day Monochrome Heatmap Grid
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel(text = "Heatmap 90 Hari")
                    Text(
                        text = "Ketuk kotak untuk detail",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }
                Spacer(Modifier.height(10.dp))

                // 9 rows x 10 columns = 90 monochrome tiles
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (row in 0 until 9) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            for (col in 0 until 10) {
                                val dayNum = row * 10 + col + 1
                                val rec = state.days[dayNum]
                                val rating = rec?.rating ?: DayRating.EMPTY
                                val isToday = dayNum == currentDay
                                val bgColor = when (rating) {
                                    DayRating.EMPTY -> HeatEmpty
                                    DayRating.RELAPSE -> HeatRelapse
                                    DayRating.PARTIAL -> HeatPartial
                                    DayRating.CLEAN -> HeatClean
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(bgColor)
                                        .border(
                                            width = if (isToday) 1.5.dp else 0.75.dp,
                                            color = if (isToday) InkPrimary else ObsidianBorder,
                                            shape = RoundedCornerShape(4.dp),
                                        )
                                        .clickable { selectedTileDay = dayNum },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = if (rating == DayRating.CLEAN) ObsidianBackground else InkMuted,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendDot(color = HeatEmpty, label = "Kosong")
                    LegendDot(color = HeatPartial, label = "Sebagian")
                    LegendDot(color = HeatClean, label = "3/3 Bersih")
                    LegendDot(color = HeatRelapse, label = "Penalti")
                }
            }
        }

        // Weekly Urge Trend (Monochrome Bar Chart)
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel(text = "Tren Dorongan Ditahan / Minggu")
                    Text(
                        text = "$totalUrges total",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary,
                    )
                }
                Spacer(Modifier.height(12.dp))
                val maxVal = (weeklyUrgeBins.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp),
                ) {
                    val barCount = weeklyUrgeBins.size
                    val slotWidth = size.width / barCount
                    val barWidth = slotWidth * 0.42f
                    val chartBottom = size.height - 8f
                    val maxBarH = (size.height - 16f).coerceAtLeast(12f)
                    weeklyUrgeBins.forEachIndexed { idx, (_, value) ->
                        val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val h = if (value == 0) 4f else (value.toFloat() / maxVal) * maxBarH
                        drawRoundRect(
                            color = if (value > 0) InkPrimary else ObsidianBorderStrong,
                            topLeft = Offset(x, chartBottom - h),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    weeklyUrgeBins.forEach { (label, count) ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                            )
                        }
                    }
                }
            }
        }

        // Deep Thinking Stoic Reflection (gemini-4-carbon, ThinkingLevel.HIGH)
        item {
            ObsidianCard(borderColor = ObsidianBorderStrong) {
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
                            tint = InkPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        SectionLabel(text = "Refleksi Mendalam • Stoik")
                    }
                    StatusBadge(text = "HIGH THINKING")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Analisis pola disiplin, pemicu dorongan, dan dilema terberat menggunakan penalaran mendalam Gemini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = reflectionQuestion,
                    onValueChange = { reflectionQuestion = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deep_reflection_input"),
                    placeholder = {
                        Text(
                            "Contoh: Kenapa dorongan selalu naik malam hari?",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkPrimary,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianBackground,
                        unfocusedContainerColor = ObsidianBackground,
                    ),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { onRunDeepAnalysis(reflectionQuestion) },
                        enabled = deepAiState !is AiUiState.Loading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("run_deep_analysis_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InkPrimary,
                            contentColor = ObsidianBackground,
                        ),
                    ) {
                        Text(
                            text = if (deepAiState is AiUiState.Loading) "Menganalisis..." else "Analisis Pola Saya",
                        )
                    }
                    if (deepAiState !is AiUiState.Idle) {
                        OutlinedButton(
                            onClick = onResetDeepAi,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ObsidianBorderStrong),
                        ) {
                            Text("Bersihkan", color = InkSecondary)
                        }
                    }
                }

                when (deepAiState) {
                    is AiUiState.Loading -> {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = InkPrimary,
                            )
                            Text(
                                text = "Menyusun analisis mendalam...",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                    }
                    is AiUiState.Streaming -> {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianBackground)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                        ) {
                            Text(
                                text = deepAiState.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                            )
                        }
                    }
                    is AiUiState.Success -> {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianBackground)
                                .border(1.dp, ObsidianBorderStrong, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                        ) {
                            Text(
                                text = deepAiState.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary,
                            )
                        }
                    }
                    is AiUiState.Error -> {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = deepAiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = StoicRust,
                        )
                    }
                    AiUiState.Idle -> {}
                }
            }
        }

        // Fase 4 Control Gate & 3-Day Grayscale Penalty
        item {
            val allPassed = state.controlGate.allPassed
            ObsidianCard(
                borderColor = if (penaltyActive) StoicRust.copy(alpha = 0.65f) else ObsidianBorderStrong,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel(text = "Gerbang Fase 4")
                    StatusBadge(
                        text = if (allPassed) "LOLOS WARNA" else "TERKUNCI MONOKROM",
                        textColor = if (allPassed) StoicSage else StoicAmber,
                        borderColor = (if (allPassed) StoicSage else StoicAmber).copy(alpha = 0.6f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "3 Syarat Kendali Lolos Warna Penuh",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                if (!allPassed && activePhase == PhaseId.FASE_4) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianBackground)
                            .border(1.dp, StoicAmber.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = StoicAmber,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Layar tetap grayscale sampai ketiga syarat kendali diverifikasi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MinimalCheckRow(
                        title = state.controlGate.consistencyLabel,
                        checked = state.controlGate.consistencyChecked,
                        onToggle = { onToggleControlGate(0) },
                        testTag = "gate_check_0",
                    )
                    MinimalCheckRow(
                        title = state.controlGate.zeroAppsLabel,
                        checked = state.controlGate.zeroAppsChecked,
                        onToggle = { onToggleControlGate(1) },
                        testTag = "gate_check_1",
                    )
                    MinimalCheckRow(
                        title = state.controlGate.shutdownLabel,
                        checked = state.controlGate.shutdownChecked,
                        onToggle = { onToggleControlGate(2) },
                        testTag = "gate_check_2",
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = ObsidianBorder)
                Spacer(Modifier.height(12.dp))

                if (penaltyActive) {
                    Text(
                        text = "Penalti Grayscale 3 Hari aktif: ${WibClock.formatCountdown(state.penaltyUntilMs - realNowMs)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFont),
                        color = StoicRust,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onClearPenalty,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        Text("Akhiri Penalti Lebih Awal", color = InkSecondary)
                    }
                } else {
                    OutlinedButton(
                        onClick = onActivatePenalty,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activate_penalty_3d_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StoicRust.copy(alpha = 0.65f)),
                    ) {
                        Text(
                            text = "Aktifkan Penalti Grayscale 3 Hari",
                            color = InkPrimary,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // 4-Phase Master Map Vertical Roadmap
        item {
            Spacer(Modifier.height(2.dp))
            SectionLabel(text = "Peta Induk 4 Fase (90 Hari)")
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MasterMapData.phases.forEach { phase ->
                    val isCurrent = activePhase == phase.id
                    val daysRemaining = when {
                        currentDay < phase.startDay -> phase.endDay - phase.startDay + 1
                        currentDay in phase.startDay..phase.endDay -> phase.endDay - currentDay + 1
                        else -> 0
                    }
                    ObsidianCard(
                        containerColor = if (isCurrent) ObsidianSurfaceElevated else ObsidianSurface,
                        borderColor = if (isCurrent) InkPrimary.copy(alpha = 0.65f) else ObsidianBorder,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${phase.id.dayRangeLabel} • ${phase.id.dateRangeLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFont),
                                color = InkMuted,
                            )
                            if (isCurrent) {
                                StatusBadge(
                                    text = "SISA ${daysRemaining}H",
                                    backgroundColor = InkPrimary,
                                    borderColor = InkPrimary,
                                    textColor = ObsidianBackground,
                                )
                            } else if (currentDay > phase.endDay) {
                                StatusBadge(text = "SELESAI")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = phase.id.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Layar: ${phase.screenStatus}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Target: ${phase.targetSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Buku: ${phase.bookSummary}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = if (phase.id == PhaseId.FASE_4) InkPrimary else InkSecondary,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // Heatmap tile detail dialog
    selectedTileDay?.let { dayNum ->
        val record: DayRecord = state.days[dayNum] ?: DayRecord(
            dayNumber = dayNum,
            dateKey = WibClock.dateKeyForDayNumber(dayNum),
        )
        Dialog(onDismissRequest = { selectedTileDay = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(1.dp, ObsidianBorderStrong),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            SectionLabel(text = "Hari $dayNum / 90")
                            Text(
                                text = WibClock.formattedDayDateShort(dayNum),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                            )
                        }
                        IconButton(onClick = { selectedTileDay = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = InkMuted)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    StatusBadge(text = record.rating.label)
                    Spacer(Modifier.height(10.dp))
                    DetailLine("WO beres", if (record.woDone) "Ya" else "Tidak")
                    DetailLine("Belajar beres", if (record.belajarDone) "Ya" else "Tidak")
                    DetailLine("Scroll liar 0", if (record.zeroScrollDone) "Ya" else "Tidak")
                    DetailLine("Dorongan ditahan", "${record.urgesResisted}x")
                    DetailLine("Pelanggaran / slip", "${record.slipsCount}x")
                    if (record.isPenaltyDay) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Hari ini ditandai Penalti Grayscale.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StoicRust,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFont),
                color = InkPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
                .border(0.5.dp, ObsidianBorderStrong, RoundedCornerShape(2.dp)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = InkPrimary,
        )
    }
}
