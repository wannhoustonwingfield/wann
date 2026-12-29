package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AiUiState
import com.example.core.AmbientAudioEngine
import com.example.core.StoicAiService
import com.example.core.WibClock
import com.example.data.ActiveTimer
import com.example.data.AmbientSoundType
import com.example.data.AppTab
import com.example.data.BookId
import com.example.data.ControlGateCriteria
import com.example.data.DayRating
import com.example.data.DayRecord
import com.example.data.EntertainmentChoice
import com.example.data.MasterMapData
import com.example.data.MusicSlotId
import com.example.data.PhaseId
import com.example.data.PreStartChecklist
import com.example.data.PreviewMode
import com.example.data.QuoteEntry
import com.example.data.Reset90Repository
import com.example.data.Reset90State
import com.example.data.SlipLog
import com.example.data.TimerKind
import com.example.data.UrgeLog
import com.example.data.VagabondUnit
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class Reset90ViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = Reset90Repository(application.applicationContext)
    private val audioEngine = AmbientAudioEngine()
    private val aiService = StoicAiService()

    private val _state = MutableStateFlow(repository.load())
    val state: StateFlow<Reset90State> = _state.asStateFlow()

    private val _realNowMs = MutableStateFlow(System.currentTimeMillis())
    val realNowMs: StateFlow<Long> = _realNowMs.asStateFlow()

    private val _currentTab = MutableStateFlow(AppTab.HARI_INI)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _showEmergencyModal = MutableStateFlow(false)
    val showEmergencyModal: StateFlow<Boolean> = _showEmergencyModal.asStateFlow()

    private val _showSettingsModal = MutableStateFlow(false)
    val showSettingsModal: StateFlow<Boolean> = _showSettingsModal.asStateFlow()

    private val _showQuickQuoteModal = MutableStateFlow(false)
    val showQuickQuoteModal: StateFlow<Boolean> = _showQuickQuoteModal.asStateFlow()

    private val _isAmbientPlaying = MutableStateFlow(false)
    val isAmbientPlaying: StateFlow<Boolean> = _isAmbientPlaying.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _deepAiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val deepAiState: StateFlow<AiUiState> = _deepAiState.asStateFlow()

    private val _fastAiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val fastAiState: StateFlow<AiUiState> = _fastAiState.asStateFlow()

    private val _quoteAiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val quoteAiState: StateFlow<AiUiState> = _quoteAiState.asStateFlow()

    private var deepAiJob: Job? = null
    private var fastAiJob: Job? = null
    private var quoteAiJob: Job? = null

    init {
        // Real-time 1-second tick synchronized against System.currentTimeMillis()
        // so countdowns remain accurate across screen locks and background switches.
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _realNowMs.value = now
                checkActiveTimerExpiration(now)
                delay(500L)
            }
        }
    }

    private fun updateAndSave(transform: (Reset90State) -> Reset90State) {
        _state.update { current ->
            val updated = transform(current)
            repository.save(updated)
            updated
        }
    }

    private fun checkActiveTimerExpiration(nowMs: Long) {
        val active = _state.value.activeTimer ?: return
        if (!active.isRunning) return
        if (nowMs >= active.endAtMs) {
            when (active.kind) {
                TimerKind.ENTERTAINMENT -> {
                    audioEngine.playMutedChime(viewModelScope)
                    updateAndSave {
                        it.copy(
                            activeTimer = null,
                            showShutdownOverlay = true,
                        )
                    }
                }
                TimerKind.MUSIC_WIND_DOWN -> {
                    stopAmbient()
                    audioEngine.playMutedChime(viewModelScope)
                    val realDay = WibClock.dayNumberFor(nowMs).coerceIn(1, 90)
                    updateAndSave { s ->
                        if (s.previewMode != PreviewMode.REAL) {
                            s.copy(activeTimer = null)
                        } else {
                            val existing = dayRecordFor(s, realDay)
                            s.copy(
                                activeTimer = null,
                                days = s.days + (realDay to existing.copy(
                                    musicWindDownUsed = true,
                                    windDownMinutes = existing.windDownMinutes + 20,
                                )),
                            )
                        }
                    }
                    showNotice("Ambient Wind-Down selesai — bersiap tidur 21:10.")
                }
                TimerKind.STUDY_FOCUS -> {
                    stopAmbient()
                    audioEngine.playMutedChime(viewModelScope)
                    updateAndSave { it.copy(activeTimer = null) }
                    showNotice("Blok Belajar Fokus 35 menit selesai.")
                }
                TimerKind.MUSIC_PAGI -> {
                    audioEngine.playMutedChime(viewModelScope)
                    updateAndSave { it.copy(activeTimer = null) }
                    showNotice("Slot Musik Pagi selesai — kembali ke hening.")
                }
                TimerKind.SLEEP_TRANSITION -> {
                    stopAmbient()
                    updateAndSave { it.copy(activeTimer = null) }
                    showNotice("Transisi 10 menit selesai. Waktunya tidur inti.")
                }
            }
        }
    }

    fun dayRecordFor(s: Reset90State, dayNumber: Int): DayRecord {
        return s.days[dayNumber] ?: DayRecord(
            dayNumber = dayNumber,
            dateKey = WibClock.dateKeyForDayNumber(dayNumber),
        )
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun openEmergencyModal() {
        _fastAiState.value = AiUiState.Idle
        _showEmergencyModal.value = true
    }

    fun closeEmergencyModal() {
        _showEmergencyModal.value = false
    }

    fun openSettingsModal() {
        _showSettingsModal.value = true
    }

    fun closeSettingsModal() {
        _showSettingsModal.value = false
    }

    fun openQuickQuoteModal() {
        _quoteAiState.value = AiUiState.Idle
        _showQuickQuoteModal.value = true
    }

    fun closeQuickQuoteModal() {
        _showQuickQuoteModal.value = false
    }

    fun dismissShutdownOverlay() {
        updateAndSave { it.copy(showShutdownOverlay = false) }
    }

    fun clearNotice() {
        _toastMessage.value = null
    }

    private fun showNotice(message: String) {
        _toastMessage.value = message
    }

    // --- Grayscale Temporary Toggle ---
    fun toggleTemporaryColor() {
        val now = System.currentTimeMillis()
        updateAndSave { s ->
            if (now < s.temporaryColorUntilMs) {
                s.copy(temporaryColorUntilMs = 0L)
            } else {
                // Allow temporary visual color check for 5 minutes
                s.copy(temporaryColorUntilMs = now + 5L * 60_000L)
            }
        }
        val active = System.currentTimeMillis() < _state.value.temporaryColorUntilMs
        showNotice(
            if (active) "Warna dibuka sementara (5 menit)." else "Grayscale aktif kembali.",
        )
    }

    // --- Preview Mode (does NOT alter saved log) ---
    fun setPreviewMode(mode: PreviewMode) {
        updateAndSave { it.copy(previewMode = mode) }
        showNotice(
            if (mode == PreviewMode.REAL) "Kembali ke waktu nyata WIB."
            else "Pratinjau: ${mode.label} (data asli tetap aman).",
        )
    }

    private fun canMutateRealLog(): Boolean {
        if (_state.value.previewMode != PreviewMode.REAL) {
            showNotice("Sedang dalam Mode Uji — kembalikan ke Waktu Nyata untuk menyimpan perubahan.")
            return false
        }
        return true
    }

    // --- Pre-Start Checklist ---
    fun togglePreStartItem(index: Int) {
        updateAndSave { s ->
            val p = s.preStartChecklist
            val updated = when (index) {
                0 -> p.copy(uninstallMl = !p.uninstallMl)
                1 -> p.copy(removeShortForm = !p.removeShortForm)
                else -> p.copy(enablePhoneGrayscale = !p.enablePhoneGrayscale)
            }
            s.copy(preStartChecklist = updated)
        }
    }

    // --- Daily Evaluation & Music Slots ---
    fun toggleEvaluation(field: String) {
        if (!canMutateRealLog()) return
        val day = WibClock.dayNumberFor(System.currentTimeMillis()).coerceIn(1, 90)
        updateAndSave { s ->
            val rec = dayRecordFor(s, day)
            val updated = when (field) {
                "wo" -> rec.copy(woDone = !rec.woDone)
                "belajar" -> rec.copy(belajarDone = !rec.belajarDone)
                "scroll" -> rec.copy(zeroScrollDone = !rec.zeroScrollDone)
                "isya" -> rec.copy(
                    finishedBeforeIsya = !rec.finishedBeforeIsya,
                    belajarDone = if (!rec.finishedBeforeIsya) true else rec.belajarDone,
                )
                else -> rec
            }
            s.copy(days = s.days + (day to updated))
        }
    }

    fun toggleMusicSlot(slot: MusicSlotId) {
        if (!canMutateRealLog()) return
        val day = WibClock.dayNumberFor(System.currentTimeMillis()).coerceIn(1, 90)
        updateAndSave { s ->
            val rec = dayRecordFor(s, day)
            val updated = when (slot) {
                MusicSlotId.PAGI -> rec.copy(musicPagiUsed = !rec.musicPagiUsed)
                MusicSlotId.MANDI -> rec.copy(musicMandiUsed = !rec.musicMandiUsed)
                MusicSlotId.BELAJAR -> rec.copy(musicBelajarUsed = !rec.musicBelajarUsed)
                MusicSlotId.WIND_DOWN -> rec.copy(musicWindDownUsed = !rec.musicWindDownUsed)
            }
            s.copy(days = s.days + (day to updated))
        }
    }

    // --- Focus & Schedule Timers (Date.now()-based) ---
    fun startTimer(kind: TimerKind, minutes: Int) {
        val now = System.currentTimeMillis()
        val effectiveNow = WibClock.effectiveNowMs(now, _state.value.previewMode)
        if (kind == TimerKind.ENTERTAINMENT && WibClock.activePhaseFor(effectiveNow) == PhaseId.FASE_1) {
            showNotice("Terkunci: Hard Reset 72 Jam s.d. 1 Jan 17:00 WIB.")
            return
        }
        val durationSec = minutes * 60
        updateAndSave {
            it.copy(
                activeTimer = ActiveTimer(
                    kind = kind,
                    startedAtMs = now,
                    endAtMs = now + durationSec * 1000L,
                    durationSeconds = durationSec,
                    isRunning = true,
                ),
            )
        }
        if (kind == TimerKind.MUSIC_WIND_DOWN) {
            setAmbientVolume(0.14f)
            startAmbient()
        }
    }

    fun stopActiveTimer() {
        val kind = _state.value.activeTimer?.kind
        if (kind == TimerKind.MUSIC_WIND_DOWN || kind == TimerKind.STUDY_FOCUS) {
            stopAmbient()
        }
        updateAndSave { it.copy(activeTimer = null) }
    }

    fun selectEntertainment(choice: EntertainmentChoice) {
        updateAndSave { it.copy(selectedEntertainment = choice) }
    }

    // --- Offline Ambient Audio Engine ---
    fun toggleAmbient() {
        if (_isAmbientPlaying.value) {
            stopAmbient()
        } else {
            startAmbient()
        }
    }

    fun startAmbient() {
        val s = _state.value
        audioEngine.start(viewModelScope, s.ambientSoundType, s.ambientVolume)
        _isAmbientPlaying.value = true
    }

    fun stopAmbient() {
        audioEngine.stop()
        _isAmbientPlaying.value = false
    }

    fun setAmbientVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        audioEngine.setVolume(clamped)
        updateAndSave { it.copy(ambientVolume = clamped) }
    }

    fun setAmbientSoundType(type: AmbientSoundType) {
        audioEngine.setSoundType(type)
        updateAndSave { it.copy(ambientSoundType = type) }
    }

    // --- Emergency Urge Protocol ---
    fun completeUrgeProtocol(actionTaken: String, triggerTag: String) {
        val now = System.currentTimeMillis()
        val realDay = WibClock.dayNumberFor(now).coerceIn(1, 90)
        if (_state.value.previewMode == PreviewMode.REAL) {
            val log = UrgeLog(
                id = UUID.randomUUID().toString(),
                timestampMs = now,
                dayNumber = realDay,
                actionTaken = actionTaken,
                triggerTag = triggerTag,
            )
            updateAndSave { s ->
                val rec = dayRecordFor(s, realDay)
                s.copy(
                    urgeLogs = listOf(log) + s.urgeLogs,
                    days = s.days + (realDay to rec.copy(urgesResisted = rec.urgesResisted + 1)),
                )
            }
            showNotice("+1 Dorongan Berhasil Ditahan.")
        } else {
            showNotice("Simulasi protokol selesai (Mode Uji).")
        }
        _showEmergencyModal.value = false
    }

    // --- Slip Log & 3-Day Grayscale Penalty ---
    fun logSlip(whatSlipped: String, reflection: String, triggerPenalty: Boolean) {
        if (!canMutateRealLog()) return
        val now = System.currentTimeMillis()
        val realDay = WibClock.dayNumberFor(now).coerceIn(1, 90)
        val slip = SlipLog(
            id = UUID.randomUUID().toString(),
            timestampMs = now,
            dayNumber = realDay,
            whatSlipped = whatSlipped.trim().ifBlank { "Pelanggaran tidak dirinci" },
            reflection = reflection.trim(),
            triggeredPenalty = triggerPenalty,
        )
        val penaltyEnd = if (triggerPenalty) now + 72L * 3600L * 1000L else _state.value.penaltyUntilMs
        updateAndSave { s ->
            val rec = dayRecordFor(s, realDay)
            s.copy(
                slipLogs = listOf(slip) + s.slipLogs,
                penaltyUntilMs = penaltyEnd,
                days = s.days + (realDay to rec.copy(
                    slipsCount = rec.slipsCount + 1,
                    isPenaltyDay = rec.isPenaltyDay || triggerPenalty,
                )),
            )
        }
        showNotice(
            if (triggerPenalty) "Slip tercatat. Penalti grayscale 72 jam aktif."
            else "Slip tercatat dengan jujur. Kembali ke blok berikutnya.",
        )
    }

    fun activateThreeDayPenalty() {
        val now = System.currentTimeMillis()
        val realDay = WibClock.dayNumberFor(now).coerceIn(1, 90)
        val end = now + 72L * 3600L * 1000L
        updateAndSave { s ->
            val updatedDays = if (s.previewMode == PreviewMode.REAL) {
                val rec = dayRecordFor(s, realDay)
                s.days + (realDay to rec.copy(isPenaltyDay = true))
            } else {
                s.days
            }
            s.copy(
                penaltyUntilMs = end,
                temporaryColorUntilMs = 0L,
                days = updatedDays,
            )
        }
        showNotice("Penalti Grayscale 3 Hari (72 jam) diaktifkan.")
    }

    fun clearPenaltyEarly() {
        updateAndSave { it.copy(penaltyUntilMs = 0L) }
        showNotice("Penalti grayscale dihentikan.")
    }

    // --- Fase 4 Control Gate ---
    fun toggleControlGate(index: Int) {
        updateAndSave { s ->
            val g = s.controlGate
            val updated = when (index) {
                0 -> g.copy(consistencyChecked = !g.consistencyChecked)
                1 -> g.copy(zeroAppsChecked = !g.zeroAppsChecked)
                else -> g.copy(shutdownChecked = !g.shutdownChecked)
            }
            s.copy(controlGate = updated)
        }
    }

    fun updateControlGateLabel(index: Int, label: String) {
        if (label.isBlank()) return
        updateAndSave { s ->
            val g = s.controlGate
            val updated = when (index) {
                0 -> g.copy(consistencyLabel = label.trim())
                1 -> g.copy(zeroAppsLabel = label.trim())
                else -> g.copy(shutdownLabel = label.trim())
            }
            s.copy(controlGate = updated)
        }
    }

    // --- Books & Quote Vault ---
    fun updateEnchiridionPoint(point: Int) {
        updateAndSave { s ->
            s.copy(books = s.books.copy(enchiridionPoint = point.coerceIn(0, 53)))
        }
    }

    fun updateMeditationsBook(book: Int) {
        updateAndSave { s ->
            s.copy(books = s.books.copy(meditationsBook = book.coerceIn(1, 12)))
        }
    }

    fun updateVagabondUnit(unit: VagabondUnit) {
        updateAndSave { s ->
            s.copy(
                books = s.books.copy(
                    vagabondUnit = unit,
                    vagabondTotal = unit.defaultTotal,
                    vagabondProgress = s.books.vagabondProgress.coerceAtMost(unit.defaultTotal),
                ),
            )
        }
    }

    fun updateVagabondProgress(progress: Int) {
        updateAndSave { s ->
            s.copy(
                books = s.books.copy(
                    vagabondProgress = progress.coerceIn(0, s.books.vagabondTotal),
                ),
            )
        }
    }

    fun updateVagabondTotal(total: Int) {
        val safeTotal = total.coerceIn(1, 999)
        updateAndSave { s ->
            s.copy(
                books = s.books.copy(
                    vagabondTotal = safeTotal,
                    vagabondProgress = s.books.vagabondProgress.coerceAtMost(safeTotal),
                ),
            )
        }
    }

    fun saveQuote(bookId: BookId, reference: String, sentence: String, reflection: String) {
        if (sentence.isBlank()) return
        val entry = QuoteEntry(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            reference = reference.trim().ifBlank { "-" },
            sentence = sentence.trim(),
            reflection = reflection.trim(),
            createdAtMs = System.currentTimeMillis(),
        )
        updateAndSave { s ->
            s.copy(quotes = listOf(entry) + s.quotes)
        }
        showNotice("1 kalimat tajam disimpan ke Tab Buku.")
    }

    fun deleteQuote(id: String) {
        updateAndSave { s ->
            s.copy(quotes = s.quotes.filterNot { it.id == id })
        }
    }

    // --- Backup JSON Export / Import / Reset ---
    fun exportJsonBackup(): String = repository.exportJson(_state.value)

    fun importJsonBackup(rawJson: String): Boolean {
        val result = repository.importJson(rawJson)
        return result.fold(
            onSuccess = { imported ->
                repository.save(imported)
                _state.value = imported
                showNotice("Cadangan JSON berhasil dipulihkan.")
                true
            },
            onFailure = { err ->
                showNotice("Gagal impor JSON: ${err.localizedMessage ?: "format tidak sesuai"}")
                false
            },
        )
    }

    fun resetAllData() {
        stopAmbient()
        val fresh = repository.resetAll()
        _state.value = fresh
        _deepAiState.value = AiUiState.Idle
        _fastAiState.value = AiUiState.Idle
        _quoteAiState.value = AiUiState.Idle
        showNotice("Semua data lokal direset.")
    }

    // --- Gemini AI Logic Intelligence ---
    fun runDeepPatternAnalysis(userQuestion: String) {
        deepAiJob?.cancel()
        val s = _state.value
        val effNow = WibClock.effectiveNowMs(_realNowMs.value, s.previewMode)
        val dayNum = WibClock.dayNumberFor(effNow).coerceAtLeast(1)
        val phase = WibClock.activePhaseFor(effNow)
        val cleanDays = s.days.values.count { it.rating == DayRating.CLEAN }
        val partialDays = s.days.values.count { it.rating == DayRating.PARTIAL }
        val relapseDays = s.days.values.count { it.rating == DayRating.RELAPSE }
        val totalUrges = s.urgeLogs.size
        val topTriggers = s.urgeLogs
            .map { it.triggerTag }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .joinToString(", ") { "${it.key} (${it.value}x)" }
            .ifBlank { "belum ada data pemicu" }
        val recentSlips = s.slipLogs.take(3)
            .joinToString(" | ") { "Hari ${it.dayNumber}: ${it.whatSlipped}" }
            .ifBlank { "0 pelanggaran tercatat" }

        val questionText = userQuestion.trim().ifBlank {
            "Analisis pola disiplin dan risiko terbesar saya saat ini, lalu beri 2 penyesuaian nyata untuk fase aktif."
        }

        val prompt = """
            Konteks pengguna RESET 90:
            - Hari aktif: Hari $dayNum / 90
            - Fase: ${phase.title} (${phase.dateRangeLabel})
            - Hari Bersih (3/3): $cleanDays | Sebagian: $partialDays | Bocor/Penalti: $relapseDays
            - Dorongan Berhasil Ditahan: $totalUrges
            - Pemicu dominan: $topTriggers
            - Pelanggaran terakhir: $recentSlips
            - Progres buku: Enchiridion ${s.books.enchiridionPoint}/53, Meditations Buku ${s.books.meditationsBook}/12, Vagabond ${s.books.vagabondProgress}/${s.books.vagabondTotal} ${s.books.vagabondUnit.label}

            Pertanyaan / kebutuhan refleksi pengguna:
            $questionText

            Jawab dalam 3 bagian ringkas:
            1. Diagnosa Pola (objektif, tanpa menghakimi)
            2. Akar Masalah Stoik (apa yang di dalam vs di luar kendali)
            3. 2 Langkah Konkret Hari Ini
        """.trimIndent()

        deepAiJob = viewModelScope.launch {
            aiService.streamDeepAnalysis(prompt).collect { uiState ->
                _deepAiState.value = uiState
            }
        }
    }

    fun requestFastGrounding(triggerTag: String, isSlip: Boolean = false, contextText: String = "") {
        fastAiJob?.cancel()
        val phase = WibClock.activePhaseFor(WibClock.effectiveNowMs(_realNowMs.value, _state.value.previewMode))
        val prompt = if (isSlip) {
            "Pengguna baru mencatat pelanggaran pada ${phase.title}: '$contextText'. Beri 2 kalimat Stoik tenang tanpa menghakimi agar ia tidak jatuh ke efek 'sekalian hancur' dan kembali ke blok jadwal berikutnya."
        } else {
            "Pengguna sedang merasakan dorongan kuat (pemicu: $triggerTag) pada ${phase.title}. Beri 2 kalimat tegas dan tenang dalam Bahasa Indonesia untuk memutus dorongan detik ini."
        }
        fastAiJob = viewModelScope.launch {
            aiService.streamFastGrounding(prompt).collect { uiState ->
                _fastAiState.value = uiState
            }
        }
    }

    fun requestQuoteReflection(bookTitle: String, sentence: String) {
        if (sentence.isBlank()) return
        quoteAiJob?.cancel()
        val phase = WibClock.activePhaseFor(WibClock.effectiveNowMs(_realNowMs.value, _state.value.previewMode))
        val prompt = """
            Pengguna menyimpan kalimat tajam dari buku $bookTitle:
            "$sentence"
            Konteks ia sedang berada di ${phase.title} dalam program reset dopamin 90 hari.
            Tulis refleksi Stoik singkat (2–3 kalimat padat) yang langsung mengaitkan kalimat ini dengan kebiasaan layar, hening, atau kendali diri hari ini.
        """.trimIndent()
        quoteAiJob = viewModelScope.launch {
            aiService.streamQuoteReflection(prompt).collect { uiState ->
                _quoteAiState.value = uiState
            }
        }
    }

    fun resetQuoteAiState() {
        quoteAiJob?.cancel()
        _quoteAiState.value = AiUiState.Idle
    }

    fun resetDeepAiState() {
        deepAiJob?.cancel()
        _deepAiState.value = AiUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stop()
    }
}
