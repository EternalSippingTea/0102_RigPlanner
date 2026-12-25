package com.example.rigplanner_finalproject.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataCatatan(
    val id: Int,
    @SerialName("build_id") val buildId: Int,
    val title: String,
    val content: String? = null,
    val priority: String,
    @SerialName("is_done") val isDone: Boolean = false,
    // Nama konfigurasi (hanya ada pada GET /notes)
    val build: RingkasNamaKonfigurasi? = null
)

@Serializable
data class RingkasNamaKonfigurasi(
    val id: Int,
    val name: String
)

@Serializable
data class CatatanRequest(
    @SerialName("build_id") val buildId: Int? = null,
    val title: String,
    val content: String?,
    val priority: String,
    @SerialName("is_done") val isDone: Boolean? = null
)

// ===== Model untuk UI =====

data class UIStateFormCatatan(
    val buildId: Int? = null,
    val title: String = "",
    val content: String = "",
    val priority: String = Prioritas.SEDANG.name,
    val isDone: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false
)

fun DataCatatan.toUiStateForm() = UIStateFormCatatan(
    buildId = buildId,
    title = title,
    content = content ?: "",
    priority = priority,
    isDone = isDone
)

fun UIStateFormCatatan.toCatatanRequest(isBaru: Boolean) = CatatanRequest(
    buildId = if (isBaru) buildId else null,
    title = title.trim(),
    content = content.trim().ifBlank { null },
    priority = priority,
    isDone = if (isBaru) null else isDone
)
