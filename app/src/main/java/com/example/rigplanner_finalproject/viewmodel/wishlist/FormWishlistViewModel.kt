package com.example.rigplanner_finalproject.viewmodel.wishlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.UIStateFormWishlist
import com.example.rigplanner_finalproject.modeldata.toUiStateForm
import com.example.rigplanner_finalproject.modeldata.toWishlistRequest
import com.example.rigplanner_finalproject.repositori.komponen.RepositoryKomponen
import com.example.rigplanner_finalproject.repositori.wishlist.RepositoryWishlist
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiFormWishlist
import com.example.rigplanner_finalproject.viewmodel.ambilErrorKolom
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import com.example.rigplanner_finalproject.viewmodel.cekInput
import kotlinx.coroutines.launch

// Tambah (REQ-51, REQ-52) dan ubah (REQ-55) item wishlist
class FormWishlistViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryWishlist: RepositoryWishlist,
    private val repositoryKomponen: RepositoryKomponen
) : ViewModel() {

    private val idWishlist: Int = savedStateHandle[DestinasiFormWishlist.idArg] ?: -1
    private val idKomponen: Int = savedStateHandle[DestinasiFormWishlist.idKomponenArg] ?: -1
    val isBaru: Boolean = idWishlist == -1

    var uiState by mutableStateOf(UIStateFormWishlist())
        private set

    init {
        viewModelScope.launch {
            try {
                uiState = if (isBaru) {
                    // Tambah dari halaman detail komponen: tampilkan nama dan harga katalognya
                    val komponen = repositoryKomponen.getSatuKomponen(idKomponen)
                    uiState.copy(componentId = komponen.id, namaKomponen = "${komponen.brand} ${komponen.name}", hargaKatalog = komponen.price)
                } else {
                    repositoryWishlist.getSatuWishlist(idWishlist).toUiStateForm()
                }
            } catch (e: Exception) {
                uiState = uiState.copy(pesanError = ambilPesanError(e))
            }
        }
    }

    // Setelah ada pesan galat, kolom dicek ulang setiap kali diubah sampai semuanya benar
    fun updateUiState(baru: UIStateFormWishlist) {
        uiState = baru.copy(errors = if (uiState.errors.isEmpty()) emptyMap() else baru.cekInput(), pesanError = null)
    }

    fun hapusPesan() {
        uiState = uiState.copy(pesanError = null)
    }

    fun simpan(onBerhasil: () -> Unit) {
        val errors = uiState.cekInput()
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(sedangProses = true, pesanError = null)
            try {
                if (isBaru) repositoryWishlist.tambahWishlist(uiState.toWishlistRequest(isBaru = true))
                else repositoryWishlist.editWishlist(idWishlist, uiState.toWishlistRequest(isBaru = false))
                onBerhasil()
            } catch (e: Exception) {
                uiState = uiState.copy(sedangProses = false, errors = ambilErrorKolom(e), pesanError = ambilPesanError(e))
            }
        }
    }
}
