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

    /** Navigasi bawah datar: garis pemisah menggantikan bayangan tonal. */
    val TanpaElevasi = 0.dp

    /** Jarak antar-kartu dalam satu baris dan padding dalam baris aktivitas. */
    val JarakSedang = 12.dp

    /** Jarak antar-section di layar utama. */
    val JarakSection = 20.dp

    /** Garis tengah pada ukuran ikon di desain. */
    val UkuranIkonPil = 14.dp
    val UkuranIkonKecil = 18.dp
    val UkuranIkon = 20.dp
    val UkuranIkonNavigasi = 22.dp

    /** Kotak ikon persegi bersudut (ringkasan kamar) dan ikon bulat (aksi cepat, aktivitas). */
    val UkuranKotakIkon = 40.dp
    val UkuranIkonBulat = 36.dp

    /** Tombol bulat lonceng di header Beranda, dan badge angkanya. */
    val UkuranLonceng = 44.dp
    val TinggiMinBadgeNotif = 20.dp
    val PaddingBadgeNotif = 6.dp
    val GeserBadgeNotif = 4.dp

    /** Tinggi kartu ringkasan kamar dan kartu aksi cepat di Beranda. */
    val TinggiKartuRingkasan = 66.dp
    val TinggiKartuAksi = 62.dp

    /** Padding dalam kartu: Figma menulis 17 (border 1 + padding 16). */
    val PaddingKartu = 17.dp

    /** Padding dalam kartu kecil di Beranda (kartu ringkasan kamar dan aksi cepat). */
    val PaddingKartuKecil = 13.dp

    /** Lebar dan tinggi minimum satu kotak di denah kamar (tiga kolom di ponsel 360 dp). */
    val UkuranKotakDenah = 100.dp

    /** Ukuran sentuh minimum aksesibilitas Android. */
    val UkuranSentuhMinimum = 48.dp

    /** Tinggi pratinjau foto bukti pembayaran di form dan layar detail */
    val TinggiPratinjauFoto = 180.dp
    val TinggiMaksFotoDetail = 320.dp
}
