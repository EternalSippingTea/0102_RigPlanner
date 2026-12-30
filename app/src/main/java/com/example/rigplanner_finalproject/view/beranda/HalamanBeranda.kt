package com.example.rigplanner_finalproject.view.beranda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.uicontroller.route.beranda.DestinasiBeranda
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.beranda.BerandaViewModel

@Composable
fun HalamanBeranda(
    bottomBar: @Composable () -> Unit,
    navigateToBuatKonfigurasi: () -> Unit,
    navigateToCatatan: () -> Unit,
    navigateToFileTersimpan: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val nama by viewModel.nama.collectAsState()

    // Dimuat ulang setiap kali kembali ke Beranda
    LaunchedEffect(Unit) { viewModel.loadRingkasan() }

    Scaffold(
        modifier = modifier,
        topBar = {
            RigTopAppBar(
                title = stringResource(DestinasiBeranda.titleRes),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = viewModel::loadRingkasan) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                }
            )
        },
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
            Text("Halo, $nama", style = MaterialTheme.typography.headlineSmall)

            KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadRingkasan) { ringkasan ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KartuAngka("Konfigurasi", ringkasan.jumlahKonfigurasi, Modifier.weight(1f))
                    KartuAngka("Wishlist", ringkasan.jumlahWishlist, Modifier.weight(1f))
                    KartuAngka("Catatan belum selesai", ringkasan.catatanBelumSelesai, Modifier.weight(1f))
                }
            }

            Text("Pintasan", style = MaterialTheme.typography.titleMedium)
            Pintasan(Icons.Default.Add, "Buat konfigurasi baru", navigateToBuatKonfigurasi)
            Pintasan(Icons.AutoMirrored.Filled.EventNote, "Catatan upgrade", navigateToCatatan)
            Pintasan(Icons.Default.Folder, "File tersimpan", navigateToFileTersimpan)
        }
    }
}

@Composable
private fun KartuAngka(label: String, angka: Int, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text("$angka", style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start)
        }
    }
}

@Composable
private fun Pintasan(ikon: ImageVector, label: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = { Text(label) },
            leadingContent = { Icon(ikon, contentDescription = null) }
        )
    }
}
