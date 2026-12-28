package com.kostku.ui.tagihan

import com.kostku.domain.model.FilterTagihan
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.denganSisa
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.usecase.BuatTagihanBerkala
import com.kostku.domain.usecase.HitungStatusTagihan
import com.kostku.domain.usecase.tingkatKeparahan
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.base.UiEvent
import com.kostku.util.PenyediaTanggal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import javax.inject.Inject

/** Satu kartu tagihan di layar Tagihan. Status sudah dihitung, tidak dihitung ulang di Composable. */
data class TagihanItemUi(
    val tagihanId: Long,
    val penghuniId: Long,
    val namaPenghuni: String,
    val nomorKamar: String?,
    val periode: YearMonth,
    val nominal: Long,
    val totalDibayar: Long,
    val sisa: Long,
    val tanggalJatuhTempo: LocalDate,
    val status: StatusTagihan,
    /** Penanda tampilan "Jatuh tempo" (keputusan D-01), bukan status. */
    val akanJatuhTempo: Boolean,
    /** Waktu terakhir pemilik mengingatkan lewat WhatsApp, null jika belum pernah (FR-39). */
    val terakhirDiingatkan: LocalDateTime? = null,
) {
    /** Tombol WhatsApp hanya untuk tagihan yang belum lunas (BR-16). Penghuni check-out tetap boleh diingatkan. */
    val bisaDiingatkan: Boolean get() = status != StatusTagihan.LUNAS
}

data class TagihanUiState(
    val isLoading: Boolean = true,
    val filter: FilterTagihan = FilterTagihan.SEMUA,
    /** Tagihan yang lolos filter, tertua jatuh tempo lebih dulu, menunggak paling atas. */
    val daftar: List<TagihanItemUi> = emptyList(),
    val jumlahPerFilter: Map<FilterTagihan, Int> = emptyMap(),
    /** Total sisa semua tagihan yang belum lunas, tidak terpengaruh filter (FR-32). */
    val totalSisa: Long = 0,
    val jumlahMenunggak: Int = 0,
    val adaTagihan: Boolean = false,
)

/**
 * Layar Tagihan (tab, UC-07 A1): daftar semua tagihan dengan status BR-07, sisa, dan filter
 * Semua / Akan Jatuh Tempo / Belum Bayar / Menunggak / Lunas. Tagihan penghuni yang sudah
 * check-out tetap tampil karena masih bisa dibayar (BR-04, FR-34).
 */
@HiltViewModel
class TagihanViewModel @Inject constructor(
    tagihanRepository: TagihanRepository,
    pembayaranRepository: PembayaranRepository,
    penghuniRepository: PenghuniRepository,
    kamarRepository: KamarRepository,
    settingsRepository: SettingsRepository,
    private val hitungStatusTagihan: HitungStatusTagihan,
    private val penyediaTanggal: PenyediaTanggal,
    private val buatTagihanBerkala: BuatTagihanBerkala,
) : BaseViewModel() {

    private val _filter = MutableStateFlow(FilterTagihan.SEMUA)
    private val _uiState = MutableStateFlow(TagihanUiState())
    val uiState: StateFlow<TagihanUiState> = _uiState.asStateFlow()

    init {
        val semuaFlow = combine(
            tagihanRepository.observeSemuaTagihan(),
            pembayaranRepository.observeTotalDibayarPerTagihan(),
            penghuniRepository.observeSemuaPenghuni(),
            kamarRepository.observeKamar(termasukArsip = true),
            settingsRepository.pengaturan,
        ) { tagihan, totalDibayar, penghuni, kamar, pengaturan ->
            val hariIni = penyediaTanggal.hariIni()
            val penghuniPerId = penghuni.associateBy { it.id }
            val nomorKamarPerId = kamar.associate { it.id to it.nomorKamar }
            tagihan.denganSisa(totalDibayar).mapNotNull { item ->
                val pemilik = penghuniPerId[item.tagihan.penghuniId] ?: return@mapNotNull null
                TagihanItemUi(
                    tagihanId = item.tagihan.id,
                    penghuniId = pemilik.id,
                    namaPenghuni = pemilik.nama,
                    nomorKamar = nomorKamarPerId[pemilik.kamarId],
                    periode = item.tagihan.periode,
                    nominal = item.tagihan.nominal,
                    totalDibayar = item.totalDibayar,
                    sisa = item.sisa,
                    tanggalJatuhTempo = item.tagihan.tanggalJatuhTempo,
                    status = hitungStatusTagihan(item, hariIni),
                    akanJatuhTempo = hitungStatusTagihan.akanJatuhTempo(item, hariIni, pengaturan.hariSebelum),
                    terakhirDiingatkan = item.tagihan.terakhirDiingatkan,
                )
            }
        }

        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            combine(semuaFlow, _filter) { semua, filter ->
                TagihanUiState(
                    isLoading = false,
                    filter = filter,
                    daftar = semua
                        .filter { filter.cocok(it.status, it.akanJatuhTempo) }
                        .sortedWith(urutanTampil),
                    jumlahPerFilter = FilterTagihan.entries.associateWith { f ->
                        semua.count { f.cocok(it.status, it.akanJatuhTempo) }
                    },
                    totalSisa = semua.sumOf { it.sisa },
                    jumlahMenunggak = semua.count { it.status == StatusTagihan.MENUNGGAK },
                    adaTagihan = semua.isNotEmpty(),
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    fun pilihFilter(filter: FilterTagihan) {
        _filter.value = filter
    }

    /** Tombol "Buat Tagihan" untuk uji dan demo, hanya ditampilkan di build debug (keputusan D-02). */
    fun buatTagihanSekarang() {
        launchSafely {
            val hasil = buatTagihanBerkala(penyediaTanggal.hariIni())
            val pesan = if (hasil.jumlahDibuat == 0) {
                "Tidak ada tagihan baru. Semua tagihan periode berjalan sudah ada."
            } else {
                "${hasil.jumlahDibuat} tagihan baru dibuat."
            }
            kirimEvent(UiEvent.TampilkanPesan(pesan))
        }
    }
}

/** Menunggak paling atas, lalu belum bayar, lalu lunas; dalam satu status, jatuh tempo terdekat lebih dulu. */
private val urutanTampil: Comparator<TagihanItemUi> =
    compareByDescending<TagihanItemUi> { it.status.tingkatKeparahan() }
        .thenBy { it.tanggalJatuhTempo }
        .thenBy { it.namaPenghuni }
