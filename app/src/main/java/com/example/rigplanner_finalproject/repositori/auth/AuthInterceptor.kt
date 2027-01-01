package com.example.rigplanner_finalproject.repositori.auth

import com.example.rigplanner_finalproject.modeldata.DataLogin
import com.example.rigplanner_finalproject.modeldata.RefreshRequest
import com.example.rigplanner_finalproject.modeldata.ResponseData
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

/**
 * REQ-08: menempelkan "Authorization: Bearer <access token>" ke setiap permintaan.
 * Login, register, dan refresh tidak butuh token, jadi dilewati.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        if (path.endsWith("auth/login") || path.endsWith("auth/register") || path.endsWith("auth/refresh")) {
            return chain.proceed(request)
        }

        val token = runBlocking { tokenManager.ambilAccessToken() }
        if (token.isBlank()) return chain.proceed(request)

        return chain.proceed(
            request.newBuilder().header("Authorization", "Bearer $token").build()
        )
    }
}

/**
 * REQ-09: dipanggil OkHttp otomatis saat backend membalas 401.
 * Minta access token baru dengan refresh token, lalu ulangi permintaan semula.
 * Jika gagal, sesi dihapus -> SessionViewModel otomatis membuka halaman Login dengan pesan sesi berakhir.
 */
class TokenAuthenticator(
    private val baseUrl: String,
    private val tokenManager: TokenManager,
    private val json: Json
) : Authenticator {

    // Klien terpisah tanpa authenticator, supaya tidak berputar-putar
    private val klienRefresh = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Permintaan tanpa token (misalnya login gagal) tidak perlu di-refresh
        val tokenLama = response.request.header("Authorization") ?: return null
        // Sudah dicoba ulang sekali dan tetap 401 -> menyerah
        if (response.priorResponse != null) return null

        synchronized(this) {
            // Bisa jadi permintaan lain sudah me-refresh duluan
            val tokenSekarang = runBlocking { tokenManager.ambilAccessToken() }
            if (tokenSekarang.isNotBlank() && "Bearer $tokenSekarang" != tokenLama) {
                return ulangi(response.request, tokenSekarang)
            }

            val tokenBaru = runBlocking { refresh() }
            if (tokenBaru == null) {
                runBlocking { tokenManager.akhiriSesi() }
                return null
            }
            return ulangi(response.request, tokenBaru)
        }
    }

    private fun ulangi(request: Request, token: String): Request =
        request.newBuilder().header("Authorization", "Bearer $token").build()

    // Mengembalikan access token baru, atau null jika refresh gagal
    private suspend fun refresh(): String? {
        val refreshToken = tokenManager.ambilRefreshToken()
        if (refreshToken.isBlank()) return null

        val body = json.encodeToString(RefreshRequest.serializer(), RefreshRequest(refreshToken))
            .toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(baseUrl + "auth/refresh").post(body).build()

        return try {
            klienRefresh.newCall(request).execute().use { res ->
                if (!res.isSuccessful) return null
                val hasil = json.decodeFromString<ResponseData<DataLogin>>(res.body!!.string()).data
                tokenManager.simpanSesi(hasil.accessToken, hasil.refreshToken, hasil.user.name, hasil.user.email)
                hasil.accessToken
            }
        } catch (e: Exception) {
            null
        }
    }
}
