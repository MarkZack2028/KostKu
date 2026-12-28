package com.kostku.worker

import java.time.LocalTime

/**
 * Kontrak penjadwalan pengingat harian. `PengaturanViewModel` bergantung pada interface ini agar
 * aturan jadwal (FR-16) bisa dites tanpa WorkManager.
 */
interface JadwalPengingat {
    fun jadwalkanPengingatHarian(jamNotifikasi: LocalTime)

    fun batalkanPengingatHarian()

    fun jalankanSekarang()
}
