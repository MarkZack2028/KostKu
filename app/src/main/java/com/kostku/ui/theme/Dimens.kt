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

    /** Jarak label ke input, juga padding dalam badge status. */
    val JarakMini = 4.dp
    val TinggiInput = 46.dp
    val TinggiTombol = 44.dp
    val UkuranTombolKembali = 40.dp

    /** Ruang kosong di akhir daftar agar item terakhir tidak tertutup floating action button. */
    val RuangBawahFab = 88.dp

    /** Tebal border kartu, input, chip, dan garis pemisah. */
    val TebalBorder = 1.dp

    /** Bayangan kartu: offset 1, blur 1 (hitam 5%), lihat `KostKuColors.bayangan`. */
    val ElevasiKartu = 1.dp

    /** Ukuran sentuh minimum aksesibilitas Android. */
    val UkuranSentuhMinimum = 48.dp
}
