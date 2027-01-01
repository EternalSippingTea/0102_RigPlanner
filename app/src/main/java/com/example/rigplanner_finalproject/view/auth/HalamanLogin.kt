package com.example.rigplanner_finalproject.view.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.ui.theme.Emas
import com.example.rigplanner_finalproject.ui.theme.Navy
import com.example.rigplanner_finalproject.view.KartuRig
import com.example.rigplanner_finalproject.view.KolomTeks
import com.example.rigplanner_finalproject.view.SnackbarGalatForm
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.auth.LoginViewModel

@Composable
fun HalamanLogin(
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val sesiBerakhir by viewModel.sesiBerakhir.collectAsState()

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarGalatForm(ui.pesanError, ui.errors, viewModel::hapusPesan) },
        containerColor = Navy,
        contentColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Memory, contentDescription = null, tint = Emas, modifier = Modifier.size(40.dp))
            Text("RigPlanner", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Rencanakan rakitan PC sesuai anggaran",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            KartuRig {
                if (sesiBerakhir) {
                    Text(
                        stringResource(R.string.sesi_berakhir),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                KolomTeks(
                    nilai = ui.email,
                    onUbah = viewModel::updateEmail,
                    label = "Email",
                    error = ui.errors["email"],
                    keyboardType = KeyboardType.Email
                )
                KolomPassword(
                    nilai = ui.password,
                    onUbah = viewModel::updatePassword,
                    label = "Password",
                    error = ui.errors["password"]
                )

                Button(
                    onClick = viewModel::login,
                    enabled = !ui.sedangProses,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Text(if (ui.sedangProses) stringResource(R.string.memuat) else stringResource(R.string.login))
                }
                TextButton(onClick = navigateToRegister, modifier = Modifier.fillMaxWidth()) {
                    Text("Belum punya akun? Daftar")
                }
            }
        }
    }
}
