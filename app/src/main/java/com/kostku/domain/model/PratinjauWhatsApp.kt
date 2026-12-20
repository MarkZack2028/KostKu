package com.kostku.domain.model

import java.time.LocalDateTime

/**
 * Hasil menyiapkan pengingat WhatsApp untuk satu tagihan (F-12, FR-36 sampai FR-38).
 * Sealed agar UI wajib menangani setiap kemungkinan, termasuk nomor HP yang tidak valid (keputusan Q-11).
 */
sealed interface PratinjauWhatsApp {

    /** Nomor valid dan pesan siap dibuka di WhatsApp. [nomorTujuan] berformat 62 (FR-38). */
    data class Siap(
        val tagihanId: Long,
        val namaPenghuni: String,
        val nomorTampil: String,
        val nomorTujuan: String,
        val pesan: String,
        val status: StatusTagihan,
        val terakhirDiingatkan: LocalDateTime?,
    ) : PratinjauWhatsApp

    /** Nomor HP tersimpan tidak valid: pemilik diminta melengkapi nomor, pesan tetap bisa disalin (Q-11). */
    data class NomorTidakValid(
        val tagihanId: Long,
        val penghuniId: Long,
        val namaPenghuni: String,
        val nomorTersimpan: String,
        val pesan: String,
        val status: StatusTagihan,
        val terakhirDiingatkan: LocalDateTime?,
    ) : PratinjauWhatsApp

    /** Tagihan sudah lunas, jadi tidak ada yang diingatkan (BR-16). */
    data object SudahLunas : PratinjauWhatsApp

    /** Tagihan atau penghuninya tidak ditemukan. */
    data object TidakDitemukan : PratinjauWhatsApp
}
