package com.example.data

object MasterMapData {
    val phases: List<PhaseInfo> = listOf(
        PhaseInfo(
            id = PhaseId.FASE_1,
            startDay = 1,
            endDay = 3,
            screenStatus = "Grayscale 100% (buka warna hanya saat butuh visual)",
            targetSummary = "0 jam hiburan layar. Uninstall ML, hapus short-form, tahan sakau 72 jam.",
            bookSummary = "Enchiridion (Poin 1–6)",
            colorLockRule = "Terkunci grayscale penuh",
        ),
        PhaseInfo(
            id = PhaseId.FASE_2,
            startDay = 4,
            endDay = 14,
            screenStatus = "Grayscale 100%",
            targetSummary = "Masuk jadwal malam 19:45–21:20. Hiburan layar maks. 25 mnt.",
            bookSummary = "Enchiridion (sampai selesai)",
            colorLockRule = "Terkunci grayscale penuh",
        ),
        PhaseInfo(
            id = PhaseId.FASE_3,
            startDay = 15,
            endDay = 30,
            screenStatus = "Grayscale + Uji Coba (warna otomatis hanya 20:20–20:45 WIB)",
            targetSummary = "Otak mulai peka lagi. Opsional tambah baca pagi 10–15 mnt.",
            bookSummary = "Meditations (mulai Buku 2)",
            colorLockRule = "Warna terbuka otomatis pukul 20:20–20:45 WIB",
        ),
        PhaseInfo(
            id = PhaseId.FASE_4,
            startDay = 31,
            endDay = 90,
            screenStatus = "Normal Warna Penuh (jika 3 Syarat Kendali Lolos terverifikasi)",
            targetSummary = "Jaga konsistensi di hari libur. Jika screen time naik, aktifkan Penalti Grayscale 3 Hari.",
            bookSummary = "Vagabond — edisi fisik (pagi / akhir pekan)",
            colorLockRule = "Warna penuh jika 3 syarat terpenuhi",
        ),
    )

