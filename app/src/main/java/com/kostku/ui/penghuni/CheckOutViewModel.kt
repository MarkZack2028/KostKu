package com.kostku.ui.penghuni

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.domain.model.denganSisa
import com.kostku.domain.model.totalSisa
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.usecase.CheckOutPenghuni
import com.kostku.domain.usecase.GalatCheckOut
import com.kostku.domain.usecase.HasilCheckOut
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.base.UiEvent
import com.kostku.ui.navigation.Screen
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

data class CheckOutUiState(
    val isLoading: Boolean = true,
    val isMenyimpan: Boolean = false,
    val penghuni: Penghuni? = null,
    val nomorKamar: String? = null,
    /** Hanya tagihan yang masih punya sisa (UC-06 langkah 4, include UC-07). */
    val tagihanBelumLunas: List<TagihanDenganSisa> = emptyList(),
    val tanggalKeluar: LocalDate? = null,
    val galatTanggalKeluar: GalatCheckOut? = null,
    val tampilkanKonfirmasi: Boolean = false,
    /** Terisi setelah check-out tersimpan. Layar lalu kembali dan menampilkan pesan ini. */
    val pesanSelesai: String? = null,
) {
    val totalSisa: Long get() = tagihanBelumLunas.totalSisa()
}

/** Layar 7 Check-out Penghuni (FR-07, FR-33, FR-34, US-05, UC-06). */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CheckOutViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    penghuniRepository: PenghuniRepository,
    kamarRepository: KamarRepository,
    tagihanRepository: TagihanRepository,
    pembayaranRepository: PembayaranRepository,
    private val checkOutPenghuni: CheckOutPenghuni,
) : BaseViewModel() {

    private val penghuniId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.CheckOut.ARG_PENGHUNI_ID)) {
        "Argumen ${Screen.CheckOut.ARG_PENGHUNI_ID} wajib ada untuk membuka check-out."
    }

    private val _uiState = MutableStateFlow(CheckOutUiState(tanggalKeluar = LocalDate.now()))
    val uiState: StateFlow<CheckOutUiState> = _uiState.asStateFlow()

    init {
        val penghuniFlow = penghuniRepository.observePenghuniById(penghuniId)
        val nomorKamarFlow = penghuniFlow.flatMapLatest { penghuni ->
            penghuni?.let { kamarRepository.observeKamarById(it.kamarId).map { kamar -> kamar?.nomorKamar } }
                ?: flowOf(null)
        }
        val tagihanFlow = combine(
            tagihanRepository.observeTagihanByPenghuni(penghuniId),
            pembayaranRepository.observeTotalDibayarPerTagihan(),
        ) { tagihan, totalDibayar -> tagihan.denganSisa(totalDibayar).filter { it.belumLunas } }

        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            combine(penghuniFlow, nomorKamarFlow, tagihanFlow) { penghuni, nomorKamar, tagihan ->
                Triple(penghuni, nomorKamar, tagihan)
            }.collect { (penghuni, nomorKamar, tagihan) ->
                _uiState.update { state ->
                    // Setelah check-out berhasil, data terakhir dipertahankan sampai layar ditutup.
                    if (state.pesanSelesai != null) {
                        state
                    } else {
                        state.copy(isLoading = false, penghuni = penghuni, nomorKamar = nomorKamar, tagihanBelumLunas = tagihan)
                    }
                }
            }
        }
    }

    fun ubahTanggalKeluar(nilai: LocalDate) = _uiState.update { it.copy(tanggalKeluar = nilai, galatTanggalKeluar = null) }

    /** UC-06 langkah 6: tanggal diperiksa dulu, baru dialog konfirmasi ditampilkan. */
    fun mintaKonfirmasi() {
        val state = _uiState.value
        val penghuni = state.penghuni ?: return
        when (val galat = CheckOutPenghuni.validasiTanggalKeluar(penghuni, state.tanggalKeluar)) {
            null -> _uiState.update { it.copy(tampilkanKonfirmasi = true) }
            else -> _uiState.update { it.copy(galatTanggalKeluar = galat) }
        }
    }

    /** Flowchart SC-09: pemilik tidak mengonfirmasi, jadi tidak ada yang berubah. */
    fun batalKonfirmasi() = _uiState.update { it.copy(tampilkanKonfirmasi = false) }

    fun konfirmasi() {
        val state = _uiState.value
        if (state.isMenyimpan) return
        _uiState.update { it.copy(tampilkanKonfirmasi = false, isMenyimpan = true) }
        launchSafely(onError = { _uiState.update { it.copy(isMenyimpan = false) } }) {
            when (val hasil = checkOutPenghuni(penghuniId, state.tanggalKeluar)) {
                is HasilCheckOut.Berhasil -> _uiState.update {
                    val keluar = hasil.penghuni.tanggalKeluar?.formatTanggal().orEmpty()
                    val catatanSisa = if (state.totalSisa > 0) {
                        " Sisa tagihan ${state.totalSisa.formatRupiah()} tetap tersimpan."
                    } else {
                        ""
                    }
                    it.copy(
                        isMenyimpan = false,
                        pesanSelesai = "${hasil.penghuni.nama} check-out pada $keluar.$catatanSisa",
                    )
                }
                is HasilCheckOut.Gagal -> _uiState.update { it.copy(isMenyimpan = false, galatTanggalKeluar = hasil.galat) }
                HasilCheckOut.PenghuniTidakAktif -> {
                    _uiState.update { it.copy(isMenyimpan = false) }
                    kirimEvent(UiEvent.TampilkanPesan("Penghuni ini sudah tidak aktif."))
                }
            }
        }
    }
}
