package com.kostku.domain.usecase

import com.kostku.domain.repository.TagihanRepository
import com.kostku.util.PenyediaTanggal
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Mencatat waktu terakhir pemilik mengingatkan penghuni lewat WhatsApp (BR-17, FR-39).
 * Aplikasi hanya membuka WhatsApp; tidak ada pengiriman otomatis dan tidak ada status terkirim.
 */
class CatatWaktuDiingatkan @Inject constructor(
    private val tagihanRepository: TagihanRepository,
    private val penyediaTanggal: PenyediaTanggal,
) {
    /** Mengembalikan true jika tagihan ditemukan dan waktunya tercatat. */
    suspend operator fun invoke(tagihanId: Long): Boolean {
        val tagihan = tagihanRepository.observeTagihanById(tagihanId).first() ?: return false
        tagihanRepository.ubah(tagihan.copy(terakhirDiingatkan = penyediaTanggal.sekarang()))
        return true
    }
}
