package com.example.rigplanner_finalproject.view.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.uicontroller.route.profil.DestinasiProfil
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.profil.ProfilViewModel

// Profil dan Bantuan: info akun, panduan singkat, batasan aplikasi, tombol Keluar (Bab 4)
@Composable
fun HalamanProfil(
    bottomBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var konfirmasiKeluar by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = { RigTopAppBar(title = stringResource(DestinasiProfil.titleRes), canNavigateBack = false) },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadProfil) { user ->
                        Column {
                            Text(user.name, style = MaterialTheme.typography.titleLarge)
                            Text(user.email)
                            Text("Peran: ${user.role}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Text("Panduan singkat", style = MaterialTheme.typography.titleMedium)
            Text(
                "1. Buat konfigurasi baru dan tentukan anggarannya.\n" +
                    "2. Buka konfigurasi, lalu pilih komponen untuk setiap kategori.\n" +
                    "3. Periksa ringkasan biaya dan status kompatibilitas.\n" +
                    "4. Simpan komponen incaran ke Wishlist dan catat rencana upgrade.\n" +
                    "5. Ekspor ringkasan atau wishlist ke berkas .txt / .csv."
            )

            Text("Batasan aplikasi", style = MaterialTheme.typography.titleMedium)
            Text(
                "Harga bersifat perkiraan. Pemeriksaan kompatibilitas hanya mencakup socket CPU, " +
                    "tipe RAM, daya PSU, dan panjang GPU. Periksa spesifikasi resmi sebelum membeli."
            )

            Button(
                onClick = { konfirmasiKeluar = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Text("Keluar", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }

    if (konfirmasiKeluar) {
        AlertDialog(
            onDismissRequest = { konfirmasiKeluar = false },
            title = { Text("Keluar") },
            text = { Text("Anda yakin ingin keluar dari akun ini?") },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiKeluar = false
                    viewModel.logout()
                }) { Text("Keluar") }
            },
            dismissButton = { TextButton(onClick = { konfirmasiKeluar = false }) { Text(stringResource(R.string.batal)) } }
        )
    }
}
