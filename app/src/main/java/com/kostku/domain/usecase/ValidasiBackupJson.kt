package com.kostku.domain.usecase

import com.kostku.data.local.BackupJsonSerializer
import javax.inject.Inject

class ValidasiBackupJson @Inject constructor() {
    operator fun invoke(jsonContent: String): HasilValidasiBackup {
        return try {
            val backupData = BackupJsonSerializer.deserialize(jsonContent)
            HasilValidasiBackup.Valid(backupData)
        } catch (e: Exception) {
            HasilValidasiBackup.Gagal("Berkas JSON tidak valid: ${e.message ?: "Format tidak sesuai"}")
        }
    }
}
