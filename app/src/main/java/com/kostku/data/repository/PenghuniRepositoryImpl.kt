package com.kostku.data.repository

import com.kostku.data.local.dao.PenghuniDao
import com.kostku.data.local.toDomain
import com.kostku.data.local.toEntity
import com.kostku.domain.model.Penghuni
import com.kostku.domain.repository.PenghuniRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Implementasi [PenghuniRepository] berbasis Room. */
class PenghuniRepositoryImpl @Inject constructor(
    private val dao: PenghuniDao,
) : PenghuniRepository {
    override fun observePenghuniAktif(): Flow<List<Penghuni>> =
        dao.observeAktif().map { daftar -> daftar.map { it.toDomain() } }

    override fun observeSemuaPenghuni(): Flow<List<Penghuni>> =
        dao.observeSemua().map { daftar -> daftar.map { it.toDomain() } }

    override fun observeRiwayatByKamar(kamarId: Long): Flow<List<Penghuni>> =
        dao.observeByKamar(kamarId).map { daftar -> daftar.map { it.toDomain() } }

    override fun observePenghuniById(id: Long): Flow<Penghuni?> = dao.observeById(id).map { it?.toDomain() }

    override suspend fun getPenghuniAktifByKamar(kamarId: Long): Penghuni? = dao.getAktifByKamar(kamarId)?.toDomain()

    override suspend fun tambah(penghuni: Penghuni): Long = dao.insert(penghuni.toEntity())

    override suspend fun ubah(penghuni: Penghuni) = dao.update(penghuni.toEntity())
}
