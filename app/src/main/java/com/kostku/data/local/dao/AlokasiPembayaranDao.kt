package com.kostku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kostku.data.local.entity.AlokasiPembayaranEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlokasiPembayaranDao {
    @Query("SELECT * FROM alokasi_pembayaran WHERE pembayaranId = :pembayaranId ORDER BY id")
    fun observeByPembayaran(pembayaranId: Long): Flow<List<AlokasiPembayaranEntity>>

    @Query("SELECT tagihanId, SUM(nominal) AS total FROM alokasi_pembayaran GROUP BY tagihanId")
    fun observeTotalPerTagihan(): Flow<List<TotalPerTagihanRow>>

    @Query("SELECT * FROM alokasi_pembayaran ORDER BY id")
    suspend fun getSemuaEntity(): List<AlokasiPembayaranEntity>

    @Query("DELETE FROM alokasi_pembayaran")
    suspend fun hapusSemua()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemua(list: List<AlokasiPembayaranEntity>)
}

/** Baris hasil agregasi total alokasi per tagihan. */
data class TotalPerTagihanRow(
    val tagihanId: Long,
    val total: Long,
)
