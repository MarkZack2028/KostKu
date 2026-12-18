package com.kostku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
    surfaceContainerLow = DarkBackground,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnSurface,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceVariant = LightBackground,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = LightKostKuColors.menunggak,
    errorContainer = LightKostKuColors.menunggakContainer,
    surfaceContainerLow = LightBackground,
)

private val LocalKostKuColors = staticCompositionLocalOf { LightKostKuColors }

/** Warna status tagihan dan elemen semantik lain dari desain. */
val MaterialTheme.kostColors: KostKuColors
    @Composable
    @ReadOnlyComposable
    get() = LocalKostKuColors.current

@Composable
fun KostKuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
