package com.kostku.ui.whatsapp

import androidx.lifecycle.SavedStateHandle
import com.kostku.domain.model.PratinjauWhatsApp
import com.kostku.domain.usecase.CatatWaktuDiingatkan
import com.kostku.domain.usecase.SiapkanPengingatWhatsApp
import com.kostku.ui.base.BaseViewModel
import com.kostku.ui.base.UiEvent
import com.kostku.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class PratinjauWhatsAppUiState(
    val isLoading: Boolean = true,
    val pratinjau: PratinjauWhatsApp? = null,
)

/** Layar 14 Pratinjau Pesan WhatsApp (F-12, UC-17, SC-15, FR-36 sampai FR-40). */
@HiltViewModel
class PratinjauWhatsAppViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val siapkanPengingatWhatsApp: SiapkanPengingatWhatsApp,
    private val catatWaktuDiingatkan: CatatWaktuDiingatkan,
) : BaseViewModel() {

    private val tagihanId: Long = requireNotNull(savedStateHandle.get<Long>(Screen.PratinjauWhatsApp.ARG_TAGIHAN_ID)) {
        "Argumen ${Screen.PratinjauWhatsApp.ARG_TAGIHAN_ID} wajib ada untuk membuka pratinjau WhatsApp."
    }

    private val _uiState = MutableStateFlow(PratinjauWhatsAppUiState())
    val uiState: StateFlow<PratinjauWhatsAppUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    private fun muat() {
        launchSafely(onError = { _uiState.update { it.copy(isLoading = false) } }) {
            val hasil = siapkanPengingatWhatsApp(tagihanId)
            _uiState.value = PratinjauWhatsAppUiState(isLoading = false, pratinjau = hasil)
        }
    }

    /** Dipanggil saat WhatsApp akan dibuka: mencatat waktu terakhir diingatkan (BR-17), lalu memuat ulang. */
    fun catatDiingatkan() {
        launchSafely {
            catatWaktuDiingatkan(tagihanId)
            muat()
        }
    }

    fun tampilkanPesan(pesan: String) {
        kirimEvent(UiEvent.TampilkanPesan(pesan))
    }
}
