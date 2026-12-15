package com.kostku.domain.model

import java.time.LocalDate

/**
 * Satu transaksi pembayaran. Pembayaran untuk beberapa tagihan disimpan sekali,
 * lalu dibagi lewat [AlokasiPembayaran] (keputusan Q-02).
 */
data class Pembayaran(
    val id: Long = 0,
    val tanggalBayar: LocalDate,
    val nominal: Long,
    val metode: MetodePembayaran,
    val fotoPath: String? = null,
    val catatan: String? = null,
)

/** Bagian nominal sebuah [Pembayaran] yang dialokasikan ke satu tagihan. */
data class AlokasiPembayaran(
    val id: Long = 0,
    val pembayaranId: Long = 0,
    val tagihanId: Long,
    val nominal: Long,
)
