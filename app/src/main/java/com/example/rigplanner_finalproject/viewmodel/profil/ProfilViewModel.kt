package com.example.rigplanner_finalproject.viewmodel.profil

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataUser
import com.example.rigplanner_finalproject.repositori.auth.RepositoryAuth
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.launch

class ProfilViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var statusUi: StatusUi<DataUser> by mutableStateOf(StatusUi.Loading)
        private set

    init {
        loadProfil()
    }

    fun loadProfil() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryAuth.getProfil())
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    // REQ-12: setelah token dihapus, SessionViewModel otomatis membuka Login
    fun logout() {
        viewModelScope.launch {
            try {
                repositoryAuth.logout()
            } catch (e: Exception) {
                // Server tidak bisa dihubungi: token di HP tetap sudah dihapus
            }
        }
    }
}
