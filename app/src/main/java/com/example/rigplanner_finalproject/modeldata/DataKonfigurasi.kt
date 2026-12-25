package com.example.rigplanner_finalproject.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Item pada GET /builds (daftar konfigurasi, REQ-28)
@Serializable
data class DataKonfigurasi(
    val id: Int,
    val name: String,
    val purpose: String,
    val budget: Long,
    val description: String? = null,
    @SerialName("total_price") val totalPrice: Long = 0,
    @SerialName("item_count") val itemCount: Int = 0,
    @SerialName("budget_status") val budgetStatus: String = "",
    @SerialName("compatibility_status") val compatibilityStatus: String = ""
)

// GET /builds/:id (REQ-29)
@Serializable
data class DetailKonfigurasi(
    val id: Int,
    val name: String,
    val purpose: String,
    val budget: Long,
    val description: String? = null,
    val items: List<ItemKonfigurasi> = emptyList(),
    val summary: RingkasanKonfigurasi,
    val notes: List<DataCatatan> = emptyList()
)

// Komponen terpasang (REQ-35)
@Serializable
data class ItemKonfigurasi(
    val id: Int,
    @SerialName("component_id") val componentId: Int,
    val category: String,
    val quantity: Int,
    val component: DataKomponen
) {
    val subtotal: Long get() = component.price * quantity
}

// GET /builds/:id/summary (REQ-41 s.d. REQ-50)
@Serializable
data class RingkasanKonfigurasi(
    val budget: Long,
    @SerialName("total_price") val totalPrice: Long,
    val difference: Long,
    @SerialName("budget_status") val budgetStatus: String,
    @SerialName("budget_message") val budgetMessage: String,
    @SerialName("compatibility_status") val compatibilityStatus: String,
    val rules: List<AturanKompatibilitas> = emptyList(),
    val disclaimer: String = ""
)

@Serializable
data class AturanKompatibilitas(
    val code: String,
    val title: String,
    val status: String,
    val message: String
)

@Serializable
data class KonfigurasiRequest(
    val name: String,
    val purpose: String,
    val budget: Long?,
    val description: String?
)

@Serializable
data class ItemRequest(
    @SerialName("component_id") val componentId: Int? = null,
    val quantity: Int? = null
)

// ===== Model untuk UI =====

data class UIStateFormKonfigurasi(
    val name: String = "",
    val purpose: String = Tujuan.GAMING_AAA.name,
    val budget: String = "",
    val description: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false
)

fun DetailKonfigurasi.toUiStateForm() = UIStateFormKonfigurasi(
    name = name,
    purpose = purpose,
    budget = budget.toString(),
    description = description ?: ""
)

fun UIStateFormKonfigurasi.toKonfigurasiRequest() = KonfigurasiRequest(
    name = name.trim(),
    purpose = purpose,
    budget = budget.toLongOrNull(),
    description = description.trim().ifBlank { null }
)
