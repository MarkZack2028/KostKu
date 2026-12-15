package com.kostku.ui.base

/** Kejadian sekali jalan dari ViewModel ke UI, misalnya snackbar atau navigasi. */
sealed interface UiEvent {
    data class TampilkanPesan(val pesan: String) : UiEvent
    data class Navigasi(val rute: String) : UiEvent
    data object Kembali : UiEvent
}
