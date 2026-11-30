package com.example.notes.data

data class Belanja(
    val id: Int,
    val namaBarang: String,
    val kategori: String,
    val jumlah: Int,
    val hargaSatuan: Long,
    val sudahDibeli: Boolean = false
) {
    val subtotal: Long
        get() = jumlah.toLong() * hargaSatuan
}