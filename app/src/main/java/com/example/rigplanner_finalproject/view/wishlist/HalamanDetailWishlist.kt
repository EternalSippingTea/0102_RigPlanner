package com.example.rigplanner_finalproject.view.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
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
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.uicontroller.route.wishlist.DestinasiDetailWishlist
import com.example.rigplanner_finalproject.view.BarisInfo
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KonfirmasiHapusDialog
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.PenandaWarna
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.TeksKeterangan
import com.example.rigplanner_finalproject.view.komponen.BarisSpesifikasi
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.StatusUi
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
    val wishlist = (viewModel.statusUi as? StatusUi.Success)?.data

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
                navigateUp = navigateBack,
                actions = {
                    if (wishlist != null) {
                        IconButton(onClick = { navigateToEdit(wishlist.id) }) {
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
        KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadWishlist, modifier = Modifier.padding(innerPadding)) { item ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KartuRig {
                    Text(item.component.name, style = MaterialTheme.typography.headlineSmall)
                    TeksKeterangan("${item.component.brand} · ${item.component.category}")
                    HorizontalDivider()
                    BarisInfo("Harga katalog", formatRupiah(item.component.price), tebal = true)
                    BarisInfo("Target harga", formatRupiah(item.targetPrice))
                    BarisInfo("Prioritas", Prioritas.label(item.priority))
                    if (item.belowTarget) PenandaBawahTarget()
                }

                KartuRig {
                    Text("Catatan", style = MaterialTheme.typography.titleMedium)
                    Text(item.notes ?: "Tidak ada catatan.", style = MaterialTheme.typography.bodyMedium)
                }

                KartuRig {
                    Text("Spesifikasi", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    BarisSpesifikasi(item.component)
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

// Harga katalog sudah sama dengan atau di bawah target. Dipakai juga di daftar wishlist
@Composable
fun PenandaBawahTarget() {
    PenandaWarna("Di bawah target", Icons.AutoMirrored.Filled.TrendingDown, MaterialTheme.colorScheme.tertiary)
}
