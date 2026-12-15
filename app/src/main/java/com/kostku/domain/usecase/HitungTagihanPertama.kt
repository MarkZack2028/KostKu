package com.kostku.domain.usecase

import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Tagihan
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/**
 * Menyusun tagihan pertama seorang penghuni saat check-in (FR-25, UC-05 langkah 10). Fungsi murni:
 * tidak menyimpan apa pun. F-11 dipersilakan memakai ulang kelas ini, bukan menulis ulang aturannya.
 *
 * - Periode = bulan tanggal masuk, format `YYYY-MM` (BR-06).
 * - Nominal = tarif sewa penghuni, tanpa prorata (keputusan Q-01).
 * - Jatuh tempo = tanggal jatuh tempo penghuni di bulan masuk. Jika tanggal itu sudah lewat saat
 *   check-in, jatuh tempo menjadi hari check-in itu sendiri (keputusan Q-01).
 */
class HitungTagihanPertama @Inject constructor() {

    operator fun invoke(penghuni: Penghuni): Tagihan {
        require(penghuni.id > 0) { "Penghuni harus sudah tersimpan sebelum tagihan pertamanya dibuat." }
        return Tagihan(
            penghuniId = penghuni.id,
            periode = YearMonth.from(penghuni.tanggalMasuk),
            nominal = penghuni.tarifSewa,
            tanggalJatuhTempo = jatuhTempoPertama(penghuni.tanggalMasuk, penghuni.tanggalJatuhTempo),
        )
    }

    companion object {
        /** Jatuh tempo tagihan pertama menurut keputusan Q-01. Dipakai juga untuk petunjuk di formulir check-in. */
        fun jatuhTempoPertama(tanggalMasuk: LocalDate, tanggalJatuhTempo: Int): LocalDate {
            require(tanggalJatuhTempo in CheckInPenghuni.RENTANG_JATUH_TEMPO) {
                "Tanggal jatuh tempo harus 1–28, tetapi bernilai $tanggalJatuhTempo."
            }
            val jatuhTempoBulanMasuk = tanggalMasuk.withDayOfMonth(tanggalJatuhTempo)
            return if (jatuhTempoBulanMasuk.isBefore(tanggalMasuk)) tanggalMasuk else jatuhTempoBulanMasuk
        }
    }
}
