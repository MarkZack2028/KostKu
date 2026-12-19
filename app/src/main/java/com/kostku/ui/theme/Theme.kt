package com.kostku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color.White,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    // 15d memakai satu warna teks (#D8E9E1) untuk semua tingkat teks.
    onSurfaceVariant = DarkOnSurface,
    surfaceVariant = DarkPrimaryContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    // Latar tombol data di 15d (#15231D), lebih gelap dari kartu.
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkBackground,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurface,
    // Card bawaan Material memakai warna ini; desain memakai warna permukaan (#1D2D26).
    surfaceContainerHighest = DarkSurface,
    // Desain tidak punya warna sekunder/tersier; dipetakan agar tidak ada warna bawaan Material.
    secondary = DarkPrimary,
    onSecondary = Color.White,
    secondaryContainer = DarkPrimaryContainer,
    onSecondaryContainer = DarkOnSurface,
    // Warna status gelap belum terbaca; sementara memakai nilai terang (lihat DarkKostKuColors).
    tertiary = LightKostKuColors.jatuhTempo,
    onTertiary = Color.White,
    tertiaryContainer = LightKostKuColors.jatuhTempoContainer,
    onTertiaryContainer = LightKostKuColors.jatuhTempo,
    error = LightKostKuColors.menunggak,
    onError = Color.White,
    errorContainer = LightKostKuColors.menunggakContainer,
    onErrorContainer = LightKostKuColors.menunggak,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceVariant = LightBackground,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = LightKostKuColors.menunggak,
    onError = Color.White,
    errorContainer = LightKostKuColors.menunggakContainer,
    onErrorContainer = LightKostKuColors.menunggak,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightBackground,
    // Navigasi bawah, dialog, dan Card bawaan Material memakai putih seperti kartu di desain.
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurface,
    surfaceContainerHighest = LightSurface,
    // Desain tidak punya warna sekunder/tersier; dipetakan agar tidak ada warna bawaan Material.
    secondary = LightPrimary,
    onSecondary = Color.White,
    secondaryContainer = LightPrimaryContainer,
    onSecondaryContainer = LightOnSurface,
    tertiary = LightKostKuColors.jatuhTempo,
    onTertiary = Color.White,
    tertiaryContainer = LightKostKuColors.jatuhTempoContainer,
    onTertiaryContainer = LightKostKuColors.jatuhTempo,
)

private val LocalKostKuColors = staticCompositionLocalOf { LightKostKuColors }

/** Warna status tagihan dan elemen semantik lain dari desain. */
val MaterialTheme.kostColors: KostKuColors
    @Composable
    @ReadOnlyComposable
    get() = LocalKostKuColors.current

@Composable
fun KostKuTheme(
    // Selalu terang sampai F-08 menyediakan pilihan Terang/Gelap (Pengaturan.tema). Figma baru punya
    // desain gelap untuk layar Pengaturan, dan warna status gelap belum terbaca, jadi mengikuti
    // tema sistem akan menampilkan layar lain tanpa acuan desain.
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val kostColors = if (darkTheme) DarkKostKuColors else LightKostKuColors

    CompositionLocalProvider(LocalKostKuColors provides kostColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = KostKuShapes,
            content = content
        )
    }
}
