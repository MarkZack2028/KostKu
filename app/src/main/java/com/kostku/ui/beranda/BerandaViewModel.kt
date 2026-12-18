package com.kostku.ui.beranda

import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.RingkasanBeranda
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TotalDibayar
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.usecase.HitungRingkasanBeranda
import com.kostku.domain.usecase.MasukanBeranda
import com.kostku.ui.base.BaseViewModel
import com.kostku.util.PenyediaTanggal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * Layar Beranda (tab, layar 1 di desain). [ringkasan] bernilai null selama data pertama dimuat.
 * [namaKos] dari pengaturan, untuk pil "Offline • nama kos".
 */
data class BerandaUiState(
    val isLoading: Boolean = true,
    val namaKos: String = "",
    val ringkasan: RingkasanBeranda? = null,
)

/**
 * Menggabungkan data kamar, penghuni, tagihan, dan pembayaran menjadi [RingkasanBeranda] lewat
 * [HitungRingkasanBeranda]. ViewModel hanya mengumpulkan data; semua hitungan ada di lapisan domain.
 * Tanggal "hari ini" dibaca sekali saat ViewModel dibuat (cukup untuk sesi layar yang dibuka).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BerandaViewModel @Inject constructor(
    kamarRepository: KamarRepository,
    penghuniRepository: PenghuniRepository,
    tagihanRepository: TagihanRepository,
    private val pembayaranRepository: PembayaranRepository,
    settingsRepository: SettingsRepository,
    private val hitungRingkasanBeranda: HitungRingkasanBeranda,
    penyediaTanggal: PenyediaTanggal,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    init {
        val hariIni = penyediaTanggal.hariIni()
        // Dua bulan sebelumnya ikut diambil supaya aktivitas terbaru tidak kosong di awal bulan.
        val awal = hariIni.withDayOfMonth(1).minusMonths(JUMLAH_BULAN_AKTIVITAS)
        val akhir = hariIni.withDayOfMonth(hariIni.lengthOfMonth())

        val daftarPembayaran = pembayaranRepository.observePembayaranAntara(awal, akhir)
        val dataMaster: Flow<DataMaster> = combine(
            kamarRepository.observeKamar(termasukArsip = true),
            penghuniRepository.observeSemuaPenghuni(),
            tagihanRepository.observeSemuaTagihan(),
        ) { kamar, penghuni, tagihan -> DataMaster(kamar, penghuni, tagihan) }
        val dataPembayaran: Flow<DataPembayaran> = combine(
            pembayaranRepository.observeTotalDibayarPerTagihan(),
            daftarPembayaran,
            daftarPembayaran.flatMapLatest { alokasiUntukAktivitas(it) },
        ) { totalDibayar, pembayaran, alokasi -> DataPembayaran(totalDibayar, pembayaran, alokasi) }

        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            combine(dataMaster, dataPembayaran, settingsRepository.pengaturan) { master, bayar, pengaturan ->
                val masukan = MasukanBeranda(
                    kamar = master.kamar,
                    penghuni = master.penghuni,
                    tagihan = master.tagihan,
                    totalDibayar = bayar.totalDibayar,
                    pembayaran = bayar.pembayaran,
                    alokasiPerPembayaran = bayar.alokasi,
                    hariSebelum = pengaturan.hariSebelum,
                )
                BerandaUiState(
                    isLoading = false,
                    namaKos = pengaturan.namaKos,
                    ringkasan = hitungRingkasanBeranda(masukan, hariIni),
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    /** Alokasi hanya diamati untuk pembayaran yang benar-benar tampil, bukan seluruh riwayat. */
    private fun alokasiUntukAktivitas(daftar: List<Pembayaran>): Flow<Map<Long, List<AlokasiPembayaran>>> {
        val tampil = hitungRingkasanBeranda.pembayaranTerbaru(daftar)
        if (tampil.isEmpty()) return flowOf(emptyMap())
        return combine(
            tampil.map { pembayaran ->
                pembayaranRepository.observeAlokasi(pembayaran.id).map { pembayaran.id to it }
            },
        ) { pasangan -> pasangan.toMap() }
    }

    private class DataMaster(val kamar: List<Kamar>, val penghuni: List<Penghuni>, val tagihan: List<Tagihan>)

    private class DataPembayaran(
        val totalDibayar: List<TotalDibayar>,
        val pembayaran: List<Pembayaran>,
        val alokasi: Map<Long, List<AlokasiPembayaran>>,
    )

    private companion object {
        const val JUMLAH_BULAN_AKTIVITAS = 2L
    }
}
