package com.kostku.ui.beranda

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Layar 1 Beranda (tab): ringkasan keuangan, kamar, tagihan yang perlu perhatian, dan pembayaran terbaru.
 * Semua tombol hanya menavigasi; tidak ada aksi yang mengubah data dari layar ini.
 */
@Composable
fun BerandaScreen(
    onBukaPengingat: () -> Unit,
    onTambahKamar: () -> Unit,
    onKeDaftarKamar: () -> Unit,
    onKeTagihan: () -> Unit,
    onKeLaporan: () -> Unit,
    onPilihPenghuni: (Long) -> Unit,
    viewModel: BerandaViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BerandaContent(
        uiState = uiState,
        aksi = BerandaAksi(
            onBukaPengingat = onBukaPengingat,
            onTambahKamar = onTambahKamar,
            onCheckIn = onKeDaftarKamar,
            onCatatPembayaran = onKeTagihan,
            onLihatTagihan = onKeTagihan,
            onLihatSemua = onKeTagihan,
            onRiwayat = onKeLaporan,
            onPilihPenghuni = onPilihPenghuni,
        ),
    )
}

/**
 * Tujuan setiap tombol di Beranda. Check-in dan Catat Pembayaran membutuhkan kamar atau penghuni
 * tertentu, jadi keduanya mengarah ke daftar tempat pemilik memilihnya (Kamar dan Tagihan).
 */
data class BerandaAksi(
    val onBukaPengingat: () -> Unit,
    val onTambahKamar: () -> Unit,
    val onCheckIn: () -> Unit,
    val onCatatPembayaran: () -> Unit,
    val onLihatTagihan: () -> Unit,
    val onLihatSemua: () -> Unit,
    val onRiwayat: () -> Unit,
    val onPilihPenghuni: (Long) -> Unit,
)
