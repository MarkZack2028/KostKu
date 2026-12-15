package com.kostku.ui.penghuni

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.usecase.CheckInPenghuni
import com.kostku.domain.usecase.GalatCheckIn
import com.kostku.domain.usecase.HasilCheckIn
import com.kostku.domain.usecase.HitungTagihanPertama
import com.kostku.domain.usecase.InputCheckIn
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.navigation.Screen
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

data class CheckInUiState(
    val isLoading: Boolean = true,
    val isMenyimpan: Boolean = false,
    val nomorKamar: String? = null,
    /** Kamar tidak ada, diarsipkan, atau sudah TERISI (BR-02). Formulir tidak ditampilkan. */
    val kamarTidakBisaCheckIn: Boolean = false,
    val nama: String = "",
    val noHp: String = "",
    val tanggalMasuk: LocalDate? = null,
    /** Hanya angka, tanpa pemisah ribuan. */
    val tarifSewa: String = "",
    val tanggalJatuhTempo: String = "",
    /** Nilai default dari Pengaturan (BR-08), untuk teks bantuan. */
    val jatuhTempoDefault: Int? = null,
    val galatNama: GalatCheckIn? = null,
    val galatNoHp: GalatCheckIn? = null,
    val galatTanggalMasuk: GalatCheckIn? = null,
    val galatTarif: GalatCheckIn? = null,
    val galatJatuhTempo: GalatCheckIn? = null,
    /** Terisi setelah check-in tersimpan. Layar lalu kembali dan menampilkan pesan ini. */
    val pesanSelesai: String? = null,
) {
    /**
     * Petunjuk keputusan Q-01: jika jatuh tempo bulan masuk sudah lewat, tagihan pertama jatuh tempo
     * pada hari check-in. Null jika isian belum lengkap atau jatuh tempo belum lewat.
     */
    val jatuhTempoPertamaDiHariMasuk: LocalDate?
        get() {
            val masuk = tanggalMasuk ?: return null
            val jatuhTempo = tanggalJatuhTempo.toIntOrNull()?.takeIf { it in CheckInPenghuni.RENTANG_JATUH_TEMPO }
                ?: return null
            return HitungTagihanPertama.jatuhTempoPertama(masuk, jatuhTempo).takeIf { jatuhTempo < masuk.dayOfMonth }
        }
}

/** Layar 5 Check-in Penghuni (FR-06, US-04, UC-05). */
@HiltViewModel
class CheckInViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    kamarRepository: KamarRepository,
    penghuniRepository: PenghuniRepository,
    settingsRepository: SettingsRepository,
    private val checkInPenghuni: CheckInPenghuni,
) : BaseViewModel() {

    private val kamarId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.CheckIn.ARG_KAMAR_ID)) {
        "Argumen ${Screen.CheckIn.ARG_KAMAR_ID} wajib ada untuk membuka check-in."
    }

    private val _uiState = MutableStateFlow(CheckInUiState())
    val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()

    init {
        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            val kamar = kamarRepository.observeKamarById(kamarId).first()
            val sudahTerisi = penghuniRepository.getPenghuniAktifByKamar(kamarId) != null
            // UC-05 langkah 5: jatuh tempo terisi dari pengaturan default (BR-08).
            val jatuhTempoDefault = settingsRepository.pengaturan.first().jatuhTempoDefault
            _uiState.update {
                it.copy(
                    isLoading = false,
                    nomorKamar = kamar?.nomorKamar,
                    kamarTidakBisaCheckIn = kamar == null || kamar.isArsip || sudahTerisi,
                    tanggalMasuk = LocalDate.now(),
                    tarifSewa = kamar?.tarifBulanan?.toString().orEmpty(),
                    tanggalJatuhTempo = jatuhTempoDefault.toString(),
                    jatuhTempoDefault = jatuhTempoDefault,
                )
            }
        }
    }

    fun ubahNama(nilai: String) = _uiState.update { it.copy(nama = nilai, galatNama = null) }

    fun ubahNoHp(nilai: String) = _uiState.update { it.copy(noHp = nilai, galatNoHp = null) }

    fun ubahTanggalMasuk(nilai: LocalDate) = _uiState.update { it.copy(tanggalMasuk = nilai, galatTanggalMasuk = null) }

    fun ubahTarifSewa(nilai: String) =
        _uiState.update { it.copy(tarifSewa = nilai.filter(Char::isDigit), galatTarif = null) }

    /** Hanya angka, paling banyak dua digit. Rentang 1–28 diperiksa saat menyimpan. */
    fun ubahTanggalJatuhTempo(nilai: String) =
        _uiState.update { it.copy(tanggalJatuhTempo = nilai.filter(Char::isDigit).take(2), galatJatuhTempo = null) }

    fun simpan() {
        val state = _uiState.value
        if (state.isMenyimpan || state.isLoading || state.kamarTidakBisaCheckIn) return
        _uiState.update { it.copy(isMenyimpan = true) }
        launchSafely(onError = { _uiState.update { it.copy(isMenyimpan = false) } }) {
            val hasil = checkInPenghuni(
                InputCheckIn(
                    kamarId = kamarId,
                    nama = state.nama,
                    noHp = state.noHp,
                    tanggalMasuk = state.tanggalMasuk,
                    tarifSewa = state.tarifSewa,
                    tanggalJatuhTempo = state.tanggalJatuhTempo,
                ),
            )
            when (hasil) {
                is HasilCheckIn.Berhasil -> _uiState.update {
                    val tagihan = hasil.tagihanPertama
                    it.copy(
                        isMenyimpan = false,
                        pesanSelesai = "${hasil.penghuni.nama} check-in ke Kamar ${state.nomorKamar.orEmpty()}. " +
                            "Tagihan ${tagihan.periode.formatPeriode()} ${tagihan.nominal.formatRupiah()} " +
                            "jatuh tempo ${tagihan.tanggalJatuhTempo.formatTanggal()}.",
                    )
                }
                is HasilCheckIn.Gagal -> _uiState.update {
                    it.copy(
                        isMenyimpan = false,
                        galatNama = hasil.galatNama,
                        galatNoHp = hasil.galatNoHp,
                        galatTanggalMasuk = hasil.galatTanggalMasuk,
                        galatTarif = hasil.galatTarif,
                        galatJatuhTempo = hasil.galatJatuhTempo,
                    )
                }
                HasilCheckIn.DitolakKamarTerisi, HasilCheckIn.KamarTidakTersedia -> _uiState.update {
                    it.copy(isMenyimpan = false, kamarTidakBisaCheckIn = true)
                }
            }
        }
    }
}
