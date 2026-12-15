package com.kostku.domain.usecase

import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TransactionRunner
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Hasil permintaan hapus kamar menurut BR-12. */
sealed interface HasilHapusKamar {
    /** Kamar masih punya penghuni aktif. Tidak ada data yang berubah. */
    data object DitolakAdaPenghuniAktif : HasilHapusKamar

    /** Kamar pernah dihuni, jadi diarsipkan agar riwayat penghuni, tagihan, dan pembayaran tetap ada. */
    data object Diarsipkan : HasilHapusKamar

    /** Kamar belum pernah dihuni, jadi dihapus permanen. */
    data object DihapusPermanen : HasilHapusKamar
}

/**
 * Aturan penghapusan kamar (BR-12, FR-04, SC-10):
 * 1. Kamar dengan penghuni aktif ditolak.
 * 2. Kamar kosong yang punya riwayat penghuni diarsipkan. Setiap tagihan selalu milik seorang
 *    penghuni, jadi riwayat tagihan sudah tercakup oleh riwayat penghuni.
 * 3. Kamar tanpa riwayat dihapus permanen.
 */
class HapusAtauArsipkanKamar @Inject constructor(
    private val kamarRepository: KamarRepository,
    private val penghuniRepository: PenghuniRepository,
    private val transactionRunner: TransactionRunner,
) {
    suspend operator fun invoke(kamarId: Long): HasilHapusKamar = transactionRunner.jalankan {
        val riwayat = penghuniRepository.observeRiwayatByKamar(kamarId).first()
        when {
            riwayat.any { it.isAktif } -> HasilHapusKamar.DitolakAdaPenghuniAktif
            riwayat.isNotEmpty() -> {
                kamarRepository.arsipkan(kamarId)
                HasilHapusKamar.Diarsipkan
            }
            else -> {
                kamarRepository.hapusPermanen(kamarId)
                HasilHapusKamar.DihapusPermanen
            }
        }
    }
}
