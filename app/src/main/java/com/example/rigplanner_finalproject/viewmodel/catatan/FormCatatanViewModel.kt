package com.example.rigplanner_finalproject.viewmodel.catatan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataKonfigurasi
import com.example.rigplanner_finalproject.modeldata.UIStateFormCatatan
import com.example.rigplanner_finalproject.modeldata.toCatatanRequest
import com.example.rigplanner_finalproject.modeldata.toUiStateForm
import com.example.rigplanner_finalproject.repositori.catatan.RepositoryCatatan
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiFormCatatan
import com.example.rigplanner_finalproject.viewmodel.ambilErrorKolom
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import com.example.rigplanner_finalproject.viewmodel.cekInput
import kotlinx.coroutines.launch

// Tambah (REQ-58) dan ubah (REQ-61) catatan
class FormCatatanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryCatatan: RepositoryCatatan,
    private val repositoryKonfigurasi: RepositoryKonfigurasi
) : ViewModel() {

    private val idCatatan: Int = savedStateHandle[DestinasiFormCatatan.idArg] ?: -1
    private val idKonfigurasiAwal: Int = savedStateHandle[DestinasiFormCatatan.idKonfigurasiArg] ?: -1
    val isBaru: Boolean = idCatatan == -1

    var uiState by mutableStateOf(UIStateFormCatatan())
        private set

    // Pilihan konfigurasi untuk catatan baru (catatan wajib milik salah satu konfigurasi)
    var daftarKonfigurasi by mutableStateOf<List<DataKonfigurasi>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            try {
                if (isBaru) {
                    daftarKonfigurasi = repositoryKonfigurasi.getKonfigurasi(null, null)
                    val awal = idKonfigurasiAwal.takeIf { it != -1 } ?: daftarKonfigurasi.firstOrNull()?.id
                    uiState = uiState.copy(
                        buildId = awal,
                        errors = if (awal == null) mapOf("build_id" to "Belum ada konfigurasi. Buat konfigurasi terlebih dahulu.") else emptyMap()
                    )
                } else {
                    uiState = repositoryCatatan.getSatuCatatan(idCatatan).toUiStateForm()
                }
            } catch (e: Exception) {
                uiState = uiState.copy(pesanError = ambilPesanError(e))
            }
        }
    }

    // Setelah ada pesan galat, kolom dicek ulang setiap kali diubah sampai semuanya benar
    fun updateUiState(baru: UIStateFormCatatan) {
        uiState = baru.copy(errors = if (uiState.errors.isEmpty()) emptyMap() else baru.cekInput(), pesanError = null)
    }

    fun hapusPesan() {
        uiState = uiState.copy(pesanError = null)
    }

    fun simpan(onBerhasil: () -> Unit) {
        val errors = uiState.cekInput()
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(sedangProses = true, pesanError = null)
            try {
                if (isBaru) repositoryCatatan.tambahCatatan(uiState.toCatatanRequest(isBaru = true))
                else repositoryCatatan.editCatatan(idCatatan, uiState.toCatatanRequest(isBaru = false))
                onBerhasil()
            } catch (e: Exception) {
                uiState = uiState.copy(sedangProses = false, errors = ambilErrorKolom(e), pesanError = ambilPesanError(e))
            }
        }
    }
}
