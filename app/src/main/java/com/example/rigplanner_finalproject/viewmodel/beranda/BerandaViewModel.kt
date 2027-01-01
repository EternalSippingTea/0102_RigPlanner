package com.example.rigplanner_finalproject.viewmodel.beranda

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.repositori.auth.RepositoryAuth
import com.example.rigplanner_finalproject.repositori.catatan.RepositoryCatatan
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.repositori.wishlist.RepositoryWishlist
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RingkasanBeranda(
    val jumlahKonfigurasi: Int,
    val jumlahWishlist: Int,
    val catatanBelumSelesai: Int
)

// Beranda: ringkasan jumlah konfigurasi, wishlist, dan catatan belum selesai (Bab 4)
class BerandaViewModel(
    repositoryAuth: RepositoryAuth,
    private val repositoryKonfigurasi: RepositoryKonfigurasi,
    private val repositoryWishlist: RepositoryWishlist,
    private val repositoryCatatan: RepositoryCatatan
) : ViewModel() {

    val nama: StateFlow<String> = repositoryAuth.nama
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    var statusUi: StatusUi<RingkasanBeranda> by mutableStateOf(StatusUi.Loading)
        private set

    fun loadRingkasan() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                // Tiga permintaan dijalankan bersamaan. coroutineScope meneruskan galat dari async
                // ke catch di bawah, supaya aplikasi tidak crash saat backend mati (NFR-19)
                coroutineScope {
                    val konfigurasi = async { repositoryKonfigurasi.getKonfigurasi(null, null) }
                    val wishlist = async { repositoryWishlist.getWishlist(null, null, null) }
                    val catatan = async { repositoryCatatan.getCatatan(null, "undone", null, null) }
                    StatusUi.Success(
                        RingkasanBeranda(konfigurasi.await().size, wishlist.await().size, catatan.await().size)
                    )
                }
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }
}
