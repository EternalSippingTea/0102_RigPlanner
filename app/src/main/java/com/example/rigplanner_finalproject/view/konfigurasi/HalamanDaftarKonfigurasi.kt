package com.example.rigplanner_finalproject.view.konfigurasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.modeldata.DataKonfigurasi
import com.example.rigplanner_finalproject.modeldata.Tujuan
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiDaftarKonfigurasi
import com.example.rigplanner_finalproject.view.BarisFilter
import com.example.rigplanner_finalproject.view.BarisInfo
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.FilterMenu
import com.example.rigplanner_finalproject.view.JarakDaftar
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.PenandaStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.TeksKeterangan
import com.example.rigplanner_finalproject.view.TombolTambah
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.DaftarKonfigurasiViewModel

@Composable
fun HalamanDaftarKonfigurasi(
    bottomBar: @Composable () -> Unit,
    navigateToDetail: (Int) -> Unit,
    navigateToTambah: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DaftarKonfigurasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.loadKonfigurasi() }

    Scaffold(
        modifier = modifier,
        topBar = { RigTopAppBar(title = stringResource(DestinasiDaftarKonfigurasi.titleRes), canNavigateBack = false) },
        bottomBar = bottomBar,
        floatingActionButton = {
            TombolTambah("Buat Konfigurasi", onClick = navigateToTambah)
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(viewModel.kataKunci, viewModel::updateKataKunci, "Cari nama atau deskripsi")
            BarisFilter {
                FilterMenu(
                    listOf<Pair<String?, String>>(null to "Semua tujuan") + Tujuan.entries.map { it.name to it.label },
                    viewModel.tujuan,
                    viewModel::updateTujuan
                )
            }

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadKonfigurasi) { daftar ->
                if (daftar.isEmpty()) {
                    EmptyScreen("Belum ada konfigurasi. Tekan + untuk membuat.")
                } else {
                    LazyColumn(
                        contentPadding = JarakDaftar,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(daftar, key = { it.id }) { konfigurasi ->
                            KartuKonfigurasi(konfigurasi, onClick = { navigateToDetail(konfigurasi.id) })
                        }
                    }
                }
            }
        }
    }
}

// REQ-28: nama, tujuan, anggaran, total biaya, jumlah komponen, status kompatibilitas ringkas
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KartuKonfigurasi(k: DataKonfigurasi, onClick: () -> Unit) {
    KartuRig(onClick = onClick) {
        Text(k.name, style = MaterialTheme.typography.titleMedium)
        TeksKeterangan("${Tujuan.label(k.purpose)} · ${k.itemCount} komponen")
        BarisInfo("Anggaran", formatRupiah(k.budget))
        BarisInfo("Total biaya", formatRupiah(k.totalPrice), tebal = true)
        // Pindah ke baris berikutnya jika tidak muat
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PenandaStatus(k.compatibilityStatus)
            PenandaStatus(k.budgetStatus)
        }
    }
}
