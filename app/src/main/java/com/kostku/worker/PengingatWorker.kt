package com.kostku.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.usecase.HasilPengingat
import com.kostku.domain.usecase.PeriksaDanKirimPengingat
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class PengingatWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val periksaDanKirimPengingat: PeriksaDanKirimPengingat,
    private val notificationHelper: NotificationHelper,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        when (val hasil = periksaDanKirimPengingat()) {
            is HasilPengingat.TidakAda -> {
                Result.success()
            }
            is HasilPengingat.Ada -> {
                val ringkasanTeks = hasil.ringkasanItem.joinToString(separator = "\n") { item ->
                    val kamarInfo = if (item.nomorKamar != null) "Kamar ${item.nomorKamar}" else ""
                    val statusText = if (item.status == StatusTagihan.MENUNGGAK) "Menunggak" else "Akan jatuh tempo"
                    "${item.namaPenghuni} ($kamarInfo) · ${item.periode.formatPeriode()}: $statusText · Sisa ${item.sisa.formatRupiah()}"
                }
                notificationHelper.tampilkanNotifikasiPengingat(hasil.jumlahTagihan, ringkasanTeks)
                Result.success()
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.retry()
    }
}
