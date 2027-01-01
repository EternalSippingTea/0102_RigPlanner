package com.example.rigplanner_finalproject.viewmodel.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.UIStateLogin
import com.example.rigplanner_finalproject.repositori.auth.RepositoryAuth
import com.example.rigplanner_finalproject.viewmodel.ambilErrorKolom
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import com.example.rigplanner_finalproject.viewmodel.cekInput
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiState by mutableStateOf(UIStateLogin())
        private set

    val sesiBerakhir: StateFlow<Boolean> = repositoryAuth.sesiBerakhir
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun updateEmail(email: String) = updateUiState(uiState.copy(email = email))

    fun updatePassword(password: String) = updateUiState(uiState.copy(password = password))

    // Setelah ada pesan galat, kolom dicek ulang setiap kali diubah sampai semuanya benar
    private fun updateUiState(baru: UIStateLogin) {
        uiState = baru.copy(errors = if (uiState.errors.isEmpty()) emptyMap() else baru.cekInput(), pesanError = null)
    }

    fun hapusPesan() {
        uiState = uiState.copy(pesanError = null)
    }

    // Jika berhasil, token tersimpan dan SessionViewModel otomatis membuka Beranda
    fun login() {
        val errors = uiState.cekInput()
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(sedangProses = true, pesanError = null)
            try {
                repositoryAuth.login(uiState.email.trim(), uiState.password)
            } catch (e: Exception) {
                // REQ-05: pesan umum "Email atau password salah" berasal dari backend
                uiState = uiState.copy(
                    sedangProses = false,
                    errors = ambilErrorKolom(e),
                    pesanError = ambilPesanError(e)
                )
            }
        }
    }
}
