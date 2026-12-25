package com.example.rigplanner_finalproject.modeldata

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val lokalIndonesia = Locale.forLanguageTag("id-ID")

// Contoh: 12500000 -> "Rp 12.500.000"
fun formatRupiah(nilai: Long): String {
    val angka = NumberFormat.getNumberInstance(lokalIndonesia).format(kotlin.math.abs(nilai))
    return if (nilai < 0) "-Rp $angka" else "Rp $angka"
}

// Contoh: 2048 -> "2,0 KB"
fun formatUkuran(byte: Long): String = when {
    byte < 1024 -> "$byte B"
    byte < 1024 * 1024 -> String.format(lokalIndonesia, "%.1f KB", byte / 1024.0)
    else -> String.format(lokalIndonesia, "%.1f MB", byte / (1024.0 * 1024.0))
}

fun formatTanggal(milidetik: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", lokalIndonesia).format(Date(milidetik))
