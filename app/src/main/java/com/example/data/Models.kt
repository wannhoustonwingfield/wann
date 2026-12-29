package com.example.data

enum class AppTab(val label: String) {
    HARI_INI("Hari Ini"),
    JADWAL("Jadwal"),
    PETA_90("Peta 90"),
    BUKU("Buku"),
    ATURAN("Aturan"),
}

enum class PhaseId(
    val number: Int,
    val title: String,
    val shortTitle: String,
    val dayRangeLabel: String,
    val dateRangeLabel: String,
) {
    PRE_START(0, "Persiapan Hard Reset", "Menuju Start", "Pra-Hari 1", "Sebelum 29 Des 17:00 WIB"),
    FASE_1(1, "Fase 1: Hard Reset", "Hard Reset", "Hari 1–3", "29 Des 17:00 – 1 Jan 17:00 WIB"),
    FASE_2(2, "Fase 2: Stabilisasi", "Stabilisasi", "Hari 4–14", "1 Jan 17:00 – 11 Jan 2027"),
    FASE_3(3, "Fase 3: Kalibrasi", "Kalibrasi", "Hari 15–30", "12 Jan – 27 Jan 2027"),
    FASE_4(4, "Fase 4: Rewire Permanen", "Rewire", "Hari 31–90", "28 Jan – 28 Mar 2027"),
}

enum class PreviewMode(val label: String, val subtitle: String) {
    REAL("Waktu Nyata (WIB)", "Gunakan jam asli perangkat dalam WIB"),
    PRE_START("Pra-Mulai", "Simulasi sebelum 29 Des 17:00 WIB"),
    DAY_1("Hari 1 (Fase 1)", "Simulasi Hard Reset 72 jam"),
    DAY_5("Hari 5 (Fase 2)", "Simulasi Stabilisasi grayscale penuh"),
    DAY_20("Hari 20 (Fase 3)", "Simulasi Kalibrasi (uji warna 20:20–20:45)"),
    DAY_40("Hari 40 (Fase 4)", "Simulasi Rewire Permanen"),
}

enum class MusicSlotId(
    val number: Int,
    val title: String,
    val timeHint: String,
    val rule: String,
    val timerMinutes: Int?,
) {
    PAGI(
        1,
        "Musik Pagi",
        "04:50+",
        "Lagu upbeat atau favorit, maks. 10–15 mnt.",
        15,
    ),
    MANDI(
        2,
        "Musik Mandi",
        "Saat Mandi",
        "Bebas, taruh HP di luar jangkauan tanpa layar.",
        null,
    ),
    BELAJAR(
        3,
        "Ambient Belajar",
        "19:45–20:20",
        "Instrumental / suara hujan tanpa lirik.",
        35,
    ),
    WIND_DOWN(
        4,
        "Ambient Wind-Down",
        "20:50–21:10",
        "Volume sangat pelan, berhenti otomatis sebelum 21:10.",
        20,
    ),
}

enum class EntertainmentChoice(val label: String) {
    ANIME("1 ep anime berbobot"),
    CATUR("1–2 game catur rapid"),
    VIDEO_ESSAY("Video essay tenang"),
}

enum class VagabondUnit(val label: String, val defaultTotal: Int) {
    JILID("Jilid", 37),
    BIND_UP("Bind-up (VIZBIG)", 12),
    CHAPTER("Chapter", 327),
}

enum class BookId(val title: String, val author: String, val phaseLabel: String) {
    ENCHIRIDION("Enchiridion", "Epictetus", "Fase 1: Poin 1–6 • Fase 2: Selesai"),
    MEDITATIONS("Meditations", "Marcus Aurelius", "Fase 3: Mulai Buku 2"),
    VAGABOND("Vagabond", "Takehiko Inoue", "Fase 4: Pagi / Akhir Pekan (Fisik)"),
}

enum class DayRating(val label: String) {
    EMPTY("Belum diisi"),
    RELAPSE("Bocor / Penalti"),
    PARTIAL("Sebagian"),
    CLEAN("Penuh (3/3)"),
}

enum class AmbientSoundType(val label: String) {
    BROWN_NOISE("Brown Noise"),
    RAIN("Hujan Pelan"),
}

enum class TimerKind(val label: String) {
    MUSIC_PAGI("Musik Pagi"),
    MUSIC_WIND_DOWN("Ambient Wind-Down"),
    STUDY_FOCUS("Belajar Fokus"),
    ENTERTAINMENT("Hiburan Layar"),
    SLEEP_TRANSITION("Transisi Tidur"),
}

