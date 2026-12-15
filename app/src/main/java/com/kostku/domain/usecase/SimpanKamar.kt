package com.kostku.domain.usecase

import com.kostku.domain.model.Kamar
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TransactionRunner
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Isian formulir kamar apa adanya dari layar. [id] bernilai null untuk kamar baru. */
data class InputKamar(
    val id: Long? = null,
    val nomorKamar: String,
    val tarifBulanan: String,
    val catatan: String = "",
)

/** Alasan isian kamar ditolak (NFR-05). Teksnya disusun di UI. */
enum class GalatKamar {
    NOMOR_KOSONG,
    NOMOR_DIPAKAI,
    NOMOR_DIPAKAI_KAMAR_ARSIP,
    TARIF_KOSONG,
    TARIF_TIDAK_VALID,
}

sealed interface HasilSimpanKamar {
    data class Berhasil(val kamar: Kamar) : HasilSimpanKamar

    /** Tidak ada data yang tersimpan. Setiap kolom punya galatnya sendiri, atau null jika valid. */
    data class Gagal(
        val galatNomor: GalatKamar?,
        val galatTarif: GalatKamar?,
    ) : HasilSimpanKamar
}

/**
 * Menambah atau mengubah kamar (FR-02, FR-03) setelah isian divalidasi.
 *
 * - Nomor kamar wajib dan unik, termasuk terhadap kamar yang diarsipkan (SC-01, BR-12).
 * - Tarif bulanan wajib dan harus lebih dari nol.
 * - Saat tarif kamar diubah, tarif sewa penghuni aktif ikut diperbarui dalam satu transaksi dan
 *   berlaku untuk tagihan periode berikutnya. Tagihan yang sudah dibuat tidak berubah (keputusan Q-12).
 */
class SimpanKamar @Inject constructor(
    private val kamarRepository: KamarRepository,
    private val penghuniRepository: PenghuniRepository,
    private val transactionRunner: TransactionRunner,
) {
    suspend operator fun invoke(input: InputKamar): HasilSimpanKamar {
        val nomor = normalisasiNomorKamar(input.nomorKamar)
        val tarif = parseTarif(input.tarifBulanan)

        val galatNomor = when {
            nomor.isEmpty() -> GalatKamar.NOMOR_KOSONG
            else -> cariKamarDenganNomor(nomor, kecualiId = input.id)?.let { bentrok ->
                if (bentrok.isArsip) GalatKamar.NOMOR_DIPAKAI_KAMAR_ARSIP else GalatKamar.NOMOR_DIPAKAI
            }
        }
        val galatTarif = when {
            input.tarifBulanan.isBlank() -> GalatKamar.TARIF_KOSONG
            tarif == null || tarif <= 0 -> GalatKamar.TARIF_TIDAK_VALID
            else -> null
        }
        if (galatNomor != null || galatTarif != null || tarif == null) {
            return HasilSimpanKamar.Gagal(galatNomor, galatTarif)
        }

        val catatan = input.catatan.trim().ifEmpty { null }
        val id = input.id
        return if (id == null) {
            val baru = Kamar(nomorKamar = nomor, tarifBulanan = tarif, catatan = catatan)
            HasilSimpanKamar.Berhasil(baru.copy(id = kamarRepository.tambah(baru)))
        } else {
            HasilSimpanKamar.Berhasil(ubahKamar(id, nomor, tarif, catatan))
        }
    }

    private suspend fun ubahKamar(id: Long, nomor: String, tarif: Long, catatan: String?): Kamar {
        val lama = requireNotNull(kamarRepository.observeKamarById(id).first()) {
            "Kamar yang akan diubah tidak ditemukan."
        }
        val baru = lama.copy(nomorKamar = nomor, tarifBulanan = tarif, catatan = catatan)
        transactionRunner.jalankan {
            kamarRepository.ubah(baru)
            if (baru.tarifBulanan != lama.tarifBulanan) {
                penghuniRepository.getPenghuniAktifByKamar(id)?.let { penghuni ->
                    penghuniRepository.ubah(penghuni.copy(tarifSewa = baru.tarifBulanan))
                }
            }
        }
        return baru
    }

    private suspend fun cariKamarDenganNomor(nomor: String, kecualiId: Long?): Kamar? =
        kamarRepository.observeKamar(termasukArsip = true).first()
            .firstOrNull { it.id != kecualiId && it.nomorKamar.equals(nomor, ignoreCase = true) }

    companion object {
        private val awalanKamar = Regex("^kamar\\s*", RegexOption.IGNORE_CASE)
        private val spasiBerulang = Regex("\\s+")

        /** "  Kamar 05 " menjadi "05". UI menampilkan nomor ini sebagai "Kamar 05". */
        fun normalisasiNomorKamar(input: String): String =
            input.trim().replace(awalanKamar, "").replace(spasiBerulang, " ")

        /** "800.000" atau "Rp800.000" menjadi 800000. Mengembalikan null jika tidak ada angka atau terlalu besar. */
        fun parseTarif(input: String): Long? = input.filter(Char::isDigit).toLongOrNull()
    }
}
