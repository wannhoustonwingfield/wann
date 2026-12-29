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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.unit.sp
import com.example.core.WibClock
import com.example.data.AmbientSoundType
import com.example.data.DayRating
import com.example.data.DayRecord
import com.example.data.MasterMapData
import com.example.data.MusicSlotId
import com.example.data.PhaseId
import com.example.data.Reset90State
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
import com.example.ui.theme.StoicAmber
import com.example.ui.theme.StoicRust
import com.example.ui.theme.StoicSage

@Composable
fun HariIniScreen(
    state: Reset90State,
    effectiveNowMs: Long,
    realNowMs: Long,
    isAmbientPlaying: Boolean,
    todayRecord: DayRecord,
    onTogglePreStart: (Int) -> Unit,
    onToggleMusicSlot: (MusicSlotId) -> Unit,
    onToggleEval: (String) -> Unit,
    onStartTimer: (TimerKind, Int) -> Unit,
    onToggleAmbient: () -> Unit,
    onChangeAmbientType: (AmbientSoundType) -> Unit,
    onChangeAmbientVolume: (Float) -> Unit,
    onOpenSchedule: () -> Unit,
) {
    val activePhase = remember(effectiveNowMs) { WibClock.activePhaseFor(effectiveNowMs) }
    val activeBlock = remember(effectiveNowMs) {
        WibClock.findActiveBlock(effectiveNowMs, MasterMapData.scheduleBlocks)
    }
    val musicReminder = remember(effectiveNowMs) { WibClock.isInMusicSlotNow(effectiveNowMs) }
    val penaltyActive = realNowMs < state.penaltyUntilMs

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Penalty 72h Countdown Banner if active
        if (penaltyActive) {
            item {
                ObsidianCard(
                    containerColor = ObsidianSurfaceElevated,
                    borderColor = StoicRust.copy(alpha = 0.6f),
                ) {
                    SectionLabel(text = "Penalti Grayscale 3 Hari Aktif", color = StoicRust)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = WibClock.formatCountdown(state.penaltyUntilMs - realNowMs),
                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFont),
                        color = InkPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Layar dikunci monokrom 72 jam penuh untuk mengembalikan kepekaan otak.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
            }
        }

        // PRE-START COUNTDOWN & CHECKLIST
        if (activePhase == PhaseId.PRE_START) {
            item {
                val remaining = (WibClock.START_TIMESTAMP_MS - effectiveNowMs).coerceAtLeast(0L)
                ObsidianCard(borderColor = ObsidianBorderStrong) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel(text = "Persiapan Hard Reset")
                        StatusBadge(text = "PRA-MULAI")
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = WibClock.formatCountdown(remaining),
                        style = MaterialTheme.typography.displayLarge,
                        color = InkPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Mulai tepat Selasa, 29 Des 2026 • 17:00 WIB",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = ObsidianBorder)
                    Spacer(Modifier.height(12.dp))
                    SectionLabel(text = "Daftar Persiapan Cepat")
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MinimalCheckRow(
                            title = "Uninstall Mobile Legends",
                            subtitle = "Putus pemicu utama sebelum jam 17:00 WIB.",
                            checked = state.preStartChecklist.uninstallMl,
                            onToggle = { onTogglePreStart(0) },
                            testTag = "prestart_uninstall_ml",
                        )
                        MinimalCheckRow(
                            title = "Hapus / nonaktifkan short-form",
                            subtitle = "Reels, Shorts, TikTok — tanpa celah scroll cepat.",
                            checked = state.preStartChecklist.removeShortForm,
                            onToggle = { onTogglePreStart(1) },
                            testTag = "prestart_remove_shortform",
                        )
                        MinimalCheckRow(
                            title = "Aktifkan grayscale HP",
                            subtitle = "Setel filter monokrom sistem Android.",
                            checked = state.preStartChecklist.enablePhoneGrayscale,
                            onToggle = { onTogglePreStart(2) },
                            testTag = "prestart_grayscale_hp",
                        )
                    }
                }
            }
        }

        // FASE 1: HARD RESET 72-HOUR LOCK COUNTDOWN
        if (activePhase == PhaseId.FASE_1) {
            item {
                val remaining = (WibClock.HARD_RESET_END_MS - effectiveNowMs).coerceAtLeast(0L)
                ObsidianCard(
                    containerColor = ObsidianSurfaceElevated,
                    borderColor = ObsidianBorderStrong,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel(text = "Kunci Hard Reset 72 Jam")
                        StatusBadge(text = "0 JAM HIBURAN")
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = WibClock.formatCountdown(remaining),
                        style = MaterialTheme.typography.displayLarge,
                        color = InkPrimary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Bebas Hard Reset: Jumat, 1 Jan 2027 • 17:00 WIB",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tahan rasa bosan dan sakau tanpa melarikan diri ke layar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
            }
        }

        // BLOK AKTIF SEKARANG CARD
        if (activeBlock != null) {
            item {
                val remSec = remember(effectiveNowMs, activeBlock) {
                    WibClock.remainingSecondsInBlock(effectiveNowMs, activeBlock)
                }
                ObsidianCard(
                    modifier = Modifier.clickable(onClick = onOpenSchedule),
                ) {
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
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Blok aktif",
                                tint = InkSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            SectionLabel(text = "Blok Aktif Sekarang")
                        }
                        Text(
                            text = activeBlock.timeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeBlock.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = activeBlock.shortRule,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "SISA BLOK",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                            )
                            Text(
                                text = WibClock.formatCountdown(remSec * 1000L),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFont,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = InkPrimary,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianBackground)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VolumeOff,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = musicReminder,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            }
        }

        // 4-SLOT MUSIK TRACKER + OFFLINE SYNTHESIZER
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel(text = "4-Slot Musik Harian")
                    val usedCount = listOf(
                        todayRecord.musicPagiUsed,
                        todayRecord.musicMandiUsed,
                        todayRecord.musicBelajarUsed,
                        todayRecord.musicWindDownUsed,
                    ).count { it }
                    StatusBadge(text = "$usedCount / 4")
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianSurfaceHigh)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "Di luar 4 slot ini: hening total.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = InkSecondary,
                    )
                }
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MusicSlotRow(
                        slot = MusicSlotId.PAGI,
                        used = todayRecord.musicPagiUsed,
                        onToggle = { onToggleMusicSlot(MusicSlotId.PAGI) },
                        trailing = {
                            CompactTimerAction(
                                label = "15 mnt",
                                testTag = "music_pagi_timer_btn",
                                onClick = { onStartTimer(TimerKind.MUSIC_PAGI, 15) },
                            )
                        },
                    )
                    MusicSlotRow(
                        slot = MusicSlotId.MANDI,
                        used = todayRecord.musicMandiUsed,
                        onToggle = { onToggleMusicSlot(MusicSlotId.MANDI) },
                    )
                    MusicSlotRow(
                        slot = MusicSlotId.BELAJAR,
                        used = todayRecord.musicBelajarUsed,
                        onToggle = { onToggleMusicSlot(MusicSlotId.BELAJAR) },
                        trailing = {
                            CompactTimerAction(
                                label = "35 mnt",
                                testTag = "music_belajar_timer_btn",
                                onClick = { onStartTimer(TimerKind.STUDY_FOCUS, 35) },
                            )
                        },
                    )

                    // Embedded Offline Audio Synthesizer (Brown Noise / Soft Rain)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianBackground)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = "Audio ambient offline",
                                    tint = if (isAmbientPlaying) InkPrimary else InkMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "Ambient Offline",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                    )
                                    Text(
                                        text = "Sintesis lokal • tanpa iklan & lirik",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted,
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .testTag("ambient_play_toggle")
                                    .clickable(onClick = onToggleAmbient),
                                shape = RoundedCornerShape(8.dp),
                                color = if (isAmbientPlaying) InkPrimary else ObsidianSurfaceElevated,
                                border = BorderStroke(1.dp, ObsidianBorderStrong),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isAmbientPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isAmbientPlaying) "Jeda ambient" else "Putar ambient",
                                        tint = if (isAmbientPlaying) ObsidianBackground else InkPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (isAmbientPlaying) "Henti" else "Putar",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isAmbientPlaying) ObsidianBackground else InkPrimary,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AmbientSoundType.entries.forEach { sound ->
                                val selected = state.ambientSoundType == sound
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) ObsidianSurfaceHigh else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (selected) InkPrimary.copy(alpha = 0.7f) else ObsidianBorder,
                                            RoundedCornerShape(8.dp),
                                        )
                                        .clickable { onChangeAmbientType(sound) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = sound.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) InkPrimary else InkMuted,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "VOL",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                            )
                            Slider(
                                value = state.ambientVolume,
                                onValueChange = onChangeAmbientVolume,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = InkPrimary,
                                    activeTrackColor = InkSecondary,
                                    inactiveTrackColor = ObsidianBorderStrong,
                                ),
                            )
                            Text(
                                text = "${(state.ambientVolume * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary,
                            )
                        }
                    }

                    MusicSlotRow(
                        slot = MusicSlotId.WIND_DOWN,
                        used = todayRecord.musicWindDownUsed,
                        onToggle = { onToggleMusicSlot(MusicSlotId.WIND_DOWN) },
                        trailing = {
                            CompactTimerAction(
                                label = "20 mnt",
                                testTag = "music_winddown_timer_btn",
                                onClick = { onStartTimer(TimerKind.MUSIC_WIND_DOWN, 20) },
                            )
                        },
                    )
                }
            }
        }

        // EVALUASI 3 POIN MALAM
        item {
            val ratingColor = when (todayRecord.rating) {
                DayRating.CLEAN -> StoicSage
                DayRating.PARTIAL -> StoicAmber
                DayRating.RELAPSE -> StoicRust
                DayRating.EMPTY -> InkMuted
            }
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel(text = "Evaluasi 3 Poin Malam")
                    StatusBadge(
                        text = "${todayRecord.completedPoints}/3 • ${todayRecord.rating.label}",
                        borderColor = ratingColor.copy(alpha = 0.6f),
                        textColor = if (todayRecord.rating == DayRating.EMPTY) InkMuted else ratingColor,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MinimalCheckRow(
                        title = "WO beres?",
                        subtitle = "Latihan fisik / gerak sadar selesai hari ini.",
                        checked = todayRecord.woDone,
                        onToggle = { onToggleEval("wo") },
                        testTag = "eval_wo_toggle",
                    )
                    MinimalCheckRow(
                        title = "Belajar beres?",
                        subtitle = "Sesi fokus 19:45–20:20 atau tuntas sebelum Isya.",
                        checked = todayRecord.belajarDone,
                        onToggle = { onToggleEval("belajar") },
                        testTag = "eval_belajar_toggle",
                    )
                    MinimalCheckRow(
                        title = "Scroll liar 0?",
                        subtitle = "Tanpa short-form, Reels, atau buka hiburan acak.",
                        checked = todayRecord.zeroScrollDone,
                        onToggle = { onToggleEval("scroll") },
                        testTag = "eval_scroll_toggle",
                    )
                }
                AnimatedVisibility(visible = todayRecord.urgesResisted > 0) {
                    Column {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Dorongan berhasil ditahan hari ini: ${todayRecord.urgesResisted}x",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                }
            }
        }

        // Bottom breathing room for pinned emergency button + nav bar
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MusicSlotRow(
    slot: MusicSlotId,
    used: Boolean,
    onToggle: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (used) ObsidianSurfaceElevated else Color.Transparent)
            .border(
                1.dp,
                if (used) ObsidianBorderStrong else ObsidianBorder,
                RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(if (used) InkPrimary else Color.Transparent)
                .border(
                    1.5.dp,
                    if (used) InkPrimary else ObsidianBorderStrong,
                    RoundedCornerShape(5.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (used) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Digunakan",
                    tint = ObsidianBackground,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${slot.number}. ${slot.title}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = if (used) InkPrimary else InkSecondary,
                )
                Text(
                    text = slot.timeHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                )
            }
            Text(
                text = slot.rule,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun CompactTimerAction(
    label: String,
    testTag: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, ObsidianBorderStrong),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = InkSecondary,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = InkPrimary,
        )
    }
}
