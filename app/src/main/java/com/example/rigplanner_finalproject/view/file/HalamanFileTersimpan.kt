package com.example.rigplanner_finalproject.view.file

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.DataBerkas
import com.example.rigplanner_finalproject.modeldata.formatTanggal
import com.example.rigplanner_finalproject.modeldata.formatUkuran
import com.example.rigplanner_finalproject.uicontroller.route.file.DestinasiFileTersimpan
import com.example.rigplanner_finalproject.view.EmptyScreen
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KonfirmasiHapusDialog
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.TeksKeterangan
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.file.FileTersimpanViewModel

// REQ-70: daftar berkas ekspor (nama, jenis, ukuran, tanggal)
@Composable
fun HalamanFileTersimpan(
    navigateBack: () -> Unit,
    navigateToBaca: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FileTersimpanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var berkasDihapus by remember { mutableStateOf<DataBerkas?>(null) }

    LaunchedEffect(Unit) { viewModel.loadBerkas() }

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(
                title = stringResource(DestinasiFileTersimpan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadBerkas, modifier = Modifier.padding(innerPadding)) { daftar ->
            if (daftar.isEmpty()) {
                EmptyScreen("Belum ada berkas. Ekspor dari detail konfigurasi atau Wishlist.", Modifier.padding(innerPadding))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftar, key = { it.nama }) { berkas ->
                        KartuRig(onClick = { navigateToBaca(berkas.nama) }) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(
                                    if (berkas.jenis == "CSV") Icons.Default.TableChart else Icons.Default.Description,
                                    contentDescription = berkas.jenis,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(berkas.nama, style = MaterialTheme.typography.titleSmall)
                                    TeksKeterangan("${berkas.jenis} · ${formatUkuran(berkas.ukuranByte)} · ${formatTanggal(berkas.tanggal)}")
                                }
                                IconButton(onClick = { berkasDihapus = berkas }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.hapus))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // REQ-73: hapus setelah konfirmasi
    berkasDihapus?.let { berkas ->
        KonfirmasiHapusDialog(
            judul = "Hapus berkas",
            pesan = "Hapus ${berkas.nama}?",
            onKonfirmasi = {
                berkasDihapus = null
                viewModel.hapusBerkas(berkas)
            },
            onBatal = { berkasDihapus = null }
        )
    }
}
