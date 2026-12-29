package com.example.core

import com.example.data.ControlGateCriteria
import com.example.data.PhaseId
import com.example.data.PreviewMode
import com.example.data.ScheduleBlock
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object WibClock {
    val wibTimeZone: TimeZone = TimeZone.getTimeZone("GMT+07:00")

    // Exact anchor timestamps in WIB (UTC+7)
    // Start: Selasa, 29 Des 2026 pukul 17:00:00 WIB
    val START_TIMESTAMP_MS: Long = buildWibMs(2026, Calendar.DECEMBER, 29, 17, 0, 0)

    // Day 1 midnight anchor: 29 Des 2026 00:00:00 WIB
    val DAY_1_MIDNIGHT_MS: Long = buildWibMs(2026, Calendar.DECEMBER, 29, 0, 0, 0)

    // Hard Reset exact end: Jumat, 1 Jan 2027 pukul 17:00:00 WIB (72 hours after start)
    val HARD_RESET_END_MS: Long = buildWibMs(2027, Calendar.JANUARY, 1, 17, 0, 0)

    private const val DAY_MS = 86_400_000L

    private val DAY_NAMES_ID = mapOf(
        Calendar.SUNDAY to "Minggu",
        Calendar.MONDAY to "Senin",
        Calendar.TUESDAY to "Selasa",
        Calendar.WEDNESDAY to "Rabu",
        Calendar.THURSDAY to "Kamis",
        Calendar.FRIDAY to "Jumat",
        Calendar.SATURDAY to "Sabtu",
    )

    private val MONTH_SHORT_ID = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
    )

    private fun buildWibMs(year: Int, monthZeroBased: Int, day: Int, hour: Int, minute: Int, second: Int): Long {
        val cal = Calendar.getInstance(wibTimeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun effectiveNowMs(realNowMs: Long, previewMode: PreviewMode): Long {
        val realCal = calendarOf(realNowMs)
        val h = realCal.get(Calendar.HOUR_OF_DAY)
        val m = realCal.get(Calendar.MINUTE)
        val s = realCal.get(Calendar.SECOND)
        return when (previewMode) {
            PreviewMode.REAL -> realNowMs
            PreviewMode.PRE_START -> buildWibMs(2026, Calendar.DECEMBER, 29, 14, 15, s)
            PreviewMode.DAY_1 -> buildWibMs(2026, Calendar.DECEMBER, 29, maxOf(17, h), m, s)
            PreviewMode.DAY_5 -> buildWibMs(2027, Calendar.JANUARY, 2, h, m, s)
            PreviewMode.DAY_20 -> buildWibMs(2027, Calendar.JANUARY, 17, h, m, s)
            PreviewMode.DAY_40 -> buildWibMs(2027, Calendar.FEBRUARY, 6, h, m, s)
        }
    }

    fun calendarOf(epochMs: Long): Calendar =
        Calendar.getInstance(wibTimeZone).apply { timeInMillis = epochMs }

    fun dayNumberFor(nowMs: Long): Int {
        val cal = calendarOf(nowMs)
        val midnightMs = buildWibMs(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
            0, 0, 0,
        )
        val diffDays = ((midnightMs - DAY_1_MIDNIGHT_MS) / DAY_MS).toInt()
        return diffDays + 1
    }

    fun dateKeyFor(nowMs: Long): String {
        val cal = calendarOf(nowMs)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun dateKeyForDayNumber(dayNumber: Int): String {
        val ms = DAY_1_MIDNIGHT_MS + (dayNumber - 1L) * DAY_MS
        return dateKeyFor(ms)
    }

    fun formattedDayDateShort(dayNumber: Int): String {
        val ms = DAY_1_MIDNIGHT_MS + (dayNumber - 1L) * DAY_MS
        val cal = calendarOf(ms)
        val dow = DAY_NAMES_ID[cal.get(Calendar.DAY_OF_WEEK)].orEmpty()
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val mon = MONTH_SHORT_ID[cal.get(Calendar.MONTH)]
        val yr = cal.get(Calendar.YEAR)
        return "$dow, $d $mon $yr"
    }

    fun formatWibClock(nowMs: Long): String {
        val cal = calendarOf(nowMs)
        return String.format(
            Locale.US,
            "%02d:%02d:%02d WIB",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            cal.get(Calendar.SECOND),
        )
    }

    fun formatWibClockShort(nowMs: Long): String {
        val cal = calendarOf(nowMs)
        return String.format(
            Locale.US,
            "%02d:%02d WIB",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
        )
    }

    fun formatFullIndonesianDate(nowMs: Long): String {
        val cal = calendarOf(nowMs)
        val dow = DAY_NAMES_ID[cal.get(Calendar.DAY_OF_WEEK)].orEmpty()
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val mon = MONTH_SHORT_ID[cal.get(Calendar.MONTH)]
        val yr = cal.get(Calendar.YEAR)
        return "$dow, $d $mon $yr"
    }

    fun formatCountdown(remainingMs: Long): String {
        val totalSec = (remainingMs.coerceAtLeast(0L)) / 1000L
        val days = totalSec / 86_400L
        val hours = (totalSec % 86_400L) / 3_600L
        val mins = (totalSec % 3_600L) / 60L
        val secs = totalSec % 60L
        return if (days > 0) {
            String.format(Locale.US, "%dh %02dj %02dm %02dd", days, hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        }
    }

    fun formatMmSs(remainingMs: Long): String {
        val totalSec = ((remainingMs.coerceAtLeast(0L)) + 999L) / 1000L
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun activePhaseFor(nowMs: Long): PhaseId {
        if (nowMs < START_TIMESTAMP_MS) return PhaseId.PRE_START
        if (nowMs < HARD_RESET_END_MS) return PhaseId.FASE_1
        val day = dayNumberFor(nowMs)
        return when {
            day <= 14 -> PhaseId.FASE_2
            day <= 30 -> PhaseId.FASE_3
            else -> PhaseId.FASE_4
        }
    }

    fun minuteOfDayWib(nowMs: Long): Int {
        val cal = calendarOf(nowMs)
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun isWithinColorTrialWindow(nowMs: Long): Boolean {
        val min = minuteOfDayWib(nowMs)
        // 20:20 (1220) to 20:45 (1245) WIB
        return min in 1220 until 1245
    }

    fun isGrayscaleEnforced(
        nowMs: Long,
        realNowMs: Long,
        controlGate: ControlGateCriteria,
        penaltyUntilMs: Long,
        temporaryColorUntilMs: Long,
    ): Boolean {
        if (realNowMs < temporaryColorUntilMs) return false
        if (realNowMs < penaltyUntilMs) return true
        return when (activePhaseFor(nowMs)) {
            PhaseId.PRE_START -> true
            PhaseId.FASE_1 -> true
            PhaseId.FASE_2 -> true
            PhaseId.FASE_3 -> !isWithinColorTrialWindow(nowMs)
            PhaseId.FASE_4 -> !controlGate.allPassed
        }
    }

    fun findActiveBlock(nowMs: Long, blocks: List<ScheduleBlock>): ScheduleBlock? {
        val currentMin = minuteOfDayWib(nowMs)
        // Prefer specific time-boxed blocks over broad "Mode Alat"
        val prioritized = blocks.filter { it.id != "mode_alat" && it.id != "mandi" }
        for (block in prioritized) {
            if (block.endMinuteOfDay > 1440) {
                val wrappedEnd = block.endMinuteOfDay - 1440
                if (currentMin >= block.startMinuteOfDay || currentMin < wrappedEnd) return block
            } else if (currentMin in block.startMinuteOfDay until block.endMinuteOfDay) {
                return block
            }
        }
        return blocks.firstOrNull { it.id == "mode_alat" }
    }

    fun remainingSecondsInBlock(nowMs: Long, block: ScheduleBlock): Long {
        val cal = calendarOf(nowMs)
        val secNow = cal.get(Calendar.HOUR_OF_DAY) * 3600L +
            cal.get(Calendar.MINUTE) * 60L +
            cal.get(Calendar.SECOND)
        val endSec = block.endMinuteOfDay * 60L
        val diff = if (block.endMinuteOfDay > 1440 && secNow < block.startMinuteOfDay * 60L) {
            (endSec - 86_400L) - secNow
        } else {
            endSec - secNow
        }
        return diff.coerceAtLeast(0L)
    }

    fun isInMusicSlotNow(nowMs: Long): String {
        val min = minuteOfDayWib(nowMs)
        return when {
            min in 290 until 315 -> "Slot Musik Pagi (maks. 10–15 mnt)."
            min in 1185 until 1220 -> "Slot Ambient Belajar (tanpa lirik)."
            min in 1250 until 1270 -> "Slot Ambient Wind-Down (pelan)."
            else -> "Di luar 4 slot musik — biarkan hening!"
        }
    }
}
