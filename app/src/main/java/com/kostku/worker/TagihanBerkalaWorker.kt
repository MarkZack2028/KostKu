package com.kostku.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kostku.domain.usecase.BuatTagihanBerkala
import com.kostku.util.PenyediaTanggal
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/**
 * Pekerjaan latar belakang yang memanggil [BuatTagihanBerkala] (FR-26, UC-08 langkah 4). Aturannya
 * ada di use case, worker hanya pemicu, sehingga hasilnya sama dengan pemicu "aplikasi dibuka".
 */
@HiltWorker
class TagihanBerkalaWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val buatTagihanBerkala: BuatTagihanBerkala,
    private val penyediaTanggal: PenyediaTanggal,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        buatTagihanBerkala(penyediaTanggal.hariIni())
        Result.success()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.retry()
    }
}
