package com.example.rigplanner_finalproject.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.DAFTAR_KATEGORI
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiKatalog
import com.example.rigplanner_finalproject.view.BarisFilter
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.FilterMenu
import com.example.rigplanner_finalproject.view.JarakDaftar
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.LabelKecil
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.TeksKeterangan
import com.example.rigplanner_finalproject.view.TombolTambah
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.komponen.KatalogViewModel

// Dipakai untuk tab Katalog, dan untuk memilih komponen wishlist (navigateBack diisi)
@Composable
fun HalamanKatalog(
    bottomBar: @Composable () -> Unit,
    navigateToDetail: (Int) -> Unit,
    navigateToTambah: () -> Unit,
    modifier: Modifier = Modifier,
    judul: String = stringResource(DestinasiKatalog.titleRes),
    navigateBack: (() -> Unit)? = null,
    viewModel: KatalogViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.loadKomponen() }

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(title = judul, canNavigateBack = navigateBack != null, navigateUp = navigateBack ?: {})
        },
        bottomBar = bottomBar,
        floatingActionButton = {
            TombolTambah("Tambah Komponen Kustom", onClick = navigateToTambah)
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(viewModel.kataKunci, viewModel::updateKataKunci, "Cari nama atau merek")
            BarisFilter {
                FilterMenu(listOf<Pair<String?, String>>(null to "Semua kategori") + DAFTAR_KATEGORI.map { it to it }, viewModel.kategori, viewModel::updateKategori)
                FilterMenu(
                    listOf("all" to "Semua jenis", "builtin" to "Bawaan", "custom" to "Kustom"),
                    viewModel.jenis,
                    onPilih = { viewModel.updateJenis(it ?: "all") }
                )
                FilterMenu(
                    listOf(null to "Urutan default", "price_asc" to "Harga termurah", "price_desc" to "Harga termahal"),
                    viewModel.urutan,
                    viewModel::updateUrutan
                )
            }

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadKomponen) { daftar ->
                if (daftar.komponen.isEmpty()) {
                    EmptyScreen("Tidak ada komponen yang cocok.")
                } else {
                    LazyColumn(
                        contentPadding = JarakDaftar,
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
    KartuRig(modifier = modifier, onClick = onClick) {
        Text(komponen.name, style = MaterialTheme.typography.titleMedium)
        TeksKeterangan("${komponen.brand} · ${komponen.category}")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(formatRupiah(komponen.price), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            LabelKecil(if (komponen.isCustom) "Kustom" else "Bawaan")
        }
    }
}
