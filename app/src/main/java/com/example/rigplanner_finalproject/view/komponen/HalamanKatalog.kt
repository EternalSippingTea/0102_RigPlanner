package com.example.rigplanner_finalproject.view.komponen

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.DAFTAR_KATEGORI
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiKatalog
import com.example.rigplanner_finalproject.view.BarisFilter
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.komponen.KatalogViewModel

@Composable
fun HalamanKatalog(
    bottomBar: @Composable () -> Unit,
    navigateToDetail: (Int) -> Unit,
    navigateToTambah: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KatalogViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.loadKomponen() }

    Scaffold(
        modifier = modifier,
        topBar = { RigTopAppBar(title = stringResource(DestinasiKatalog.titleRes), canNavigateBack = false) },
        bottomBar = bottomBar,
        floatingActionButton = {
            FloatingActionButton(onClick = navigateToTambah) {
                Icon(Icons.Default.Add, contentDescription = "Tambah komponen kustom")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(viewModel.kataKunci, viewModel::updateKataKunci, "Cari nama atau merek")
            BarisFilter(
                pilihan = listOf<Pair<String?, String>>(null to "Semua kategori") + DAFTAR_KATEGORI.map { it to it },
                terpilih = viewModel.kategori,
                onPilih = viewModel::updateKategori,
                modifier = Modifier.padding(top = 8.dp)
            )
            BarisFilter(
                pilihan = listOf("all" to "Semua", "builtin" to "Bawaan", "custom" to "Kustom"),
                terpilih = viewModel.jenis,
                onPilih = { viewModel.updateJenis(it ?: "all") }
            )
            BarisFilter(
                pilihan = listOf(null to "Urutan default", "price_asc" to "Harga termurah", "price_desc" to "Harga termahal"),
                terpilih = viewModel.urutan,
                onPilih = viewModel::updateUrutan
            )

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadKomponen) { daftar ->
                if (daftar.komponen.isEmpty()) {
                    EmptyScreen("Tidak ada komponen yang cocok.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(daftar.komponen, key = { it.id }) { komponen ->
                            KartuKomponen(komponen, onClick = { navigateToDetail(komponen.id) })
                        }
                        // Pagination: muat 20 item berikutnya (REQ-20)
                        if (daftar.adaHalamanBerikutnya) {
                            item {
                                OutlinedButton(
                                    onClick = viewModel::muatHalamanBerikutnya,
                                    enabled = !viewModel.sedangMemuatLagi,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (viewModel.sedangMemuatLagi) stringResource(R.string.memuat) else "Muat lebih banyak")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Kartu satu komponen: nama, merek, kategori, harga, dan penanda Bawaan/Kustom (REQ-20)
@Composable
fun KartuKomponen(komponen: DataKomponen, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(komponen.name, style = MaterialTheme.typography.titleMedium)
                Text("${komponen.brand} · ${komponen.category}", style = MaterialTheme.typography.bodySmall)
                Text(formatRupiah(komponen.price), style = MaterialTheme.typography.bodyLarge)
            }
            AssistChip(onClick = onClick, label = { Text(if (komponen.isCustom) "Kustom" else "Bawaan") })
        }
    }
}
