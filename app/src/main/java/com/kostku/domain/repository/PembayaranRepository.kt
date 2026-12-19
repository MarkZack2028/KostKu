package com.kostku.domain.repository

import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.TotalDibayar
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Kontrak data pembayaran dan alokasinya (keputusan Q-02).
 * Validasi nominal (BR-13) dan urutan alokasi dikerjakan di lapisan domain fitur F-03.
 */
interface PembayaranRepository {
    fun observePembayaranById(id: Long): Flow<Pembayaran?>
    fun observePembayaranByTagihan(tagihanId: Long): Flow<List<Pembayaran>>
    fun observePembayaranByPenghuni(penghuniId: Long): Flow<List<Pembayaran>>
    fun observePembayaranAntara(dari: LocalDate, sampai: LocalDate): Flow<List<Pembayaran>>
    fun observeAlokasi(pembayaranId: Long): Flow<List<AlokasiPembayaran>>
    fun observeTotalDibayarPerTagihan(): Flow<List<TotalDibayar>>

    /** Menyimpan pembayaran beserta alokasinya dalam satu transaksi. Mengembalikan id pembayaran. */
    suspend fun simpan(pembayaran: Pembayaran, alokasi: List<AlokasiPembayaran>): Long
}