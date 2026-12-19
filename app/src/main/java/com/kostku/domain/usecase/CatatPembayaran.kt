package com.kostku.domain.usecase

import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.domain.model.denganSisa
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.repository.TransactionRunner
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

/** Alasan pembayaran ditolak. Teksnya disusun di UI. Selama ada galat, tidak ada data yang tersimpan. */
enum class GalatPembayaran {
    /** Tidak ada tagihan belum lunas yang dipilih. */
    TAGIHAN_BELUM_DIPILIH,

    /** BR-13, SC-07: nominal kosong atau 0 atau negatif. */
    NOMINAL_TIDAK_POSITIF,

    /** BR-13, SC-07: nominal lebih besar dari total sisa tagihan yang dipilih (keputusan Q-03: tanpa bayar di muka). */
    NOMINAL_MELEBIHI_SISA,

    TANGGAL_BAYAR_KOSONG,
}

sealed interface HasilCatatPembayaran {
    data class Berhasil(
        val pembayaranId: Long,
        val pembayaran: Pembayaran,
        val alokasi: List<AlokasiPembayaran>,
    ) : HasilCatatPembayaran

    data class Gagal(val galat: GalatPembayaran) : HasilCatatPembayaran
}

/**
 * Mencatat pembayaran sewa (US-06, UC-09, FR-09, FR-28, FR-30, FR-31).
 *
 * - Satu pembayaran bisa mencakup beberapa tagihan. Disimpan sebagai satu [Pembayaran] dengan satu
 *   [AlokasiPembayaran] per tagihan, dibagi mulai dari periode tertua (BR-05, keputusan Q-02).
 * - Nominal harus lebih dari nol dan tidak melebihi total sisa tagihan yang dipilih (BR-13).
 *   Pembayaran di muka tidak ada (keputusan Q-03).
 * - Sisa dihitung ulang dari repository saat menyimpan, bukan dari data layar yang mungkin sudah usang.
 * - Penghuni yang sudah check-out tetap boleh membayar tunggakan (BR-04, FR-34), jadi status aktif tidak diperiksa.
 * - Status tagihan tidak disimpan. Setelah pembayaran tersimpan, status dan sisa berubah sendiri (BR-07, FR-29).
 * - F-06: foto bukti opsional (BR-10). [fotoPath] null atau kosong berarti pembayaran tanpa foto.
 */
class CatatPembayaran @Inject constructor(
    private val tagihanRepository: TagihanRepository,
    private val pembayaranRepository: PembayaranRepository,
    private val transactionRunner: TransactionRunner,
) {
    suspend operator fun invoke(
        penghuniId: Long,
        tagihanDipilih: Set<Long>,
        nominal: Long?,
        tanggalBayar: LocalDate?,
        metode: MetodePembayaran,
        fotoPath: String? = null,
    ): HasilCatatPembayaran = transactionRunner.jalankan {
        val belumLunas = tagihanRepository.observeTagihanByPenghuni(penghuniId).first()
            .denganSisa(pembayaranRepository.observeTotalDibayarPerTagihan().first())
            .filter { it.tagihan.id in tagihanDipilih && it.belumLunas }

        val galat = validasi(belumLunas, nominal, tanggalBayar)
        if (galat != null) {
            HasilCatatPembayaran.Gagal(galat)
        } else {
            val nominalValid = requireNotNull(nominal) { "Nominal sudah divalidasi tetapi bernilai null." }
            val tanggalValid = requireNotNull(tanggalBayar) { "Tanggal bayar sudah divalidasi tetapi bernilai null." }
            val pembayaran = Pembayaran(
                tanggalBayar = tanggalValid,
                nominal = nominalValid,
                metode = metode,
                fotoPath = normalisasiFotoPath(fotoPath),
            )
            val alokasi = alokasikan(belumLunas, nominalValid)
            val id = pembayaranRepository.simpan(pembayaran, alokasi)
            HasilCatatPembayaran.Berhasil(id, pembayaran.copy(id = id), alokasi)
        }
    }

    companion object {
        /** Null berarti valid. Dipakai juga oleh layar untuk menampilkan galat di bawah kolom yang tepat. */
        fun validasi(dipilih: List<TagihanDenganSisa>, nominal: Long?, tanggalBayar: LocalDate?): GalatPembayaran? = when {
            dipilih.isEmpty() -> GalatPembayaran.TAGIHAN_BELUM_DIPILIH
            nominal == null || nominal <= 0 -> GalatPembayaran.NOMINAL_TIDAK_POSITIF
            nominal > dipilih.sumOf { it.sisa } -> GalatPembayaran.NOMINAL_MELEBIHI_SISA
            tanggalBayar == null -> GalatPembayaran.TANGGAL_BAYAR_KOSONG
            else -> null
        }

        /**
         * Membagi [nominal] ke tagihan mulai dari periode tertua. Setiap tagihan dilunasi dulu sebelum
         * pindah ke periode berikutnya (SC-06). Tagihan yang tidak kebagian tidak mendapat alokasi.
         */
        fun alokasikan(dipilih: List<TagihanDenganSisa>, nominal: Long): List<AlokasiPembayaran> {
            var sisaNominal = nominal
            return dipilih.sortedBy { it.tagihan.periode }.mapNotNull { item ->
                val bagian = minOf(item.sisa, sisaNominal)
                if (bagian <= 0) {
                    null
                } else {
                    sisaNominal -= bagian
                    AlokasiPembayaran(tagihanId = item.tagihan.id, nominal = bagian)
                }
            }
        }

        fun normalisasiFotoPath(fotoPath: String?): String? = fotoPath?.trim()?.ifEmpty { null }
    }
}