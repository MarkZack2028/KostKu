package com.kostku.domain.usecase

import com.kostku.domain.model.Penghuni
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TransactionRunner
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

/** Alasan tanggal keluar ditolak. Teksnya disusun di UI. */
enum class GalatCheckOut {
    TANGGAL_KELUAR_KOSONG,

    /** PRD tidak mengatur ini (UC-06 "Ambigu"); tim memutuskan tanggal keluar tidak boleh sebelum tanggal masuk. */
    TANGGAL_KELUAR_SEBELUM_MASUK,
}

sealed interface HasilCheckOut {
    data class Berhasil(val penghuni: Penghuni) : HasilCheckOut
    data class Gagal(val galat: GalatCheckOut) : HasilCheckOut

    /** Penghuni tidak ditemukan atau sudah check-out sebelumnya. Tidak ada data yang berubah. */
    data object PenghuniTidakAktif : HasilCheckOut
}

/**
 * Check-out penghuni (FR-07, US-05, UC-06).
 *
 * - Tanggal keluar dicatat, sehingga penghuni tidak aktif dan kamar kembali KOSONG (BR-03, FR-08).
 * - Penghuni dan tagihannya tidak dihapus (BR-04, FR-34), jadi tunggakan tetap bisa dibayar.
 * - Pembuatan tagihan berkala (F-11) hanya memproses penghuni aktif, sehingga setelah check-out
 *   tidak ada tagihan baru (FR-33).
 */
class CheckOutPenghuni @Inject constructor(
    private val penghuniRepository: PenghuniRepository,
    private val transactionRunner: TransactionRunner,
) {
    suspend operator fun invoke(penghuniId: Long, tanggalKeluar: LocalDate?): HasilCheckOut =
        transactionRunner.jalankan {
            val penghuni = penghuniRepository.observePenghuniById(penghuniId).first()
            when {
                penghuni == null || !penghuni.isAktif -> HasilCheckOut.PenghuniTidakAktif
                else -> when (val galat = validasiTanggalKeluar(penghuni, tanggalKeluar)) {
                    null -> {
                        val keluar = penghuni.copy(tanggalKeluar = tanggalKeluar)
                        penghuniRepository.ubah(keluar)
                        HasilCheckOut.Berhasil(keluar)
                    }
                    else -> HasilCheckOut.Gagal(galat)
                }
            }
        }

    companion object {
        /** Dipakai juga oleh layar 7 sebelum menampilkan dialog konfirmasi. Null berarti valid. */
        fun validasiTanggalKeluar(penghuni: Penghuni, tanggalKeluar: LocalDate?): GalatCheckOut? = when {
            tanggalKeluar == null -> GalatCheckOut.TANGGAL_KELUAR_KOSONG
            tanggalKeluar.isBefore(penghuni.tanggalMasuk) -> GalatCheckOut.TANGGAL_KELUAR_SEBELUM_MASUK
            else -> null
        }
    }
}
