package com.example.rigplanner_finalproject.viewmodel.komponen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.FIELD_SPESIFIKASI
import com.example.rigplanner_finalproject.modeldata.UIStateFormKomponen
import com.example.rigplanner_finalproject.modeldata.toKomponenRequest
import com.example.rigplanner_finalproject.modeldata.toUiStateForm
import com.example.rigplanner_finalproject.repositori.komponen.RepositoryKomponen
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiFormKomponen
import com.example.rigplanner_finalproject.viewmodel.ambilErrorKolom
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import com.example.rigplanner_finalproject.viewmodel.cekInput
import kotlinx.coroutines.launch

// Tambah dan ubah komponen kustom (REQ-18, REQ-19, REQ-22)
class FormKomponenViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKomponen: RepositoryKomponen
) : ViewModel() {

    private val idKomponen: Int = savedStateHandle[DestinasiFormKomponen.idArg] ?: -1
    val isBaru: Boolean = idKomponen == -1

    var uiState by mutableStateOf(UIStateFormKomponen())
        private set

    init {
        if (!isBaru) {
            viewModelScope.launch {
                try {
                    uiState = repositoryKomponen.getSatuKomponen(idKomponen).toUiStateForm()
                } catch (e: Exception) {
                    uiState = uiState.copy(pesanError = ambilPesanError(e))
                }
            }
        }
    }

    // Setelah ada pesan galat, kolom dicek ulang setiap kali diubah sampai semuanya benar
    fun updateUiState(baru: UIStateFormKomponen) {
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
                if (isBaru) repositoryKomponen.tambahKomponen(uiState.toKomponenRequest())
                else repositoryKomponen.editKomponen(idKomponen, uiState.toKomponenRequest())
                onBerhasil()
            } catch (e: Exception) {
                uiState = uiState.copy(sedangProses = false, errors = ambilErrorKolom(e), pesanError = ambilPesanError(e))
            }
        }
    }
}
