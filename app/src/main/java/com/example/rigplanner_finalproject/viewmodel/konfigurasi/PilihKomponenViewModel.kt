package com.example.rigplanner_finalproject.viewmodel.konfigurasi

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.repositori.konfigurasi.RepositoryKonfigurasi
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiPilihKomponen
import com.example.rigplanner_finalproject.viewmodel.ambilPesanError
import kotlinx.coroutines.launch

/**
 * Memasang (REQ-33) atau mengganti (REQ-36) komponen pada satu kategori slot.
 * Daftar komponennya sendiri diambil oleh KatalogViewModel dengan kategori dikunci.
 */
class PilihKomponenViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryKonfigurasi: RepositoryKonfigurasi
) : ViewModel() {

    private val idKonfigurasi: Int = checkNotNull(savedStateHandle[DestinasiPilihKomponen.idKonfigurasiArg])
    val kategori: String = checkNotNull(savedStateHandle[DestinasiPilihKomponen.kategoriArg])
    private val idItem: Int = savedStateHandle[DestinasiPilihKomponen.idItemArg] ?: -1
    val isGanti: Boolean = idItem != -1

    // REQ-34: hanya RAM dan Storage yang boleh lebih dari 1 (maksimal 4)
    val bolehBanyak: Boolean = kategori == "RAM" || kategori == "Storage"

    var pesanError by mutableStateOf<String?>(null)
        private set
    var sedangProses by mutableStateOf(false)
        private set

    fun hapusPesanError() {
        pesanError = null
    }

    fun pilih(komponen: DataKomponen, jumlah: Int, onBerhasil: () -> Unit) {
        viewModelScope.launch {
            sedangProses = true
            try {
                if (isGanti) repositoryKonfigurasi.editItem(idKonfigurasi, idItem, komponen.id, jumlah)
                else repositoryKonfigurasi.tambahItem(idKonfigurasi, komponen.id, jumlah)
                onBerhasil()
            } catch (e: Exception) {
                pesanError = ambilPesanError(e)
            }
            sedangProses = false
        }
    }
}
