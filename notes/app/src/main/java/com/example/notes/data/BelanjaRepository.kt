package com.example.notes.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration.Companion.milliseconds

class BelanjaRepository {
    private val data = mutableListOf<Belanja>()
    private var idBerikutnya = 1

    private val _daftarBelanja = MutableStateFlow<List<Belanja>>(emptyList())
    val daftarBelanja: StateFlow<List<Belanja>> = _daftarBelanja.asStateFlow()

    suspend fun muatAwal() {
        delay(400.milliseconds)
        if (data.isEmpty()) {
            data.addAll(
                listOf(
                    Belanja(idBerikutnya++, "Beras 5 kg", "Kebutuhan Pokok", 1, 74_000, true),
                    Belanja(idBerikutnya++, "Minyak Goreng 2L", "Kebutuhan Pokok", 1, 36_000, false),
                    Belanja(idBerikutnya++, "Camilan & Kopi", "Self-Reward", 2, 22_500, false)
                )
            )
        }
        _daftarBelanja.value = data.toList()
    }

    suspend fun tambah(namaBarang: String, kategori: String, jumlah: Int, hargaSatuan: Long) {
        delay(200.milliseconds)
        data.add(
            Belanja(
                id = idBerikutnya++,
                namaBarang = namaBarang,
                kategori = kategori,
                jumlah = jumlah,
                hargaSatuan = hargaSatuan,
                sudahDibeli = false
            )
        )
        _daftarBelanja.value = data.toList()
    }

    suspend fun toggleStatusBeli(id: Int) {
        delay(100.milliseconds)
        val index = data.indexOfFirst { it.id == id }
        if (index != -1) {
            val itemLama = data[index]
            data[index] = itemLama.copy(sudahDibeli = !itemLama.sudahDibeli)
            _daftarBelanja.value = data.toList()
        }
    }

    suspend fun hapus(id: Int) {
        delay(150.milliseconds)
        data.removeAll { it.id == id }
        _daftarBelanja.value = data.toList()
    }
}