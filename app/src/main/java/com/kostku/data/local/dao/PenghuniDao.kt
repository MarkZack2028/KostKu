package com.kostku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kostku.data.local.entity.PenghuniEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PenghuniDao {
    @Query("SELECT * FROM penghuni WHERE tanggalKeluar IS NULL ORDER BY nama")
    fun observeAktif(): Flow<List<PenghuniEntity>>

    @Query("SELECT * FROM penghuni ORDER BY nama")
    fun observeSemua(): Flow<List<PenghuniEntity>>

    @Query("SELECT * FROM penghuni WHERE kamarId = :kamarId ORDER BY tanggalMasuk DESC")
    fun observeByKamar(kamarId: Long): Flow<List<PenghuniEntity>>

    @Query("SELECT * FROM penghuni WHERE id = :id")
    fun observeById(id: Long): Flow<PenghuniEntity?>

    @Query("SELECT * FROM penghuni WHERE kamarId = :kamarId AND tanggalKeluar IS NULL LIMIT 1")
    suspend fun getAktifByKamar(kamarId: Long): PenghuniEntity?

    @Insert
    suspend fun insert(penghuni: PenghuniEntity): Long

    @Update
    suspend fun update(penghuni: PenghuniEntity)

    @Query("SELECT * FROM penghuni ORDER BY id")
    suspend fun getSemuaEntity(): List<PenghuniEntity>

    @Query("DELETE FROM penghuni")
    suspend fun hapusSemua()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemua(list: List<PenghuniEntity>)
}
