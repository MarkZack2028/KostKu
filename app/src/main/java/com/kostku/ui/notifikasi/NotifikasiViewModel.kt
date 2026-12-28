
package com.kostku.ui.notifikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kostku.domain.usecase.HasilPengingat
import com.kostku.domain.usecase.ItemPengingat
import com.kostku.domain.usecase.PeriksaDanKirimPengingat
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NotifikasiUiState(
    val sedangMemuat: Boolean = true,
    val daftarPengingat: List<ItemPengingat> = emptyList(),
)

@HiltViewModel
class NotifikasiViewModel @Inject constructor(
    private val periksaDanKirimPengingat: PeriksaDanKirimPengingat,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotifikasiUiState())
    val uiState: StateFlow<NotifikasiUiState> = _uiState.asStateFlow()

    init {
        muatNotifikasi()
    }

    fun muatNotifikasi() {
        viewModelScope.launch {
            _uiState.value = NotifikasiUiState(sedangMemuat = true)

            val hasil = runCatching {
                periksaDanKirimPengingat()
            }

            _uiState.value = NotifikasiUiState(
                sedangMemuat = false,
                daftarPengingat = hasil.getOrNull()
                    .let { it as? HasilPengingat.Ada }
                    ?.ringkasanItem
                    .orEmpty(),
            )
        }
    }
}
