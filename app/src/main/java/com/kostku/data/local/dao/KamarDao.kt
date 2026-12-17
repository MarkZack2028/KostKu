package com.kostku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kostku.data.local.entity.KamarEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KamarDao {
    @Query("SELECT * FROM kamar WHERE isArsip = 0 OR :termasukArsip ORDER BY nomorKamar")
    fun observeSemua(termasukArsip: Boolean): Flow<List<KamarEntity>>

    @Query("SELECT * FROM kamar WHERE id = :id")
    fun observeById(id: Long): Flow<KamarEntity?>

    @Query("SELECT COUNT(*) FROM kamar WHERE nomorKamar = :nomorKamar")
    suspend fun hitungNomorKamar(nomorKamar: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(kamar: KamarEntity): Long

    @Update
    suspend fun update(kamar: KamarEntity)

    @Query("UPDATE kamar SET isArsip = 1 WHERE id = :id")
    suspend fun arsipkan(id: Long)

    @Query("DELETE FROM kamar WHERE id = :id")
    suspend fun hapus(id: Long)

    @Query("SELECT * FROM kamar ORDER BY id")
    suspend fun getSemuaEntity(): List<KamarEntity>

    @Query("DELETE FROM kamar")
    suspend fun hapusSemua()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemua(list: List<KamarEntity>)
}
