package com.example.rigplanner_finalproject.viewmodel

import com.example.rigplanner_finalproject.modeldata.ErrorResponse
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

// isLenient: errors kadang berisi angka, misalnya { "existing_item_id": 5 }
private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

// Membaca body galat dari backend: { code, message, errors? }.
// peek() dipakai karena body hanya bisa dibaca sekali, sedangkan formulir membacanya dua kali
// (ambilErrorKolom lalu ambilPesanError).
private fun bacaErrorResponse(e: HttpException): ErrorResponse? = try {
    json.decodeFromString<ErrorResponse>(e.response()?.errorBody()?.source()?.peek()?.readUtf8().orEmpty())
} catch (ex: Exception) {
    null
}

/**
 * Pesan galat singkat dalam Bahasa Indonesia untuk snackbar / teks galat.
 * - HttpException          : backend membalas galat, ambil pesannya
 * - IOException            : HP tidak bisa terhubung ke server
 * - SerializationException : jawaban server bukan JSON yang dikenal. Harus dicek sebelum
 *                            IllegalArgumentException karena merupakan turunannya
 * - IllegalArgumentException / IllegalStateException: pesan dari aplikasi sendiri (misalnya berkas tidak valid)
 */
fun ambilPesanError(e: Exception): String = when (e) {
    is HttpException -> bacaErrorResponse(e)?.message?.takeIf { it.isNotBlank() }
        ?: "Terjadi galat pada server (${e.code()})."
    is IOException -> "Tidak dapat terhubung ke server. Pastikan backend berjalan."
    is SerializationException -> "Jawaban server tidak dapat dibaca. Coba lagi."
    is IllegalArgumentException, is IllegalStateException -> e.message ?: "Data tidak valid."
    else -> "Terjadi galat. Coba lagi."
}

// REQ-69: saat ekspor, IOException berasal dari penyimpanan HP, bukan dari jaringan
fun ambilPesanErrorEkspor(e: Exception): String =
    if (e is IOException) "Berkas tidak dapat ditulis. Periksa ruang penyimpanan HP, lalu coba lagi."
    else ambilPesanError(e)

/**
 * Galat per kolom dari respons 409/422, misalnya { "email": "Email sudah terdaftar." },
 * supaya bisa ditampilkan di bawah kolom terkait (REQ-02).
 */
fun ambilErrorKolom(e: Exception): Map<String, String> =
    if (e is HttpException) bacaErrorResponse(e)?.errors.orEmpty() else emptyMap()
