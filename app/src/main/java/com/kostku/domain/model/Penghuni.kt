package com.kostku.domain.model

import java.time.LocalDate

/**
 * Penghuni kamar. [tanggalKeluar] bernilai null selama penghuni masih aktif.
 * [tanggalJatuhTempo] adalah tanggal 1–28 setiap bulan (BR-08).
 */
data class Penghuni(
    val id: Long = 0,
    val kamarId: Long,
    val nama: String,
    val noHp: String,
    val tanggalMasuk: LocalDate,
    val tanggalKeluar: LocalDate? = null,
    val tarifSewa: Long,
    val tanggalJatuhTempo: Int,
) {
    val isAktif: Boolean get() = tanggalKeluar == null
}
