package com.kostku.domain.model

import com.kostku.data.local.entity.AlokasiPembayaranEntity
import com.kostku.data.local.entity.KamarEntity
import com.kostku.data.local.entity.PembayaranEntity
import com.kostku.data.local.entity.PenghuniEntity
import com.kostku.data.local.entity.TagihanEntity

/**
 * Model kontainer untuk mencadangkan dan memulihkan seluruh data aplikasi KostKu.
 */
data class BackupData(
    val versi: Int = VERSI_BACKUP,
    val tanggalBackup: String,
    val kamar: List<KamarEntity>,
    val penghuni: List<PenghuniEntity>,
    val tagihan: List<TagihanEntity>,
    val pembayaran: List<PembayaranEntity>,
    val alokasiPembayaran: List<AlokasiPembayaranEntity>,
    val pengaturan: Pengaturan,
) {
    companion object {
        const val VERSI_BACKUP = 1
    }
}
