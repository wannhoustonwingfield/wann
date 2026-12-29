package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Reset90Repository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): Reset90State {
        val raw = prefs.getString(STORAGE_KEY, null) ?: return Reset90State()
        return runCatching { decodeState(raw) }.getOrElse { Reset90State() }
    }

    fun save(state: Reset90State) {
        val json = encodeState(state)
        prefs.edit().putString(STORAGE_KEY, json).apply()
    }

    fun exportJson(state: Reset90State): String = encodeState(state, pretty = true)

    fun importJson(jsonString: String): Result<Reset90State> = runCatching {
        val trimmed = jsonString.trim()
        require(trimmed.startsWith("{")) { "Format JSON tidak valid." }
        decodeState(trimmed)
    }

    fun resetAll(): Reset90State {
        prefs.edit().remove(STORAGE_KEY).apply()
        return Reset90State()
    }

    private fun encodeState(state: Reset90State, pretty: Boolean = false): String {
        val root = JSONObject().apply {
            put("schemaVersion", 2)
            put("penaltyUntilMs", state.penaltyUntilMs)
            put("previewMode", state.previewMode.name)
            put("selectedEntertainment", state.selectedEntertainment.name)
            put("ambientSoundType", state.ambientSoundType.name)
            put("ambientVolume", state.ambientVolume.toDouble())
            put("showShutdownOverlay", state.showShutdownOverlay)
            put("temporaryColorUntilMs", state.temporaryColorUntilMs)

            put(
                "preStartChecklist",
                JSONObject().apply {
                    put("uninstallMl", state.preStartChecklist.uninstallMl)
                    put("removeShortForm", state.preStartChecklist.removeShortForm)
                    put("enablePhoneGrayscale", state.preStartChecklist.enablePhoneGrayscale)
                },
            )

            put(
                "books",
                JSONObject().apply {
                    put("enchiridionPoint", state.books.enchiridionPoint)
                    put("meditationsBook", state.books.meditationsBook)
                    put("vagabondUnit", state.books.vagabondUnit.name)
                    put("vagabondProgress", state.books.vagabondProgress)
                    put("vagabondTotal", state.books.vagabondTotal)
                },
            )

            put(
                "controlGate",
                JSONObject().apply {
                    put("consistencyLabel", state.controlGate.consistencyLabel)
                    put("consistencyChecked", state.controlGate.consistencyChecked)
                    put("zeroAppsLabel", state.controlGate.zeroAppsLabel)
                    put("zeroAppsChecked", state.controlGate.zeroAppsChecked)
                    put("shutdownLabel", state.controlGate.shutdownLabel)
                    put("shutdownChecked", state.controlGate.shutdownChecked)
                },
            )

            state.activeTimer?.let { timer ->
                put(
                    "activeTimer",
                    JSONObject().apply {
                        put("kind", timer.kind.name)
                        put("startedAtMs", timer.startedAtMs)
                        put("endAtMs", timer.endAtMs)
                        put("durationSeconds", timer.durationSeconds)
                        put("isRunning", timer.isRunning)
                    },
                )
            }

            val daysObj = JSONObject()
            state.days.forEach { (dayNum, rec) ->
                daysObj.put(
                    dayNum.toString(),
                    JSONObject().apply {
                        put("dayNumber", rec.dayNumber)
                        put("dateKey", rec.dateKey)
                        put("woDone", rec.woDone)
                        put("belajarDone", rec.belajarDone)
                        put("zeroScrollDone", rec.zeroScrollDone)
                        put("finishedBeforeIsya", rec.finishedBeforeIsya)
                        put("musicPagiUsed", rec.musicPagiUsed)
                        put("musicMandiUsed", rec.musicMandiUsed)
                        put("musicBelajarUsed", rec.musicBelajarUsed)
                        put("musicWindDownUsed", rec.musicWindDownUsed)
                        put("isPenaltyDay", rec.isPenaltyDay)
                        put("windDownMinutes", rec.windDownMinutes)
                        put("urgesResisted", rec.urgesResisted)
                        put("slipsCount", rec.slipsCount)
                        put("note", rec.note)
                    },
                )
            }
            put("days", daysObj)

            val urgesArr = JSONArray()
            state.urgeLogs.forEach { u ->
                urgesArr.put(
                    JSONObject().apply {
                        put("id", u.id)
                        put("timestampMs", u.timestampMs)
                        put("dayNumber", u.dayNumber)
                        put("actionTaken", u.actionTaken)
                        put("triggerTag", u.triggerTag)
                    },
                )
            }
            put("urgeLogs", urgesArr)

            val slipsArr = JSONArray()
            state.slipLogs.forEach { s ->
                slipsArr.put(
                    JSONObject().apply {
                        put("id", s.id)
                        put("timestampMs", s.timestampMs)
                        put("dayNumber", s.dayNumber)
                        put("whatSlipped", s.whatSlipped)
                        put("reflection", s.reflection)
                        put("triggeredPenalty", s.triggeredPenalty)
                    },
                )
            }
            put("slipLogs", slipsArr)

            val quotesArr = JSONArray()
            state.quotes.forEach { q ->
                quotesArr.put(
                    JSONObject().apply {
                        put("id", q.id)
                        put("bookId", q.bookId.name)
                        put("reference", q.reference)
                        put("sentence", q.sentence)
                        put("reflection", q.reflection)
                        put("createdAtMs", q.createdAtMs)
                    },
                )
            }
            put("quotes", quotesArr)
        }
        return if (pretty) root.toString(2) else root.toString()
    }

    private fun decodeState(raw: String): Reset90State {
        val root = JSONObject(raw)

        val preObj = root.optJSONObject("preStartChecklist")
        val preStart = PreStartChecklist(
            uninstallMl = preObj?.optBoolean("uninstallMl", false) ?: false,
            removeShortForm = preObj?.optBoolean("removeShortForm", false) ?: false,
            enablePhoneGrayscale = preObj?.optBoolean("enablePhoneGrayscale", false) ?: false,
        )

        val booksObj = root.optJSONObject("books")
        val books = BooksState(
            enchiridionPoint = booksObj?.optInt("enchiridionPoint", 0)?.coerceIn(0, 53) ?: 0,
            meditationsBook = booksObj?.optInt("meditationsBook", 1)?.coerceIn(1, 12) ?: 1,
            vagabondUnit = enumOrDefault(booksObj?.optString("vagabondUnit"), VagabondUnit.JILID),
            vagabondProgress = booksObj?.optInt("vagabondProgress", 0)?.coerceAtLeast(0) ?: 0,
            vagabondTotal = booksObj?.optInt("vagabondTotal", 37)?.coerceAtLeast(1) ?: 37,
        )

        val gateObj = root.optJSONObject("controlGate")
        val gate = ControlGateCriteria(
            consistencyLabel = gateObj?.optString("consistencyLabel")?.ifBlank { null }
                ?: "14 hari beruntun Evaluasi 3 Poin >= 80%",
            consistencyChecked = gateObj?.optBoolean("consistencyChecked", false) ?: false,
            zeroAppsLabel = gateObj?.optString("zeroAppsLabel")?.ifBlank { null }
                ?: "0 install ML & aplikasi short-form",
            zeroAppsChecked = gateObj?.optBoolean("zeroAppsChecked", false) ?: false,
            shutdownLabel = gateObj?.optString("shutdownLabel")?.ifBlank { null }
                ?: "Disiplin jam mati layar 20:45 WIB",
            shutdownChecked = gateObj?.optBoolean("shutdownChecked", false) ?: false,
        )

        val timerObj = root.optJSONObject("activeTimer")
        val activeTimer = timerObj?.let {
            ActiveTimer(
                kind = enumOrDefault(it.optString("kind"), TimerKind.STUDY_FOCUS),
                startedAtMs = it.optLong("startedAtMs", 0L),
                endAtMs = it.optLong("endAtMs", 0L),
                durationSeconds = it.optInt("durationSeconds", 0),
                isRunning = it.optBoolean("isRunning", false),
            )
        }

        val daysMap = mutableMapOf<Int, DayRecord>()
        val daysObj = root.optJSONObject("days")
        if (daysObj != null) {
            val keys = daysObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val dayNum = key.toIntOrNull() ?: continue
                val d = daysObj.optJSONObject(key) ?: continue
                daysMap[dayNum] = DayRecord(
                    dayNumber = dayNum,
                    dateKey = d.optString("dateKey", ""),
                    woDone = d.optBoolean("woDone", false),
                    belajarDone = d.optBoolean("belajarDone", false),
                    zeroScrollDone = d.optBoolean("zeroScrollDone", false),
                    finishedBeforeIsya = d.optBoolean("finishedBeforeIsya", false),
                    musicPagiUsed = d.optBoolean("musicPagiUsed", false),
                    musicMandiUsed = d.optBoolean("musicMandiUsed", false),
                    musicBelajarUsed = d.optBoolean("musicBelajarUsed", false),
                    musicWindDownUsed = d.optBoolean("musicWindDownUsed", false),
                    isPenaltyDay = d.optBoolean("isPenaltyDay", false),
                    windDownMinutes = d.optInt("windDownMinutes", 0),
                    urgesResisted = d.optInt("urgesResisted", 0),
                    slipsCount = d.optInt("slipsCount", 0),
                    note = d.optString("note", ""),
                )
            }
        }

        val urgeLogs = mutableListOf<UrgeLog>()
        val urgesArr = root.optJSONArray("urgeLogs")
        if (urgesArr != null) {
            for (i in 0 until urgesArr.length()) {
                val u = urgesArr.optJSONObject(i) ?: continue
                urgeLogs.add(
                    UrgeLog(
                        id = u.optString("id"),
                        timestampMs = u.optLong("timestampMs", 0L),
                        dayNumber = u.optInt("dayNumber", 1),
                        actionTaken = u.optString("actionTaken"),
                        triggerTag = u.optString("triggerTag"),
                    ),
                )
            }
        }

        val slipLogs = mutableListOf<SlipLog>()
        val slipsArr = root.optJSONArray("slipLogs")
        if (slipsArr != null) {
            for (i in 0 until slipsArr.length()) {
                val s = slipsArr.optJSONObject(i) ?: continue
                slipLogs.add(
                    SlipLog(
                        id = s.optString("id"),
                        timestampMs = s.optLong("timestampMs", 0L),
                        dayNumber = s.optInt("dayNumber", 1),
                        whatSlipped = s.optString("whatSlipped"),
                        reflection = s.optString("reflection"),
                        triggeredPenalty = s.optBoolean("triggeredPenalty", false),
                    ),
                )
            }
        }

        val quotes = mutableListOf<QuoteEntry>()
        val quotesArr = root.optJSONArray("quotes")
        if (quotesArr != null) {
            for (i in 0 until quotesArr.length()) {
                val q = quotesArr.optJSONObject(i) ?: continue
                quotes.add(
                    QuoteEntry(
                        id = q.optString("id"),
                        bookId = enumOrDefault(q.optString("bookId"), BookId.ENCHIRIDION),
                        reference = q.optString("reference"),
                        sentence = q.optString("sentence"),
                        reflection = q.optString("reflection"),
                        createdAtMs = q.optLong("createdAtMs", 0L),
                    ),
                )
            }
        }

        return Reset90State(
            schemaVersion = root.optInt("schemaVersion", 2),
            preStartChecklist = preStart,
            days = daysMap,
            urgeLogs = urgeLogs,
            slipLogs = slipLogs,
            quotes = quotes,
            books = books,
            controlGate = gate,
            penaltyUntilMs = root.optLong("penaltyUntilMs", 0L),
            previewMode = enumOrDefault(root.optString("previewMode"), PreviewMode.REAL),
            selectedEntertainment = enumOrDefault(root.optString("selectedEntertainment"), EntertainmentChoice.ANIME),
            ambientSoundType = enumOrDefault(root.optString("ambientSoundType"), AmbientSoundType.BROWN_NOISE),
            ambientVolume = root.optDouble("ambientVolume", 0.25).toFloat().coerceIn(0f, 1f),
            activeTimer = activeTimer,
            showShutdownOverlay = root.optBoolean("showShutdownOverlay", false),
            temporaryColorUntilMs = root.optLong("temporaryColorUntilMs", 0L),
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
        if (name.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
    }

    companion object {
        private const val PREFS_NAME = "reset90_prefs"
        const val STORAGE_KEY = "reset90_state_v2"
    }
}
