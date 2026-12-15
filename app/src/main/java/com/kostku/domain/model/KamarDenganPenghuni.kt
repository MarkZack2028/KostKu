package com.kostku.domain.model

/**
 * Kamar beserta penghuni aktifnya. Status kamar dihitung dari ada tidaknya penghuni aktif
 * (BR-01, FR-08), tidak disimpan di database.
 */
data class KamarDenganPenghuni(
    val kamar: Kamar,
    val penghuniAktif: Penghuni?,
) {
    val status: StatusKamar
        get() = if (penghuniAktif != null) StatusKamar.TERISI else StatusKamar.KOSONG
}

/** Memasangkan setiap kamar dengan penghuni aktifnya (paling banyak satu per kamar). */
fun List<Kamar>.denganPenghuniAktif(penghuniAktif: List<Penghuni>): List<KamarDenganPenghuni> {
    val penghuniPerKamar = penghuniAktif.filter { it.isAktif }.associateBy { it.kamarId }
    return map { kamar -> KamarDenganPenghuni(kamar, penghuniPerKamar[kamar.id]) }
}
