package com.example.notes.ui

import com.example.notes.data.Belanja

data class BelanjaUiState(
    val daftar: List<Belanja> = emptyList(),
    val namaBarangInput: String = "",
    val kategoriDipilih: String = "Kebutuhan Pokok",
    val jumlahInput: String = "1",
    val hargaInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
) {
    val totalAnggaran: Long
        get() = daftar.sumOf { it.subtotal }

    val totalSudahDibeli: Long
        get() = daftar.filter { it.sudahDibeli }.sumOf { it.subtotal }
}