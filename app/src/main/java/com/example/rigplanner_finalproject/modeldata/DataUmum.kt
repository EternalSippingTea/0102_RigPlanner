package com.example.rigplanner_finalproject.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Bentuk respons berhasil dari backend: { message?, data, pagination? }
@Serializable
data class ResponseData<T>(
    val message: String? = null,
    val data: T,
    val pagination: Pagination? = null
)

// Respons tanpa data, misalnya setelah hapus: { message }
@Serializable
data class ResponsePesan(
    val message: String = ""
)

@Serializable
data class Pagination(
    val page: Int = 1,
    @SerialName("page_size") val pageSize: Int = 20,
    @SerialName("total_items") val totalItems: Int = 0,
    @SerialName("total_pages") val totalPages: Int = 0
)

// Bentuk respons galat dari backend: { code, message, errors? }
// errors berisi pesan per kolom, misalnya { "email": "Format email tidak valid." }
@Serializable
data class ErrorResponse(
    val code: String = "",
    val message: String = "",
    val errors: Map<String, String> = emptyMap()
)

// Pilihan tetap (Kamus Data A.5.7). nilai = yang dikirim ke backend, label = yang tampil di layar
enum class Prioritas(val label: String) {
    TINGGI("Tinggi"), SEDANG("Sedang"), RENDAH("Rendah");

    companion object {
        fun label(nilai: String) = entries.find { it.name == nilai }?.label ?: nilai
    }
}

enum class Tujuan(val label: String) {
    GAMING_KOMPETITIF("Gaming Kompetitif"),
    GAMING_AAA("Gaming AAA"),
    GAMING_STREAMING("Gaming dan Streaming"),
    LAINNYA("Lainnya");

    companion object {
        fun label(nilai: String) = entries.find { it.name == nilai }?.label ?: nilai
    }
}

// Kode status dari backend -> teks yang tampil di layar dan di berkas ekspor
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

val DAFTAR_KATEGORI = listOf("CPU", "Motherboard", "RAM", "GPU", "Storage", "PSU", "Case", "CPU Cooler")
