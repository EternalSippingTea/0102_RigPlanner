package com.example.rigplanner_finalproject.viewmodel.konfigurasi

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataKonfigurasi
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Daftar konfigurasi (REQ-28) dengan pencarian nama/deskripsi dan filter tujuan (REQ-32)
class DaftarKonfigurasiViewModel(private val repositoryKonfigurasi: RepositoryKonfigurasi) : ViewModel() {

    var statusUi: StatusUi<List<DataKonfigurasi>> by mutableStateOf(StatusUi.Loading)
        private set

    var kataKunci by mutableStateOf("")
        private set
    var tujuan by mutableStateOf<String?>(null)
        private set

    private var jobCari: Job? = null

    fun updateKataKunci(kata: String) {
        kataKunci = kata
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(400)
            loadKonfigurasi()
        }
    }

    fun updateTujuan(baru: String?) {
        tujuan = baru
        loadKonfigurasi()
    }

    fun loadKonfigurasi() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryKonfigurasi.getKonfigurasi(kataKunci.ifBlank { null }, tujuan))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }
}
