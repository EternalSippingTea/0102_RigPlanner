package com.example.rigplanner_finalproject.repositori.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Satu DataStore untuk seluruh aplikasi (REQ-10: token disimpan dengan DataStore)
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesi_pengguna")

/**
 * Menyimpan token dan data akun di HP, sehingga pengguna tetap login
 * walaupun aplikasi ditutup (REQ-11).
 */
class TokenManager(private val context: Context) {

    private val keyAccessToken = stringPreferencesKey("access_token")
    private val keyRefreshToken = stringPreferencesKey("refresh_token")
    private val keyNama = stringPreferencesKey("nama")
    private val keyEmail = stringPreferencesKey("email")
    private val keySesiBerakhir = booleanPreferencesKey("sesi_berakhir")

    // Refresh token kosong ("") artinya belum login / sesi sudah dihapus
    val refreshToken: Flow<String> = context.dataStore.data.map { it[keyRefreshToken] ?: "" }

    val nama: Flow<String> = context.dataStore.data.map { it[keyNama] ?: "" }

    val email: Flow<String> = context.dataStore.data.map { it[keyEmail] ?: "" }

    // true = sesi dihapus karena refresh token ditolak, bukan karena logout
    val sesiBerakhir: Flow<Boolean> = context.dataStore.data.map { it[keySesiBerakhir] ?: false }

    suspend fun ambilAccessToken(): String =
        context.dataStore.data.first()[keyAccessToken] ?: ""

    suspend fun ambilRefreshToken(): String = refreshToken.first()

    suspend fun simpanSesi(accessToken: String, refreshToken: String, nama: String, email: String) {
        context.dataStore.edit {
            it[keyAccessToken] = accessToken
            it[keyRefreshToken] = refreshToken
            it[keyNama] = nama
            it[keyEmail] = email
            it.remove(keySesiBerakhir)
        }
    }

    // Dipakai saat logout
    suspend fun hapusSesi() {
        context.dataStore.edit { it.clear() }
    }

    // Dipakai saat refresh token ditolak: Login menampilkan pesan sesi berakhir (REQ-09)
    suspend fun akhiriSesi() {
        context.dataStore.edit {
            // Sudah kosong (misalnya baru saja logout), tidak perlu diubah lagi
            if (it[keyRefreshToken].isNullOrBlank()) return@edit
            it.clear()
            it[keySesiBerakhir] = true
        }
    }
}
