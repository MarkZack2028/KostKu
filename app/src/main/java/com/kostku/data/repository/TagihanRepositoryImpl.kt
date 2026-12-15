package com.kostku.data.repository

import com.kostku.data.local.dao.TagihanDao
import com.kostku.data.local.toDomain
import com.kostku.data.local.toEntity
import com.kostku.domain.model.Tagihan
import com.kostku.domain.repository.TagihanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject

/** Implementasi [TagihanRepository] berbasis Room. */
class TagihanRepositoryImpl @Inject constructor(
    private val dao: TagihanDao,
) : TagihanRepository {
    override fun observeSemuaTagihan(): Flow<List<Tagihan>> =
        dao.observeSemua().map { daftar -> daftar.map { it.toDomain() } }

    override fun observeTagihanByPenghuni(penghuniId: Long): Flow<List<Tagihan>> =
        dao.observeByPenghuni(penghuniId).map { daftar -> daftar.map { it.toDomain() } }

    override fun observeTagihanById(id: Long): Flow<Tagihan?> = dao.observeById(id).map { it?.toDomain() }

    override suspend fun getTagihan(penghuniId: Long, periode: YearMonth): Tagihan? =
        dao.getByPenghuniDanPeriode(penghuniId, periode)?.toDomain()

    override suspend fun tambahJikaBelumAda(tagihan: Tagihan): Long? =
        dao.insertAbaikanDuplikat(tagihan.toEntity()).takeIf { it != ID_DUPLIKAT }

    override suspend fun ubah(tagihan: Tagihan) = dao.update(tagihan.toEntity())

    private companion object {
        /** Nilai yang dikembalikan Room saat insert diabaikan karena konflik UNIQUE. */
        const val ID_DUPLIKAT = -1L
    }
}
