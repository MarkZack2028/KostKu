package com.kostku.ui.kamar

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusKamar
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.usecase.HapusAtauArsipkanKamar
import com.kostku.domain.usecase.HasilHapusKamar
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.base.UiEvent
import com.kostku.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class DetailKamarUiState(
    val isLoading: Boolean = true,
    val kamar: Kamar? = null,
    val penghuniAktif: Penghuni? = null,
    val isMenghapus: Boolean = false,
    /** Terisi setelah kamar dihapus atau diarsipkan. Layar lalu kembali ke daftar dan menampilkan pesan ini. */
    val pesanSelesai: String? = null,
) {
    val status: StatusKamar get() = if (penghuniAktif != null) StatusKamar.TERISI else StatusKamar.KOSONG

    /** Check-in hanya untuk kamar KOSONG (BR-02). */
    val bisaCheckIn: Boolean get() = kamar != null && penghuniAktif == null
}

/** Layar 3 Detail Kamar: info kamar dan penghuni aktif (FR-05), serta hapus atau arsip (FR-04, BR-12). */
@HiltViewModel
class DetailKamarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    kamarRepository: KamarRepository,
    penghuniRepository: PenghuniRepository,
    private val hapusAtauArsipkanKamar: HapusAtauArsipkanKamar,
) : BaseViewModel() {

    private val kamarId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.DetailKamar.ARG_KAMAR_ID)) {
        "Argumen ${Screen.DetailKamar.ARG_KAMAR_ID} wajib ada untuk membuka detail kamar."
    }

    private val _uiState = MutableStateFlow(DetailKamarUiState())
    val uiState: StateFlow<DetailKamarUiState> = _uiState.asStateFlow()

    init {
        launchSafely {
            combine(
                kamarRepository.observeKamarById(kamarId),
                penghuniRepository.observeRiwayatByKamar(kamarId),
            ) { kamar, riwayat -> kamar to riwayat.firstOrNull { it.isAktif } }
                .collect { (kamar, penghuniAktif) ->
                    _uiState.update { state ->
                        // Setelah dihapus, kamar menjadi null; data terakhir dipertahankan sampai layar ditutup.
                        if (state.pesanSelesai != null) {
                            state
                        } else {
                            state.copy(isLoading = false, kamar = kamar, penghuniAktif = penghuniAktif)
                        }
                    }
                }
        }
    }

    /** Dipanggil setelah pemilik mengonfirmasi dialog hapus (flowchart SC-10). */
    fun hapus() {
        val nama = _uiState.value.kamar?.let { "Kamar ${it.nomorKamar}" } ?: "Kamar"
        _uiState.update { it.copy(isMenghapus = true) }
        launchSafely(onError = { _uiState.update { it.copy(isMenghapus = false) } }) {
            when (hapusAtauArsipkanKamar(kamarId)) {
                HasilHapusKamar.DitolakAdaPenghuniAktif -> {
                    _uiState.update { it.copy(isMenghapus = false) }
                    kirimEvent(
                        UiEvent.TampilkanPesan("$nama tidak bisa dihapus karena masih memiliki penghuni aktif."),
                    )
                }
                HasilHapusKamar.Diarsipkan -> _uiState.update {
                    it.copy(pesanSelesai = "$nama diarsipkan. Riwayat penghuni dan pembayarannya tetap tersimpan.")
                }
                HasilHapusKamar.DihapusPermanen -> _uiState.update {
                    it.copy(pesanSelesai = "$nama dihapus.")
                }
            }
        }
    }
}