    val scheduleBlocks: List<ScheduleBlock> = listOf(
        ScheduleBlock(
            id = "pagi",
            timeLabel = "04:50 – 05:10",
            title = "Bangun & Persiapan",
            shortRule = "Musik Pagi maks. 10–15 mnt",
            detailNote = "Satu putaran lagu upbeat/favorit untuk mulai bergerak. Setelah selesai, matikan musik.",
            startMinuteOfDay = 290,
            endMinuteOfDay = 310,
        ),
        ScheduleBlock(
            id = "mandi",
            timeLabel = "Saat Mandi",
            title = "Mandi",
            shortRule = "Musik Mandi (taruh HP)",
            detailNote = "Putar lalu letakkan HP tanpa membuka layar. Tidak perlu ganti-ganti lagu.",
            startMinuteOfDay = -1,
            endMinuteOfDay = -1,
        ),
        ScheduleBlock(
            id = "mode_alat",
            timeLabel = "04:50 – 19:45",
            title = "Mode Alat",
            shortRule = "0 hiburan layar",
            detailNote = "HP hanya sebagai alat: belajar, WO, chat penting, timer. Di luar 4 slot musik, biarkan hening.",
            startMinuteOfDay = 290,
            endMinuteOfDay = 1185,
        ),
        ScheduleBlock(
            id = "belajar",
            timeLabel = "19:45 – 20:20",
            title = "Belajar Fokus (35 mnt)",
            shortRule = "Musik Ambient tanpa lirik",
            detailNote = "Gunakan brown noise / hujan pelan. Jika sudah kelar sebelum Isya, tandai selesai agar blok ini bebas.",
            startMinuteOfDay = 1185,
            endMinuteOfDay = 1220,
            isStudyBlock = true,
        ),
        ScheduleBlock(
            id = "hiburan",
            timeLabel = "20:20 – 20:45",
            title = "Hiburan Layar (25 mnt)",
            shortRule = "Pilih 1: anime / catur / video essay",
            detailNote = "Hitung mundur tegas 25 menit. Saat 20:45 tiba, layar mati tanpa negosiasi.",
            startMinuteOfDay = 1220,
            endMinuteOfDay = 1245,
            isEntertainmentBlock = true,
        ),
        ScheduleBlock(
            id = "evaluasi",
            timeLabel = "20:45 – 20:50",
            title = "Evaluasi 3 Poin (5 mnt)",
            shortRule = "WO • Belajar • Scroll liar 0",
            detailNote = "Jawab 3 pertanyaan inti dengan jujur tanpa menghakimi diri sendiri.",
            startMinuteOfDay = 1245,
            endMinuteOfDay = 1250,
            isEvalBlock = true,
        ),
        ScheduleBlock(
            id = "wind_down",
            timeLabel = "20:50 – 21:10",
            title = "Wind-Down Buku (20 mnt)",
            shortRule = "0 layar, lampu redup + ambient pelan",
            detailNote = "Pegang pensil, cari 1 kalimat tajam. Simpan langsung ke Tab Buku.",
            startMinuteOfDay = 1250,
            endMinuteOfDay = 1270,
            isWindDownBlock = true,
        ),
        ScheduleBlock(
            id = "transisi",
            timeLabel = "21:10 – 21:20",
            title = "Transisi Tidur (10 mnt)",
            shortRule = "Lampu & musik mati total",
            detailNote = "Mata terpejam, hening total, turunkan detak jantung sebelum tidur inti.",
            startMinuteOfDay = 1270,
            endMinuteOfDay = 1280,
            isSleepTransitionBlock = true,
        ),
        ScheduleBlock(
            id = "tidur",
            timeLabel = "21:20 – 04:50",
            title = "Tidur Inti (7 jam 30 mnt)",
            shortRule = "5 siklus penuh (5 × 90 menit)",
            detailNote = "Fondasi utama pemulihan dopamin dan kontrol impuls esok hari.",
            startMinuteOfDay = 1280,
            endMinuteOfDay = 1730, // 28:50 -> wraps to 04:50
        ),
    )

    val greenList: List<Pair<String, String>> = listOf(
        "Buku & manga fisik (termasuk Vagabond)" to "Di luar jam layar terhitung aktivitas pemulihan hijau.",
        "Skill fisik & olahraga" to "WO terstruktur, calisthenics, atau latihan gerak sadar.",
        "Menulis refleksi" to "Catat 1 kalimat tajam atau pola pemicu dengan jujur.",
        "Jalan / sepeda sore tanpa HP" to "Berikan ruang hening untuk sistem saraf.",
        "Catur rapid (1–2 game)" to "Hanya pada slot hiburan 20:20–20:45 WIB.",
        "1 episode anime berbobot" to "Tamat di slot 25 menit, tanpa autoplay episode berikut.",
        "1 film akhir pekan" to "Mulai maksimal pukul 19:30 WIB agar tidur tetap terjaga.",
        "Musik khusus di 4 slot" to "Pagi, mandi, belajar ambient, dan wind-down pelan.",
    )

    val redList: List<Pair<String, String>> = listOf(
        "Mobile Legends solo rank" to "Pemicu dopamin acak, emosi tinggi, dan lupa waktu.",
        "Scroll video pendek / Reels / Shorts" to "Memecah rentang perhatian dan merusak kepekaan otak.",
        "Skip lagu berulang-ulang" to "Mencari lonjakan mikro tanpa henti. Biarkan mengalir atau hening.",
        "Buka hiburan sebelum tugas kelar" to "Balikkan urutan: selesai dulu, baru hadiah terkendali.",
        "Multitasking layar & suara" to "Satu aktivitas pada satu waktu agar kepala tetap jernih.",
    )

    val triggerTags: List<String> = listOf("Bosan", "Rebahan", "Stres", "Malam", "Refleks")

    val physicalActions: List<String> = listOf("10 Push-up", "Jalan Sebentar", "Pegang Buku Fisik")
}
