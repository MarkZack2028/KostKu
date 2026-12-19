
package com.kostku.ui.pengaturan

import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.TemaAplikasi
import com.kostku.domain.repository.SettingsRepository
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.base.UiEvent
import com.kostku.worker.PenjadwalPengingat
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update

data class PengaturanUiState(
    val pengaturan: Pengaturan = Pengaturan(),
    val sedangMemuat: Boolean = true,
)

@HiltViewModel
class PengaturanViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val penjadwalPengingat: PenjadwalPengingat,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(PengaturanUiState())
    val uiState: StateFlow<PengaturanUiState> = _uiState.asStateFlow()


    init {
        var pengaturanSebelumnya: Pengaturan? = null

        launchSafely {
            settingsRepository.pengaturan.collect { pengaturan ->

                val sebelumnya = pengaturanSebelumnya

                if (
                    sebelumnya == null ||
                    sebelumnya.pengingatAktif != pengaturan.pengingatAktif ||
                    sebelumnya.jamNotifikasi != pengaturan.jamNotifikasi
                ) {
                    if (pengaturan.pengingatAktif) {
                        penjadwalPengingat.jadwalkanPengingatHarian(
                            pengaturan.jamNotifikasi
                        )
                    } else {
                        penjadwalPengingat.batalkanPengingatHarian()
                    }
                }

                pengaturanSebelumnya = pengaturan

                _uiState.update {
                    it.copy(
                        pengaturan = pengaturan,
                        sedangMemuat = false,
                    )
                }
            }
        }
    }


    private fun simpanPengaturan(
        transform: (Pengaturan) -> Pengaturan,
    ) {
        launchSafely {
            settingsRepository.perbarui(transform)
        }
    }

    fun ubahJatuhTempoDefault(nilai: Int) {
        if (nilai in 1..28) {
            simpanPengaturan {
                it.copy(jatuhTempoDefault = nilai)
            }
        }
    }

    fun ubahPengingatAktif(aktif: Boolean) {
        simpanPengaturan {
            it.copy(pengingatAktif = aktif)
        }
    }

    fun ubahHariSebelum(nilai: Int) {
        if (nilai >= 0) {
            simpanPengaturan {
                it.copy(hariSebelum = nilai)
            }
        }
    }

    fun ubahJamNotifikasi(jam: LocalTime) {
        simpanPengaturan {
            it.copy(jamNotifikasi = jam)
        }
    }

    fun ubahTema(tema: TemaAplikasi) {
        simpanPengaturan {
            it.copy(tema = tema)
        }
    }

    fun ubahNamaKos(nama: String) {
        simpanPengaturan {
            it.copy(namaKos = nama)
        }
    }

    fun ubahTemplateSebelumJatuhTempo(template: String) {
        simpanPengaturan {
            it.copy(templatePesanSebelumJatuhTempo = template)
        }
    }

    fun ubahTemplateMenunggak(template: String) {
        simpanPengaturan {
            it.copy(templatePesanMenunggak = template)
        }
    }

    fun ujiPengingatSekarang() {
        penjadwalPengingat.jalankanSekarang()
        kirimEvent(UiEvent.TampilkanPesan("Worker pengingat dijalankan."))
    }
}
