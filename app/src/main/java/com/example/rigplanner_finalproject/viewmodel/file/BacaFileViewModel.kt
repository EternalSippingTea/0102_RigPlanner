package com.example.rigplanner_finalproject.viewmodel.file

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.IsiBerkas
import com.example.rigplanner_finalproject.repositori.file.RepositoryFile
import com.example.rigplanner_finalproject.uicontroller.route.file.DestinasiBacaFile
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.launch

// Membaca dan menampilkan isi berkas .csv / .txt (REQ-71, REQ-72)
class BacaFileViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryFile: RepositoryFile
) : ViewModel() {

    val namaBerkas: String = checkNotNull(savedStateHandle[DestinasiBacaFile.namaArg])

    var statusUi: StatusUi<IsiBerkas> by mutableStateOf(StatusUi.Loading)
        private set

    init {
        loadIsi()
    }

    fun loadIsi() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryFile.bacaBerkas(namaBerkas))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }
}
