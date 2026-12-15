package com.kostku.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "kamar",
    indices = [Index(value = ["nomorKamar"], unique = true)],
)
data class KamarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nomorKamar: String,
    val tarifBulanan: Long,
    val catatan: String?,
    val isArsip: Boolean,
)
