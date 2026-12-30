package com.example.rigplanner_finalproject.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// primary = tombol dan tautan, secondaryContainer = pilihan aktif, tertiary = status baik
private val LightColorScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoMuda,
    onPrimaryContainer = Navy,
    secondary = Indigo,
    onSecondary = Color.White,
    secondaryContainer = EmasMuda,
    onSecondaryContainer = Navy,
    tertiary = Hijau,
    onTertiary = Color.White,
    error = Merah,
    onError = Color.White,
    background = LatarTerang,
    onBackground = TeksTerang,
    surface = Color.White,
    onSurface = TeksTerang,
    surfaceVariant = IndigoMuda,
    onSurfaceVariant = TeksRedupTerang,
    surfaceTint = Indigo,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = IndigoMuda,
    outline = TeksRedupTerang,
    outlineVariant = GarisTerang,
    inverseSurface = Navy,
    inverseOnSurface = Color.White,
    inversePrimary = Emas
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoTerang,
    onPrimary = Navy,
    primaryContainer = GarisGelap,
    onPrimaryContainer = TeksGelap,
    secondary = IndigoTerang,
    onSecondary = Navy,
    secondaryContainer = Emas,
    onSecondaryContainer = Navy,
    tertiary = HijauTerang,
    onTertiary = Navy,
    error = MerahTerang,
    onError = Navy,
    background = LatarGelap,
    onBackground = TeksGelap,
    surface = KartuGelap,
    onSurface = TeksGelap,
    surfaceVariant = GarisGelap,
    onSurfaceVariant = TeksRedupGelap,
    surfaceTint = IndigoTerang,
    surfaceContainerLowest = LatarGelap,
    surfaceContainerLow = KartuGelap,
    surfaceContainer = KartuGelap,
    surfaceContainerHigh = KartuGelap,
    surfaceContainerHighest = GarisGelap,
    outline = TeksRedupGelap,
    outlineVariant = GarisGelap,
    inverseSurface = TeksGelap,
    inverseOnSurface = Navy,
    inversePrimary = Indigo
)

private val Bentuk = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

// Warna dinamis (mengikuti wallpaper) sengaja tidak dipakai, supaya tampilan sama di semua HP
@Composable
fun RigPlannerFinalProjectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        shapes = Bentuk,
        typography = Typography,
        content = content
    )
}
