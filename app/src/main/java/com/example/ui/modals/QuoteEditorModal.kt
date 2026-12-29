package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.AiUiState
import com.example.data.BookId
import com.example.ui.components.SectionLabel
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.StoicRust

@Composable
fun QuoteEditorModal(
    quoteAiState: AiUiState,
    onRequestAiReflection: (bookTitle: String, sentence: String) -> Unit,
    onSave: (bookId: BookId, reference: String, sentence: String, reflection: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedBook by remember { mutableStateOf(BookId.ENCHIRIDION) }
    var reference by remember { mutableStateOf("") }
    var sentence by remember { mutableStateOf("") }
    var reflection by remember { mutableStateOf("") }

    LaunchedEffect(quoteAiState) {
        if (quoteAiState is AiUiState.Success && reflection.isBlank()) {
            reflection = quoteAiState.text
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(1.dp, ObsidianBorderStrong),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        SectionLabel(text = "Arsip Buku")
                        Text(
                            text = "Simpan 1 Kalimat / Panel Tajam",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = InkMuted)
                    }
                }

                // Book selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BookId.entries.forEach { b ->
                        val selected = selectedBook == b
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
                                .clickable { selectedBook = b }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = b.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) InkPrimary else InkMuted,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Referensi (mis. Poin 5 / Buku 2 / Ch. 42)", style = MaterialTheme.typography.bodySmall) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkPrimary,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianBackground,
                        unfocusedContainerColor = ObsidianBackground,
                    ),
                )

                OutlinedTextField(
                    value = sentence,
                    onValueChange = { sentence = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quote_sentence_input"),
                    minLines = 3,
                    label = { Text("Kalimat atau dialog panel tajam", style = MaterialTheme.typography.bodySmall) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkPrimary,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianBackground,
                        unfocusedContainerColor = ObsidianBackground,
                    ),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = { onRequestAiReflection(selectedBook.title, sentence) },
                        enabled = sentence.isNotBlank() && quoteAiState !is AiUiState.Loading,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        if (quoteAiState is AiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = InkPrimary,
                            )
                        } else {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        Spacer(Modifier.size(6.dp))
                        Text("Gali Makna Stoik", color = InkPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (quoteAiState is AiUiState.Streaming) {
                    Text(
                        text = quoteAiState.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                } else if (quoteAiState is AiUiState.Error) {
                    Text(
                        text = quoteAiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = StoicRust,
                    )
                }

                OutlinedTextField(
                    value = reflection,
                    onValueChange = { reflection = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    label = { Text("Refleksi 1 baris (opsional)", style = MaterialTheme.typography.bodySmall) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkPrimary,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianBackground,
                        unfocusedContainerColor = ObsidianBackground,
                    ),
                )

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        onSave(selectedBook, reference, sentence, reflection)
                        onDismiss()
                    },
                    enabled = sentence.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_quote_confirm_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InkPrimary,
                        contentColor = ObsidianBackground,
                    ),
                ) {
                    Text("Simpan ke Arsip", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
