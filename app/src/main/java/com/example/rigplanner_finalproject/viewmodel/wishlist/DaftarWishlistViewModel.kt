package com.example.rigplanner_finalproject.viewmodel.wishlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataWishlist
import com.example.rigplanner_finalproject.modeldata.FormatEkspor
import com.example.rigplanner_finalproject.repositori.file.RepositoryFile
import com.example.rigplanner_finalproject.repositori.wishlist.RepositoryWishlist
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import com.example.rigplanner_finalproject.viewmodel.ambilPesanErrorEkspor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Daftar wishlist (REQ-53), pencarian & filter (REQ-57), dan ekspor (REQ-65)
class DaftarWishlistViewModel(
    private val repositoryWishlist: RepositoryWishlist,
    private val repositoryFile: RepositoryFile
) : ViewModel() {

    var statusUi: StatusUi<List<DataWishlist>> by mutableStateOf(StatusUi.Loading)
        private set

    var kataKunci by mutableStateOf("")
        private set
    var kategori by mutableStateOf<String?>(null)
        private set
    var prioritas by mutableStateOf<String?>(null)
        private set
    var pesan by mutableStateOf<String?>(null)
        private set

    private var jobCari: Job? = null

    fun updateKataKunci(kata: String) {
        kataKunci = kata
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(400)
            loadWishlist()
        }
    }

    fun updateKategori(baru: String?) {
        kategori = baru
        loadWishlist()
    }

    fun updatePrioritas(baru: String?) {
        prioritas = baru
        loadWishlist()
    }

    fun hapusPesan() {
        pesan = null
    }

    fun loadWishlist() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryWishlist.getWishlist(kataKunci.ifBlank { null }, kategori, prioritas))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    // REQ-65, REQ-69: ambil data terbaru dari backend (sesuai filter yang dipilih), lalu tulis berkas
    fun ekspor(format: FormatEkspor) {
        viewModelScope.launch {
            val daftar = try {
                repositoryWishlist.getWishlist(kataKunci.ifBlank { null }, kategori, prioritas)
            } catch (e: Exception) {
                pesan = "Ekspor gagal: ${ambilPesanError(e)}"
                return@launch
            }
            statusUi = StatusUi.Success(daftar)
            if (daftar.isEmpty()) {
                pesan = "Tidak ada wishlist untuk diekspor."
                return@launch
            }

            pesan = try {
                val berkas = repositoryFile.eksporWishlist(daftar, format)
                "Berhasil disimpan: ${berkas.name}\nLokasi: ${berkas.parent}"
            } catch (e: Exception) {
                "Ekspor gagal: ${ambilPesanErrorEkspor(e)}"
            }
        }
    }
}
