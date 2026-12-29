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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.WibClock
import com.example.data.BookId
import com.example.data.Reset90State
import com.example.data.VagabondUnit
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
import com.example.ui.theme.SerifFont
import com.example.ui.theme.StoicSage

@Composable
fun BukuScreen(
    state: Reset90State,
    onEnchiridionChange: (Int) -> Unit,
    onMeditationsChange: (Int) -> Unit,
    onVagabondUnitChange: (VagabondUnit) -> Unit,
    onVagabondProgressChange: (Int) -> Unit,
    onVagabondTotalChange: (Int) -> Unit,
    onOpenAddQuote: () -> Unit,
    onDeleteQuote: (String) -> Unit,
) {
    var parkedExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var filterBook by remember { mutableStateOf<BookId?>(null) }
    var totalInputText by remember(state.books.vagabondTotal) {
        mutableStateOf(state.books.vagabondTotal.toString())
    }

    val filteredQuotes = remember(state.quotes, searchQuery, filterBook) {
        state.quotes.filter { entry ->
            val matchBook = filterBook == null || entry.bookId == filterBook
            val q = searchQuery.trim().lowercase()
            val matchText = q.isEmpty() ||
                entry.sentence.lowercase().contains(q) ||
                entry.reflection.lowercase().contains(q) ||
                entry.reference.lowercase().contains(q)
            matchBook && matchText
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                SectionLabel(text = "Urutan Baca Berjenjang")
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Buku & 1 Kalimat Tajam",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
            }
        }

        // 1. Enchiridion
        item {
            val pt = state.books.enchiridionPoint
            BookProgressCard(
                orderLabel = "01",
                title = BookId.ENCHIRIDION.title,
                subtitle = BookId.ENCHIRIDION.author,
                phaseNote = BookId.ENCHIRIDION.phaseLabel,
                progressFraction = pt / 53f,
                progressLabel = "Poin $pt / 53",
                onDecrement = { onEnchiridionChange(pt - 1) },
                onIncrement = { onEnchiridionChange(pt + 1) },
                extraNote = "Fase 1 target minimal Poin 1–6. Baca perlahan dengan pensil.",
            )
        }

        // 2. Meditations
        item {
            val bk = state.books.meditationsBook
            BookProgressCard(
                orderLabel = "02",
                title = BookId.MEDITATIONS.title,
                subtitle = BookId.MEDITATIONS.author,
                phaseNote = BookId.MEDITATIONS.phaseLabel,
                progressFraction = bk / 12f,
                progressLabel = "Buku $bk / 12",
                onDecrement = { onMeditationsChange(bk - 1) },
                onIncrement = { onMeditationsChange(bk + 1) },
                extraNote = "Mulai dari Buku 2 pada Fase 3 Kalibrasi.",
            )
        }

        // 3. Vagabond (flexible unit & editable total target)
        item {
            val prog = state.books.vagabondProgress
            val total = state.books.vagabondTotal.coerceAtLeast(1)
            ObsidianCard(borderColor = ObsidianBorderStrong) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "03 • ${BookId.VAGABOND.phaseLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFont),
                        color = InkMuted,
                    )
                    StatusBadge(text = "FISIK = HIJAU", textColor = StoicSage)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = BookId.VAGABOND.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                )
                Text(
                    text = "${BookId.VAGABOND.author} • Pagi / Akhir Pekan",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                Spacer(Modifier.height(10.dp))

                // Unit selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    VagabondUnit.entries.forEach { unit ->
                        val selected = state.books.vagabondUnit == unit
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) ObsidianSurfaceHigh else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selected) InkPrimary else ObsidianBorder,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { onVagabondUnitChange(unit) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unit.label.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) InkPrimary else InkMuted,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { (prog.toFloat() / total).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = InkPrimary,
                    trackColor = ObsidianBorder,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "$prog / $total ${state.books.vagabondUnit.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFont),
                        color = InkPrimary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onVagabondProgressChange(prog - 1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi", tint = InkPrimary)
                        }
                        IconButton(onClick = { onVagabondProgressChange(prog + 1) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah", tint = InkPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Target total:",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                    OutlinedTextField(
                        value = totalInputText,
                        onValueChange = { txt ->
                            val digits = txt.filter { it.isDigit() }.take(3)
                            totalInputText = digits
                            digits.toIntOrNull()?.let { onVagabondTotalChange(it) }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(88.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFont,
                            color = InkPrimary,
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = InkPrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedContainerColor = ObsidianBackground,
                            unfocusedContainerColor = ObsidianBackground,
                        ),
                    )
                    Text(
                        text = state.books.vagabondUnit.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Catatan: membaca manga fisik di luar jam layar terhitung Aktivitas Hijau.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }

        // Collapsed Parking Shelf (zero nagging progress bars)
        item {
            ObsidianCard(
                containerColor = ObsidianBackground,
                borderColor = ObsidianBorder,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { parkedExpanded = !parkedExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SectionLabel(text = "Rak Parkir (Nanti Kalau Sudah Siap)")
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Notes from Underground",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                        )
                    }
                    Icon(
                        imageVector = if (parkedExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (parkedExpanded) "Tutup" else "Buka",
                        tint = InkMuted,
                    )
                }
                AnimatedVisibility(visible = parkedExpanded) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Status: Ditunda (setelah 90 hari / kapan pun siap). Tidak ada target waktu atau beban progres.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }
            }
        }

        // Arsip 1 Kalimat / Panel Tajam
        item {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    SectionLabel(text = "Arsip 1 Kalimat / Panel Tajam")
                    Text(
                        text = "${state.quotes.size} catatan tersimpan",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
                Button(
                    onClick = onOpenAddQuote,
                    modifier = Modifier.testTag("add_quote_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InkPrimary,
                        contentColor = ObsidianBackground,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah")
                }
            }
        }

        // Search & Filter Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(
                            "Cari kalimat, referensi, atau refleksi...",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = InkMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkPrimary,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianSurface,
                        unfocusedContainerColor = ObsidianSurface,
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChipBox(
                        label = "Semua",
                        selected = filterBook == null,
                        onClick = { filterBook = null },
                        modifier = Modifier.weight(1f),
                    )
                    BookId.entries.forEach { b ->
                        FilterChipBox(
                            label = b.title,
                            selected = filterBook == b,
                            onClick = { filterBook = if (filterBook == b) null else b },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (filteredQuotes.isEmpty()) {
            item {
                ObsidianCard(containerColor = ObsidianBackground, borderColor = ObsidianBorder) {
                    Text(
                        text = if (state.quotes.isEmpty()) {
                            "Belum ada kalimat tersimpan. Saat Wind-Down 20:50 dengan pensil, catat 1 kalimat atau dialog panel paling tajam yang benar-benar menempel di kepala."
                        } else {
                            "Tidak ada catatan yang cocok dengan pencarian."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = InkMuted,
                    )
                }
            }
        } else {
            items(filteredQuotes, key = { it.id }) { q ->
                ObsidianCard(containerColor = ObsidianSurfaceElevated) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(text = "${q.bookId.title} • ${q.reference}")
                        IconButton(onClick = { onDeleteQuote(q.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus catatan",
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "“${q.sentence}”",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SerifFont,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = InkPrimary,
                    )
                    if (q.reflection.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = q.reflection,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = WibClock.formatFullIndonesianDate(q.createdAtMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun BookProgressCard(
    orderLabel: String,
    title: String,
    subtitle: String,
    phaseNote: String,
    progressFraction: Float,
    progressLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    extraNote: String,
) {
    ObsidianCard {
        Text(
            text = "$orderLabel • $phaseNote",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFont),
            color = InkMuted,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
        )
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progressFraction.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = InkPrimary,
            trackColor = ObsidianBorder,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = progressLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFont),
                color = InkPrimary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrement) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Kurangi", tint = InkPrimary)
                }
                IconButton(onClick = onIncrement) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah", tint = InkPrimary)
                }
            }
        }
        Text(
            text = extraNote,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
        )
    }
}

@Composable
private fun FilterChipBox(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) ObsidianSurfaceHigh else Color.Transparent)
            .border(
                1.dp,
                if (selected) InkPrimary else ObsidianBorder,
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) InkPrimary else InkMuted,
            maxLines = 1,
        )
    }
}
