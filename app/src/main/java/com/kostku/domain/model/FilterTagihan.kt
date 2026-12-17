package com.kostku.domain.model

/** Chip filter di layar Tagihan (UC-07 A1, FR-35): Semua, Akan Jatuh Tempo, Belum Bayar, Menunggak, Lunas. */
enum class FilterTagihan {
    SEMUA,
    AKAN_JATUH_TEMPO,
    BELUM_BAYAR,
    MENUNGGAK,
    LUNAS,
    ;

    /** [akanJatuhTempo] adalah penanda tampilan dari `HitungStatusTagihan.akanJatuhTempo`. */
    fun cocok(status: StatusTagihan, akanJatuhTempo: Boolean): Boolean = when (this) {
        SEMUA -> true
        AKAN_JATUH_TEMPO -> akanJatuhTempo
        BELUM_BAYAR -> status == StatusTagihan.BELUM
        MENUNGGAK -> status == StatusTagihan.MENUNGGAK
        LUNAS -> status == StatusTagihan.LUNAS
    }
}
