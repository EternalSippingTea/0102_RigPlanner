package com.example.rigplanner_finalproject.view.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.wishlist.DaftarWishlistViewModel

@Composable
fun HalamanDaftarWishlist(
    bottomBar: @Composable () -> Unit,
    navigateToDetail: (Int) -> Unit,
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
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(viewModel.kataKunci, viewModel::updateKataKunci, "Cari nama, merek, atau catatan")
            BarisFilter(
                pilihan = listOf<Pair<String?, String>>(null to "Semua kategori") + DAFTAR_KATEGORI.map { it to it },
                terpilih = viewModel.kategori,
                onPilih = viewModel::updateKategori,
                modifier = Modifier.padding(top = 8.dp)
            )
            BarisFilter(
                pilihan = listOf<Pair<String?, String>>(null to "Semua prioritas") + Prioritas.entries.map { it.name to it.label },
                terpilih = viewModel.prioritas,
                onPilih = viewModel::updatePrioritas
            )

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadWishlist) { daftar ->
                if (daftar.isEmpty()) {
                    EmptyScreen("Wishlist kosong. Tambahkan dari halaman detail komponen di Katalog.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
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
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.component.name, style = MaterialTheme.typography.titleMedium)
            Text("${item.component.brand} · ${item.component.category} · Prioritas ${Prioritas.label(item.priority)}", style = MaterialTheme.typography.bodySmall)
            Row {
                Text("Harga katalog", modifier = Modifier.weight(1f))
                Text(formatRupiah(item.component.price))
            }
            Row {
                Text("Target harga", modifier = Modifier.weight(1f))
                Text(formatRupiah(item.targetPrice))
            }
            if (item.belowTarget) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingDown, contentDescription = null, tint = Color(0xFF2E7D32))
                    Text("Di bawah target", color = Color(0xFF2E7D32), modifier = Modifier.padding(start = 4.dp))
                }
            }
        }
    }
}