data class PhaseInfo(
    val id: PhaseId,
    val startDay: Int,
    val endDay: Int,
    val screenStatus: String,
    val targetSummary: String,
    val bookSummary: String,
    val colorLockRule: String,
)

data class ScheduleBlock(
    val id: String,
    val timeLabel: String,
    val title: String,
    val shortRule: String,
    val detailNote: String,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int, // Exclusive; may exceed 1440 for overnight wrap handling
    val isEntertainmentBlock: Boolean = false,
    val isStudyBlock: Boolean = false,
    val isEvalBlock: Boolean = false,
    val isWindDownBlock: Boolean = false,
    val isSleepTransitionBlock: Boolean = false,
)

data class PreStartChecklist(
    val uninstallMl: Boolean = false,
    val removeShortForm: Boolean = false,
    val enablePhoneGrayscale: Boolean = false,
)

data class DayRecord(
    val dayNumber: Int,
    val dateKey: String, // YYYY-MM-DD in WIB
    val woDone: Boolean = false,
    val belajarDone: Boolean = false,
    val zeroScrollDone: Boolean = false,
    val finishedBeforeIsya: Boolean = false,
    val musicPagiUsed: Boolean = false,
    val musicMandiUsed: Boolean = false,
    val musicBelajarUsed: Boolean = false,
    val musicWindDownUsed: Boolean = false,
    val isPenaltyDay: Boolean = false,
    val windDownMinutes: Int = 0,
    val urgesResisted: Int = 0,
    val slipsCount: Int = 0,
    val note: String = "",
) {
    val completedPoints: Int
        get() = listOf(woDone, belajarDone, zeroScrollDone).count { it }

    val rating: DayRating
        get() = when {
            isPenaltyDay || slipsCount > 0 -> DayRating.RELAPSE
            completedPoints == 3 -> DayRating.CLEAN
            completedPoints in 1..2 -> DayRating.PARTIAL
            else -> DayRating.EMPTY
        }
}

data class UrgeLog(
    val id: String,
    val timestampMs: Long,
    val dayNumber: Int,
    val actionTaken: String,
    val triggerTag: String,
)

data class SlipLog(
    val id: String,
    val timestampMs: Long,
    val dayNumber: Int,
    val whatSlipped: String,
    val reflection: String,
    val triggeredPenalty: Boolean,
)

data class QuoteEntry(
    val id: String,
    val bookId: BookId,
    val reference: String,
    val sentence: String,
    val reflection: String,
    val createdAtMs: Long,
)

data class BooksState(
    val enchiridionPoint: Int = 0, // 0..53
    val meditationsBook: Int = 1, // 1..12 (Fase 3 starts at Book 2)
    val vagabondUnit: VagabondUnit = VagabondUnit.JILID,
    val vagabondProgress: Int = 0,
    val vagabondTotal: Int = 37,
)

data class ControlGateCriteria(
    val consistencyLabel: String = "14 hari beruntun Evaluasi 3 Poin >= 80%",
    val consistencyChecked: Boolean = false,
    val zeroAppsLabel: String = "0 install ML & aplikasi short-form",
    val zeroAppsChecked: Boolean = false,
    val shutdownLabel: String = "Disiplin jam mati layar 20:45 WIB",
    val shutdownChecked: Boolean = false,
) {
    val allPassed: Boolean get() = consistencyChecked && zeroAppsChecked && shutdownChecked
}

data class ActiveTimer(
    val kind: TimerKind,
    val startedAtMs: Long,
    val endAtMs: Long,
    val durationSeconds: Int,
    val isRunning: Boolean = true,
)

data class Reset90State(
    val schemaVersion: Int = 2,
    val preStartChecklist: PreStartChecklist = PreStartChecklist(),
    val days: Map<Int, DayRecord> = emptyMap(),
    val urgeLogs: List<UrgeLog> = emptyList(),
    val slipLogs: List<SlipLog> = emptyList(),
    val quotes: List<QuoteEntry> = emptyList(),
    val books: BooksState = BooksState(),
    val controlGate: ControlGateCriteria = ControlGateCriteria(),
    val penaltyUntilMs: Long = 0L,
    val previewMode: PreviewMode = PreviewMode.REAL,
    val selectedEntertainment: EntertainmentChoice = EntertainmentChoice.ANIME,
    val ambientSoundType: AmbientSoundType = AmbientSoundType.BROWN_NOISE,
    val ambientVolume: Float = 0.25f,
    val activeTimer: ActiveTimer? = null,
    val showShutdownOverlay: Boolean = false,
    val temporaryColorUntilMs: Long = 0L,
)
