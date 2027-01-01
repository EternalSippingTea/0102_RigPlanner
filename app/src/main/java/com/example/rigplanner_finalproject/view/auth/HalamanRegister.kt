package com.example.rigplanner_finalproject.view.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.auth.DestinasiRegister
import com.example.rigplanner_finalproject.view.KolomTeks
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.view.SnackbarGalatForm
import com.example.rigplanner_finalproject.viewmodel.BatasInput
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.auth.RegisterViewModel

@Composable
fun HalamanRegister(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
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
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KolomTeks(
                nilai = ui.name,
                onUbah = { viewModel.updateUiState(ui.copy(name = it)) },
                label = "Nama lengkap",
                error = ui.errors["name"],
                maks = BatasInput.NAMA_PENGGUNA
            )
            KolomTeks(
                nilai = ui.email,
                onUbah = { viewModel.updateUiState(ui.copy(email = it)) },
                label = "Email",
                error = ui.errors["email"],
                keyboardType = KeyboardType.Email
            )
            KolomPassword(
                nilai = ui.password,
                onUbah = { viewModel.updateUiState(ui.copy(password = it)) },
                label = "Password",
                error = ui.errors["password"]
            )
            KolomPassword(
                nilai = ui.confirmPassword,
                onUbah = { viewModel.updateUiState(ui.copy(confirmPassword = it)) },
                label = "Konfirmasi password",
                error = ui.errors["confirmPassword"]
            )

            Button(
                onClick = viewModel::register,
                enabled = !ui.sedangProses,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (ui.sedangProses) stringResource(R.string.memuat) else stringResource(R.string.register))
            }
        }
    }

    // Setelah berhasil, beri tahu lalu kembali ke halaman Login
    if (ui.berhasil) {
        AlertDialog(
            onDismissRequest = navigateBack,
            title = { Text("Pendaftaran berhasil") },
            text = { Text("Akun sudah dibuat. Silakan masuk dengan email dan password Anda.") },
            confirmButton = { TextButton(onClick = navigateBack) { Text(stringResource(R.string.login)) } }
        )
    }
}
