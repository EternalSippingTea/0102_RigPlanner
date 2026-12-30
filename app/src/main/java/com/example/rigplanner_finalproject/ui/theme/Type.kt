package com.example.rigplanner_finalproject.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun teks(ukuran: Int, tinggiBaris: Int, tebal: FontWeight = FontWeight.Normal) =
    TextStyle(fontSize = ukuran.sp, lineHeight = tinggiBaris.sp, fontWeight = tebal)

// Sedikit lebih kecil dari ukuran bawaan Material 3, supaya daftar komponen tidak terasa penuh.
// Memakai sp, jadi tetap mengikuti pengaturan ukuran huruf di HP.
val Typography = Typography(
    headlineMedium = teks(22, 28, FontWeight.Bold),
    headlineSmall = teks(19, 25, FontWeight.SemiBold),
    titleLarge = teks(17, 23, FontWeight.SemiBold),
    titleMedium = teks(15, 20, FontWeight.SemiBold),
    titleSmall = teks(13, 18, FontWeight.SemiBold),
    bodyLarge = teks(14, 20),
    bodyMedium = teks(13, 18),
    bodySmall = teks(12, 16),
    labelLarge = teks(13, 18, FontWeight.Medium),
    labelMedium = teks(12, 16, FontWeight.Medium),
    labelSmall = teks(11, 14, FontWeight.Medium)
)
