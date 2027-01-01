package com.example.rigplanner_finalproject.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.DataKomponen
import com.example.rigplanner_finalproject.modeldata.FIELD_SPESIFIKASI
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.modeldata.spec
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiDetailKomponen
import com.example.rigplanner_finalproject.view.BarisInfo
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KonfirmasiHapusDialog
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.LabelKecil
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.TeksKeterangan
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.StatusUi
import com.example.rigplanner_finalproject.viewmodel.komponen.DetailKomponenViewModel

@Composable
fun HalamanDetailKomponen(
    navigateBack: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    navigateToTambahWishlist: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailKomponenViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val komponen = (viewModel.statusUi as? StatusUi.Success)?.data

    LaunchedEffect(Unit) { viewModel.loadKomponen() }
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
                title = stringResource(DestinasiDetailKomponen.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    // REQ-15: Ubah dan Hapus hanya untuk komponen kustom milik sendiri
                    if (komponen?.isCustom == true) {
                        IconButton(onClick = { navigateToEdit(komponen.id) }) {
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
        KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadKomponen, modifier = Modifier.padding(innerPadding)) { data ->
            IsiDetailKomponen(
                komponen = data,
                onTambahWishlist = { navigateToTambahWishlist(data.id) },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (konfirmasiHapus) {
        KonfirmasiHapusDialog(
            judul = "Hapus komponen",
            pesan = "Komponen kustom ini akan dihapus permanen.",
            onKonfirmasi = {
                konfirmasiHapus = false
                viewModel.hapusKomponen(onBerhasil = navigateBack)
            },
            onBatal = { konfirmasiHapus = false }
        )
    }
}

@Composable
private fun IsiDetailKomponen(komponen: DataKomponen, onTambahWishlist: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KartuRig {
            Text(komponen.name, style = MaterialTheme.typography.headlineSmall)
            TeksKeterangan("${komponen.brand} · ${komponen.category}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatRupiah(komponen.price),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                LabelKecil(if (komponen.isCustom) "Kustom" else "Bawaan")
            }
        }

        // REQ-21: seluruh field spesifikasi
        KartuRig {
            Text("Spesifikasi", style = MaterialTheme.typography.titleMedium)
            HorizontalDivider()
            BarisSpesifikasi(komponen)
        }

        KartuRig {
            Text("Deskripsi", style = MaterialTheme.typography.titleMedium)
            Text(komponen.description ?: "Tidak ada deskripsi.", style = MaterialTheme.typography.bodyMedium)
        }

        Button(onClick = onTambahWishlist, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.FavoriteBorder, contentDescription = null)
            Text("Tambah ke Wishlist", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

// Baris spesifikasi sesuai kategori, misalnya "Tipe RAM   DDR5".
// Dipakai di detail komponen, detail wishlist, dan dialog Pilih Komponen
@Composable
fun BarisSpesifikasi(komponen: DataKomponen) {
    val fields = FIELD_SPESIFIKASI[komponen.category].orEmpty()
    if (fields.isEmpty()) TeksKeterangan("Tidak ada spesifikasi khusus untuk kategori ini.")
    fields.forEach { BarisInfo(it.label, komponen.spec(it.key)) }
}
