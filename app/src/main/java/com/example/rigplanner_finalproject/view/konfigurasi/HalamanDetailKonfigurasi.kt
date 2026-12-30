package com.example.rigplanner_finalproject.view.konfigurasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.modeldata.DAFTAR_KATEGORI
import com.example.rigplanner_finalproject.modeldata.DetailKonfigurasi
import com.example.rigplanner_finalproject.modeldata.FormatEkspor
import com.example.rigplanner_finalproject.modeldata.ItemKonfigurasi
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.modeldata.RingkasanKonfigurasi
import com.example.rigplanner_finalproject.modeldata.Tujuan
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.uicontroller.route.konfigurasi.DestinasiDetailKonfigurasi
import com.example.rigplanner_finalproject.view.KolomCari
import com.example.rigplanner_finalproject.view.KonfirmasiHapusDialog
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.PenandaStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.konfigurasi.DetailKonfigurasiViewModel

@Composable
fun HalamanDetailKonfigurasi(
    navigateBack: () -> Unit,
    navigateToEdit: (Int) -> Unit,
    navigateToPilihKomponen: (idKonfigurasi: Int, kategori: String, idItem: Int) -> Unit,
    navigateToCatatan: (Int) -> Unit,
    navigateToTambahCatatan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailKonfigurasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    var itemDilepas by remember { mutableStateOf<ItemKonfigurasi?>(null) }
    var menuEkspor by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val id = viewModel.idKonfigurasi

    LaunchedEffect(Unit) { viewModel.loadDetail() }
    LaunchedEffect(viewModel.pesan) {
        viewModel.pesan?.let {
            snackbar.showSnackbar(it, withDismissAction = true, duration = SnackbarDuration.Long)
            viewModel.hapusPesan()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            RigTopAppBar(
                title = stringResource(DestinasiDetailKonfigurasi.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    IconButton(onClick = { menuEkspor = true }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Ekspor")
                    }
                    // REQ-66: pilih format .txt atau .csv
                    DropdownMenu(expanded = menuEkspor, onDismissRequest = { menuEkspor = false }) {
                        FormatEkspor.entries.forEach { format ->
                            DropdownMenuItem(
                                text = { Text("Ekspor .${format.ekstensi}") },
                                onClick = {
                                    menuEkspor = false
                                    viewModel.ekspor(format)
                                }
                            )
                        }
                    }
                    IconButton(onClick = { navigateToEdit(id) }) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.ubah))
                    }
                    IconButton(onClick = { konfirmasiHapus = true }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.hapus))
                    }
                }
            )
        }
    ) { innerPadding ->
        KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadDetail, modifier = Modifier.padding(innerPadding)) { detail ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { InfoKonfigurasi(detail) }
                item { KartuRingkasan(detail.summary) }

                item {
                    Text("Komponen terpasang", style = MaterialTheme.typography.titleMedium)
                    KolomCari(viewModel.kataKunciItem, viewModel::updateKataKunciItem, "Cari komponen terpasang")
                }

                val hasilCari = viewModel.hasilCariItem
                if (hasilCari != null) {
                    // Mode pencarian (REQ-38): tampilkan hanya item yang cocok
                    if (hasilCari.isEmpty()) item { Text("Tidak ada komponen terpasang yang cocok.") }
                    items(hasilCari, key = { "cari-${it.id}" }) { item ->
                        KartuSlot(
                            kategori = item.category,
                            item = item,
                            onPilih = { navigateToPilihKomponen(id, item.category, item.id) },
                            onLepas = { itemDilepas = item },
                            onUbahJumlah = { viewModel.ubahJumlah(item, it) }
                        )
                    }
                } else {
                    // REQ-35: satu slot per kategori; yang kosong ditandai "Belum dipilih"
                    items(DAFTAR_KATEGORI, key = { it }) { kategori ->
                        val item = detail.items.find { it.category == kategori }
                        KartuSlot(
                            kategori = kategori,
                            item = item,
                            onPilih = { navigateToPilihKomponen(id, kategori, item?.id ?: -1) },
                            onLepas = { itemDilepas = item },
                            onUbahJumlah = { jumlah -> item?.let { viewModel.ubahJumlah(it, jumlah) } }
                        )
                    }
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Catatan upgrade", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = { navigateToCatatan(id) }) { Text("Lihat semua") }
                        IconButton(onClick = { navigateToTambahCatatan(id) }) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah catatan")
                        }
                    }
                    if (detail.notes.isEmpty()) Text("Belum ada catatan.")
                }
                items(detail.notes, key = { "catatan-${it.id}" }) { catatan ->
                    Text(
                        (if (catatan.isDone) "✔ " else "• ") + "${catatan.title} (${Prioritas.label(catatan.priority)})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }

    if (konfirmasiHapus) {
        KonfirmasiHapusDialog(
            judul = "Hapus konfigurasi",
            pesan = "Konfigurasi beserta komponen terpasang dan catatannya akan dihapus. Data katalog tidak ikut terhapus.",
            onKonfirmasi = {
                konfirmasiHapus = false
                viewModel.hapusKonfigurasi(onBerhasil = navigateBack)
            },
            onBatal = { konfirmasiHapus = false }
        )
    }

    itemDilepas?.let { item ->
        KonfirmasiHapusDialog(
            judul = "Lepas komponen",
            pesan = "Lepas ${item.component.name} dari konfigurasi ini? Komponen tetap ada di katalog.",
            onKonfirmasi = {
                itemDilepas = null
                viewModel.lepasItem(item)
            },
            onBatal = { itemDilepas = null }
        )
    }
}

@Composable
private fun InfoKonfigurasi(detail: DetailKonfigurasi) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(detail.name, style = MaterialTheme.typography.headlineSmall)
        Text("${Tujuan.label(detail.purpose)} · Anggaran ${formatRupiah(detail.budget)}")
        detail.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}

