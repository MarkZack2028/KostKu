package com.kostku.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Induk semua ViewModel KostKu. Alasan pewarisan: penanganan galat coroutine dan kanal
 * [UiEvent] dibuat di satu tempat, sehingga tidak diulang di setiap ViewModel fitur.
 */
abstract class BaseViewModel : ViewModel() {
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    /** Pesan yang ditampilkan jika galat tidak punya pesan sendiri. Subclass boleh mengganti. */
    protected open val pesanGalatUmum: String = "Terjadi kesalahan. Coba lagi."

    protected fun kirimEvent(event: UiEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    /**
     * Menjalankan [block] di viewModelScope. Galat ditangkap, diteruskan ke [onError],
     * lalu ditampilkan sebagai pesan. Pembatalan coroutine tetap diteruskan.
     */
    protected fun launchSafely(
        onError: (Throwable) -> Unit = {},
        block: suspend CoroutineScope.() -> Unit,
    ): Job = viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onError(e)
            _events.send(UiEvent.TampilkanPesan(e.message ?: pesanGalatUmum))
        }
    }
}
