package com.kostku.domain.model

/** Kamar kos. Tarif dalam rupiah. */
data class Kamar(
    val id: Long = 0,
    val nomorKamar: String,
    val tarifBulanan: Long,
    val catatan: String? = null,
    val isArsip: Boolean = false,
)
