package com.kostku.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kostku.domain.model.MetodePembayaran
import java.time.LocalDate

@Entity(
    tableName = "pembayaran",
    indices = [Index("tanggalBayar")],
)
data class PembayaranEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggalBayar: LocalDate,
    val nominal: Long,
    val metode: MetodePembayaran,
    val fotoPath: String?,
    val catatan: String?,
)
