package com.kostku.domain.repository

import com.kostku.domain.model.Penghuni
import kotlinx.coroutines.flow.Flow

/** Kontrak data penghuni. Penghuni yang sudah check-out tetap tersimpan (BR-04). */
interface PenghuniRepository {
    fun observePenghuniAktif(): Flow<List<Penghuni>>

    /** Semua penghuni, aktif maupun sudah check-out. Dipakai layar Tagihan karena tunggakan tetap tampil (BR-04, FR-34). */
    fun observeSemuaPenghuni(): Flow<List<Penghuni>>
    fun observeRiwayatByKamar(kamarId: Long): Flow<List<Penghuni>>
    fun observePenghuniById(id: Long): Flow<Penghuni?>
    suspend fun getPenghuniAktifByKamar(kamarId: Long): Penghuni?
    suspend fun tambah(penghuni: Penghuni): Long
    suspend fun ubah(penghuni: Penghuni)
}
