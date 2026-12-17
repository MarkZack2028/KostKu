package com.kostku.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Menjadwalkan [TagihanBerkalaWorker] lewat WorkManager (FR-26): sekali sehari secara berkala, dan
 * sekali setiap aplikasi dibuka (FR-27). Tanpa syarat jaringan karena KostKu sepenuhnya offline.
 */
@Singleton
class PenjadwalTagihanBerkala @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    /** Pemeriksaan harian. KEEP: jadwal yang sudah ada tidak diganti setiap aplikasi dibuka. */
    fun jadwalkanBerkala() {
        val permintaan = PeriodicWorkRequestBuilder<TagihanBerkalaWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.NONE)
            .build()
        workManager.enqueueUniquePeriodicWork(NAMA_PEKERJAAN_BERKALA, ExistingPeriodicWorkPolicy.KEEP, permintaan)
    }

    /** Pemeriksaan satu kali, dipanggil saat aplikasi dibuka. Aman dipanggil berulang karena idempoten (BR-14). */
    fun jalankanSekarang() {
        val permintaan = OneTimeWorkRequestBuilder<TagihanBerkalaWorker>().build()
        workManager.enqueueUniqueWork(NAMA_PEKERJAAN_SAAT_DIBUKA, ExistingWorkPolicy.REPLACE, permintaan)
    }

    private companion object {
        const val NAMA_PEKERJAAN_BERKALA = "tagihan_berkala_harian"
        const val NAMA_PEKERJAAN_SAAT_DIBUKA = "tagihan_berkala_saat_dibuka"
    }
}
