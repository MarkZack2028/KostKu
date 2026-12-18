package com.kostku.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kostku.R

/**
 * Tipografi dari Figma (DESIGN.md §2). Dua keluarga font, keduanya variabel (OFL):
 * Wix Madefor Display untuk judul dan angka, Instrument Sans untuk teks lain.
 * Variasi bobot hanya berlaku di API 26+; di API 24-25 semua bobot tampil Regular.
 */
@OptIn(ExperimentalTextApi::class)
private fun variabel(resId: Int, bobot: FontWeight) = Font(
    resId = resId,
    weight = bobot,
    variationSettings = FontVariation.Settings(FontVariation.weight(bobot.weight)),
)

val WixMadefor = FontFamily(
    variabel(R.font.wix_madefor_display, FontWeight.SemiBold),
    variabel(R.font.wix_madefor_display, FontWeight.Bold),
)

val InstrumentSans = FontFamily(
    variabel(R.font.instrument_sans, FontWeight.Normal),
    variabel(R.font.instrument_sans, FontWeight.SemiBold),
)

val Typography = Typography(
    // Judul layar tab, mis. "Tagihan Penghuni" (24/30, Wix Bold).
    headlineMedium = TextStyle(
        fontFamily = WixMadefor, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.3).sp,
    ),
    // Judul layar bertombol kembali, mis. "Check-in Penghuni" (20/26, Wix Bold).
    headlineSmall = TextStyle(
        fontFamily = WixMadefor, fontWeight = FontWeight.Bold,
        fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp,
    ),
    // Angka besar di kartu ringkasan, mis. "Rp12.000.000" (18/24, Wix SemiBold).
    titleLarge = TextStyle(
        fontFamily = WixMadefor, fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = (-0.1).sp,
    ),
    // Judul section, mis. "Aksi Cepat", dan nilai uang di kartu (16/22, Instrument SemiBold).
    titleMedium = TextStyle(
        fontFamily = InstrumentSans, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 22.sp,
    ),
    // Judul kartu, mis. "Dimas • Kamar 03" di Beranda (14/20, Instrument SemiBold).
    titleSmall = TextStyle(
        fontFamily = InstrumentSans, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    // Teks isi dan isi input (14/20, Instrument Regular).
    bodyMedium = TextStyle(
        fontFamily = InstrumentSans, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    // Keterangan, mis. "Jatuh tempo: 01 Desember 2026" (12/16, Instrument Regular).
    bodySmall = TextStyle(
        fontFamily = InstrumentSans, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.1.sp,
    ),
    // Tombol utama, mis. "Simpan & Check-in" (14/20, Instrument SemiBold).
    labelLarge = TextStyle(
        fontFamily = InstrumentSans, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp,
    ),
    // Label form, badge, chip, tab navigasi, tombol kecil (12/16, Instrument SemiBold).
    labelMedium = TextStyle(
        fontFamily = InstrumentSans, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp,
    ),
)

/** Gaya teks di luar peran Material 3. */
object KostKuTextStyles {
    /** Angka di kartu ringkasan Tagihan, mis. "15", "11" (16/22, Wix SemiBold). */
    val AngkaSedang = TextStyle(
        fontFamily = WixMadefor, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 22.sp,
    )
}
