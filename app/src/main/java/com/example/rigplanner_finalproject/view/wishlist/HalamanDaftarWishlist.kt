package com.example.rigplanner_finalproject.view.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.modeldata.DAFTAR_KATEGORI
import com.example.rigplanner_finalproject.modeldata.DataWishlist
import com.example.rigplanner_finalproject.modeldata.FormatEkspor
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiDaftarWishlist
import com.example.rigplanner_finalproject.view.BarisFilter
import com.example.rigplanner_finalproject.view.BarisInfo
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.FilterMenu
import com.example.rigplanner_finalproject.view.JarakDaftar
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.TeksKeterangan
import com.example.rigplanner_finalproject.view.TombolTambah
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.wishlist.DaftarWishlistViewModel

@Composable
fun HalamanDaftarWishlist(
    bottomBar: @Composable () -> Unit,
    navigateToDetail: (Int) -> Unit,
    navigateToTambah: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DaftarWishlistViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var menuEkspor by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.loadWishlist() }
    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbar.showSnackbar(it, withDismissAction = true, duration = SnackbarDuration.Long)
            viewModel.hapusPesan()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            RigTopAppBar(
                title = stringResource(DestinasiDaftarWishlist.titleRes),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { menuEkspor = true }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Ekspor")
                    }
                    DropdownMenu(expanded = menuEkspor, onDismissRequest = { menuEkspor = false }) {
                        FormatEkspor.entries.forEach { format ->
                            DropdownMenuItem(
                                text = { Text("Ekspor .${format.ekstensi}") },
                                onClick = {
                                    menuEkspor = false
                                    viewModel.ekspor(format)
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = bottomBar,
        floatingActionButton = {
            TombolTambah("Tambah ke Wishlist", onClick = navigateToTambah)
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(viewModel.kataKunci, viewModel::updateKataKunci, "Cari nama, merek, atau catatan")
            BarisFilter {
                FilterMenu(listOf<Pair<String?, String>>(null to "Semua kategori") + DAFTAR_KATEGORI.map { it to it }, viewModel.kategori, viewModel::updateKategori)
                FilterMenu(listOf<Pair<String?, String>>(null to "Semua prioritas") + Prioritas.entries.map { it.name to it.label }, viewModel.prioritas, viewModel::updatePrioritas)
            }

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadWishlist) { daftar ->
                if (daftar.isEmpty()) {
                    EmptyScreen("Tidak ada wishlist. Tekan tombol + untuk menambah komponen.")
                } else {
                    LazyColumn(
                        contentPadding = JarakDaftar,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(daftar, key = { it.id }) { item ->
                            KartuWishlist(item, onClick = { navigateToDetail(item.id) })
                        }
                    }
                }
            }
        }
    }
}

// REQ-53: nama, merek, kategori, harga katalog, target, prioritas, penanda "Di bawah target"
@Composable
private fun KartuWishlist(item: DataWishlist, onClick: () -> Unit) {
    KartuRig(onClick = onClick) {
        Text(item.component.name, style = MaterialTheme.typography.titleMedium)
        TeksKeterangan("${item.component.brand} · ${item.component.category} · Prioritas ${Prioritas.label(item.priority)}")
        BarisInfo("Harga katalog", formatRupiah(item.component.price), tebal = true)
        BarisInfo("Target harga", formatRupiah(item.targetPrice))
        if (item.belowTarget) PenandaBawahTarget()
    }
}
