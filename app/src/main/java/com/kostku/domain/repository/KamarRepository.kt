package com.kostku.domain.repository

import com.kostku.domain.model.Kamar
import kotlinx.coroutines.flow.Flow

/** Kontrak data kamar. Aturan hapus atau arsip (BR-12) diputuskan di lapisan domain fitur F-01. */
interface KamarRepository {
    fun observeKamar(termasukArsip: Boolean = false): Flow<List<Kamar>>
    fun observeKamarById(id: Long): Flow<Kamar?>
    suspend fun isNomorKamarDipakai(nomorKamar: String): Boolean
    suspend fun tambah(kamar: Kamar): Long
    suspend fun ubah(kamar: Kamar)
    suspend fun arsipkan(id: Long)
    suspend fun hapusPermanen(id: Long)
}
