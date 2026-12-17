package com.kostku.domain.usecase

sealed interface HasilRestore {
    data object Sukses : HasilRestore
    data class Gagal(val pesan: String) : HasilRestore
}
