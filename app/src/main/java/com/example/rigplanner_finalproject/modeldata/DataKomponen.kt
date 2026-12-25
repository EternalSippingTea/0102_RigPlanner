package com.example.rigplanner_finalproject.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class DataKomponen(
    val id: Int,
    val category: String,
    @SerialName("user_id") val userId: Int? = null,
    val name: String,
    val brand: String,
    val price: Long,
    // Spesifikasi berbeda per kategori, jadi disimpan sebagai objek JSON bebas
    val specs: JsonObject? = null,
    val description: String? = null,
    @SerialName("is_custom") val isCustom: Boolean = false
)

// Isi teks dari satu field spesifikasi, misalnya specs["socket"] -> "AM5"
fun DataKomponen.spec(key: String): String =
    specs?.get(key)?.jsonPrimitive?.contentOrNull ?: "-"

@Serializable
data class KomponenRequest(
    val category: String,
    val name: String,
    val brand: String,
    val price: Long?,
    val description: String?,
    val specs: Map<String, JsonPrimitive>
)

// ===== Field spesifikasi per kategori (Kamus Data A.5.7) =====

// pilihan kosong = isian bebas; isAngka = keyboard angka
data class FieldSpesifikasi(
    val key: String,
    val label: String,
    val isAngka: Boolean = false,
    val pilihan: List<String> = emptyList()
)

val FIELD_SPESIFIKASI: Map<String, List<FieldSpesifikasi>> = mapOf(
    "CPU" to listOf(
        FieldSpesifikasi("socket", "Socket"),
        FieldSpesifikasi("tdp_watt", "TDP (watt)", isAngka = true)
    ),
    "Motherboard" to listOf(
        FieldSpesifikasi("socket", "Socket"),
        FieldSpesifikasi("ram_type", "Tipe RAM", pilihan = listOf("DDR4", "DDR5")),
        FieldSpesifikasi("form_factor", "Form factor", pilihan = listOf("ATX", "mATX", "ITX"))
    ),
    "RAM" to listOf(
        FieldSpesifikasi("ram_type", "Tipe RAM", pilihan = listOf("DDR4", "DDR5")),
        FieldSpesifikasi("capacity_gb", "Kapasitas per keping (GB)", isAngka = true)
    ),
    "GPU" to listOf(
        FieldSpesifikasi("tdp_watt", "TDP (watt)", isAngka = true),
        FieldSpesifikasi("length_mm", "Panjang (mm)", isAngka = true)
    ),
    "Storage" to listOf(
        FieldSpesifikasi("storage_type", "Jenis", pilihan = listOf("SSD", "HDD")),
        FieldSpesifikasi("capacity_gb", "Kapasitas (GB)", isAngka = true)
    ),
    "PSU" to listOf(FieldSpesifikasi("wattage", "Daya (watt)", isAngka = true)),
    "Case" to listOf(FieldSpesifikasi("max_gpu_length_mm", "Panjang GPU maks (mm)", isAngka = true)),
    "CPU Cooler" to emptyList()
)

// ===== Model untuk UI =====

data class UIStateFormKomponen(
    val category: String = "CPU",
    val name: String = "",
    val brand: String = "",
    val price: String = "",
    val description: String = "",
    val specs: Map<String, String> = emptyMap(),
    val errors: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false
)

fun DataKomponen.toUiStateForm() = UIStateFormKomponen(
    category = category,
    name = name,
    brand = brand,
    price = price.toString(),
    description = description ?: "",
    specs = FIELD_SPESIFIKASI[category].orEmpty().associate { it.key to spec(it.key).takeIf { v -> v != "-" }.orEmpty() }
)

fun UIStateFormKomponen.toKomponenRequest() = KomponenRequest(
    category = category,
    name = name.trim(),
    brand = brand.trim(),
    price = price.toLongOrNull(),
    description = description.trim().ifBlank { null },
    // Hanya kirim field milik kategori yang dipilih; angka dikirim sebagai angka
    specs = FIELD_SPESIFIKASI[category].orEmpty().associate { field ->
        val nilai = specs[field.key].orEmpty().trim()
        field.key to (if (field.isAngka) JsonPrimitive(nilai.toIntOrNull()) else JsonPrimitive(nilai))
    }
)
