package com.kostku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.kostku.data.local.entity.AlokasiPembayaranEntity
import com.kostku.data.local.entity.PembayaranEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface PembayaranDao {
    @Query("SELECT * FROM pembayaran WHERE id = :id")
    fun observeById(id: Long): Flow<PembayaranEntity?>

    @Query(
        """
        SELECT p.* FROM pembayaran p
        INNER JOIN alokasi_pembayaran a ON a.pembayaranId = p.id
        WHERE a.tagihanId = :tagihanId
        ORDER BY p.tanggalBayar DESC, p.id DESC
        """,
    )
    fun observeByTagihan(tagihanId: Long): Flow<List<PembayaranEntity>>

    @Query(
        """
        SELECT DISTINCT p.* FROM pembayaran p
        INNER JOIN alokasi_pembayaran a ON a.pembayaranId = p.id
        INNER JOIN tagihan t ON t.id = a.tagihanId
        WHERE t.penghuniId = :penghuniId
        ORDER BY p.tanggalBayar DESC, p.id DESC
        """,
    )
    fun observeByPenghuni(penghuniId: Long): Flow<List<PembayaranEntity>>

    @Query("SELECT * FROM pembayaran WHERE tanggalBayar BETWEEN :dari AND :sampai ORDER BY tanggalBayar, id")
    fun observeAntara(dari: LocalDate, sampai: LocalDate): Flow<List<PembayaranEntity>>

    @Insert
    suspend fun insert(pembayaran: PembayaranEntity): Long

    @Insert
    suspend fun insertAlokasi(alokasi: List<AlokasiPembayaranEntity>)

    /** Menyimpan pembayaran dan alokasinya secara atomik: gagal satu, batal semua. */
    @Transaction
    suspend fun simpanDenganAlokasi(
        pembayaran: PembayaranEntity,
        alokasi: List<AlokasiPembayaranEntity>,
    ): Long {
        val pembayaranId = insert(pembayaran)
        insertAlokasi(alokasi.map { it.copy(pembayaranId = pembayaranId) })
        return pembayaranId
    }

    @Query("SELECT * FROM pembayaran ORDER BY id")
    suspend fun getSemuaEntity(): List<PembayaranEntity>

    @Query("DELETE FROM pembayaran")
    suspend fun hapusSemua()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSemua(list: List<PembayaranEntity>)
}