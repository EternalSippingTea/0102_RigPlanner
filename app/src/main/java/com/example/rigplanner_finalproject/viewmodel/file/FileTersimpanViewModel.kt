package com.example.rigplanner_finalproject.viewmodel.file

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataBerkas
import com.example.rigplanner_finalproject.repositori.file.RepositoryFile
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.launch

// Layar "File Tersimpan" (REQ-70) dan hapus berkas (REQ-73)
class FileTersimpanViewModel(private val repositoryFile: RepositoryFile) : ViewModel() {

    var statusUi: StatusUi<List<DataBerkas>> by mutableStateOf(StatusUi.Loading)
        private set

    fun loadBerkas() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryFile.daftarBerkas())
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    fun hapusBerkas(berkas: DataBerkas) {
        viewModelScope.launch {
            try {
                repositoryFile.hapusBerkas(berkas.nama)
                statusUi = StatusUi.Success(repositoryFile.daftarBerkas())
            } catch (e: Exception) {
                statusUi = StatusUi.Error(ambilPesanError(e))
            }
        }
    }
}
