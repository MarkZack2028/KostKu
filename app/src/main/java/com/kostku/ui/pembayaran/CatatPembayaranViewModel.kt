package com.kostku.ui.pembayaran

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.domain.model.denganSisa
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.PenyimpananFotoBukti
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.usecase.CatatPembayaran
import com.kostku.domain.usecase.GalatPembayaran
import com.kostku.domain.usecase.HasilCatatPembayaran
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.base.UiEvent
import com.kostku.ui.navigation.Screen
import com.kostku.util.PenyediaTanggal
import com.kostku.util.formatRupiah
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import java.io.InputStream
import java.time.LocalDate
import javax.inject.Inject

data class CatatPembayaranUiState(
    val isLoading: Boolean = true,
    val isMenyimpan: Boolean = false,
    val penghuni: Penghuni? = null,
    /** Hanya tagihan yang masih punya sisa, urut dari periode tertua (UC-09 langkah 2). */
    val tagihanBelumLunas: List<TagihanDenganSisa> = emptyList(),
    val tagihanDipilih: Set<Long> = emptySet(),
    /** Isi kolom nominal, hanya angka. Diubah menjadi Long saat disimpan. */
    val nominal: String = "",
    val tanggalBayar: LocalDate? = null,
    val metode: MetodePembayaran = MetodePembayaran.TUNAI,
    /** path berkas foto bukti sementara sebelum pembayaran disimpan. Opsional (BR-10). */
    val fotoPath: String? = null,
    val galat: GalatPembayaran? = null,
    /** Terisi setelah pembayaran tersimpan. Layar lalu kembali dan menampilkan pesan ini. */
    val pesanSelesai: String? = null,
) {
    /** Total sisa tagihan yang dipilih, yaitu batas atas nominal (BR-13). */
    val totalSisaDipilih: Long
        get() = tagihanBelumLunas.filter { it.tagihan.id in tagihanDipilih }.sumOf { it.sisa }
}

