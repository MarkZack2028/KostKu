package com.kostku.ui.penghuni

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.domain.model.denganSisa
import com.kostku.domain.model.totalSisa
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.usecase.HitungStatusTagihan
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.navigation.Screen
import com.kostku.util.PenyediaTanggal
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
import javax.inject.Inject

data class DetailPenghuniUiState(
    val isLoading: Boolean = true,
    val penghuni: Penghuni? = null,
    val nomorKamar: String? = null,
    /** Semua tagihan penghuni, urut dari periode tertua, termasuk setelah check-out (BR-04, FR-34). */
    val tagihan: List<TagihanDenganSisa> = emptyList(),
    /** Status BR-07 per id tagihan (F-04), dihitung dari sisa dan tanggal hari ini. */
    val statusTagihan: Map<Long, StatusTagihan> = emptyMap(),
    /** Riwayat pembayaran (F-03), terbaru di atas. Pembayaran multi-tagihan tampil sebagai satu baris. */
    val riwayatPembayaran: List<Pembayaran> = emptyList(),
) {
    /** Tombol "Catat Pembayaran" hanya berguna jika ada sisa. Penghuni check-out tetap boleh membayar (BR-04). */
    val bisaCatatPembayaran: Boolean get() = tagihan.any { it.belumLunas }

    val totalSisa: Long get() = tagihan.totalSisa()
}

/**
 * Layar 6 Detail Penghuni: informasi penghuni dan daftar tagihan beserta sisanya.
 * Tagihan penghuni yang sudah check-out tetap tampil di sini (UC-06 langkah 11).
 * Badge status dihitung `HitungStatusTagihan` (F-04). Riwayat pembayaran berasal dari F-03.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailPenghuniViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    penghuniRepository: PenghuniRepository,
    kamarRepository: KamarRepository,
    tagihanRepository: TagihanRepository,
    pembayaranRepository: PembayaranRepository,
    private val hitungStatusTagihan: HitungStatusTagihan,
    private val penyediaTanggal: PenyediaTanggal,
) : BaseViewModel() {

    private val penghuniId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.DetailPenghuni.ARG_PENGHUNI_ID)) {
        "Argumen ${Screen.DetailPenghuni.ARG_PENGHUNI_ID} wajib ada untuk membuka detail penghuni."
    }

    private val _uiState = MutableStateFlow(DetailPenghuniUiState())
    val uiState: StateFlow<DetailPenghuniUiState> = _uiState.asStateFlow()

    init {
        val penghuniFlow = penghuniRepository.observePenghuniById(penghuniId)
        val nomorKamarFlow = penghuniFlow.flatMapLatest { penghuni ->
            penghuni?.let { kamarRepository.observeKamarById(it.kamarId).map { kamar -> kamar?.nomorKamar } }
                ?: flowOf(null)
        }
        val tagihanFlow = combine(
            tagihanRepository.observeTagihanByPenghuni(penghuniId),
            pembayaranRepository.observeTotalDibayarPerTagihan(),
        ) { tagihan, totalDibayar -> tagihan.denganSisa(totalDibayar) }

        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            combine(
                penghuniFlow,
                nomorKamarFlow,
                tagihanFlow,
                pembayaranRepository.observePembayaranByPenghuni(penghuniId),
            ) { penghuni, nomorKamar, tagihan, riwayat ->
                val hariIni = penyediaTanggal.hariIni()
                DetailPenghuniUiState(
                    isLoading = false,
                    penghuni = penghuni,
                    nomorKamar = nomorKamar,
                    tagihan = tagihan,
                    statusTagihan = tagihan.associate { it.tagihan.id to hitungStatusTagihan(it, hariIni) },
                    riwayatPembayaran = riwayat.sortedWith(compareByDescending<Pembayaran> { it.tanggalBayar }.thenByDescending { it.id }),
                )
            }.collect { state -> _uiState.value = state }
        }
    }
}
