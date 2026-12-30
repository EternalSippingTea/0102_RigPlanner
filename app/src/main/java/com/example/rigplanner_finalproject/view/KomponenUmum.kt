package com.example.rigplanner_finalproject.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.viewmodel.StatusUi

// ===== Kondisi layar daftar: memuat, kosong, galat (Bab 4) =====

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Text(stringResource(R.string.memuat), modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun ErrorScreen(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.WifiOff, contentDescription = null, modifier = Modifier.size(48.dp))
        Text(pesan, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
        Button(onClick = onCobaLagi) { Text(stringResource(R.string.coba_lagi)) }
    }
}

@Composable
fun EmptyScreen(pesan: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(48.dp))
        Text(pesan, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
    }
}

// Menampilkan isi sesuai StatusUi: Loading -> LoadingScreen, Error -> ErrorScreen, Success -> konten
@Composable
fun <T> KontenStatus(
    statusUi: StatusUi<T>,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
    konten: @Composable (T) -> Unit
) {
    when (statusUi) {
        is StatusUi.Loading -> LoadingScreen(modifier)
        is StatusUi.Error -> ErrorScreen(statusUi.pesan, onCobaLagi, modifier)
        is StatusUi.Success -> konten(statusUi.data)
    }
}

// ===== Dialog konfirmasi hapus (NFR-07) =====

@Composable
fun KonfirmasiHapusDialog(
    judul: String,
    pesan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = { Text(pesan) },
        confirmButton = { TextButton(onClick = onKonfirmasi) { Text(stringResource(R.string.hapus)) } },
        dismissButton = { TextButton(onClick = onBatal) { Text(stringResource(R.string.batal)) } }
    )
}

// ===== Input formulir =====

// Kolom teks dengan pesan galat di bawahnya (validasi per kolom).
// maks = tampilkan penghitung karakter, misalnya "12/100", yang menjadi merah jika melewati batas
@Composable
fun KolomTeks(
    nilai: String,
    onUbah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maks: Int? = null
) {
    val panjang = nilai.trim().length
    val penghitung = maks?.let { "$panjang/$it" }

    OutlinedTextField(
        value = nilai,
        // Teks satu baris yang ditempel bisa membawa baris baru
        onValueChange = { onUbah(if (singleLine) it.replace('\n', ' ') else it) },
        label = { Text(label) },
        isError = error != null || (maks != null && panjang > maks),
        supportingText = (error ?: penghitung)?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth()
    )
}

// Pilihan satu nilai dari daftar. pilihan: pasangan (nilai, label)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilihanDropdown(
    label: String,
    pilihan: List<Pair<String, String>>,
    nilaiTerpilih: String?,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true
) {
    var terbuka by remember { mutableStateOf(false) }
    val labelTerpilih = pilihan.find { it.first == nilaiTerpilih }?.second.orEmpty()

    ExposedDropdownMenuBox(
        expanded = terbuka,
        onExpandedChange = { if (enabled) terbuka = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = labelTerpilih,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            pilihan.forEach { (nilai, teks) ->
                DropdownMenuItem(
                    text = { Text(teks) },
                    onClick = {
                        onPilih(nilai)
                        terbuka = false
                    }
                )
            }
        }
    }
}

private const val MAKS_KATA_KUNCI = 100

// Kolom pencarian di atas setiap daftar. Kata kunci dipotong karena dikirim lewat URL
@Composable
fun KolomCari(nilai: String, onUbah: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = nilai,
        onValueChange = { onUbah(it.take(MAKS_KATA_KUNCI)) },
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cari)) },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

// Deretan chip filter yang bisa digeser. Pilihan pertama biasanya "Semua" (nilai null)
@Composable
fun BarisFilter(
    pilihan: List<Pair<String?, String>>,
    terpilih: String?,
    onPilih: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        pilihan.forEach { (nilai, label) ->
            FilterChip(selected = terpilih == nilai, onClick = { onPilih(nilai) }, label = { Text(label) })
        }
    }
}

// ===== Penanda status: teks + ikon, bukan hanya warna (REQ-48) =====

@Composable
fun PenandaStatus(status: String, modifier: Modifier = Modifier) {
    val (ikon, warna, teks) = when (status) {
        "COCOK", "KOMPATIBEL", "SESUAI_ANGGARAN" ->
            Triple(Icons.Default.CheckCircle, Color(0xFF2E7D32), labelStatus(status))
        "PERINGATAN" -> Triple(Icons.Default.Warning, Color(0xFFEF6C00), labelStatus(status))
        "BELUM_DAPAT_DIPERIKSA" -> Triple(Icons.Default.HelpOutline, MaterialTheme.colorScheme.outline, labelStatus(status))
        else -> Triple(Icons.Default.Error, MaterialTheme.colorScheme.error, labelStatus(status))
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(ikon, contentDescription = null, tint = warna, modifier = Modifier.size(18.dp))
        Text(teks, color = warna, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 4.dp))
    }
}

fun labelStatus(status: String): String = when (status) {
    "COCOK" -> "Cocok"
    "TIDAK_COCOK" -> "Tidak Cocok"
    "PERINGATAN" -> "Peringatan"
    "BELUM_DAPAT_DIPERIKSA" -> "Belum dapat diperiksa"
    "KOMPATIBEL" -> "Kompatibel"
    "ADA_MASALAH" -> "Ada Masalah"
    "SESUAI_ANGGARAN" -> "Sesuai Anggaran"
    "MELEBIHI_ANGGARAN" -> "Melebihi Anggaran"
    else -> status
}
