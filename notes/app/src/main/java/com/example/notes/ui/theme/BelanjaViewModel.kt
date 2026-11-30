package com.example.notes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.data.BelanjaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BelanjaViewModel : ViewModel() {
    private val repository = BelanjaRepository()

    private val _uiState = MutableStateFlow(BelanjaUiState())
    val uiState: StateFlow<BelanjaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.muatAwal()
            repository.daftarBelanja.collect { daftar ->
                _uiState.update {
                    it.copy(daftar = daftar, sedangMemuat = false)
                }
            }
        }
    }

    fun onEvent(event: BelanjaEvent) {
        when (event) {
            is BelanjaEvent.NamaBarangBerubah ->
                _uiState.update { it.copy(namaBarangInput = event.nilai, pesan = null) }
            is BelanjaEvent.KategoriDipilih ->
                _uiState.update { it.copy(kategoriDipilih = event.kategori, pesan = null) }
            is BelanjaEvent.JumlahBerubah ->
                _uiState.update {
                    it.copy(jumlahInput = event.nilai.filter { ch -> ch.isDigit() }, pesan = null)
                }
            is BelanjaEvent.HargaBerubah ->
                _uiState.update {
                    it.copy(hargaInput = event.nilai.filter { ch -> ch.isDigit() }, pesan = null)
                }
            BelanjaEvent.Simpan -> simpan()
            is BelanjaEvent.ToggleBeli -> toggleBeli(event.id)
            is BelanjaEvent.Hapus -> hapus(event.id)
        }
    }

    private fun simpan() {
        val sekarang = _uiState.value
        val nama = sekarang.namaBarangInput.trim()
        val jumlah = sekarang.jumlahInput.toIntOrNull() ?: 0
        val harga = sekarang.hargaInput.toLongOrNull() ?: -1L

        if (nama.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama barang tidak boleh kosong") }
            return
        }
        if (jumlah <= 0) {
            _uiState.update { it.copy(pesan = "Jumlah minimal 1") }
            return
        }
        if (harga < 0L) {
            _uiState.update { it.copy(pesan = "Harga satuan harus diisi dengan benar") }
            return
        }

        viewModelScope.launch {
            repository.tambah(
                namaBarang = nama,
                kategori = sekarang.kategoriDipilih,
                jumlah = jumlah,
                hargaSatuan = harga
            )
            _uiState.update {
                it.copy(
                    namaBarangInput = "",
                    jumlahInput = "1",
                    hargaInput = "",
                    pesan = "Item belanja tersimpan"
                )
            }
        }
    }

    private fun toggleBeli(id: Int) {
        viewModelScope.launch {
            repository.toggleStatusBeli(id)
        }
    }

    private fun hapus(id: Int) {
        viewModelScope.launch {
            repository.hapus(id)
        }
    }
}