package com.kostku.ui.kamar

import com.kostku.domain.model.FilterKamar
import com.kostku.domain.model.KamarDenganPenghuni
import com.kostku.domain.model.StatusDenah
import com.kostku.domain.model.StatusKamar
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.denganPenghuniAktif
import com.kostku.domain.model.jumlahPerStatus
import com.kostku.domain.model.saringKamar
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.model.denganSisa
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.usecase.HitungStatusTagihan
import com.kostku.util.PenyediaTanggal
import com.kostku.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Cara menampilkan kamar di tab Kamar. Pilihan bertahan selama ViewModel hidup, tidak disimpan. */
enum class TampilanKamar { DAFTAR, DENAH }

/** Satu baris di daftar kamar, sekaligus satu kotak di denah. */
data class KamarItemUi(
    val id: Long,
    val nomorKamar: String,
    val tarifBulanan: Long,
    val status: StatusKamar,
    val namaPenghuni: String?,
    /** Badge tagihan terburuk (UC-01 A1, F-04). Null jika kamar kosong atau penghuninya belum punya tagihan. */
    val statusTagihanTerburuk: StatusTagihan? = null,
) {
    val statusDenah: StatusDenah get() = StatusDenah.dari(status, statusTagihanTerburuk)
}

data class KamarListUiState(
    val isLoading: Boolean = true,
    val daftar: List<KamarItemUi> = emptyList(),
    val filter: FilterKamar = FilterKamar.SEMUA,
    val kueri: String = "",
    val jumlahSemua: Int = 0,
    val jumlahTerisi: Int = 0,
    val jumlahKosong: Int = 0,
    val tampilan: TampilanKamar = TampilanKamar.DAFTAR,
    /** Angka legenda denah, dihitung dari semua kamar aktif (tidak terpengaruh filter dan pencarian). */
    val jumlahPerStatusDenah: Map<StatusDenah, Int> = emptyMap(),
) {
    /** Belum ada kamar sama sekali, bukan sekadar hasil filter yang kosong (UC-01 A3). */
    val belumAdaKamar: Boolean get() = !isLoading && jumlahSemua == 0
}

/** Daftar kamar aktif dengan filter status dan pencarian (FR-01, US-01). Kamar arsip tidak tampil (UC-01 A2). */
@HiltViewModel
class KamarListViewModel @Inject constructor(
    kamarRepository: KamarRepository,
    penghuniRepository: PenghuniRepository,
    tagihanRepository: TagihanRepository,
    pembayaranRepository: PembayaranRepository,
    private val hitungStatusTagihan: HitungStatusTagihan,
    private val penyediaTanggal: PenyediaTanggal,
) : BaseViewModel() {

    private val _filter = MutableStateFlow(FilterKamar.SEMUA)
    private val _kueri = MutableStateFlow("")
    private val _tampilan = MutableStateFlow(TampilanKamar.DAFTAR)
    private val _uiState = MutableStateFlow(KamarListUiState())
    val uiState: StateFlow<KamarListUiState> = _uiState.asStateFlow()

    init {
        // F-04: status tagihan terburuk per penghuni aktif, untuk badge di setiap kamar terisi (UC-01 A1).
        val statusTerburukFlow = combine(
            tagihanRepository.observeSemuaTagihan(),
            pembayaranRepository.observeTotalDibayarPerTagihan(),
        ) { tagihan, totalDibayar ->
            val hariIni = penyediaTanggal.hariIni()
            tagihan.denganSisa(totalDibayar)
                .groupBy { it.tagihan.penghuniId }
                .mapValues { (_, daftar) -> hitungStatusTagihan.statusTerburuk(daftar, hariIni) }
        }

        launchSafely {
            combine(
                combine(kamarRepository.observeKamar(), penghuniRepository.observePenghuniAktif(), statusTerburukFlow) { kamar, penghuniAktif, statusTerburuk ->
                    Triple(kamar, penghuniAktif, statusTerburuk)
                },
                _filter,
                _kueri,
                _tampilan,
            ) { (kamar, penghuniAktif, statusTerburuk), filter, kueri, tampilan ->
                val semua = kamar.denganPenghuniAktif(penghuniAktif)
                KamarListUiState(
                    isLoading = false,
                    daftar = saringKamar(semua, filter, kueri).map { it.keItemUi(statusTerburuk) },
                    filter = filter,
                    kueri = kueri,
                    jumlahSemua = semua.size,
                    jumlahTerisi = semua.count { it.status == StatusKamar.TERISI },
                    jumlahKosong = semua.count { it.status == StatusKamar.KOSONG },
                    tampilan = tampilan,
                    jumlahPerStatusDenah = semua.map { it.keItemUi(statusTerburuk).statusDenah }.jumlahPerStatus(),
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    fun pilihFilter(filter: FilterKamar) {
        _filter.value = filter
        _uiState.update { it.copy(filter = filter) }
    }

    fun ubahKueri(kueri: String) {
        _kueri.value = kueri
        _uiState.update { it.copy(kueri = kueri) }
    }

    fun pilihTampilan(tampilan: TampilanKamar) {
        _tampilan.value = tampilan
        _uiState.update { it.copy(tampilan = tampilan) }
    }

    private fun KamarDenganPenghuni.keItemUi(statusTerburuk: Map<Long, StatusTagihan?>) = KamarItemUi(
        id = kamar.id,
        nomorKamar = kamar.nomorKamar,
        tarifBulanan = kamar.tarifBulanan,
        status = status,
        namaPenghuni = penghuniAktif?.nama,
        statusTagihanTerburuk = penghuniAktif?.let { statusTerburuk[it.id] },
    )
}
