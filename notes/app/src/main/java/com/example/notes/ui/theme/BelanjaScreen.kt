package com.example.notes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notes.data.Belanja
import com.example.notes.ui.theme.CatatanBelanjaTheme
import java.text.NumberFormat
import java.util.Locale

private val kategoriList = listOf("Kebutuhan Pokok", "Self-Reward", "Rumah Tangga")

private fun formatRupiah(nominal: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(nominal)
}

@Composable
fun BelanjaScreen(viewModel: BelanjaViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BelanjaContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun BelanjaContent(
    state: BelanjaUiState,
    onEvent: (BelanjaEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Catatan Belanja Bulanan", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Ringkasan Bulan Ini", fontWeight = FontWeight.SemiBold)
                Text("Total Rencana: ${formatRupiah(state.totalAnggaran)}")
                Text(
                    "Sudah Dibeli: ${formatRupiah(state.totalSudahDibeli)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        OutlinedTextField(
            value = state.namaBarangInput,
            onValueChange = { onEvent(BelanjaEvent.NamaBarangBerubah(it)) },
            label = { Text("Nama barang") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            kategoriList.forEach { kategori ->
                FilterChip(
                    selected = state.kategoriDipilih == kategori,
                    onClick = { onEvent(BelanjaEvent.KategoriDipilih(kategori)) },
                    label = { Text(kategori, maxLines = 1) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.jumlahInput,
                onValueChange = { onEvent(BelanjaEvent.JumlahBerubah(it)) },
                label = { Text("Jumlah") },
                modifier = Modifier.weight(0.4f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = state.hargaInput,
                onValueChange = { onEvent(BelanjaEvent.HargaBerubah(it)) },
                label = { Text("Harga satuan (Rp)") },
                modifier = Modifier.weight(0.6f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        Button(
            onClick = { onEvent(BelanjaEvent.Simpan) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simpan ke Daftar Belanja")
        }

        state.pesan?.let { pesan ->
            val isError = pesan.contains("tidak boleh", ignoreCase = true) ||
                    pesan.contains("minimal", ignoreCase = true) ||
                    pesan.contains("harus", ignoreCase = true)
            Text(
                text = pesan,
                color = if (isError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                fontWeight = FontWeight.Medium
            )
        }

        DaftarBelanjaSection(state = state, onEvent = onEvent)
    }
}

@Composable
private fun DaftarBelanjaSection(
    state: BelanjaUiState,
    onEvent: (BelanjaEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator()
        state.daftar.isEmpty() -> Text("Belum ada catatan belanja bulan ini.")
        else -> state.daftar.forEach { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.sudahDibeli,
                        onCheckedChange = { onEvent(BelanjaEvent.ToggleBeli(item.id)) }
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = item.namaBarang,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (item.sudahDibeli) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        )
                        Text(
                            text = "${item.kategori} • ${item.jumlah} x ${formatRupiah(item.hargaSatuan)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Subtotal: ${formatRupiah(item.subtotal)}",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(onClick = { onEvent(BelanjaEvent.Hapus(item.id)) }) {
                        Text("Hapus")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BelanjaContentPreview() {
    CatatanBelanjaTheme {
        BelanjaContent(
            state = BelanjaUiState(
                sedangMemuat = false,
                daftar = listOf(
                    Belanja(1, "Beras 5 kg", "Kebutuhan Pokok", 1, 74_000, true),
                    Belanja(2, "Sabun Cuci", "Rumah Tangga", 2, 18_500, false)
                )
            ),
            onEvent = {}
        )
    }
}