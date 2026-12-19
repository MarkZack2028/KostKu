package com.kostku.domain.repository

import com.kostku.domain.model.BackupData

/**
 * Interface repositori untuk operasi backup dan restore data aplikasi.
 */
interface BackupRepository {
    suspend fun ambilDataBackup(): BackupData
    suspend fun pulihkanData(backupData: BackupData)
}