/** Layar 10 Catat Pembayaran (US-06, UC-09, FR-09, FR-28, FR-30, FR-31, F-06). */
@HiltViewModel
class CatatPembayaranViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    penghuniRepository: PenghuniRepository,
    tagihanRepository: TagihanRepository,
    pembayaranRepository: PembayaranRepository,
    penyediaTanggal: PenyediaTanggal,
    private val catatPembayaran: CatatPembayaran,
    private val penyimpananFotoBukti: PenyimpananFotoBukti,
) : BaseViewModel() {

    private val penghuniId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.CatatPembayaran.ARG_PENGHUNI_ID)) {
        "Argumen ${Screen.CatatPembayaran.ARG_PENGHUNI_ID} wajib ada untuk mencatat pembayaran."
    }

    private val _uiState = MutableStateFlow(CatatPembayaranUiState(tanggalBayar = penyediaTanggal.hariIni()))
    val uiState: StateFlow<CatatPembayaranUiState> = _uiState.asStateFlow()

    /** Tagihan tertua dipilih otomatis hanya pada pemuatan pertama, supaya pilihan pengguna tidak tertimpa. */
    private var pilihanAwalSudahDiisi = false

    init {
        val tagihanFlow = combine(
            tagihanRepository.observeTagihanByPenghuni(penghuniId),
            pembayaranRepository.observeTotalDibayarPerTagihan(),
        ) { tagihan, totalDibayar -> tagihan.denganSisa(totalDibayar).filter { it.belumLunas } }

        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            combine(penghuniRepository.observePenghuniById(penghuniId), tagihanFlow) { penghuni, tagihan ->
                penghuni to tagihan
            }.collect { (penghuni, tagihan) ->
                val pilihanAwal = if (pilihanAwalSudahDiisi) null else tagihan.firstOrNull()?.tagihan?.id
                pilihanAwalSudahDiisi = true
                _uiState.update { state ->
                    // Setelah tersimpan, data terakhir dipertahankan sampai layar ditutup.
                    if (state.pesanSelesai != null) state else muatData(state, penghuni, tagihan, pilihanAwal)
                }
            }
        }
    }

    private fun muatData(
        state: CatatPembayaranUiState,
        penghuni: Penghuni?,
        tagihan: List<TagihanDenganSisa>,
        pilihanAwal: Long?,
    ): CatatPembayaranUiState {
        val idMasihAda = tagihan.map { it.tagihan.id }.toSet()
        val dipilih = pilihanAwal?.let { setOf(it) } ?: (state.tagihanDipilih intersect idMasihAda)
        val baru = state.copy(isLoading = false, penghuni = penghuni, tagihanBelumLunas = tagihan, tagihanDipilih = dipilih)
        return if (pilihanAwal != null) baru.copy(nominal = baru.totalSisaDipilih.toString()) else baru
    }

    /** Memilih atau membatalkan satu tagihan. Nominal diisi sebesar total sisa pilihan, dan masih bisa diubah (UC-09 langkah 4). */
    fun pilihTagihan(tagihanId: Long) = _uiState.update { state ->
        val dipilih = if (tagihanId in state.tagihanDipilih) state.tagihanDipilih - tagihanId else state.tagihanDipilih + tagihanId
        val baru = state.copy(tagihanDipilih = dipilih, galat = null)
        baru.copy(nominal = if (dipilih.isEmpty()) "" else baru.totalSisaDipilih.toString())
    }

    /** Hanya angka yang diterima. Panjang dibatasi agar tidak melebihi rentang Long. */
    fun ubahNominal(nilai: String) = _uiState.update {
        it.copy(nominal = nilai.filter(Char::isDigit).take(BATAS_DIGIT_NOMINAL), galat = null)
    }

    fun ubahTanggalBayar(nilai: LocalDate) = _uiState.update { it.copy(tanggalBayar = nilai, galat = null) }

    fun ubahMetode(nilai: MetodePembayaran) = _uiState.update { it.copy(metode = nilai) }

    /** menyiapkan path berkas baru sebelum kamera dibuka. */
    fun buatPathFotoBaru(): String = penyimpananFotoBukti.buatPathBaru()

    /**  mengganti path foto bukti. Berkas foto lama yang belum tersimpan ikut dihapus. */
    fun ubahFotoPath(path: String) {
        val lama = _uiState.value.fotoPath
        if (lama != null && lama != path) penyimpananFotoBukti.hapus(lama)
        _uiState.update { it.copy(fotoPath = path) }
    }

    /**  menyalin gambar yang dipilih dari galeri ke berkas internal aplikasi. */
    fun pilihFotoDariGaleri(buka: () -> InputStream?) {
        launchSafely {
            val stream = buka()
            val path = stream?.let { penyimpananFotoBukti.salinDariStream(it) }
            if (path != null) {
                ubahFotoPath(path)
            } else {
                kirimEvent(UiEvent.TampilkanPesan(PESAN_GAMBAR_TIDAK_VALID))
            }
        }
    }

    /**  menghapus berkas sementara jika pengguna membatalkan kamera. */
    fun hapusBerkasSementara(path: String) {
        if (_uiState.value.fotoPath != path) penyimpananFotoBukti.hapus(path)
    }

    /**  menghapus foto bukti yang dipilih dari form. */
    fun hapusFoto() {
        _uiState.value.fotoPath?.let { penyimpananFotoBukti.hapus(it) }
        _uiState.update { it.copy(fotoPath = null) }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.isMenyimpan) return
        _uiState.update { it.copy(isMenyimpan = true, galat = null) }
        launchSafely(onError = { _uiState.update { it.copy(isMenyimpan = false) } }) {
            val hasil = catatPembayaran(
                penghuniId = penghuniId,
                tagihanDipilih = state.tagihanDipilih,
                nominal = state.nominal.toLongOrNull(),
                tanggalBayar = state.tanggalBayar,
                metode = state.metode,
                fotoPath = state.fotoPath,
            )
            when (hasil) {
                is HasilCatatPembayaran.Berhasil -> _uiState.update {
                    val nama = state.penghuni?.nama.orEmpty()
                    it.copy(
                        isMenyimpan = false,
                        pesanSelesai = "Pembayaran ${hasil.pembayaran.nominal.formatRupiah()} dari $nama berhasil dicatat.",
                    )
                }
                is HasilCatatPembayaran.Gagal -> _uiState.update { it.copy(isMenyimpan = false, galat = hasil.galat) }
            }
        }
    }

    private companion object {
        /** 12 digit cukup untuk ratusan miliar rupiah dan aman untuk Long. */
        const val BATAS_DIGIT_NOMINAL = 12
        const val PESAN_GAMBAR_TIDAK_VALID = "Gambar tidak bisa dipakai. Pilih gambar lain atau ambil foto."
    }
}