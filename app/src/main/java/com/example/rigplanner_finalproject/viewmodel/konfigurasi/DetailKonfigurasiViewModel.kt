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
import com.example.rigplanner_finalproject.viewmodel.ambilPesanErrorEkspor
import kotlinx.coroutines.CancellationException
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

    // Pencarian dan filter kategori komponen terpasang (REQ-38). hasilCariItem null = tidak sedang mencari
    var kataKunciItem by mutableStateOf("")
        private set
    var kategoriItem by mutableStateOf<String?>(null)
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
            // Hasil pencarian ikut diperbarui, misalnya setelah komponen diganti
            if (statusUi is StatusUi.Success && sedangMencari()) cariItem()
        }
    }

    private fun sedangMencari() = kataKunciItem.isNotBlank() || kategoriItem != null

    // Muat ulang tanpa menampilkan layar "memuat" (setelah ubah jumlah / lepas komponen)
    private suspend fun segarkan() {
        statusUi = StatusUi.Success(repositoryKonfigurasi.getDetailKonfigurasi(idKonfigurasi))
        if (sedangMencari()) cariItem()
    }

    fun hapusPesan() {
        pesan = null
    }

    fun updateKataKunciItem(kata: String) {
        kataKunciItem = kata
        mulaiCari(jeda = 400)
    }

    fun updateKategoriItem(kategori: String?) {
        kategoriItem = kategori
        mulaiCari(jeda = 0)
    }

    private fun mulaiCari(jeda: Long) {
        jobCari?.cancel()
        if (!sedangMencari()) {
            hasilCariItem = null
            return
        }
        jobCari = viewModelScope.launch {
            delay(jeda)
            cariItem()
        }
    }

    private suspend fun cariItem() {
        try {
            hasilCariItem = repositoryKonfigurasi.getItem(idKonfigurasi, kataKunciItem.ifBlank { null }, kategoriItem)
        } catch (e: CancellationException) {
            throw e // pencarian diganti yang baru, bukan galat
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

    // REQ-64, REQ-69: ambil data terbaru dari backend, tulis berkas, lalu tampilkan nama dan lokasinya
    fun ekspor(format: FormatEkspor) {
        viewModelScope.launch {
            val detail = try {
                repositoryKonfigurasi.getDetailKonfigurasi(idKonfigurasi)
            } catch (e: Exception) {
                pesan = "Ekspor gagal: ${ambilPesanError(e)}"
                return@launch
            }
            statusUi = StatusUi.Success(detail)

            pesan = try {
                val berkas = repositoryFile.eksporKonfigurasi(detail, format)
                "Berhasil disimpan: ${berkas.name}\nLokasi: ${berkas.parent}"
            } catch (e: Exception) {
                "Ekspor gagal: ${ambilPesanErrorEkspor(e)}"
            }
        }
    }
}
