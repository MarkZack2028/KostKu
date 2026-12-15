package com.kostku.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Token ukuran dari desain Figma (DESIGN.md §2). Layar tidak boleh menulis ukuran langsung;
 * pakai token ini. Token warna, font, dan radius menyusul setelah dibaca dari Figma Dev Mode.
 */
object Dimens {
    val MarginLayar = 16.dp
    val Jarak = 16.dp
    val JarakKecil = 8.dp
    val TinggiInput = 46.dp
    val TinggiTombol = 44.dp
    val UkuranTombolKembali = 40.dp

    /** Ukuran sentuh minimum aksesibilitas Android. */
    val UkuranSentuhMinimum = 48.dp
}
