package com.kostku.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

/** Tidak ada kolom status: status dihitung (BR-07). UNIQUE(penghuniId, periode) menjaga BR-14. */
@Entity(
    tableName = "tagihan",
    foreignKeys = [
        ForeignKey(
            entity = PenghuniEntity::class,
            parentColumns = ["id"],
            childColumns = ["penghuniId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["penghuniId", "periode"], unique = true)],
)
data class TagihanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val penghuniId: Long,
    val periode: YearMonth,
    val nominal: Long,
    val tanggalJatuhTempo: LocalDate,
    val terakhirDiingatkan: LocalDateTime?,
)
