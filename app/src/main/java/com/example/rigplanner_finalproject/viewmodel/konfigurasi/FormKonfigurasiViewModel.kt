package com.example.rigplanner_finalproject.viewmodel.konfigurasi

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.UIStateFormKonfigurasi
import com.example.rigplanner_finalproject.modeldata.toKonfigurasiRequest
import com.example.rigplanner_finalproject.modeldata.toUiStateForm
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiFormKonfigurasi
import com.example.rigplanner_finalproject.viewmodel.ambilErrorKolom
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import com.example.rigplanner_finalproject.viewmodel.cekInput
import kotlinx.coroutines.launch

// Tambah dan ubah konfigurasi (REQ-26, REQ-27, REQ-30)
class FormKonfigurasiViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKonfigurasi: RepositoryKonfigurasi
) : ViewModel() {

    private val idKonfigurasi: Int = savedStateHandle[DestinasiFormKonfigurasi.idArg] ?: -1
    val isBaru: Boolean = idKonfigurasi == -1

    var uiState by mutableStateOf(UIStateFormKonfigurasi())
        private set

    init {
        if (!isBaru) {
            viewModelScope.launch {
                try {
                    uiState = repositoryKonfigurasi.getDetailKonfigurasi(idKonfigurasi).toUiStateForm()
                } catch (e: Exception) {
                    uiState = uiState.copy(pesanError = ambilPesanError(e))
                }
            }
        }
    }

    // Setelah ada pesan galat, kolom dicek ulang setiap kali diubah sampai semuanya benar
    fun updateUiState(baru: UIStateFormKonfigurasi) {
        uiState = baru.copy(errors = if (uiState.errors.isEmpty()) emptyMap() else baru.cekInput(), pesanError = null)
    }

    fun hapusPesan() {
        uiState = uiState.copy(pesanError = null)
    }

    // Konfigurasi baru langsung dibuka detailnya (3.3.2), sedangkan ubah kembali ke halaman sebelumnya
    fun simpan(onDibuat: (idBaru: Int) -> Unit, onDiubah: () -> Unit) {
        val errors = uiState.cekInput()
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(sedangProses = true, pesanError = null)
            try {
                if (isBaru) {
                    onDibuat(repositoryKonfigurasi.tambahKonfigurasi(uiState.toKonfigurasiRequest()).id)
                } else {
                    repositoryKonfigurasi.editKonfigurasi(idKonfigurasi, uiState.toKonfigurasiRequest())
                    onDiubah()
                }
            } catch (e: Exception) {
                // Nama duplikat (409) tampil di bawah kolom nama
                uiState = uiState.copy(sedangProses = false, errors = ambilErrorKolom(e), pesanError = ambilPesanError(e))
            }
        }
    }
}
