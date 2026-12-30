package com.example.rigplanner_finalproject.viewmodel.konfigurasi

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DetailKonfigurasi
import com.example.rigplanner_finalproject.modeldata.FormatEkspor
import com.example.rigplanner_finalproject.modeldata.ItemKonfigurasi
import com.example.rigplanner_finalproject.repositori.file.RepositoryFile
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiDetailKonfigurasi
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Detail konfigurasi (REQ-29): info, komponen terpasang, ringkasan biaya &
 * kompatibilitas (dihitung backend, REQ-49), dan catatan.
 * Setiap perubahan item memuat ulang detail sehingga ringkasan ikut diperbarui (REQ-39).
 */
class DetailKonfigurasiViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKonfigurasi: RepositoryKonfigurasi,
    private val repositoryFile: RepositoryFile
) : ViewModel() {

    val idKonfigurasi: Int = checkNotNull(savedStateHandle[DestinasiDetailKonfigurasi.idArg])

    var statusUi: StatusUi<DetailKonfigurasi> by mutableStateOf(StatusUi.Loading)
        private set

    // Pesan untuk snackbar: galat, atau konfirmasi ekspor berhasil
    var pesan by mutableStateOf<String?>(null)
        private set

    // Pencarian komponen terpasang (REQ-38). null = tidak sedang mencari
    var kataKunciItem by mutableStateOf("")
        private set
    var hasilCariItem by mutableStateOf<List<ItemKonfigurasi>?>(null)
        private set

    private var jobCari: Job? = null

    fun loadDetail() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryKonfigurasi.getDetailKonfigurasi(idKonfigurasi))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    // Muat ulang tanpa menampilkan layar "memuat" (setelah ubah jumlah / lepas komponen)
    private suspend fun segarkan() {
        statusUi = StatusUi.Success(repositoryKonfigurasi.getDetailKonfigurasi(idKonfigurasi))
        if (kataKunciItem.isNotBlank()) cariItem()
    }

    fun hapusPesan() {
        pesan = null
    }

    fun updateKataKunciItem(kata: String) {
        kataKunciItem = kata
        jobCari?.cancel()
        if (kata.isBlank()) {
            hasilCariItem = null
            return
        }
        jobCari = viewModelScope.launch {
            delay(400)
            cariItem()
        }
    }

    private suspend fun cariItem() {
        try {
            hasilCariItem = repositoryKonfigurasi.getItem(idKonfigurasi, kataKunciItem, null)
        } catch (e: Exception) {
            pesan = ambilPesanError(e)
        }
    }

    // REQ-36: ubah jumlah (1-4 untuk RAM dan Storage, divalidasi backend)
    fun ubahJumlah(item: ItemKonfigurasi, jumlahBaru: Int) {
        viewModelScope.launch {
            try {
                repositoryKonfigurasi.editItem(idKonfigurasi, item.id, null, jumlahBaru)
                segarkan()
            } catch (e: Exception) {
                pesan = ambilPesanError(e)
            }
        }
    }

    // REQ-37: lepas komponen dari konfigurasi (data katalog tetap ada)
    fun lepasItem(item: ItemKonfigurasi) {
        viewModelScope.launch {
            try {
                repositoryKonfigurasi.hapusItem(idKonfigurasi, item.id)
                segarkan()
            } catch (e: Exception) {
                pesan = ambilPesanError(e)
            }
        }
    }

    // REQ-31: hapus konfigurasi beserta item dan catatannya
    fun hapusKonfigurasi(onBerhasil: () -> Unit) {
        viewModelScope.launch {
            try {
                repositoryKonfigurasi.hapusKonfigurasi(idKonfigurasi)
                onBerhasil()
            } catch (e: Exception) {
                pesan = ambilPesanError(e)
            }
        }
    }

    // REQ-64, REQ-69: ekspor ringkasan, lalu tampilkan nama dan lokasi berkas
    fun ekspor(format: FormatEkspor) {
        val detail = (statusUi as? StatusUi.Success)?.data ?: return
        viewModelScope.launch {
            pesan = try {
                val berkas = repositoryFile.eksporKonfigurasi(detail, format)
                "Berhasil disimpan: ${berkas.name}\nLokasi: ${berkas.parent}"
            } catch (e: Exception) {
                "Ekspor gagal: ${ambilPesanError(e)}"
            }
        }
    }
}
