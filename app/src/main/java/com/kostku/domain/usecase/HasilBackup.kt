package com.kostku.domain.usecase

sealed interface HasilBackup {
    data class Sukses(val jsonContent: String) : HasilBackup
    data class Gagal(val pesan: String) : HasilBackup
}
