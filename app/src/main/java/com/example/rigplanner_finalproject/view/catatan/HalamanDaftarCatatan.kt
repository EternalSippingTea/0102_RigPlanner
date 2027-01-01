package com.example.rigplanner_finalproject.view.catatan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.modeldata.DataCatatan
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiDaftarCatatan
import com.example.rigplanner_finalproject.view.BarisFilter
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
import com.example.rigplanner_finalproject.viewmodel.catatan.DaftarCatatanViewModel

@Composable
fun HalamanDaftarCatatan(
    navigateBack: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    navigateToTambah: (idKonfigurasi: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DaftarCatatanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.loadCatatan() }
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
                title = stringResource(DestinasiDaftarCatatan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            TombolTambah("Tambah catatan", onClick = { navigateToTambah(viewModel.idKonfigurasi ?: -1) })
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            KolomCari(viewModel.kataKunci, viewModel::updateKataKunci, "Cari judul atau isi")
            BarisFilter {
                FilterMenu(
                    listOf<Pair<String?, String>>(null to "Semua konfigurasi") + viewModel.daftarKonfigurasi.map { it.id.toString() to it.name },
                    viewModel.idKonfigurasi?.toString(),
                    onPilih = { viewModel.updateKonfigurasi(it?.toInt()) }
                )
                FilterMenu(
                    listOf(null to "Semua status", "undone" to "Belum selesai", "done" to "Selesai"),
                    viewModel.status,
                    viewModel::updateStatus
                )
                FilterMenu(listOf<Pair<String?, String>>(null to "Semua prioritas") + Prioritas.entries.map { it.name to it.label }, viewModel.prioritas, viewModel::updatePrioritas)
            }

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadCatatan) { daftar ->
                if (daftar.isEmpty()) {
                    EmptyScreen("Belum ada catatan.")
                } else {
                    LazyColumn(
                        contentPadding = JarakDaftar,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(daftar, key = { it.id }) { catatan ->
                            KartuCatatan(
                                catatan = catatan,
                                onClick = { navigateToDetail(catatan.id) },
                                onCentang = { viewModel.tandaiSelesai(catatan, it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// REQ-59: judul, nama konfigurasi, prioritas, status selesai
@Composable
private fun KartuCatatan(catatan: DataCatatan, onClick: () -> Unit, onCentang: (Boolean) -> Unit) {
    KartuRig(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    catatan.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (catatan.isDone) TextDecoration.LineThrough else null
                )
                TeksKeterangan(catatan.build?.name.orEmpty())
                TeksKeterangan("Prioritas ${Prioritas.label(catatan.priority)} · " + if (catatan.isDone) "Selesai" else "Belum selesai")
            }
            Checkbox(checked = catatan.isDone, onCheckedChange = onCentang)
        }
    }
}
