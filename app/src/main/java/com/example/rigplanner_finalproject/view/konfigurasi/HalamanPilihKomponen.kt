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
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.komponen.BarisSpesifikasi
import com.example.rigplanner_finalproject.view.komponen.KartuKomponen
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.komponen.KatalogViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.PilihKomponenViewModel

// Daftar katalog yang sudah disaring sesuai kategori slot (Bab 4)
@Composable
fun HalamanPilihKomponen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PilihKomponenViewModel = viewModel(factory = PenyediaViewModel.Factory),
    katalogViewModel: KatalogViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var dipilih by remember { mutableStateOf<DataKomponen?>(null) }
    val snackbar = remember { SnackbarHostState() }

    // Kunci daftar katalog ke kategori slot ini
    LaunchedEffect(Unit) { katalogViewModel.updateKategori(viewModel.kategori) }
    LaunchedEffect(viewModel.pesanError) {
        viewModel.pesanError?.let {
            snackbar.showSnackbar(it)
            viewModel.hapusPesanError()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            RigTopAppBar(
                title = (if (viewModel.isGanti) "Ganti " else "Pilih ") + viewModel.kategori,
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(katalogViewModel.kataKunci, katalogViewModel::updateKataKunci, "Cari nama atau merek")
            KontenStatus(katalogViewModel.statusUi, onCobaLagi = katalogViewModel::loadKomponen) { daftar ->
                if (daftar.komponen.isEmpty()) {
                    EmptyScreen("Tidak ada komponen ${viewModel.kategori}.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(daftar.komponen, key = { it.id }) { komponen ->
                            KartuKomponen(komponen, onClick = { dipilih = komponen })
                        }
                        if (daftar.adaHalamanBerikutnya) {
                            item {
                                OutlinedButton(onClick = katalogViewModel::muatHalamanBerikutnya, modifier = Modifier.fillMaxWidth()) {
                                    Text("Muat lebih banyak")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Konfirmasi pilihan + atur jumlah (hanya RAM dan Storage boleh lebih dari 1)
    dipilih?.let { komponen ->
        var jumlah by remember(komponen.id) { mutableIntStateOf(1) }
        AlertDialog(
            onDismissRequest = { dipilih = null },
            title = { Text(komponen.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${komponen.brand} · ${formatRupiah(komponen.price)}")
                    HorizontalDivider()
                    BarisSpesifikasi(komponen)
                    if (viewModel.bolehBanyak) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Jumlah", modifier = Modifier.weight(1f))
                            IconButton(onClick = { jumlah-- }, enabled = jumlah > 1) {
                                Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                            }
                            Text("$jumlah")
                            IconButton(onClick = { jumlah++ }, enabled = jumlah < 4) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !viewModel.sedangProses,
                    onClick = {
                        viewModel.pilih(komponen, jumlah, onBerhasil = {
                            dipilih = null
                            navigateBack()
                        })
                    }
                ) { Text(if (viewModel.isGanti) "Ganti Komponen" else "Pasang") }
            },
            dismissButton = { TextButton(onClick = { dipilih = null }) { Text(stringResource(R.string.batal)) } }
        )
    }
}
