package com.kostku.domain.model

/**
 * Status satu kotak di denah kamar: gabungan status kamar (BR-01) dan status tagihan terburuk
 * penghuni aktifnya (BR-07). Dihitung, tidak disimpan di database. Urutan nilai dipakai untuk legenda.
 */
enum class StatusDenah {
    KOSONG,
    LUNAS,
    BELUM,
    MENUNGGAK,
    ;

    companion object {
        /**
         * Kamar kosong selalu [KOSONG], apa pun tagihannya. Kamar terisi mengikuti [statusTagihanTerburuk].
         * Penghuni tanpa tagihan (null) dianggap [LUNAS] karena tidak ada yang perlu dibayar.
         */
        fun dari(statusKamar: StatusKamar, statusTagihanTerburuk: StatusTagihan?): StatusDenah = when (statusKamar) {
            StatusKamar.KOSONG -> KOSONG
            StatusKamar.TERISI -> when (statusTagihanTerburuk) {
                StatusTagihan.MENUNGGAK -> MENUNGGAK
                StatusTagihan.BELUM -> BELUM
                StatusTagihan.LUNAS, null -> LUNAS
            }
        }
    }
}

/** Jumlah kamar untuk setiap [StatusDenah], termasuk yang nol, agar legenda selalu lengkap. */
fun List<StatusDenah>.jumlahPerStatus(): Map<StatusDenah, Int> =
    StatusDenah.entries.associateWith { status -> count { it == status } }
