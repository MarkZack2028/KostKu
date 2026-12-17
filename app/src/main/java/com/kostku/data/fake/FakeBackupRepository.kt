package com.kostku.data.fake

import com.kostku.domain.model.BackupData
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.repository.BackupRepository
import java.time.LocalDateTime

/** Implementasi [BackupRepository] di memori untuk unit test dan preview Compose. */
class FakeBackupRepository(
    initialData: BackupData = BackupData(
        tanggalBackup = LocalDateTime.now().toString(),
        kamar = emptyList(),
        penghuni = emptyList(),
        tagihan = emptyList(),
        pembayaran = emptyList(),
        alokasiPembayaran = emptyList(),
        pengaturan = Pengaturan(),
    ),
) : BackupRepository {
    var backupState: BackupData = initialData

    override suspend fun ambilDataBackup(): BackupData = backupState

    override suspend fun pulihkanData(backupData: BackupData) {
        backupState = backupData
    }
}
