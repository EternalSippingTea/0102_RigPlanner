package com.example.rigplanner_finalproject.view.konfigurasi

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
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.PenandaStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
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
            FloatingActionButton(onClick = navigateToTambah) {
                Icon(Icons.Default.Add, contentDescription = "Buat konfigurasi")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(viewModel.kataKunci, viewModel::updateKataKunci, "Cari nama atau deskripsi")
            BarisFilter(
                pilihan = listOf<Pair<String?, String>>(null to "Semua tujuan") + Tujuan.entries.map { it.name to it.label },
                terpilih = viewModel.tujuan,
                onPilih = viewModel::updateTujuan,
                modifier = Modifier.padding(top = 8.dp)
            )

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadKonfigurasi) { daftar ->
                if (daftar.isEmpty()) {
                    EmptyScreen("Belum ada konfigurasi. Tekan + untuk membuat.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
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
@Composable
private fun KartuKonfigurasi(k: DataKonfigurasi, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(k.name, style = MaterialTheme.typography.titleMedium)
            Text(Tujuan.label(k.purpose), style = MaterialTheme.typography.bodySmall)
            Row {
                Text("Anggaran", modifier = Modifier.weight(1f))
                Text(formatRupiah(k.budget))
            }
            Row {
                Text("Total (${k.itemCount} komponen)", modifier = Modifier.weight(1f))
                Text(formatRupiah(k.totalPrice))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PenandaStatus(k.compatibilityStatus)
                PenandaStatus(k.budgetStatus)
            }
        }
    }
}
