package com.kostku.domain.usecase

import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Tagihan
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.repository.TransactionRunner
import com.kostku.util.PhoneNumberFormatter
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

/** Isian formulir check-in apa adanya dari layar 5. */
data class InputCheckIn(
    val kamarId: Long,
    val nama: String,
    val noHp: String,
    val tanggalMasuk: LocalDate?,
    val tarifSewa: String,
    val tanggalJatuhTempo: String,
)

/** Alasan isian check-in ditolak (NFR-05, flowchart SC-02 E2). Teksnya disusun di UI. */
enum class GalatCheckIn {
    NAMA_KOSONG,
    NO_HP_KOSONG,
    NO_HP_TIDAK_VALID,
    TANGGAL_MASUK_KOSONG,
    TARIF_KOSONG,
    TARIF_TIDAK_VALID,
    JATUH_TEMPO_KOSONG,
    JATUH_TEMPO_DI_LUAR_RENTANG,
}

sealed interface HasilCheckIn {
    data class Berhasil(val penghuni: Penghuni, val tagihanPertama: Tagihan) : HasilCheckIn

    /** Tidak ada data yang tersimpan. Setiap kolom punya galatnya sendiri, atau null jika valid. */
    data class Gagal(
        val galatNama: GalatCheckIn? = null,
        val galatNoHp: GalatCheckIn? = null,
        val galatTanggalMasuk: GalatCheckIn? = null,
        val galatTarif: GalatCheckIn? = null,
        val galatJatuhTempo: GalatCheckIn? = null,
    ) : HasilCheckIn

    /** Kamar sudah punya penghuni aktif (BR-02). Tidak ada data yang berubah. */
    data object DitolakKamarTerisi : HasilCheckIn

    /** Kamar tidak ada atau sudah diarsipkan. Tidak ada data yang berubah. */
    data object KamarTidakTersedia : HasilCheckIn
}

/**
 * Check-in penghuni (FR-06, US-04, UC-05).
 *
 * - Hanya untuk kamar KOSONG yang tidak diarsipkan (BR-02).
 * - Nama, nomor HP valid, tanggal masuk, tarif > 0, dan jatuh tempo 1–28 (BR-08) wajib.
 * - Penghuni dan tagihan pertamanya ([HitungTagihanPertama], FR-25) disimpan dalam satu transaksi,
 *   sehingga kamar menjadi TERISI (FR-08) dan tagihan periode pertama langsung ada (SC-02).
 */
class CheckInPenghuni @Inject constructor(
    private val kamarRepository: KamarRepository,
    private val penghuniRepository: PenghuniRepository,
    private val tagihanRepository: TagihanRepository,
    private val transactionRunner: TransactionRunner,
    private val hitungTagihanPertama: HitungTagihanPertama,
) {
    suspend operator fun invoke(input: InputCheckIn): HasilCheckIn {
        val nama = normalisasiNama(input.nama)
        val noHp = PhoneNumberFormatter.keFormatLokal(input.noHp)
        val tarif = SimpanKamar.parseTarif(input.tarifSewa)
        val jatuhTempo = input.tanggalJatuhTempo.trim().toIntOrNull()

        val gagal = HasilCheckIn.Gagal(
            galatNama = GalatCheckIn.NAMA_KOSONG.takeIf { nama.isEmpty() },
            galatNoHp = when {
                input.noHp.isBlank() -> GalatCheckIn.NO_HP_KOSONG
                noHp == null -> GalatCheckIn.NO_HP_TIDAK_VALID
                else -> null
            },
            galatTanggalMasuk = GalatCheckIn.TANGGAL_MASUK_KOSONG.takeIf { input.tanggalMasuk == null },
            galatTarif = when {
                input.tarifSewa.isBlank() -> GalatCheckIn.TARIF_KOSONG
                tarif == null || tarif <= 0 -> GalatCheckIn.TARIF_TIDAK_VALID
                else -> null
            },
            galatJatuhTempo = when {
                input.tanggalJatuhTempo.isBlank() -> GalatCheckIn.JATUH_TEMPO_KOSONG
                jatuhTempo == null || jatuhTempo !in RENTANG_JATUH_TEMPO -> GalatCheckIn.JATUH_TEMPO_DI_LUAR_RENTANG
                else -> null
            },
        )
        if (gagal != HasilCheckIn.Gagal() || noHp == null || input.tanggalMasuk == null || tarif == null || jatuhTempo == null) {
            return gagal
        }

        val calon = Penghuni(
            kamarId = input.kamarId,
            nama = nama,
            noHp = noHp,
            tanggalMasuk = input.tanggalMasuk,
            tarifSewa = tarif,
            tanggalJatuhTempo = jatuhTempo,
        )
        return transactionRunner.jalankan {
            val kamar = kamarRepository.observeKamarById(input.kamarId).first()
            when {
                kamar == null || kamar.isArsip -> HasilCheckIn.KamarTidakTersedia
                penghuniRepository.getPenghuniAktifByKamar(input.kamarId) != null -> HasilCheckIn.DitolakKamarTerisi
                else -> simpan(calon)
            }
        }
    }

    private suspend fun simpan(calon: Penghuni): HasilCheckIn.Berhasil {
        val penghuni = calon.copy(id = penghuniRepository.tambah(calon))
        val tagihan = hitungTagihanPertama(penghuni)
        val tagihanId = requireNotNull(tagihanRepository.tambahJikaBelumAda(tagihan)) {
            "Tagihan pertama penghuni baru ternyata sudah ada (BR-14)."
        }
        return HasilCheckIn.Berhasil(penghuni, tagihan.copy(id = tagihanId))
    }

    companion object {
        /** Rentang tanggal jatuh tempo bulanan (BR-08). */
        val RENTANG_JATUH_TEMPO = 1..28

        private val spasiBerulang = Regex("\\s+")

        /** "  rina   amelia " menjadi "rina amelia". */
        fun normalisasiNama(input: String): String = input.trim().replace(spasiBerulang, " ")
    }
}
