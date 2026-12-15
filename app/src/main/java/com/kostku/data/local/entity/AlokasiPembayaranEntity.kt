package com.kostku.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "alokasi_pembayaran",
    foreignKeys = [
        ForeignKey(
            entity = PembayaranEntity::class,
            parentColumns = ["id"],
            childColumns = ["pembayaranId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagihanEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagihanId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("pembayaranId"), Index("tagihanId")],
)
data class AlokasiPembayaranEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pembayaranId: Long,
    val tagihanId: Long,
    val nominal: Long,
)
