package com.example.rigplanner_finalproject.viewmodel.catatan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataCatatan
import com.example.rigplanner_finalproject.modeldata.DataKonfigurasi
import com.example.rigplanner_finalproject.modeldata.toCatatanRequest
import com.example.rigplanner_finalproject.modeldata.toUiStateForm
import com.example.rigplanner_finalproject.repositori.catatan.RepositoryCatatan
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiDaftarCatatan
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Daftar catatan per konfigurasi atau seluruhnya (REQ-59),
 * pencarian judul/isi dengan filter status, prioritas, dan konfigurasi (REQ-63),
 * dan tandai selesai langsung dari daftar (REQ-61).
 */
class DaftarCatatanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryCatatan: RepositoryCatatan,
    private val repositoryKonfigurasi: RepositoryKonfigurasi
) : ViewModel() {

    // null = semua catatan milik pengguna
    var idKonfigurasi by mutableStateOf((savedStateHandle.get<Int>(DestinasiDaftarCatatan.idKonfigurasiArg) ?: -1).takeIf { it != -1 })
        private set

    // Pilihan untuk filter konfigurasi
    var daftarKonfigurasi by mutableStateOf<List<DataKonfigurasi>>(emptyList())
        private set

    var statusUi: StatusUi<List<DataCatatan>> by mutableStateOf(StatusUi.Loading)
        private set

    var kataKunci by mutableStateOf("")
        private set
    var status by mutableStateOf<String?>(null)     // null, done, undone
        private set
    var prioritas by mutableStateOf<String?>(null)
        private set
    var pesanError by mutableStateOf<String?>(null)
        private set

    private var jobCari: Job? = null

    fun updateKataKunci(kata: String) {
        kataKunci = kata
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(400)
            loadCatatan()
        }
    }

    fun updateStatus(baru: String?) {
        status = baru
        loadCatatan()
    }

    fun updatePrioritas(baru: String?) {
        prioritas = baru
        loadCatatan()
    }

    fun updateKonfigurasi(baru: Int?) {
        idKonfigurasi = baru
        loadCatatan()
    }

    fun hapusPesanError() {
        pesanError = null
    }

    fun loadCatatan() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                if (daftarKonfigurasi.isEmpty()) daftarKonfigurasi = repositoryKonfigurasi.getKonfigurasi(null, null)
                StatusUi.Success(repositoryCatatan.getCatatan(kataKunci.ifBlank { null }, status, prioritas, idKonfigurasi))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    fun tandaiSelesai(catatan: DataCatatan, selesai: Boolean) {
        viewModelScope.launch {
            try {
                val request = catatan.toUiStateForm().copy(isDone = selesai).toCatatanRequest(isBaru = false)
                repositoryCatatan.editCatatan(catatan.id, request)
                statusUi = StatusUi.Success(
                    repositoryCatatan.getCatatan(kataKunci.ifBlank { null }, status, prioritas, idKonfigurasi)
                )
            } catch (e: Exception) {
                pesanError = ambilPesanError(e)
            }
        }
    }
}
