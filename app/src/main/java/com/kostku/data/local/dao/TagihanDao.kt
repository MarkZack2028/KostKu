package com.kostku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kostku.data.local.entity.TagihanEntity
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

@Dao
interface TagihanDao {
    @Query("SELECT * FROM tagihan ORDER BY periode, penghuniId")
    fun observeSemua(): Flow<List<TagihanEntity>>

    @Query("SELECT * FROM tagihan WHERE penghuniId = :penghuniId ORDER BY periode")
    fun observeByPenghuni(penghuniId: Long): Flow<List<TagihanEntity>>

    @Query("SELECT * FROM tagihan WHERE id = :id")
    fun observeById(id: Long): Flow<TagihanEntity?>

    @Query("SELECT * FROM tagihan WHERE penghuniId = :penghuniId AND periode = :periode LIMIT 1")
    suspend fun getByPenghuniDanPeriode(penghuniId: Long, periode: YearMonth): TagihanEntity?

    /** Mengembalikan -1 jika (penghuniId, periode) sudah ada. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAbaikanDuplikat(tagihan: TagihanEntity): Long

    @Update
    suspend fun update(tagihan: TagihanEntity)

    @Query("SELECT * FROM tagihan ORDER BY id")
    suspend fun getSemuaEntity(): List<TagihanEntity>

    @Query("DELETE FROM tagihan")
    suspend fun hapusSemua()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemua(list: List<TagihanEntity>)
}
