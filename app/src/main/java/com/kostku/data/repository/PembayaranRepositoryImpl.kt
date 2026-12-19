package com.kostku.data.repository

import com.kostku.data.local.dao.AlokasiPembayaranDao
import com.kostku.data.local.dao.PembayaranDao
import com.kostku.data.local.toDomain
import com.kostku.data.local.toEntity
import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.TotalDibayar
import com.kostku.domain.repository.PembayaranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

/** Implementasi [PembayaranRepository] berbasis Room. */
class PembayaranRepositoryImpl @Inject constructor(
    private val pembayaranDao: PembayaranDao,
    private val alokasiDao: AlokasiPembayaranDao,
) : PembayaranRepository {
    override fun observePembayaranById(id: Long): Flow<Pembayaran?> =
        pembayaranDao.observeById(id).map { it?.toDomain() }

    override fun observePembayaranByTagihan(tagihanId: Long): Flow<List<Pembayaran>> =
        pembayaranDao.observeByTagihan(tagihanId).map { daftar -> daftar.map { it.toDomain() } }

    override fun observePembayaranByPenghuni(penghuniId: Long): Flow<List<Pembayaran>> =
        pembayaranDao.observeByPenghuni(penghuniId).map { daftar -> daftar.map { it.toDomain() } }

    override fun observePembayaranAntara(dari: LocalDate, sampai: LocalDate): Flow<List<Pembayaran>> =
        pembayaranDao.observeAntara(dari, sampai).map { daftar -> daftar.map { it.toDomain() } }

    override fun observeAlokasi(pembayaranId: Long): Flow<List<AlokasiPembayaran>> =
        alokasiDao.observeByPembayaran(pembayaranId).map { daftar -> daftar.map { it.toDomain() } }

    override fun observeTotalDibayarPerTagihan(): Flow<List<TotalDibayar>> =
        alokasiDao.observeTotalPerTagihan().map { daftar -> daftar.map { it.toDomain() } }

    override suspend fun simpan(pembayaran: Pembayaran, alokasi: List<AlokasiPembayaran>): Long {
        require(alokasi.isNotEmpty()) { "Pembayaran harus dialokasikan ke minimal satu tagihan" }
        return pembayaranDao.simpanDenganAlokasi(pembayaran.toEntity(), alokasi.map { it.toEntity() })
    }
}