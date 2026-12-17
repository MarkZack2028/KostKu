package com.kostku.domain.usecase

import com.kostku.data.local.BackupJsonSerializer
import com.kostku.domain.repository.BackupRepository
import javax.inject.Inject

class ImporBackupJson @Inject constructor(
    private val backupRepository: BackupRepository,
) {
    suspend operator fun invoke(jsonContent: String): HasilRestore {
        return try {
            val backupData = BackupJsonSerializer.deserialize(jsonContent)
            backupRepository.pulihkanData(backupData)
            HasilRestore.Sukses
        } catch (e: Exception) {
            HasilRestore.Gagal("Berkas JSON tidak valid: ${e.message ?: "Format tidak sesuai"}")
        }
    }
}
