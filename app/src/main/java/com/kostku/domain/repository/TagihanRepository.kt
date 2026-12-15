package com.kostku.domain.repository

import com.kostku.domain.model.Tagihan
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

/** Kontrak data tagihan. Status tagihan tidak disimpan (BR-07). */
interface TagihanRepository {
    fun observeSemuaTagihan(): Flow<List<Tagihan>>
    fun observeTagihanByPenghuni(penghuniId: Long): Flow<List<Tagihan>>
    fun observeTagihanById(id: Long): Flow<Tagihan?>
    suspend fun getTagihan(penghuniId: Long, periode: YearMonth): Tagihan?

    /** Mengembalikan id tagihan baru, atau null jika tagihan untuk penghuni dan periode itu sudah ada (BR-14). */
    suspend fun tambahJikaBelumAda(tagihan: Tagihan): Long?
    suspend fun ubah(tagihan: Tagihan)
}
