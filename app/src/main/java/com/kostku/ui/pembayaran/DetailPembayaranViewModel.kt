package com.kostku.ui.pembayaran

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenyimpananFotoBukti
import com.kostku.domain.repository.TagihanRepository
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import java.time.YearMonth
import javax.inject.Inject

/** Status berkas foto bukti pada layar Detail Pembayaran */
enum class StatusFotoBukti {
    TIDAK_ADA,
    TERSEDIA,
    BERKAS_HILANG,
}

data class AlokasiItemUi(
    val tagihanId: Long,
    val periode: YearMonth?,
    val nominal: Long,
)

data class DetailPembayaranUiState(
    val isLoading: Boolean = true,
    val pembayaran: Pembayaran? = null,
    val alokasi: List<AlokasiItemUi> = emptyList(),
    val statusFoto: StatusFotoBukti = StatusFotoBukti.TIDAK_ADA,
)

/** Layar 11 Detail Pembayaran (US-09, UC-11, FR-12, FR-14). */
@HiltViewModel
class DetailPembayaranViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    pembayaranRepository: PembayaranRepository,
    tagihanRepository: TagihanRepository,
    private val penyimpananFotoBukti: PenyimpananFotoBukti,
) : BaseViewModel() {

    private val pembayaranId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.DetailPembayaran.ARG_PEMBAYARAN_ID)) {
        "Argumen ${Screen.DetailPembayaran.ARG_PEMBAYARAN_ID} wajib ada untuk membuka detail pembayaran."
    }

    private val _uiState = MutableStateFlow(DetailPembayaranUiState())
    val uiState: StateFlow<DetailPembayaranUiState> = _uiState.asStateFlow()

    init {
        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            combine(
                pembayaranRepository.observePembayaranById(pembayaranId),
                pembayaranRepository.observeAlokasi(pembayaranId),
                tagihanRepository.observeSemuaTagihan(),
            ) { pembayaran, daftarAlokasi, semuaTagihan ->
                val petaPeriode = semuaTagihan.associate { it.id to it.periode }
                val alokasiUi = daftarAlokasi.map { item ->
                    AlokasiItemUi(
                        tagihanId = item.tagihanId,
                        periode = petaPeriode[item.tagihanId],
                        nominal = item.nominal,
                    )
                }.sortedBy { it.periode }
                val statusFoto = when (val path = pembayaran?.fotoPath) {
                    null -> StatusFotoBukti.TIDAK_ADA
                    else -> if (penyimpananFotoBukti.fileAda(path)) StatusFotoBukti.TERSEDIA else StatusFotoBukti.BERKAS_HILANG
                }
                DetailPembayaranUiState(
                    isLoading = false,
                    pembayaran = pembayaran,
                    alokasi = alokasiUi,
                    statusFoto = statusFoto,
                )
            }.collect { state -> _uiState.value = state }
        }
    }
}