package com.example.rigplanner_finalproject.view.catatan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.uicontroller.route.catatan.DestinasiDetailCatatan
import com.example.rigplanner_finalproject.view.BarisInfo
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KonfirmasiHapusDialog
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.catatan.DetailCatatanViewModel

@Composable
fun HalamanDetailCatatan(
    navigateBack: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailCatatanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val dataCatatan = (viewModel.statusUi as? StatusUi.Success)?.data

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
                title = stringResource(DestinasiDetailCatatan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    if (dataCatatan != null) {
                        IconButton(onClick = { navigateToEdit(dataCatatan.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.ubah))
                        }
                        IconButton(onClick = { konfirmasiHapus = true }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.hapus))
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadCatatan, modifier = Modifier.padding(innerPadding)) { catatan ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KartuRig {
                    Text(catatan.title, style = MaterialTheme.typography.headlineSmall)
                    HorizontalDivider()
                    BarisInfo("Konfigurasi", catatan.build?.name.orEmpty())
                    BarisInfo("Prioritas", Prioritas.label(catatan.priority))
                    BarisInfo("Status", if (catatan.isDone) "Selesai" else "Belum selesai")
                }

                KartuRig {
                    Text("Isi", style = MaterialTheme.typography.titleMedium)
                    Text(catatan.content ?: "Tidak ada isi.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    if (konfirmasiHapus) {
        KonfirmasiHapusDialog(
            judul = "Hapus catatan",
            pesan = "Catatan ini akan dihapus permanen.",
            onKonfirmasi = {
                konfirmasiHapus = false
                viewModel.hapusCatatan(onBerhasil = navigateBack)
            },
            onBatal = { konfirmasiHapus = false }
        )
    }
}
