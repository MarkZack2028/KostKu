package com.kostku.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

/**
 * Tagihan satu periode untuk satu penghuni. Status tidak disimpan (BR-07).
 * Pasangan (penghuniId, periode) unik (BR-14).
 */
data class Tagihan(
    val id: Long = 0,
    val penghuniId: Long,
    val periode: YearMonth,
    val nominal: Long,
    val tanggalJatuhTempo: LocalDate,
    val terakhirDiingatkan: LocalDateTime? = null,
)
