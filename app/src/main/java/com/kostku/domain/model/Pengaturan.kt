package com.kostku.domain.model

import java.time.LocalTime

/**
 * Pengaturan aplikasi yang disimpan di DataStore, bukan Room.
 * Nilai default di sini sementara dan boleh disesuaikan pemilik F-08 dan F-12.
 */
data class Pengaturan(
    val jatuhTempoDefault: Int = JATUH_TEMPO_DEFAULT,
    val pengingatAktif: Boolean = true,
    val hariSebelum: Int = HARI_SEBELUM_DEFAULT,
    val jamNotifikasi: LocalTime = JAM_NOTIFIKASI_DEFAULT,
    val tema: TemaAplikasi = TemaAplikasi.SISTEM,
    val namaKos: String = NAMA_KOS_DEFAULT,
    val templatePesanSebelumJatuhTempo: String = TEMPLATE_SEBELUM_JATUH_TEMPO_DEFAULT,
    val templatePesanMenunggak: String = TEMPLATE_MENUNGGAK_DEFAULT,
) {
    companion object {
        const val JATUH_TEMPO_DEFAULT = 5
        const val HARI_SEBELUM_DEFAULT = 3
        val JAM_NOTIFIKASI_DEFAULT: LocalTime = LocalTime.of(8, 0)
        const val NAMA_KOS_DEFAULT = "Kos Saya"

        /** Placeholder yang bisa dipakai di template pesan WhatsApp. */
        val PLACEHOLDER = listOf("{nama}", "{kamar}", "{periode}", "{sisa}", "{jatuhTempo}", "{namaKos}")

        const val TEMPLATE_SEBELUM_JATUH_TEMPO_DEFAULT =
            "Halo {nama}, sisa tagihan kos {kamar} untuk {periode} adalah {sisa}. " +
                "Jatuh tempo: {jatuhTempo}. Terima kasih."
        const val TEMPLATE_MENUNGGAK_DEFAULT =
            "Halo {nama}, tagihan kos {kamar} untuk {periode} sebesar {sisa} sudah melewati " +
                "jatuh tempo {jatuhTempo}. Mohon segera dibayar. Terima kasih."
    }
}
