package com.kostku.data.fake

import com.kostku.domain.model.Penghuni
import com.kostku.domain.repository.PenghuniRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Implementasi [PenghuniRepository] di memori untuk unit test dan preview Compose. */
class FakePenghuniRepository(awal: List<Penghuni> = emptyList()) : PenghuniRepository {
    private val data = MutableStateFlow(awal)
    private var idBerikutnya = (awal.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observePenghuniAktif(): Flow<List<Penghuni>> =
        data.map { daftar -> daftar.filter { it.isAktif }.sortedBy { it.nama } }

    override fun observeSemuaPenghuni(): Flow<List<Penghuni>> = data.map { daftar -> daftar.sortedBy { it.nama } }

    override fun observeRiwayatByKamar(kamarId: Long): Flow<List<Penghuni>> =
        data.map { daftar -> daftar.filter { it.kamarId == kamarId }.sortedByDescending { it.tanggalMasuk } }

    override fun observePenghuniById(id: Long): Flow<Penghuni?> =
        data.map { daftar -> daftar.firstOrNull { it.id == id } }

    override suspend fun getPenghuniAktifByKamar(kamarId: Long): Penghuni? =
        data.value.firstOrNull { it.kamarId == kamarId && it.isAktif }

    override suspend fun tambah(penghuni: Penghuni): Long {
        val baru = penghuni.copy(id = idBerikutnya++)
        data.update { it + baru }
        return baru.id
    }

    override suspend fun ubah(penghuni: Penghuni) =
        data.update { daftar -> daftar.map { if (it.id == penghuni.id) penghuni else it } }
}
