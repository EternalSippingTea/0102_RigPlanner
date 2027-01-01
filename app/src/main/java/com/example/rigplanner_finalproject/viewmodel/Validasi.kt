package com.example.rigplanner_finalproject.viewmodel

import com.example.rigplanner_finalproject.modeldata.DAFTAR_KATEGORI
import com.example.rigplanner_finalproject.modeldata.FIELD_SPESIFIKASI
import com.example.rigplanner_finalproject.modeldata.FieldSpesifikasi
import com.example.rigplanner_finalproject.modeldata.Prioritas
import com.example.rigplanner_finalproject.modeldata.Tujuan
import com.example.rigplanner_finalproject.modeldata.UIStateFormCatatan
import com.example.rigplanner_finalproject.modeldata.UIStateFormKomponen
import com.example.rigplanner_finalproject.modeldata.UIStateFormKonfigurasi
import com.example.rigplanner_finalproject.modeldata.UIStateFormWishlist
import com.example.rigplanner_finalproject.modeldata.UIStateLogin
import com.example.rigplanner_finalproject.modeldata.UIStateRegister
import java.text.NumberFormat
import java.util.Locale

/**
 * Aturan validasi semua formulir, sama dengan folder validations/ di backend.
 * Setiap fungsi cekInput() mengembalikan pesan per kolom, misalnya { "name": "Nama wajib diisi." }.
 * Map kosong = semua input valid. Tidak memakai kelas Android, jadi bisa diuji dengan unit test.
 */

// Batas panjang teks, dipakai juga oleh penghitung karakter di formulir
object BatasInput {
    const val NAMA_PENGGUNA = 100
    const val EMAIL = 150
    const val PASSWORD_BYTE = 72 // bcrypt di backend hanya membaca 72 byte pertama
    const val NAMA_KOMPONEN = 150
    const val MEREK = 50
    const val SOCKET = 50
    const val DESKRIPSI_KOMPONEN = 1000
    const val NAMA_KONFIGURASI = 100
    const val DESKRIPSI_KONFIGURASI = 500
    const val CATATAN_WISHLIST = 500
    const val JUDUL_CATATAN = 100
    const val ISI_CATATAN = 1000
    const val HARGA = 999_999_999_999L
}

private val POLA_EMAIL = Regex("""[A-Za-z0-9+._%\-]+@[A-Za-z0-9][A-Za-z0-9\-]*(\.[A-Za-z0-9][A-Za-z0-9\-]*)+""")

private fun formatAngka(nilai: Long): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nilai)

// ===== Aturan dasar: mengembalikan pesan galat, atau null jika valid =====

private fun cekOpsional(nilai: String, label: String, maks: Int): String? =
    if (nilai.trim().length > maks) "$label maksimal ${formatAngka(maks.toLong())} karakter." else null

private fun cekWajib(nilai: String, label: String, maks: Int): String? =
    if (nilai.isBlank()) "$label wajib diisi." else cekOpsional(nilai, label, maks)

private fun cekEmail(nilai: String): String? {
    val email = nilai.trim()
    return when {
        email.isEmpty() -> "Email wajib diisi."
        email.length > BatasInput.EMAIL || !POLA_EMAIL.matches(email) -> "Format email tidak valid."
        else -> null
    }
}

private fun cekPasswordBaru(nilai: String): String? = when {
    nilai.isBlank() -> "Password wajib diisi."
    nilai.length < 8 || nilai.none { it in 'a'..'z' || it in 'A'..'Z' } || nilai.none { it in '0'..'9' } ->
        "Password minimal 8 karakter dan mengandung huruf serta angka."
    nilai.toByteArray().size > BatasInput.PASSWORD_BYTE -> "Password maksimal ${BatasInput.PASSWORD_BYTE} karakter."
    else -> null
}

private fun cekHarga(nilai: String, label: String): String? {
    // Terlalu banyak digit untuk Long = pasti di atas batas
    val harga = nilai.toLongOrNull() ?: if (semuaAngka(nilai)) Long.MAX_VALUE else 0
    return when {
        harga <= 0 -> "$label harus bilangan bulat lebih dari 0."
        harga > BatasInput.HARGA -> "$label maksimal Rp ${formatAngka(BatasInput.HARGA)}."
        else -> null
    }
}