// Ringkasan biaya dan kompatibilitas dari backend (REQ-41 s.d. REQ-50)
@Composable
private fun KartuRingkasan(r: RingkasanKonfigurasi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row {
                Text("Total biaya", modifier = Modifier.weight(1f))
                Text(formatRupiah(r.totalPrice), fontWeight = FontWeight.Bold)
            }
            PenandaStatus(r.budgetStatus)
            Text(r.budgetMessage, style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Kompatibilitas", modifier = Modifier.weight(1f))
                PenandaStatus(r.compatibilityStatus)
            }
            r.rules.forEach { aturan ->
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${aturan.code} ${aturan.title}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        PenandaStatus(aturan.status)
                    }
                    Text(aturan.message, style = MaterialTheme.typography.bodySmall)
                }
            }
            HorizontalDivider()
            Text(r.disclaimer, style = MaterialTheme.typography.labelSmall)
        }
    }
}

// Satu slot kategori: kosong ("Belum dipilih") atau berisi komponen + jumlah + subtotal
@Composable
private fun KartuSlot(
    kategori: String,
    item: ItemKonfigurasi?,
    onPilih: () -> Unit,
    onLepas: () -> Unit,
    onUbahJumlah: (Int) -> Unit
) {
    val bolehBanyak = kategori == "RAM" || kategori == "Storage"

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(kategori, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            if (item == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Belum dipilih", modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = onPilih) { Text("Pilih") }
                }
            } else {
                Text(item.component.name, style = MaterialTheme.typography.titleMedium)
                Text("${item.component.brand} · ${formatRupiah(item.component.price)} x ${item.quantity}", style = MaterialTheme.typography.bodySmall)
                Text("Subtotal ${formatRupiah(item.subtotal)}", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // REQ-34: jumlah 1-4 hanya untuk RAM dan Storage
                    if (bolehBanyak) {
                        IconButton(onClick = { onUbahJumlah(item.quantity - 1) }, enabled = item.quantity > 1) {
                            Icon(Icons.Default.Remove, contentDescription = "Kurangi jumlah")
                        }
                        Text("${item.quantity}")
                        IconButton(onClick = { onUbahJumlah(item.quantity + 1) }, enabled = item.quantity < 4) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah jumlah")
                        }
                    }
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onPilih) { Text("Ganti") }
                        TextButton(onClick = onLepas) { Text("Lepas") }
                    }
                }
            }
        }
    }
}
