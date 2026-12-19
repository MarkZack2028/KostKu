package com.kostku.domain.usecase

import com.kostku.data.local.BackupJsonSerializer
import com.kostku.domain.repository.BackupRepository
import javax.inject.Inject

class EksporBackupJson @Inject constructor(
    private val backupRepository: BackupRepository,
) {
    suspend operator fun invoke(): HasilBackup {
        return try {
            val data = backupRepository.ambilDataBackup()
            val jsonString = BackupJsonSerializer.serialize(data)
            HasilBackup.Sukses(jsonString)
        } catch (e: Exception) {
            HasilBackup.Gagal("Gagal membuat berkas backup: ${e.message ?: "Terjadi kesalahan"}")
        }
    }
}
