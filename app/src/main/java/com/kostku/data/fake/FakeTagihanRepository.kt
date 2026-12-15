package com.kostku.data.fake

import com.kostku.domain.model.Tagihan
import com.kostku.domain.repository.TagihanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.YearMonth

/** Implementasi [TagihanRepository] di memori untuk unit test dan preview Compose. */
class FakeTagihanRepository(awal: List<Tagihan> = emptyList()) : TagihanRepository {
    private val data = MutableStateFlow(awal)
    private var idBerikutnya = (awal.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeSemuaTagihan(): Flow<List<Tagihan>> =
        data.map { daftar -> daftar.sortedWith(compareBy({ it.periode }, { it.penghuniId })) }

    override fun observeTagihanByPenghuni(penghuniId: Long): Flow<List<Tagihan>> =
        data.map { daftar -> daftar.filter { it.penghuniId == penghuniId }.sortedBy { it.periode } }

    override fun observeTagihanById(id: Long): Flow<Tagihan?> = data.map { daftar -> daftar.firstOrNull { it.id == id } }

    override suspend fun getTagihan(penghuniId: Long, periode: YearMonth): Tagihan? =
        data.value.firstOrNull { it.penghuniId == penghuniId && it.periode == periode }

    override suspend fun tambahJikaBelumAda(tagihan: Tagihan): Long? {
        if (getTagihan(tagihan.penghuniId, tagihan.periode) != null) return null
        val baru = tagihan.copy(id = idBerikutnya++)
        data.update { it + baru }
        return baru.id
    }

    override suspend fun ubah(tagihan: Tagihan) =
        data.update { daftar -> daftar.map { if (it.id == tagihan.id) tagihan else it } }
}
