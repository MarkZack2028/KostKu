package com.kostku.domain.usecase

import com.kostku.domain.model.BackupData

sealed interface HasilValidasiBackup {
    data class Valid(val backupData: BackupData) : HasilValidasiBackup
    data class Gagal(val pesan: String) : HasilValidasiBackup
}
