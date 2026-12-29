package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.WibClock
import com.example.data.DayRecord
import com.example.data.EntertainmentChoice
import com.example.data.MasterMapData
import com.example.data.PhaseId
import com.example.data.Reset90State
import com.example.data.ScheduleBlock
import com.example.data.TimerKind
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JadwalScreen(
    state: Reset90State,
    effectiveNowMs: Long,
    todayRecord: DayRecord,
    onSelectEntertainment: (EntertainmentChoice) -> Unit,
    onToggleEval: (String) -> Unit,
    onStartTimer: (TimerKind, Int) -> Unit,
    onOpenQuickQuote: () -> Unit,
) {
    val activePhase = remember(effectiveNowMs) { WibClock.activePhaseFor(effectiveNowMs) }
    val activeBlockId = remember(effectiveNowMs) {
        WibClock.findActiveBlock(effectiveNowMs, MasterMapData.scheduleBlocks)?.id
    }
    val isHardResetLocked = activePhase == PhaseId.FASE_1

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                SectionLabel(text = "Ritme Harian WIB")
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Jadwal Fokus & Pemulihan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Blok aktif disorot otomatis sesuai jam Indonesia Barat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
        }

        items(MasterMapData.scheduleBlocks, key = { it.id }) { block ->
            val isActive = block.id == activeBlockId
            ScheduleTimelineCard(
                block = block,
                isActive = isActive,
                isHardResetLocked = isHardResetLocked,
                todayRecord = todayRecord,
                selectedEntertainment = state.selectedEntertainment,
                onSelectEntertainment = onSelectEntertainment,
                onToggleEval = onToggleEval,
                onStartTimer = onStartTimer,
                onOpenQuickQuote = onOpenQuickQuote,
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleTimelineCard(
    block: ScheduleBlock,
    isActive: Boolean,
    isHardResetLocked: Boolean,
    todayRecord: DayRecord,
    selectedEntertainment: EntertainmentChoice,
    onSelectEntertainment: (EntertainmentChoice) -> Unit,
    onToggleEval: (String) -> Unit,
    onStartTimer: (TimerKind, Int) -> Unit,
    onOpenQuickQuote: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        // Minimal vertical timeline indicator
        Column(
            modifier = Modifier
                .width(20.dp)
                .padding(top = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(if (isActive) 10.dp else 7.dp)
                    .clip(CircleShape)
                    .background(if (isActive) InkPrimary else ObsidianBorderStrong),
            )
        }

        Spacer(Modifier.width(6.dp))

        ObsidianCard(
            containerColor = if (isActive) ObsidianSurfaceElevated else ObsidianSurface,
            borderColor = if (isActive) InkPrimary.copy(alpha = 0.65f) else ObsidianBorder,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = block.timeLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFont),
                    color = if (isActive) InkPrimary else InkMuted,
                )
                if (isActive) {
                    StatusBadge(
                        text = "AKTIF",
                        backgroundColor = InkPrimary,
                        borderColor = InkPrimary,
                        textColor = ObsidianBackground,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = block.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = block.shortRule,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = block.detailNote,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
            )

            // Block-specific interactive tools
            when {
                block.isStudyBlock -> {
                    Spacer(Modifier.height(12.dp))
                    MinimalCheckRow(
                        title = "Sudah Kelar Sebelum Isya",
                        subtitle = "Blok belajar tuntas lebih awal — waktu bisa gabung ke hiburan.",
                        checked = todayRecord.finishedBeforeIsya,
                        onToggle = { onToggleEval("isya") },
                        testTag = "schedule_done_before_isya",
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onStartTimer(TimerKind.STUDY_FOCUS, 35) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_study_35m_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Mulai Timer Belajar 35 Menit", color = InkPrimary)
                    }
                }

                block.isEntertainmentBlock -> {
                    Spacer(Modifier.height(12.dp))
                    if (isHardResetLocked) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianBackground)
                                .border(1.dp, StoicRust.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Terkunci",
                                tint = StoicRust,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Terkunci: Hard Reset 72 Jam s.d. 1 Jan 17:00 WIB",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = InkPrimary,
                            )
                        }
                    } else {
                        SectionLabel(text = "Pilih 1 Hiburan")
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            EntertainmentChoice.entries.forEach { choice ->
                                val selected = selectedEntertainment == choice
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSelectEntertainment(choice) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) ObsidianSurfaceHigh else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) InkPrimary else ObsidianBorder,
                                    ),
                                ) {
                                    Text(
                                        text = choice.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) InkPrimary else InkMuted,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onStartTimer(TimerKind.ENTERTAINMENT, 25) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_entertainment_25m_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = InkPrimary,
                                contentColor = ObsidianBackground,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Mulai Hitung Mundur 25 Menit (Tegas)")
                        }
                    }
                }

                block.isEvalBlock -> {
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MinimalCheckRow(
                            title = "WO beres?",
                            checked = todayRecord.woDone,
                            onToggle = { onToggleEval("wo") },
                        )
                        MinimalCheckRow(
                            title = "Belajar beres?",
                            checked = todayRecord.belajarDone,
                            onToggle = { onToggleEval("belajar") },
                        )
                        MinimalCheckRow(
                            title = "Scroll liar 0?",
                            checked = todayRecord.zeroScrollDone,
                            onToggle = { onToggleEval("scroll") },
                        )
                    }
                }

                block.isWindDownBlock -> {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onStartTimer(TimerKind.MUSIC_WIND_DOWN, 20) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ObsidianBorderStrong),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("20 mnt", color = InkPrimary)
                        }
                        Button(
                            onClick = onOpenQuickQuote,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("wind_down_save_quote_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ObsidianSurfaceHigh,
                                contentColor = InkPrimary,
                            ),
                            border = BorderStroke(1.dp, ObsidianBorderStrong),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Simpan 1 Kalimat")
                        }
                    }
                }

                block.isSleepTransitionBlock -> {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onStartTimer(TimerKind.SLEEP_TRANSITION, 10) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_sleep_10m_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Timer Transisi Tenang 10 Menit", color = InkPrimary)
                    }
                }
            }
        }
    }
}
