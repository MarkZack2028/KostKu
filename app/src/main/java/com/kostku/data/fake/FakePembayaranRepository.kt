package com.kostku.data.fake

import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.TotalDibayar
import com.kostku.domain.repository.PembayaranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * Implementasi [PembayaranRepository] di memori untuk unit test dan preview Compose.
 * [penghuniDariTagihan] memetakan id tagihan ke id penghuni, karena fake ini tidak menyimpan tagihan.
 */
class FakePembayaranRepository(
    private val penghuniDariTagihan: (tagihanId: Long) -> Long? = { null },
) : PembayaranRepository {
    private val pembayaran = MutableStateFlow<List<Pembayaran>>(emptyList())
    private val alokasi = MutableStateFlow<List<AlokasiPembayaran>>(emptyList())
    private var idPembayaranBerikutnya = 1L
    private var idAlokasiBerikutnya = 1L

    override fun observePembayaranById(id: Long): Flow<Pembayaran?> =
        pembayaran.map { semua -> semua.firstOrNull { it.id == id } }

    override fun observePembayaranByTagihan(tagihanId: Long): Flow<List<Pembayaran>> =
        combine(pembayaran, alokasi) { semua, semuaAlokasi ->
            val ids = semuaAlokasi.filter { it.tagihanId == tagihanId }.map { it.pembayaranId }.toSet()
            semua.filter { it.id in ids }.sortedByDescending { it.tanggalBayar }
        }

    override fun observePembayaranByPenghuni(penghuniId: Long): Flow<List<Pembayaran>> =
        combine(pembayaran, alokasi) { semua, semuaAlokasi ->
            val ids = semuaAlokasi
                .filter { penghuniDariTagihan(it.tagihanId) == penghuniId }
                .map { it.pembayaranId }
                .toSet()
            semua.filter { it.id in ids }.sortedByDescending { it.tanggalBayar }
        }

    override fun observePembayaranAntara(dari: LocalDate, sampai: LocalDate): Flow<List<Pembayaran>> =
        pembayaran.map { semua -> semua.filter { it.tanggalBayar in dari..sampai }.sortedBy { it.tanggalBayar } }

    override fun observeAlokasi(pembayaranId: Long): Flow<List<AlokasiPembayaran>> =
        alokasi.map { semua -> semua.filter { it.pembayaranId == pembayaranId } }

    override fun observeTotalDibayarPerTagihan(): Flow<List<TotalDibayar>> =
        alokasi.map { semua ->
            semua.groupBy { it.tagihanId }.map { (tagihanId, daftar) -> TotalDibayar(tagihanId, daftar.sumOf { it.nominal }) }
        }

    override suspend fun simpan(pembayaran: Pembayaran, alokasi: List<AlokasiPembayaran>): Long {
        require(alokasi.isNotEmpty()) { "Pembayaran harus dialokasikan ke minimal satu tagihan" }
        val baru = pembayaran.copy(id = idPembayaranBerikutnya++)
        this.pembayaran.update { it + baru }
        this.alokasi.update { lama -> lama + alokasi.map { it.copy(id = idAlokasiBerikutnya++, pembayaranId = baru.id) } }
        return baru.id
    }
}