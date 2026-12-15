package com.kostku.ui.kamar

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.usecase.GalatKamar
import com.kostku.domain.usecase.HasilSimpanKamar
import com.kostku.domain.usecase.InputKamar
import com.kostku.domain.usecase.SimpanKamar
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.navigation.Screen
import com.kostku.util.formatRupiah
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class FormKamarUiState(
    val isEdit: Boolean = false,
    val isLoading: Boolean = false,
    val isMenyimpan: Boolean = false,
    val nomorKamar: String = "",
    /** Hanya angka, tanpa pemisah ribuan. */
    val tarifBulanan: String = "",
    val catatan: String = "",
    val galatNomor: GalatKamar? = null,
    val galatTarif: GalatKamar? = null,
    /** Terisi setelah kamar tersimpan. Layar lalu kembali dan menampilkan pesan ini. */
    val pesanSelesai: String? = null,
)

/** Layar 4 Tambah / Edit Kamar (FR-02, FR-03, NFR-05). */
@HiltViewModel
class FormKamarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    kamarRepository: KamarRepository,
    private val simpanKamar: SimpanKamar,
) : BaseViewModel() {

    /** null untuk kamar baru. */
    private val kamarId: Long? = savedStateHandle.get<Long>(Screen.FormKamar.ARG_KAMAR_ID)
        ?.takeIf { it != Screen.FormKamar.KAMAR_BARU }

    private val _uiState = MutableStateFlow(FormKamarUiState(isEdit = kamarId != null, isLoading = kamarId != null))
    val uiState: StateFlow<FormKamarUiState> = _uiState.asStateFlow()

    init {
        kamarId?.let { id ->
            launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
                val kamar = requireNotNull(kamarRepository.observeKamarById(id).first()) {
                    "Kamar yang akan diubah tidak ditemukan."
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        nomorKamar = kamar.nomorKamar,
                        tarifBulanan = kamar.tarifBulanan.toString(),
                        catatan = kamar.catatan.orEmpty(),
                    )
                }
            }
        }
    }

    fun ubahNomorKamar(nilai: String) = _uiState.update { it.copy(nomorKamar = nilai, galatNomor = null) }

    /** Hanya angka yang diterima, sehingga kolom tarif tidak bisa berisi huruf. */
    fun ubahTarifBulanan(nilai: String) =
        _uiState.update { it.copy(tarifBulanan = nilai.filter(Char::isDigit), galatTarif = null) }

    fun ubahCatatan(nilai: String) = _uiState.update { it.copy(catatan = nilai) }

    fun simpan() {
        val state = _uiState.value
        if (state.isMenyimpan || state.isLoading) return
        _uiState.update { it.copy(isMenyimpan = true) }
        launchSafely(onError = { _uiState.update { it.copy(isMenyimpan = false) } }) {
            val hasil = simpanKamar(
                InputKamar(
                    id = kamarId,
                    nomorKamar = state.nomorKamar,
                    tarifBulanan = state.tarifBulanan,
                    catatan = state.catatan,
                ),
            )
            when (hasil) {
                is HasilSimpanKamar.Berhasil -> _uiState.update {
                    val kamar = hasil.kamar
                    val aksi = if (state.isEdit) "diperbarui" else "ditambahkan"
                    it.copy(
                        isMenyimpan = false,
                        pesanSelesai = "Kamar ${kamar.nomorKamar} $aksi (${kamar.tarifBulanan.formatRupiah()} per bulan).",
                    )
                }
                is HasilSimpanKamar.Gagal -> _uiState.update {
                    it.copy(isMenyimpan = false, galatNomor = hasil.galatNomor, galatTarif = hasil.galatTarif)
                }
            }
        }
    }
}
