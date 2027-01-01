package com.example.rigplanner_finalproject.viewmodel.komponen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.repositori.komponen.RepositoryKomponen
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Hasil daftar komponen beserta info halaman (pagination 20 item, REQ-20)
data class DaftarKomponen(
    val komponen: List<DataKomponen>,
    val halaman: Int,
    val totalHalaman: Int
) {
    val adaHalamanBerikutnya: Boolean get() = halaman < totalHalaman
}

/**
 * Katalog komponen (REQ-20, REQ-24): pencarian nama/merek, filter kategori,
 * jenis (Semua/Bawaan/Kustom), urutan harga, dan muat bertahap.
 * Juga dipakai halaman "Pilih Komponen" dengan kategori yang dikunci.
 */
class KatalogViewModel(private val repositoryKomponen: RepositoryKomponen) : ViewModel() {

    var statusUi: StatusUi<DaftarKomponen> by mutableStateOf(StatusUi.Loading)
        private set

    var kataKunci by mutableStateOf("")
        private set
    var kategori by mutableStateOf<String?>(null)   // null = semua kategori
        private set
    var jenis by mutableStateOf("all")              // all, builtin, custom
        private set
    var urutan by mutableStateOf<String?>(null)     // null, price_asc, price_desc
        private set
    var sedangMemuatLagi by mutableStateOf(false)
        private set

    private var jobCari: Job? = null

    fun updateKataKunci(kata: String) {
        kataKunci = kata
        // Tunggu sebentar setelah mengetik supaya tidak memanggil API di setiap huruf
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(400)
            loadKomponen()
        }
    }

    fun updateKategori(baru: String?) {
        kategori = baru
        loadKomponen()
    }

    fun updateJenis(baru: String) {
        jenis = baru
        loadKomponen()
    }

    fun updateUrutan(baru: String?) {
        urutan = baru
        loadKomponen()
    }

    fun loadKomponen() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                val hasil = repositoryKomponen.getKomponen(kataKunci.ifBlank { null }, kategori, jenis, urutan, 1)
                StatusUi.Success(DaftarKomponen(hasil.data, 1, hasil.pagination?.totalPages ?: 1))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    // Tombol "Muat lebih banyak": ambil halaman berikutnya lalu sambungkan ke daftar
    fun muatHalamanBerikutnya() {
        val sekarang = (statusUi as? StatusUi.Success)?.data ?: return
        if (!sekarang.adaHalamanBerikutnya || sedangMemuatLagi) return

        viewModelScope.launch {
            sedangMemuatLagi = true
            try {
                val hasil = repositoryKomponen.getKomponen(
                    kataKunci.ifBlank { null }, kategori, jenis, urutan, sekarang.halaman + 1
                )
                // distinctBy: komponen yang sama bisa terkirim lagi jika katalog berubah di antara dua halaman
                val gabungan = (sekarang.komponen + hasil.data).distinctBy { it.id }
                statusUi = StatusUi.Success(
                    DaftarKomponen(gabungan, sekarang.halaman + 1, hasil.pagination?.totalPages ?: 1)
                )
            } catch (e: Exception) {
                statusUi = StatusUi.Error(ambilPesanError(e))
            }
            sedangMemuatLagi = false
        }
    }
}
