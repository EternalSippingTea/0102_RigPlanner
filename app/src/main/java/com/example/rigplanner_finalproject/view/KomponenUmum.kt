package com.example.rigplanner_finalproject.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rigplanner_finalproject.R
import com.example.rigplanner_finalproject.ui.theme.Emas
import com.example.rigplanner_finalproject.ui.theme.Navy
import com.example.rigplanner_finalproject.ui.theme.Oranye
import com.example.rigplanner_finalproject.ui.theme.OranyeTerang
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
        Icon(Icons.Default.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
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
        Icon(Icons.Default.Inbox, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
        Text(pesan, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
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

// Latar kolom sama dengan kartu, garisnya tipis
@Composable
fun warnaKolom() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    disabledContainerColor = MaterialTheme.colorScheme.surface,
    errorContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
)

// Snackbar galat jaringan atau server pada formulir (4.1), dipasang di snackbarHost milik Scaffold.
// Tidak ditampilkan jika pesan yang sama sudah ada di bawah kolom
@Composable
fun SnackbarGalatForm(pesan: String?, errors: Map<String, String>, onSelesai: () -> Unit) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(pesan) {
        if (pesan != null) {
            if (pesan !in errors.values) snackbar.showSnackbar(pesan, duration = SnackbarDuration.Long)
            onSelesai()
        }
    }
    // Warna galat, supaya tetap terlihat di latar navy halaman Login
    SnackbarHost(snackbar) {
        Snackbar(
            snackbarData = it,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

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
        colors = warnaKolom(),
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
            colors = warnaKolom(),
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
        colors = warnaKolom(),
        modifier = modifier.fillMaxWidth().padding(top = 12.dp)
    )
}

// Baris filter di bawah kolom pencarian. Bisa digeser jika tidak muat
@Composable
fun BarisFilter(modifier: Modifier = Modifier, konten: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = konten
    )
}

// Satu filter: chip yang membuka daftar pilihan. Pilihan pertama = tanpa filter (misalnya "Semua kategori")
@Composable
fun FilterMenu(
    pilihan: List<Pair<String?, String>>,
    terpilih: String?,
    onPilih: (String?) -> Unit
) {
    var terbuka by remember { mutableStateOf(false) }
    val aktif = pilihan.find { it.first == terpilih } ?: pilihan.first()

    Box {
        FilterChip(
            selected = aktif != pilihan.first(),
            onClick = { terbuka = true },
            label = {
                Text(aktif.second, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 180.dp))
            },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            pilihan.forEach { (nilai, label) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        terbuka = false
                        onPilih(nilai)
                    }
                )
            }
        }
    }
}

// ===== Kartu dan baris informasi =====

// Kartu dengan garis tipis, dipakai di semua halaman supaya tampilannya seragam
@Composable
fun KartuRig(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    konten: @Composable ColumnScope.() -> Unit
) {
    val warna = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    val garis = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val isi: @Composable ColumnScope.() -> Unit = {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = konten)
    }
    if (onClick == null) OutlinedCard(modifier.fillMaxWidth(), colors = warna, border = garis, content = isi)
    else OutlinedCard(onClick, modifier.fillMaxWidth(), colors = warna, border = garis, content = isi)
}

// Label di kiri, nilai di kanan. Misalnya "Anggaran   Rp 12.500.000"
@Composable
fun BarisInfo(label: String, nilai: String, tebal: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            nilai,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (tebal) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// Teks keterangan yang lebih kecil dan redup, misalnya "AMD · CPU"
@Composable
fun TeksKeterangan(teks: String, modifier: Modifier = Modifier) {
    Text(teks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
}

@Composable
fun LabelKecil(teks: String) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.extraSmall) {
        Text(teks, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
    }
}

// Ruang kosong di bawah daftar, supaya kartu terakhir tidak tertutup tombol +
val JarakDaftar = PaddingValues(top = 8.dp, bottom = 88.dp)

// Tombol + berwarna emas pada setiap daftar
@Composable
fun TombolTambah(deskripsi: String, onClick: () -> Unit) {
    FloatingActionButton(onClick = onClick, containerColor = Emas, contentColor = Navy) {
        Icon(Icons.Default.Add, contentDescription = deskripsi)
    }
}

// ===== Penanda status: teks + ikon, bukan hanya warna (REQ-48) =====

@Composable
fun PenandaStatus(status: String, modifier: Modifier = Modifier) {
    val (ikon, warna) = when (status) {
        "COCOK", "KOMPATIBEL", "SESUAI_ANGGARAN" -> Icons.Default.CheckCircle to MaterialTheme.colorScheme.tertiary
        "PERINGATAN" -> Icons.Default.Warning to if (isSystemInDarkTheme()) OranyeTerang else Oranye
        "BELUM_DAPAT_DIPERIKSA" -> Icons.AutoMirrored.Filled.HelpOutline to MaterialTheme.colorScheme.outline
        else -> Icons.Default.Error to MaterialTheme.colorScheme.error
    }
    PenandaWarna(labelStatus(status), ikon, warna, modifier)
}

// Ikon dan teks di atas latar tipis dengan warna yang sama
@Composable
fun PenandaWarna(teks: String, ikon: ImageVector, warna: Color, modifier: Modifier = Modifier) {
    Surface(color = warna.copy(alpha = 0.12f), shape = MaterialTheme.shapes.extraSmall, modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(ikon, contentDescription = null, tint = warna, modifier = Modifier.size(14.dp))
            Text(teks, color = warna, style = MaterialTheme.typography.labelMedium)
        }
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
