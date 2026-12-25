package com.example.rigplanner_finalproject.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataWishlist(
    val id: Int,
    @SerialName("component_id") val componentId: Int,
    @SerialName("target_price") val targetPrice: Long,
    val priority: String,
    val notes: String? = null,
    val component: DataKomponen,
    // true jika harga katalog <= target harga (REQ-53)
    @SerialName("below_target") val belowTarget: Boolean = false
)

@Serializable
data class WishlistRequest(
    @SerialName("component_id") val componentId: Int? = null,
    @SerialName("target_price") val targetPrice: Long?,
    val priority: String,
    val notes: String?
)

// ===== Model untuk UI =====

data class UIStateFormWishlist(
    val componentId: Int? = null,
    val namaKomponen: String = "",
    val hargaKatalog: Long = 0,
    val targetPrice: String = "",
    val priority: String = Prioritas.SEDANG.name,
    val notes: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false
)

fun DataWishlist.toUiStateForm() = UIStateFormWishlist(
    componentId = componentId,
    namaKomponen = "${component.brand} ${component.name}",
    hargaKatalog = component.price,
    targetPrice = targetPrice.toString(),
    priority = priority,
    notes = notes ?: ""
)

fun UIStateFormWishlist.toWishlistRequest(isBaru: Boolean) = WishlistRequest(
    componentId = if (isBaru) componentId else null,
    targetPrice = targetPrice.toLongOrNull(),
    priority = priority,
    notes = notes.trim().ifBlank { null }
)
