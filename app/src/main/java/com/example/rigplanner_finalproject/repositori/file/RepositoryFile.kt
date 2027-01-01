package com.example.rigplanner_finalproject.repositori.file

import android.content.Context
import com.example.rigplanner_finalproject.modeldata.DataBerkas
import com.example.rigplanner_finalproject.modeldata.DataWishlist
import com.example.rigplanner_finalproject.modeldata.DetailKonfigurasi
import com.example.rigplanner_finalproject.modeldata.FormatEkspor
import com.example.rigplanner_finalproject.modeldata.IsiBerkas
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.modeldata.Tujuan
import com.example.rigplanner_finalproject.modeldata.formatRupiah
import com.example.rigplanner_finalproject.modeldata.labelStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Fitur 3.8: ekspor ke .txt / .csv dan membaca berkas di direktori khusus aplikasi
interface RepositoryFile {
    suspend fun eksporKonfigurasi(detail: DetailKonfigurasi, format: FormatEkspor): File
    suspend fun eksporWishlist(daftar: List<DataWishlist>, format: FormatEkspor): File
    suspend fun daftarBerkas(): List<DataBerkas>
    suspend fun bacaBerkas(nama: String): IsiBerkas
    suspend fun hapusBerkas(nama: String)
}

class LokalRepositoryFile(context: Context, private val emailAktif: Flow<String>) : RepositoryFile {

    // REQ-68: direktori khusus aplikasi (Android/data/<paket>/files/ekspor)
    private val folderEkspor: File = context.getExternalFilesDir("ekspor") ?: File(context.filesDir, "ekspor")

    // Setiap akun punya folder sendiri, supaya berkas akun lain di HP yang sama tidak terlihat
    private suspend fun folderAkun(): File {
        val email = emailAktif.first()
        check(email.isNotBlank()) { "Sesi berakhir. Silakan login kembali." }
        return File(folderEkspor, email.replace(Regex("[^A-Za-z0-9@._+-]"), "_")).apply { mkdirs() }
    }

    private val batasUkuran = 1024 * 1024L // REQ-72: maksimal 1 MB

    // REQ-74: semua operasi berkas dijalankan di Dispatchers.IO (bukan thread utama)

    override suspend fun eksporKonfigurasi(detail: DetailKonfigurasi, format: FormatEkspor) = withContext(Dispatchers.IO) {
        val isi = when (format) {
            FormatEkspor.CSV -> csvKonfigurasi(detail)
            FormatEkspor.TXT -> txtKonfigurasi(detail)
        }
        tulis("konfigurasi", format, isi)
    }

    override suspend fun eksporWishlist(daftar: List<DataWishlist>, format: FormatEkspor) = withContext(Dispatchers.IO) {
        val isi = when (format) {
            FormatEkspor.CSV -> csvWishlist(daftar)
            FormatEkspor.TXT -> txtWishlist(daftar)
        }
        tulis("wishlist", format, isi)
    }

    override suspend fun daftarBerkas() = withContext(Dispatchers.IO) {
        folderAkun().listFiles { f -> f.extension == "csv" || f.extension == "txt" }
            .orEmpty()
            .sortedByDescending { it.lastModified() }
            .map { DataBerkas(it.name, it.extension.uppercase(), it.length(), it.lastModified()) }
    }

