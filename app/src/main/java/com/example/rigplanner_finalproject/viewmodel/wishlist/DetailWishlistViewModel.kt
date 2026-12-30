package com.example.rigplanner_finalproject.viewmodel.wishlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataWishlist
import com.example.rigplanner_finalproject.repositori.wishlist.RepositoryWishlist
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiDetailWishlist
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.launch

// Detail item wishlist (REQ-54) dan hapus (REQ-56)
class DetailWishlistViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryWishlist: RepositoryWishlist
) : ViewModel() {

    private val idWishlist: Int = checkNotNull(savedStateHandle[DestinasiDetailWishlist.idArg])

    var statusUi: StatusUi<DataWishlist> by mutableStateOf(StatusUi.Loading)
        private set
    var pesanError by mutableStateOf<String?>(null)
        private set

    fun loadWishlist() {
        viewModelScope.launch {
            statusUi = StatusUi.Loading
            statusUi = try {
                StatusUi.Success(repositoryWishlist.getSatuWishlist(idWishlist))
            } catch (e: Exception) {
                StatusUi.Error(ambilPesanError(e))
            }
        }
    }

    fun hapusPesanError() {
        pesanError = null
    }

    fun hapusWishlist(onBerhasil: () -> Unit) {
        viewModelScope.launch {
            try {
                repositoryWishlist.hapusWishlist(idWishlist)
                onBerhasil()
            } catch (e: Exception) {
                pesanError = ambilPesanError(e)
            }
        }
    }
}
