package com.example.rigplanner_finalproject.view.komponen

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
import com.example.rigplanner_finalproject.modeldata.DAFTAR_KATEGORI
import com.example.rigplanner_finalproject.modeldata.FIELD_SPESIFIKASI
import com.example.rigplanner_finalproject.uicontroller.route.komponen.DestinasiFormKomponen
import com.example.rigplanner_finalproject.view.KolomTeks
import com.example.rigplanner_finalproject.view.PilihanDropdown
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.SnackbarGalatForm
import com.example.rigplanner_finalproject.viewmodel.BatasInput
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.komponen.FormKomponenViewModel

@Composable
fun HalamanFormKomponen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormKomponenViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(
                title = (if (viewModel.isBaru) "Tambah " else "Ubah ") + stringResource(DestinasiFormKomponen.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        snackbarHost = { SnackbarGalatForm(ui.pesanError, ui.errors, viewModel::hapusPesan) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PilihanDropdown(
                label = "Kategori",
                pilihan = DAFTAR_KATEGORI.map { it to it },
                nilaiTerpilih = ui.category,
                onPilih = { viewModel.updateUiState(ui.copy(category = it, specs = emptyMap())) },
                error = ui.errors["category"]
            )
            KolomTeks(ui.name, { viewModel.updateUiState(ui.copy(name = it)) }, "Nama", error = ui.errors["name"], maks = BatasInput.NAMA_KOMPONEN)
            KolomTeks(ui.brand, { viewModel.updateUiState(ui.copy(brand = it)) }, "Merek", error = ui.errors["brand"], maks = BatasInput.MEREK)
            KolomTeks(
                ui.price,
                { viewModel.updateUiState(ui.copy(price = it.filter(Char::isDigit))) },
                "Harga (Rp)",
                error = ui.errors["price"],
                keyboardType = KeyboardType.Number
            )

            // Field spesifikasi berubah sesuai kategori yang dipilih
            val fields = FIELD_SPESIFIKASI[ui.category].orEmpty()
            if (fields.isNotEmpty()) {
                Text("Spesifikasi", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            }
            fields.forEach { field ->
                val nilai = ui.specs[field.key].orEmpty()
                val ubah: (String) -> Unit = { viewModel.updateUiState(ui.copy(specs = ui.specs + (field.key to it))) }
                if (field.pilihan.isNotEmpty()) {
                    PilihanDropdown(
                        label = field.label,
                        pilihan = field.pilihan.map { it to it },
                        nilaiTerpilih = nilai,
                        onPilih = ubah,
                        error = ui.errors["specs.${field.key}"]
                    )
                } else {
                    KolomTeks(
                        nilai,
                        { ubah(if (field.isAngka) it.filter(Char::isDigit) else it) },
                        field.label,
                        error = ui.errors["specs.${field.key}"],
                        keyboardType = if (field.isAngka) KeyboardType.Number else KeyboardType.Text
                    )
                }
            }

            KolomTeks(
                ui.description,
                { viewModel.updateUiState(ui.copy(description = it)) },
                "Deskripsi (opsional)",
                error = ui.errors["description"],
                maks = BatasInput.DESKRIPSI_KOMPONEN,
                singleLine = false,
                minLines = 3
            )

            Button(
                onClick = { viewModel.simpan(onBerhasil = navigateBack) },
                enabled = !ui.sedangProses,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(stringResource(R.string.simpan))
            }
        }
    }
}
