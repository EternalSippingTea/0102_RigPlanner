package com.example.rigplanner_finalproject.view.catatan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.view.KolomTeks
import com.example.rigplanner_finalproject.view.PilihanDropdown
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.SnackbarGalatForm
import com.example.rigplanner_finalproject.viewmodel.BatasInput
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.catatan.FormCatatanViewModel

@Composable
fun HalamanFormCatatan(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormCatatanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(
                title = if (viewModel.isBaru) "Tambah Catatan" else "Ubah Catatan",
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
            // Konfigurasi hanya dipilih saat membuat catatan baru
            if (viewModel.isBaru) {
                PilihanDropdown(
                    label = "Konfigurasi",
                    pilihan = viewModel.daftarKonfigurasi.map { it.id.toString() to it.name },
                    nilaiTerpilih = ui.buildId?.toString(),
                    onPilih = { viewModel.updateUiState(ui.copy(buildId = it.toInt())) },
                    error = ui.errors["build_id"]
                )
            }
            KolomTeks(ui.title, { viewModel.updateUiState(ui.copy(title = it)) }, "Judul", error = ui.errors["title"], maks = BatasInput.JUDUL_CATATAN)
            KolomTeks(
                ui.content,
                { viewModel.updateUiState(ui.copy(content = it)) },
                "Isi (opsional)",
                error = ui.errors["content"],
                maks = BatasInput.ISI_CATATAN,
                singleLine = false,
                minLines = 4
            )
            PilihanDropdown(
                label = "Prioritas",
                pilihan = Prioritas.entries.map { it.name to it.label },
                nilaiTerpilih = ui.priority,
                onPilih = { viewModel.updateUiState(ui.copy(priority = it)) },
                error = ui.errors["priority"]
            )
            if (!viewModel.isBaru) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Sudah selesai", modifier = Modifier.weight(1f))
                    Switch(checked = ui.isDone, onCheckedChange = { viewModel.updateUiState(ui.copy(isDone = it)) })
                }
            }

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
