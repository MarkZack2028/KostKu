package com.kostku

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.kostku.worker.PenjadwalTagihanBerkala
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Titik awal Hilt. WorkManager memakai [HiltWorkerFactory] agar worker (F-05, F-11)
 * bisa menerima repository lewat injeksi.
 */
@HiltAndroidApp
class KostKuApp : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var penjadwalTagihanBerkala: PenjadwalTagihanBerkala

    override fun onCreate() {
        super.onCreate()
        // F-11: pemeriksaan tagihan berkala harian lewat WorkManager (FR-26).
        penjadwalTagihanBerkala.jadwalkanBerkala()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}
