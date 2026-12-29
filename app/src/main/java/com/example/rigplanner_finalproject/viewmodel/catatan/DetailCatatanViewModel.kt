package com.example.rigplanner_finalproject.viewmodel.catatan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataCatatan
import com.example.rigplanner_finalproject.repositori.catatan.RepositoryCatatan
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiDetailCatatan
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.launch

// Detail catatan (REQ-60) dan hapus (REQ-62)
class DetailCatatanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryCatatan: RepositoryCatatan
) : ViewModel() {

    private val idCatatan: Int = checkNotNull(savedStateHandle[DestinasiDetailCatatan.idArg])

    var statusUi: StatusUi<DataCatatan> by mutableStateOf(StatusUi.Loading)
        private set
    var pesanError by mutableStateOf<String?>(null)
        private set

    fun loadCatatan() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryCatatan.getSatuCatatan(idCatatan))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    fun hapusPesanError() {
        pesanError = null
    }

    fun hapusCatatan(onBerhasil: () -> Unit) {
        viewModelScope.launch {
            try {
                repositoryCatatan.hapusCatatan(idCatatan)
                onBerhasil()
            } catch (e: Exception) {
                pesanError = ambilPesanError(e)
            }
        }
    }
}
