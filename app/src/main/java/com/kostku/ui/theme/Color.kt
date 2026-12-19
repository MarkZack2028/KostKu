package com.kostku.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Token warna dari Figma (DESIGN.md §2). Nilai diambil dari `get_design_context` frame
 * 62:5 (Beranda, terang) dan 62:9282 (15d, gelap). Layar tidak boleh menulis hex sendiri.
 */

// ---- Terang ----
internal val LightPrimary = Color(0xFF176B50)
internal val LightPrimaryContainer = Color(0xFFDCECE2)

/** Warna ikon di atas wadah primer (ikon aksi cepat di Beranda). */
internal val LightOnPrimaryContainer = Color(0xFF0F4B37)
internal val LightBackground = Color(0xFFF7F8F5)
internal val LightSurface = Color(0xFFFFFFFF)
internal val LightOnSurface = Color(0xFF202923)
internal val LightOnSurfaceVariant = Color(0xFF56615B)
internal val LightOutline = Color(0xFFD3DBD5)

// ---- Gelap (hanya terbaca dari 15d) ----
internal val DarkPrimary = Color(0xFF176B50)
internal val DarkBackground = Color(0xFF15231D)
internal val DarkSurface = Color(0xFF1D2D26)
internal val DarkOnSurface = Color(0xFFD8E9E1)
internal val DarkOutline = Color(0xFF304138)

/** Tombol sekunder tema gelap; terbaca dari tombol "Mode Terang" yang tidak terpilih di 15d. */
internal val DarkPrimaryContainer = Color(0xFF304138)

/** Warna status tagihan dan elemen semantik di luar skema Material 3. */
@Immutable
data class KostKuColors(
    val menunggak: Color,
    val menunggakContainer: Color,
    val jatuhTempo: Color,
    val jatuhTempoContainer: Color,
    /** Latar badge "BELUM". Sedikit berbeda dari [jatuhTempoContainer] di desain. */
    val belumContainer: Color,
    val lunas: Color,
    val lunasContainer: Color,
    val notifBadge: Color,
    val onNotifBadge: Color,
    /** Border kartu: [outline] pada alfa 50%. */
    val borderKartu: Color,
    /** Garis bawah header: [outline] pada alfa 40%. */
    val borderHeader: Color,
    /** Garis atas navigasi bawah: [outline] pada alfa 60%. */
    val borderNavigasi: Color,
    /** Bayangan kartu: hitam pada alfa 5%. */
    val bayangan: Color,
)

internal val LightKostKuColors = KostKuColors(
    menunggak = Color(0xFF8C211E),
    menunggakContainer = Color(0xFFFBE5E4),
    jatuhTempo = Color(0xFF7A4B08),
    jatuhTempoContainer = Color(0xFFFDF1DC),
    belumContainer = Color(0xFFFAEFDA),
    lunas = Color(0xFF115C38),
    lunasContainer = Color(0xFFDDF3E8),
    notifBadge = Color(0xFFD9534F),
    onNotifBadge = Color(0xFF171717),
    borderKartu = LightOutline.copy(alpha = 0.50f),
    borderHeader = LightOutline.copy(alpha = 0.40f),
    borderNavigasi = LightOutline.copy(alpha = 0.60f),
    bayangan = Color.Black.copy(alpha = 0.05f),
)

/**
 * Warna status untuk tema gelap belum terbaca dari Figma (15d tidak memuat badge status),
 * jadi sementara sama dengan tema terang. Perlu frame gelap yang memuat badge.
 */
internal val DarkKostKuColors = LightKostKuColors.copy(
    borderKartu = DarkOutline.copy(alpha = 0.50f),
    borderHeader = DarkOutline.copy(alpha = 0.40f),
    borderNavigasi = DarkOutline.copy(alpha = 0.60f),
)
