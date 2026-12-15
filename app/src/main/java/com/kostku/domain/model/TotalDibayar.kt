package com.kostku.domain.model

/** Total nominal yang sudah dialokasikan ke satu tagihan. Dipakai untuk menghitung status dan sisa. */
data class TotalDibayar(
    val tagihanId: Long,
    val total: Long,
)
