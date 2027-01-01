package com.example.rigplanner_finalproject.viewmodel.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.UIStateRegister
import com.example.rigplanner_finalproject.modeldata.toRegisterRequest
import com.example.rigplanner_finalproject.repositori.auth.RepositoryAuth
import com.example.rigplanner_finalproject.viewmodel.ambilErrorKolom
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import com.example.rigplanner_finalproject.viewmodel.cekInput
import kotlinx.coroutines.launch

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiState by mutableStateOf(UIStateRegister())
        private set

    // Setelah ada pesan galat, kolom dicek ulang setiap kali diubah sampai semuanya benar
    fun updateUiState(baru: UIStateRegister) {
        uiState = baru.copy(errors = if (uiState.errors.isEmpty()) emptyMap() else baru.cekInput(), pesanError = null)
    }

    fun hapusPesan() {
        uiState = uiState.copy(pesanError = null)
    }

    fun register() {
        val errors = uiState.cekInput()
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(sedangProses = true, pesanError = null)
            uiState = try {
                repositoryAuth.register(uiState.toRegisterRequest())
                uiState.copy(sedangProses = false, berhasil = true)
            } catch (e: Exception) {
                uiState.copy(sedangProses = false, errors = ambilErrorKolom(e), pesanError = ambilPesanError(e))
            }
        }
    }
}
