package com.example.rigplanner_finalproject.modeldata

// Berkas hasil ekspor yang tampil di layar "File Tersimpan" (REQ-70)
data class DataBerkas(
    val nama: String,
    val jenis: String,      // "CSV" atau "TXT"
    val ukuranByte: Long,
    val tanggal: Long        // waktu terakhir diubah (milidetik)
)

// Isi berkas yang dibaca (REQ-71): CSV jadi tabel, TXT jadi teks
sealed interface IsiBerkas {
    data class Tabel(val baris: List<List<String>>) : IsiBerkas
    data class Teks(val isi: String) : IsiBerkas
}

enum class FormatEkspor(val ekstensi: String) {
    TXT("txt"), CSV("csv")
}
