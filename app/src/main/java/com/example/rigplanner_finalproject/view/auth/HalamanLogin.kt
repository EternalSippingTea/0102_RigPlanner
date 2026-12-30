package com.example.rigplanner_finalproject.view.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.view.KolomTeks
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.auth.LoginViewModel

@Composable
fun HalamanLogin(
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Memory, contentDescription = null)
            Text("RigPlanner", style = MaterialTheme.typography.headlineMedium)
            Text("Rencanakan rakitan PC sesuai anggaran", style = MaterialTheme.typography.bodyMedium)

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

            ui.pesanError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = viewModel::login,
                enabled = !ui.sedangProses,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (ui.sedangProses) stringResource(R.string.memuat) else stringResource(R.string.login))
            }
            TextButton(onClick = navigateToRegister) {
                Text("Belum punya akun? Daftar")
            }
        }
    }
}
