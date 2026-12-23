package com.kostku.ui.backup

import com.kostku.domain.usecase.EksporBackupJson
import com.kostku.domain.usecase.HasilBackup
import com.kostku.domain.usecase.HasilRestore
import com.kostku.domain.usecase.HasilValidasiBackup
import com.kostku.domain.usecase.ImporBackupJson
import com.kostku.domain.usecase.ValidasiBackupJson
import com.kostku.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val eksporBackupJson: EksporBackupJson,
    private val imporBackupJson: ImporBackupJson,
    private val validasiBackupJson: ValidasiBackupJson,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun mulaiEkspor(onBerhasilEkspor: (String) -> Unit) {
        launchSafely {
            _uiState.update { it.copy(sedangProses = true, pesanSukses = null, pesanError = null) }
            when (val hasil = eksporBackupJson()) {
                is HasilBackup.Sukses -> {
                    _uiState.update { it.copy(sedangProses = false) }
                    onBerhasilEkspor(hasil.jsonContent)
                }
                is HasilBackup.Gagal -> {
                    _uiState.update { it.copy(sedangProses = false, pesanError = hasil.pesan) }
                }
            }
        }
    }

    fun pilihBerkasRestore(kontenJson: String, namaBerkas: String) {
        when (val validasi = validasiBackupJson(kontenJson)) {
            is HasilValidasiBackup.Valid -> {
                _uiState.update {
                    it.copy(
                        tampilkanDialogKonfirmasi = true,
                        kontenJsonDipilih = kontenJson,
                        namaBerkasDipilih = namaBerkas,
                        pesanError = null,
                        pesanSukses = null,
                    )
                }
            }
            is HasilValidasiBackup.Gagal -> {
                _uiState.update {
                    it.copy(
                        tampilkanDialogKonfirmasi = false,
                        kontenJsonDipilih = null,
                        namaBerkasDipilih = null,
                        pesanError = validasi.pesan,
                        pesanSukses = null,
                    )
                }
            }
        }
    }

    fun batalkanKonfirmasi() {
        _uiState.update {
            it.copy(
                tampilkanDialogKonfirmasi = false,
                kontenJsonDipilih = null,
                namaBerkasDipilih = null,
            )
        }
    }

    fun konfirmasiRestore() {
        val jsonContent = _uiState.value.kontenJsonDipilih ?: return
        _uiState.update { it.copy(tampilkanDialogKonfirmasi = false, sedangProses = true) }
        launchSafely {
            when (val hasil = imporBackupJson(jsonContent)) {
                is HasilRestore.Sukses -> {
                    _uiState.update {
                        it.copy(
                            sedangProses = false,
                            kontenJsonDipilih = null,
                            namaBerkasDipilih = null,
                            pesanSukses = "backup_berhasil_pulih",
                        )
                    }
                }
                is HasilRestore.Gagal -> {
                    _uiState.update {
                        it.copy(
                            sedangProses = false,
                            kontenJsonDipilih = null,
                            namaBerkasDipilih = null,
                            pesanError = hasil.pesan,
                        )
                    }
                }
            }
        }
    }

    fun hapusPesanStatus() {
        _uiState.update { it.copy(pesanSukses = null, pesanError = null) }
    }
}
