package com.example.rigplanner_finalproject.view.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.view.KolomTeks
import com.example.rigplanner_finalproject.view.PilihanDropdown
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.BatasInput
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.wishlist.FormWishlistViewModel

@Composable
fun HalamanFormWishlist(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormWishlistViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(
                title = if (viewModel.isBaru) "Tambah ke Wishlist" else "Ubah Wishlist",
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(ui.namaKomponen, style = MaterialTheme.typography.titleLarge)
            Text("Harga katalog: ${formatRupiah(ui.hargaKatalog)}", modifier = Modifier.padding(bottom = 8.dp))

            KolomTeks(
                ui.targetPrice,
                { viewModel.updateUiState(ui.copy(targetPrice = it.filter(Char::isDigit))) },
                "Target harga (Rp)",
                error = ui.errors["target_price"],
                keyboardType = KeyboardType.Number
            )
            PilihanDropdown(
                label = "Prioritas",
                pilihan = Prioritas.entries.map { it.name to it.label },
                nilaiTerpilih = ui.priority,
                onPilih = { viewModel.updateUiState(ui.copy(priority = it)) },
                error = ui.errors["priority"]
            )
            KolomTeks(
                ui.notes,
                { viewModel.updateUiState(ui.copy(notes = it)) },
                "Catatan (opsional)",
                error = ui.errors["notes"] ?: ui.errors["component_id"],
                maks = BatasInput.CATATAN_WISHLIST,
                singleLine = false,
                minLines = 3
            )

            ui.pesanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { viewModel.simpan(onBerhasil = navigateBack) },
                enabled = !ui.sedangProses && ui.componentId != null,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(stringResource(R.string.simpan))
            }
        }
    }
}
