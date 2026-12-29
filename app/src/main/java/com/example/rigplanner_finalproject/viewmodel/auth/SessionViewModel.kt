package com.example.rigplanner_finalproject.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.repositori.auth.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Memantau refresh token di DataStore untuk menentukan halaman awal (REQ-11):
 * null  = masih membaca DataStore
 * true  = ada sesi  -> Beranda
 * false = tidak ada -> Login
 * Saat login, logout, atau refresh gagal (REQ-09), nilainya berubah
 * sehingga halaman otomatis berpindah.
 */
class SessionViewModel(repositoryAuth: RepositoryAuth) : ViewModel() {
    val sudahLogin: StateFlow<Boolean?> = repositoryAuth.refreshToken
        .map { it.isNotBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
}
