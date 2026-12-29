package com.example.rigplanner_finalproject.viewmodel

// Tiga kondisi setiap layar yang memuat data dari backend:
// memuat, berhasil (berisi data), dan galat (dengan tombol "Coba Lagi")
sealed interface StatusUi<out T> {
    object Loading : StatusUi<Nothing>
    data class Success<T>(val data: T) : StatusUi<T>
    data class Error(val pesan: String) : StatusUi<Nothing>
}
