package com.kostku.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "penghuni",
    foreignKeys = [
        ForeignKey(
            entity = KamarEntity::class,
            parentColumns = ["id"],
            childColumns = ["kamarId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("kamarId")],
)
data class PenghuniEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kamarId: Long,
    val nama: String,
    val noHp: String,
    val tanggalMasuk: LocalDate,
    val tanggalKeluar: LocalDate?,
    val tarifSewa: Long,
    val tanggalJatuhTempo: Int,
)
