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
import com.example.rigplanner_finalproject.view.KonfirmasiHapusDialog
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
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
                navigateUp = navigateBack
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(catatan.title, style = MaterialTheme.typography.headlineSmall)
                Text("Konfigurasi: ${catatan.build?.name.orEmpty()}")
                Text("Prioritas: ${Prioritas.label(catatan.priority)}")
                Text("Status: " + if (catatan.isDone) "Selesai" else "Belum selesai")
                Text("Isi", style = MaterialTheme.typography.titleMedium)
                Text(catatan.content ?: "Tidak ada isi.")

                androidx.compose.foundation.layout.Row {
                    IconButton(onClick = { navigateToEdit(catatan.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.ubah))
                    }
                    IconButton(onClick = { konfirmasiHapus = true }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.hapus))
                    }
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
