package com.kostku.ui.notifikasi

import com.kostku.domain.usecase.ItemPengingat
import com.kostku.domain.usecase.PeriksaDanKirimPengingat
import com.kostku.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotifikasiUiState(
    val sedangMemuat: Boolean = true,
    val gagalMemuat: Boolean = false,
    val daftarPengingat: List<ItemPengingat> = emptyList(),
)

/**
 * Daftar tagihan yang perlu perhatian. Isinya sama dengan badge lonceng di Beranda (D-12), jadi tetap
 * tampil walaupun notifikasi harian dimatikan di Pengaturan.
 */
@HiltViewModel
class NotifikasiViewModel @Inject constructor(
    private val periksaDanKirimPengingat: PeriksaDanKirimPengingat,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(NotifikasiUiState())
    val uiState: StateFlow<NotifikasiUiState> = _uiState.asStateFlow()

    init {
        muatNotifikasi()
    }

    fun muatNotifikasi() {
        _uiState.value = NotifikasiUiState(sedangMemuat = true)
        launchSafely(
            onError = { _uiState.value = NotifikasiUiState(sedangMemuat = false, gagalMemuat = true) },
        ) {
            val daftar = periksaDanKirimPengingat.daftarPengingat()
            _uiState.value = NotifikasiUiState(sedangMemuat = false, daftarPengingat = daftar)
        }
    }
}
