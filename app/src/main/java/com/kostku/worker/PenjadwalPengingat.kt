package com.kostku.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PenjadwalPengingat @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : JadwalPengingat {
    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    override fun jadwalkanPengingatHarian(jamNotifikasi: LocalTime) {
        val initialDelay = hitungInitialDelay(jamNotifikasi, LocalDateTime.now())
        val permintaan = PeriodicWorkRequestBuilder<PengingatWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay.toMillis(), TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.NONE)
            .build()
        workManager.enqueueUniquePeriodicWork(
            NAMA_PEKERJAAN_PENGINGAT,
            ExistingPeriodicWorkPolicy.UPDATE,
            permintaan,
        )
    }

    override fun jalankanSekarang() {
        val permintaan = OneTimeWorkRequestBuilder<PengingatWorker>().build()
        workManager.enqueueUniqueWork(NAMA_PEKERJAAN_SEGERA, ExistingWorkPolicy.REPLACE, permintaan)
    }

    override fun batalkanPengingatHarian() {
        workManager.cancelUniqueWork(NAMA_PEKERJAAN_PENGINGAT)
    }

    companion object {
        const val NAMA_PEKERJAAN_PENGINGAT = "pengingat_jatuh_tempo_harian"
        const val NAMA_PEKERJAAN_SEGERA = "pengingat_jatuh_tempo_segera"

        fun hitungInitialDelay(jamTarget: LocalTime, sekarang: LocalDateTime): Duration {
            var targetDateTime = sekarang.withHour(jamTarget.hour).withMinute(jamTarget.minute).withSecond(0).withNano(0)
            if (!targetDateTime.isAfter(sekarang)) {
                targetDateTime = targetDateTime.plusDays(1)
            }
            return Duration.between(sekarang, targetDateTime)
        }
    }
}
