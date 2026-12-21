
package com.kostku.ui.rekap

import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.denganSisa
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.ui.base.BaseViewModel
import com.kostku.util.PenyediaTanggal
import com.kostku.domain.usecase.BarisRekapCsv
import com.kostku.domain.usecase.EksporRekapCsv
import com.kostku.ui.base.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class RincianAlokasiUi(
    val nomorKamar: String,
    val namaPenghuni: String,
    val nominal: Long
)

data class PembayaranRekapUi(
    val id: Long,
    val tanggalBayar: LocalDate,
    val nominal: Long,
    val metode: MetodePembayaran,
    val catatan: String?,
    val rincian: List<RincianAlokasiUi> = emptyList()
)

data class GrafikPemasukanUi(
    val bulan: YearMonth,
    val total: Long
)

data class RekapUiState(
    val isLoading: Boolean = true,
    val bulan: YearMonth = YearMonth.now(),
    val totalPemasukan: Long = 0,
    val totalSisaTagihan: Long = 0,
    val totalTransaksi: Int = 0,
    val grafikPemasukan: List<GrafikPemasukanUi> = emptyList(),
    val daftarPembayaran: List<PembayaranRekapUi> = emptyList(),
    val urutTerbesar: Boolean = true
)

@HiltViewModel
class RekapViewModel @Inject constructor(
    pembayaranRepository: PembayaranRepository,
    tagihanRepository: TagihanRepository,
    penghuniRepository: PenghuniRepository,
    kamarRepository: KamarRepository,
    penyediaTanggal: PenyediaTanggal,
    private val eksporRekapCsv: EksporRekapCsv
) : BaseViewModel() {

    private val _bulan = MutableStateFlow(
        YearMonth.from(penyediaTanggal.hariIni())
    )

    private val _urutTerbesar = MutableStateFlow(true)

    private val _uiState = MutableStateFlow(RekapUiState())

    val uiState: StateFlow<RekapUiState> = _uiState.asStateFlow()

    init {
        val pembayaranBulanFlow = _bulan.flatMapLatest { bulan ->
            pembayaranRepository.observePembayaranAntara(
                dari = bulan.atDay(1),
                sampai = bulan.atEndOfMonth()
            )
        }

        val rincianPembayaranFlow = pembayaranBulanFlow.flatMapLatest { pembayaran ->
            if (pembayaran.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    pembayaran.map { item ->
                        pembayaranRepository.observeAlokasi(item.id)
                    }
                ) { daftarAlokasi ->
                    pembayaran.mapIndexed { index, item ->
                        item to daftarAlokasi[index]
                    }
                }
            }
        }

        val ringkasanFlow = combine(
            rincianPembayaranFlow,
            tagihanRepository.observeSemuaTagihan(),
            pembayaranRepository.observeTotalDibayarPerTagihan(),
            penghuniRepository.observeSemuaPenghuni(),
            kamarRepository.observeKamar(termasukArsip = true)
        ) { dataPembayaran, tagihan, totalDibayar, penghuni, kamar ->

            val tagihanById = tagihan.associateBy { it.id }
            val penghuniById = penghuni.associateBy { it.id }
            val kamarById = kamar.associateBy { it.id }

            val daftar = dataPembayaran.map { (pembayaran, alokasi) ->
                val rincian = alokasi.mapNotNull { itemAlokasi ->
                    val dataTagihan = tagihanById[itemAlokasi.tagihanId]
                        ?: return@mapNotNull null

                    val dataPenghuni = penghuniById[dataTagihan.penghuniId]
                        ?: return@mapNotNull null

                    val dataKamar = kamarById[dataPenghuni.kamarId]
                        ?: return@mapNotNull null

                    RincianAlokasiUi(
                        nomorKamar = dataKamar.nomorKamar,
                        namaPenghuni = dataPenghuni.nama,
                        nominal = itemAlokasi.nominal
                    )
                }

                PembayaranRekapUi(
                    id = pembayaran.id,
                    tanggalBayar = pembayaran.tanggalBayar,
                    nominal = pembayaran.nominal,
                    metode = pembayaran.metode,
                    catatan = pembayaran.catatan,
                    rincian = rincian
                )
            }

            daftar to tagihan.denganSisa(totalDibayar).sumOf { it.sisa }
        }

        val grafikPemasukanFlow = _bulan.flatMapLatest { bulan ->
            val bulanAwal = bulan.minusMonths(5)

            pembayaranRepository.observePembayaranAntara(
                dari = bulanAwal.atDay(1),
                sampai = bulan.atEndOfMonth()
            ).map { pembayaran ->
                (0..5).map { index ->
                    val bulanGrafik = bulanAwal.plusMonths(index.toLong())

                    GrafikPemasukanUi(
                        bulan = bulanGrafik,
                        total = pembayaran
                            .filter {
                                YearMonth.from(it.tanggalBayar) == bulanGrafik
                            }
                            .sumOf { it.nominal }
                    )
                }
            }
        }

        launchSafely {
            combine(
                ringkasanFlow,
                grafikPemasukanFlow,
                _bulan,
                _urutTerbesar
            ) { ringkasan, grafik, bulan, urutTerbesar ->

                val daftar = if (urutTerbesar) {
                    ringkasan.first.sortedByDescending { it.nominal }
                } else {
                    ringkasan.first.sortedBy { it.nominal }
                }

                RekapUiState(
                    isLoading = false,
                    bulan = bulan,
                    totalPemasukan = ringkasan.first.sumOf { it.nominal },
                    totalSisaTagihan = ringkasan.second,
                    totalTransaksi = ringkasan.first.size,
                    grafikPemasukan = grafik,
                    daftarPembayaran = daftar,
                    urutTerbesar = urutTerbesar
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun pilihBulan(bulan: YearMonth) {
        _bulan.value = bulan
    }

    fun ubahUrutan() {
        _urutTerbesar.update { !it }
    }

    /** menyusun isi CSV dan nama berkas dari bulan yang sedang tampil. */
    fun siapkanCsv(): Pair<String, String> {
        val state = _uiState.value
        val baris = state.daftarPembayaran.map { pembayaran ->
            val ringkasanPenghuni = pembayaran.rincian.joinToString("; ") {
                "${it.namaPenghuni} (Kamar ${it.nomorKamar})"
            }
            BarisRekapCsv(
                tanggalBayar = pembayaran.tanggalBayar,
                penghuniDanKamar = ringkasanPenghuni,
                metode = pembayaran.metode.name,
                nominal = pembayaran.nominal,
                catatan = pembayaran.catatan,
            )
        }
        val isiCsv = eksporRekapCsv(
            bulan = state.bulan,
            totalPemasukan = state.totalPemasukan,
            totalSisaTagihan = state.totalSisaTagihan,
            baris = baris,
        )
        return EksporRekapCsv.namaBerkas(state.bulan) to isiCsv
    }

    fun laporkanHasilEkspor(berhasil: Boolean) {
        val pesan = if (berhasil) "Rekap CSV berhasil disimpan." else "Gagal menyimpan berkas CSV. Coba lagi."
        kirimEvent(UiEvent.TampilkanPesan(pesan))
    }
}
