package com.kostku.data.repository

import com.kostku.data.local.dao.KamarDao
import com.kostku.data.local.toDomain
import com.kostku.data.local.toEntity
import com.kostku.domain.model.Kamar
import com.kostku.domain.repository.KamarRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Implementasi [KamarRepository] berbasis Room. */
class KamarRepositoryImpl @Inject constructor(
    private val dao: KamarDao,
) : KamarRepository {
    override fun observeKamar(termasukArsip: Boolean): Flow<List<Kamar>> =
        dao.observeSemua(termasukArsip).map { daftar -> daftar.map { it.toDomain() } }

    override fun observeKamarById(id: Long): Flow<Kamar?> = dao.observeById(id).map { it?.toDomain() }

    override suspend fun isNomorKamarDipakai(nomorKamar: String): Boolean = dao.hitungNomorKamar(nomorKamar) > 0

    override suspend fun tambah(kamar: Kamar): Long = dao.insert(kamar.toEntity())

    override suspend fun ubah(kamar: Kamar) = dao.update(kamar.toEntity())

    override suspend fun arsipkan(id: Long) = dao.arsipkan(id)

    override suspend fun hapusPermanen(id: Long) = dao.hapus(id)
}
