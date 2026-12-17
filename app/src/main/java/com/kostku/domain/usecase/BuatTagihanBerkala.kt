package com.kostku.domain.usecase

import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Tagihan
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.repository.TransactionRunner
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/** Hasil pemeriksaan tagihan berkala: tagihan yang benar-benar baru dibuat (bukan yang sudah ada). */
data class HasilBuatTagihan(val tagihanBaru: List<Tagihan>) {
    val jumlahDibuat: Int get() = tagihanBaru.size
}

/**
 * Membuat tagihan periode berikutnya untuk semua penghuni aktif (FR-25, FR-26, FR-27, US-12, UC-08).
 * Dipanggil oleh `TagihanBerkalaWorker` (WorkManager), saat aplikasi dibuka, dan tombol debug.
 *
 * - Hanya penghuni aktif yang diproses, jadi setelah check-out tidak ada tagihan baru (FR-33).
 * - Tagihan periode pertama dibuat saat check-in oleh [HitungTagihanPertama] (keputusan Q-13),
 *   sehingga di sini dimulai dari bulan setelah tanggal masuk.
 * - Periode P dibuat pada [tanggalPembuatan] (keputusan Q-04). Periode yang terlewat dibuat sekaligus.
 * - Nominal = tarif sewa penghuni saat ini (keputusan Q-12). Jatuh tempo = tanggal jatuh tempo penghuni di bulan P.
 * - Idempoten (BR-14): pemeriksaan boleh berjalan berkali-kali, tagihan yang sudah ada dilewati.
 */
class BuatTagihanBerkala @Inject constructor(
    private val penghuniRepository: PenghuniRepository,
    private val tagihanRepository: TagihanRepository,
    private val settingsRepository: SettingsRepository,
    private val transactionRunner: TransactionRunner,
) {
    suspend operator fun invoke(hariIni: LocalDate): HasilBuatTagihan {
        val hariSebelum = settingsRepository.pengaturan.first().hariSebelum
        val penghuniAktif = penghuniRepository.observePenghuniAktif().first()
        val tagihanBaru = transactionRunner.jalankan {
            penghuniAktif.flatMap { penghuni ->
                periodeYangSudahWaktunya(penghuni, hariIni, hariSebelum).mapNotNull { periode ->
                    val tagihan = susunTagihan(penghuni, periode)
                    tagihanRepository.tambahJikaBelumAda(tagihan)?.let { id -> tagihan.copy(id = id) }
                }
            }
        }
        return HasilBuatTagihan(tagihanBaru)
    }

    private fun susunTagihan(penghuni: Penghuni, periode: YearMonth) = Tagihan(
        penghuniId = penghuni.id,
        periode = periode,
        nominal = penghuni.tarifSewa,
        tanggalJatuhTempo = periode.atDay(penghuni.tanggalJatuhTempo),
    )

    companion object {
        /**
         * Tanggal tagihan [periode] mulai dibuat (keputusan Q-04): yang lebih awal di antara tanggal 1
         * bulan itu dan (jatuh tempo dikurangi [hariSebelum]), supaya tagihan sudah ada saat pengingat.
         */
        fun tanggalPembuatan(periode: YearMonth, tanggalJatuhTempo: Int, hariSebelum: Int): LocalDate {
            require(tanggalJatuhTempo in CheckInPenghuni.RENTANG_JATUH_TEMPO) {
                "Tanggal jatuh tempo harus 1–28, tetapi bernilai $tanggalJatuhTempo."
            }
            val awalBulan = periode.atDay(1)
            val mulaiPengingat = periode.atDay(tanggalJatuhTempo).minusDays(hariSebelum.coerceAtLeast(0).toLong())
            return minOf(awalBulan, mulaiPengingat)
        }

        /** Periode setelah bulan masuk yang sudah waktunya dibuat pada [hariIni], urut dari yang tertua. */
        fun periodeYangSudahWaktunya(penghuni: Penghuni, hariIni: LocalDate, hariSebelum: Int): List<YearMonth> =
            generateSequence(YearMonth.from(penghuni.tanggalMasuk).plusMonths(1)) { it.plusMonths(1) }
                .takeWhile { tanggalPembuatan(it, penghuni.tanggalJatuhTempo, hariSebelum) <= hariIni }
                .toList()
    }
}
