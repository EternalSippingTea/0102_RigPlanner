package com.example.rigplanner_finalproject.view.wishlist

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
import androidx.compose.material3.Card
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
import com.example.rigplanner_finalproject.modeldata.FIELD_SPESIFIKASI
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.modeldata.spec
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiDetailWishlist
import com.example.rigplanner_finalproject.view.KonfirmasiHapusDialog
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.wishlist.DetailWishlistViewModel

// REQ-54: detail termasuk catatan lengkap dan spesifikasi komponen
@Composable
fun HalamanDetailWishlist(
    navigateBack: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailWishlistViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.loadWishlist() }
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
                title = stringResource(DestinasiDetailWishlist.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadWishlist, modifier = Modifier.padding(innerPadding)) { item ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.component.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${item.component.brand} · ${item.component.category}")
                    }
                    IconButton(onClick = { navigateToEdit(item.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.ubah))
                    }
                    IconButton(onClick = { konfirmasiHapus = true }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.hapus))
                    }
                }
                Baris("Harga katalog", formatRupiah(item.component.price))
                Baris("Target harga", formatRupiah(item.targetPrice))
                Baris("Prioritas", Prioritas.label(item.priority))
                if (item.belowTarget) Text("Harga katalog sudah di bawah target.", color = MaterialTheme.colorScheme.primary)

                Text("Catatan", style = MaterialTheme.typography.titleMedium)
                Text(item.notes ?: "Tidak ada catatan.")

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Spesifikasi", style = MaterialTheme.typography.titleMedium)
                        HorizontalDivider()
                        val fields = FIELD_SPESIFIKASI[item.component.category].orEmpty()
                        if (fields.isEmpty()) Text("Tidak ada spesifikasi khusus.")
                        fields.forEach { Baris(it.label, item.component.spec(it.key)) }
                    }
                }
            }
        }
    }

    if (konfirmasiHapus) {
        KonfirmasiHapusDialog(
            judul = "Hapus dari wishlist",
            pesan = "Item ini akan dihapus dari wishlist.",
            onKonfirmasi = {
                konfirmasiHapus = false
                viewModel.hapusWishlist(onBerhasil = navigateBack)
            },
            onBatal = { konfirmasiHapus = false }
        )
    }
}

@Composable
private fun Baris(label: String, nilai: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Text(nilai)
    }
}
