package com.example.rigplanner_finalproject.viewmodel.komponen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.repositori.komponen.RepositoryKomponen
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiDetailKomponen
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.launch

class DetailKomponenViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKomponen: RepositoryKomponen
) : ViewModel() {

    private val idKomponen: Int = checkNotNull(savedStateHandle[DestinasiDetailKomponen.idArg])

    var statusUi: StatusUi<DataKomponen> by mutableStateOf(StatusUi.Loading)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    fun loadKomponen() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryKomponen.getSatuKomponen(idKomponen))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    fun hapusPesanError() {
        pesanError = null
    }

    // REQ-23: jika masih dipakai, backend menolak (409) dan alasannya ditampilkan
    fun hapusKomponen(onBerhasil: () -> Unit) {
        viewModelScope.launch {
            try {
                repositoryKomponen.hapusKomponen(idKomponen)
                onBerhasil()
            } catch (e: Exception) {
                pesanError = ambilPesanError(e)
            }
        }
    }
}
