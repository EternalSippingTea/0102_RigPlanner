package com.example.rigplanner_finalproject.repositori

import android.app.Application
import android.content.Context
import com.example.rigplanner_finalproject.apiservice.ServiceApiRigPlanner
import com.example.rigplanner_finalproject.repositori.auth.AuthInterceptor
import com.example.rigplanner_finalproject.repositori.auth.JaringanRepositoryAuth
import com.example.rigplanner_finalproject.repositori.auth.RepositoryAuth
import com.example.rigplanner_finalproject.repositori.auth.TokenAuthenticator
import com.example.rigplanner_finalproject.repositori.auth.TokenManager
import com.example.rigplanner_finalproject.repositori.catatan.JaringanRepositoryCatatan
import com.example.rigplanner_finalproject.repositori.catatan.RepositoryCatatan
import com.example.rigplanner_finalproject.repositori.file.LokalRepositoryFile
import com.example.rigplanner_finalproject.repositori.file.RepositoryFile
import com.example.rigplanner_finalproject.repositori.komponen.JaringanRepositoryKomponen
import com.example.rigplanner_finalproject.repositori.komponen.RepositoryKomponen
import com.example.rigplanner_finalproject.repositori.konfigurasi.JaringanRepositoryKonfigurasi
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.repositori.wishlist.JaringanRepositoryWishlist
import com.example.rigplanner_finalproject.repositori.wishlist.RepositoryWishlist
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryKomponen: RepositoryKomponen
    val repositoryKonfigurasi: RepositoryKonfigurasi
    val repositoryWishlist: RepositoryWishlist
    val repositoryCatatan: RepositoryCatatan
    val repositoryFile: RepositoryFile
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // Alamat backend diatur di satu tempat ini saja.
    // "localhost" butuh adb reverse setiap kali HP / emulator tersambung:
    //   adb reverse tcp:3000 tcp:3000
    // Untuk HP lewat Wi-Fi (tanpa kabel), ganti dengan IP laptop, misalnya "http://192.168.1.10:3000/api/v1/"
    private val baseUrl = "http://localhost:3000/api/v1/"

    private val tokenManager = TokenManager(context)

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    // Tidak memakai logging interceptor agar token & password tidak tercatat di log (NFR-16)
    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(baseUrl, tokenManager, json))
        .connectTimeout(10, TimeUnit.SECONDS) // batas waktu 10 detik (Bab 4)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .client(klien)
        .build()

    private val retrofitService: ServiceApiRigPlanner by lazy {
        retrofit.create(ServiceApiRigPlanner::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, tokenManager)
    }

    override val repositoryKomponen: RepositoryKomponen by lazy {
        JaringanRepositoryKomponen(retrofitService)
    }

    override val repositoryKonfigurasi: RepositoryKonfigurasi by lazy {
        JaringanRepositoryKonfigurasi(retrofitService)
    }

    override val repositoryWishlist: RepositoryWishlist by lazy {
        JaringanRepositoryWishlist(retrofitService)
    }

    override val repositoryCatatan: RepositoryCatatan by lazy {
        JaringanRepositoryCatatan(retrofitService)
    }

    override val repositoryFile: RepositoryFile by lazy {
        LokalRepositoryFile(context, tokenManager.email)
    }
}

class AplikasiRigPlanner : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