private fun cekSpesifikasi(field: FieldSpesifikasi, nilai: String): String? = when {
    nilai.isBlank() -> "Wajib diisi."
    field.pilihan.isNotEmpty() ->
        if (nilai in field.pilihan) null else "Harus salah satu dari: ${field.pilihan.joinToString()}."
    field.isAngka -> when {
        semuaAngka(nilai) && nilai.toIntOrNull() == null -> "Angka terlalu besar."
        (nilai.toIntOrNull() ?: 0) <= 0 -> "Harus berupa bilangan bulat lebih dari 0."
        else -> null
    }
    // Backend menghapus spasi sebelum menghitung panjang socket
    nilai.filterNot(Char::isWhitespace).length > BatasInput.SOCKET -> "Maksimal ${BatasInput.SOCKET} karakter."
    else -> null
}

private fun cekPrioritas(nilai: String): String? =
    if (Prioritas.entries.any { it.name == nilai }) null else "Prioritas tidak valid."

private fun semuaAngka(nilai: String) = nilai.isNotEmpty() && nilai.all(Char::isDigit)

private fun MutableMap<String, String>.cek(kolom: String, pesan: String?) {
    if (pesan != null) put(kolom, pesan)
}

// ===== Validasi per formulir =====

fun UIStateLogin.cekInput(): Map<String, String> = buildMap {
    cek("email", cekEmail(email))
    if (password.isBlank()) put("password", "Password wajib diisi.")
}

// REQ-02
fun UIStateRegister.cekInput(): Map<String, String> = buildMap {
    cek("name", cekWajib(name, "Nama", BatasInput.NAMA_PENGGUNA))
    cek("email", cekEmail(email))
    cek("password", cekPasswordBaru(password))
    if (confirmPassword.isEmpty()) put("confirmPassword", "Konfirmasi password wajib diisi.")
    else if (confirmPassword != password) put("confirmPassword", "Konfirmasi password tidak sama.")
}

// REQ-19
fun UIStateFormKomponen.cekInput(): Map<String, String> = buildMap {
    if (category !in DAFTAR_KATEGORI) put("category", "Kategori tidak valid.")
    cek("name", cekWajib(name, "Nama", BatasInput.NAMA_KOMPONEN))
    cek("brand", cekWajib(brand, "Merek", BatasInput.MEREK))
    cek("price", cekHarga(price, "Harga"))
    cek("description", cekOpsional(description, "Deskripsi", BatasInput.DESKRIPSI_KOMPONEN))
    FIELD_SPESIFIKASI[category].orEmpty().forEach { field ->
        cek("specs.${field.key}", cekSpesifikasi(field, specs[field.key].orEmpty().trim()))
    }
}

// REQ-27
fun UIStateFormKonfigurasi.cekInput(): Map<String, String> = buildMap {
    cek("name", cekWajib(name, "Nama konfigurasi", BatasInput.NAMA_KONFIGURASI))
    if (Tujuan.entries.none { it.name == purpose }) put("purpose", "Tujuan tidak valid.")
    cek("budget", cekHarga(budget, "Anggaran"))
    cek("description", cekOpsional(description, "Deskripsi", BatasInput.DESKRIPSI_KONFIGURASI))
}

// REQ-52
fun UIStateFormWishlist.cekInput(): Map<String, String> = buildMap {
    cek("target_price", cekHarga(targetPrice, "Target harga"))
    cek("priority", cekPrioritas(priority))
    cek("notes", cekOpsional(notes, "Catatan", BatasInput.CATATAN_WISHLIST))
}

// REQ-58, REQ-61
fun UIStateFormCatatan.cekInput(): Map<String, String> = buildMap {
    if (buildId == null) put("build_id", "Konfigurasi wajib dipilih.")
    cek("title", cekWajib(title, "Judul", BatasInput.JUDUL_CATATAN))
    cek("content", cekOpsional(content, "Isi", BatasInput.ISI_CATATAN))
    cek("priority", cekPrioritas(priority))
}
