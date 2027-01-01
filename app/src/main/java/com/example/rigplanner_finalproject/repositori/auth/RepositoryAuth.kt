package com.example.rigplanner_finalproject.repositori.auth

import com.example.rigplanner_finalproject.apiservice.ServiceApiRigPlanner
import com.example.rigplanner_finalproject.modeldata.DataUser
import com.example.rigplanner_finalproject.modeldata.LoginRequest
import com.example.rigplanner_finalproject.modeldata.RegisterRequest
import kotlinx.coroutines.flow.Flow

interface RepositoryAuth {
    val refreshToken: Flow<String>
    val nama: Flow<String>
    val email: Flow<String>
    val sesiBerakhir: Flow<Boolean>
    suspend fun register(request: RegisterRequest)
    suspend fun login(email: String, password: String)
    suspend fun getProfil(): DataUser
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiRigPlanner,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override val refreshToken: Flow<String> = tokenManager.refreshToken
    override val nama: Flow<String> = tokenManager.nama
    override val email: Flow<String> = tokenManager.email
    override val sesiBerakhir: Flow<Boolean> = tokenManager.sesiBerakhir

    override suspend fun register(request: RegisterRequest) {
        serviceApi.register(request)
    }

    // Simpan kedua token dari backend ke DataStore (REQ-04, REQ-10)
    override suspend fun login(email: String, password: String) {
        val hasil = serviceApi.login(LoginRequest(email, password)).data
        tokenManager.simpanSesi(hasil.accessToken, hasil.refreshToken, hasil.user.name, hasil.user.email)
    }

    override suspend fun getProfil() = serviceApi.getProfil().data

    // REQ-12: cabut refresh token di server, lalu hapus token di HP.
    // Token di HP tetap dihapus walaupun server tidak bisa dihubungi.
    override suspend fun logout() {
        try {
            serviceApi.logout()
        } finally {
            tokenManager.hapusSesi()
        }
    }
}
