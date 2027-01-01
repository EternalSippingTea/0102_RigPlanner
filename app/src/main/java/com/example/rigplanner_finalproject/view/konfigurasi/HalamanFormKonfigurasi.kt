package com.example.rigplanner_finalproject.view.konfigurasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.Tujuan
import com.example.rigplanner_finalproject.view.KolomTeks
import com.example.rigplanner_finalproject.view.PilihanDropdown
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.SnackbarGalatForm
import com.example.rigplanner_finalproject.viewmodel.BatasInput
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.FormKonfigurasiViewModel

@Composable
fun HalamanFormKonfigurasi(
    navigateBack: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormKonfigurasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(
                title = if (viewModel.isBaru) "Buat Konfigurasi" else "Ubah Konfigurasi",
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
            KolomTeks(ui.name, { viewModel.updateUiState(ui.copy(name = it)) }, "Nama konfigurasi", error = ui.errors["name"], maks = BatasInput.NAMA_KONFIGURASI)
            PilihanDropdown(
                label = "Tujuan",
                pilihan = Tujuan.entries.map { it.name to it.label },
                nilaiTerpilih = ui.purpose,
                onPilih = { viewModel.updateUiState(ui.copy(purpose = it)) },
                error = ui.errors["purpose"]
            )
            KolomTeks(
                ui.budget,
                { viewModel.updateUiState(ui.copy(budget = it.filter(Char::isDigit))) },
                "Anggaran (Rp)",
                error = ui.errors["budget"],
                keyboardType = KeyboardType.Number
            )
            KolomTeks(
                ui.description,
                { viewModel.updateUiState(ui.copy(description = it)) },
                "Deskripsi (opsional)",
                error = ui.errors["description"],
                maks = BatasInput.DESKRIPSI_KONFIGURASI,
                singleLine = false,
                minLines = 3
            )

            Button(
                onClick = { viewModel.simpan(onDibuat = navigateToDetail, onDiubah = navigateBack) },
                enabled = !ui.sedangProses,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(stringResource(R.string.simpan))
            }
        }
    }
}
