package com.kostku.domain.model

/**
 * Tagihan beserta total yang sudah dibayar dan sisanya. Dipakai ringkasan check-out (UC-06 langkah 4)
 * dan detail penghuni. Status LUNAS/BELUM/MENUNGGAK (BR-07) tidak dihitung di sini, melainkan di F-04.
 */
data class TagihanDenganSisa(
    val tagihan: Tagihan,
    val totalDibayar: Long,
) {
    val sisa: Long get() = (tagihan.nominal - totalDibayar).coerceAtLeast(0)
    val belumLunas: Boolean get() = sisa > 0
}

/** Memasangkan setiap tagihan dengan total pembayarannya, urut dari periode tertua. */
fun List<Tagihan>.denganSisa(totalDibayar: List<TotalDibayar>): List<TagihanDenganSisa> {
    val totalPerTagihan = totalDibayar.associate { it.tagihanId to it.total }
    return sortedBy { it.periode }.map { tagihan -> TagihanDenganSisa(tagihan, totalPerTagihan[tagihan.id] ?: 0L) }
}

/** Jumlah sisa semua tagihan yang belum lunas. */
fun List<TagihanDenganSisa>.totalSisa(): Long = sumOf { it.sisa }