    override suspend fun bacaBerkas(nama: String): IsiBerkas = withContext(Dispatchers.IO) {
        val berkas = File(folderAkun(), nama)

        // REQ-72: validasi ekstensi, ukuran, dan encoding
        require(berkas.extension == "csv" || berkas.extension == "txt") { "Hanya berkas .csv atau .txt yang dapat dibaca." }
        require(berkas.exists()) { "Berkas tidak ditemukan." }
        require(berkas.length() <= batasUkuran) { "Ukuran berkas melebihi 1 MB." }

        val teks = try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(berkas.readBytes()))
                .toString()
                .removePrefix("﻿")
        } catch (e: Exception) {
            throw IllegalArgumentException("Isi berkas bukan teks UTF-8 yang valid.")
        }

        if (berkas.extension == "csv") IsiBerkas.Tabel(parseCsv(teks)) else IsiBerkas.Teks(teks)
    }

    override suspend fun hapusBerkas(nama: String) {
        withContext(Dispatchers.IO) { File(folderAkun(), nama).delete() }
    }

    // REQ-68 dan REQ-69: nama rigplanner_<jenis>_<yyyyMMdd_HHmmss>.<ekstensi>.
    // Ditulis ke berkas sementara dulu, lalu di-rename, supaya tidak ada berkas setengah jadi.
    private suspend fun tulis(jenis: String, format: FormatEkspor, isi: String): File {
        val waktu = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val folder = folderAkun()
        val tujuan = File(folder, "rigplanner_${jenis}_$waktu.${format.ekstensi}")
        val sementara = File(folder, tujuan.name + ".tmp")
        try {
            sementara.writeText(isi, Charsets.UTF_8)
            if (!sementara.renameTo(tujuan)) error("Gagal menyimpan berkas.")
        } finally {
            sementara.delete()
        }
        return tujuan
    }

    // ===== Isi CSV dan TXT (REQ-64, REQ-65, REQ-67) =====

    private fun csvKonfigurasi(d: DetailKonfigurasi): String = buildString {
        barisCsv(listOf("Kategori", "Nama", "Merek", "Harga Satuan", "Jumlah", "Subtotal"))
        d.items.forEach {
            barisCsv(listOf(it.category, it.component.name, it.component.brand, it.component.price.toString(), it.quantity.toString(), it.subtotal.toString()))
        }
        barisCsv(listOf("", "", "", "", "Total", d.summary.totalPrice.toString()))
        barisCsv(listOf("", "", "", "", "Anggaran", d.budget.toString()))
        barisCsv(listOf("", "", "", "", "Selisih", d.summary.difference.toString()))
        barisCsv(emptyList())
        barisCsv(listOf("Konfigurasi", d.name))
        barisCsv(listOf("Tujuan", Tujuan.label(d.purpose)))
        barisCsv(listOf("Kompatibilitas", labelStatus(d.summary.compatibilityStatus)))
        d.summary.rules.forEach { barisCsv(listOf(it.code, it.title, labelStatus(it.status), it.message)) }
    }

    private fun txtKonfigurasi(d: DetailKonfigurasi): String = buildString {
        appendLine("RINGKASAN KONFIGURASI - RigPlanner")
        appendLine("==================================")
        appendLine("Nama     : ${d.name}")
        appendLine("Tujuan   : ${Tujuan.label(d.purpose)}")
        appendLine("Anggaran : ${formatRupiah(d.budget)}")
        appendLine()
        appendLine("KOMPONEN")
        d.items.forEach {
            appendLine("- [${it.category}] ${it.component.brand} ${it.component.name}")
            appendLine("  ${formatRupiah(it.component.price)} x ${it.quantity} = ${formatRupiah(it.subtotal)}")
        }
        appendLine()
        appendLine("Total biaya : ${formatRupiah(d.summary.totalPrice)}")
        appendLine("Status      : ${d.summary.budgetMessage}")
        appendLine()
        appendLine("KOMPATIBILITAS: ${labelStatus(d.summary.compatibilityStatus)}")
        d.summary.rules.forEach {
            appendLine("- ${it.code} ${it.title}: ${labelStatus(it.status)}")
            appendLine("  ${it.message}")
        }
        appendLine()
        appendLine(d.summary.disclaimer)
    }

    private fun csvWishlist(daftar: List<DataWishlist>): String = buildString {
        barisCsv(listOf("Nama", "Merek", "Kategori", "Harga Katalog", "Target Harga", "Prioritas", "Catatan"))
        daftar.forEach {
            barisCsv(listOf(it.component.name, it.component.brand, it.component.category, it.component.price.toString(), it.targetPrice.toString(), Prioritas.label(it.priority), it.notes.orEmpty()))
        }
    }

    private fun txtWishlist(daftar: List<DataWishlist>): String = buildString {
        appendLine("DAFTAR WISHLIST - RigPlanner")
        appendLine("============================")
        daftar.forEach {
            appendLine("- ${it.component.brand} ${it.component.name} (${it.component.category})")
            appendLine("  Harga katalog : ${formatRupiah(it.component.price)}")
            appendLine("  Target harga  : ${formatRupiah(it.targetPrice)}")
            appendLine("  Prioritas     : ${Prioritas.label(it.priority)}")
            if (!it.notes.isNullOrBlank()) appendLine("  Catatan       : ${it.notes}")
        }
    }

    // Nilai yang mengandung koma, kutip, atau baris baru diapit tanda kutip ganda
    private fun StringBuilder.barisCsv(kolom: List<String>) {
        append(kolom.joinToString(",") { nilai ->
            if (nilai.any { it == ',' || it == '"' || it == '\n' }) "\"" + nilai.replace("\"", "\"\"") + "\"" else nilai
        })
        append("\r\n")
    }

    private fun parseCsv(teks: String): List<List<String>> {
        val hasil = mutableListOf<List<String>>()
        var baris = mutableListOf<String>()
        val sel = StringBuilder()
        var dalamKutip = false
        var i = 0
        while (i < teks.length) {
            val c = teks[i]
            when {
                dalamKutip && c == '"' && teks.getOrNull(i + 1) == '"' -> { sel.append('"'); i++ }
                c == '"' -> dalamKutip = !dalamKutip
                !dalamKutip && c == ',' -> { baris.add(sel.toString()); sel.clear() }
                !dalamKutip && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && teks.getOrNull(i + 1) == '\n') i++
                    baris.add(sel.toString()); sel.clear()
                    hasil.add(baris); baris = mutableListOf()
                }
                else -> sel.append(c)
            }
            i++
        }
        if (sel.isNotEmpty() || baris.isNotEmpty()) { baris.add(sel.toString()); hasil.add(baris) }
        return hasil
    }
}
