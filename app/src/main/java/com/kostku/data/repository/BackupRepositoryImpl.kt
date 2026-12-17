package com.kostku.data.repository

import com.kostku.data.local.KostDatabase
import com.kostku.domain.model.BackupData
import com.kostku.domain.repository.BackupRepository
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.repository.TransactionRunner
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepositoryImpl @Inject constructor(
    private val database: KostDatabase,
    private val settingsRepository: SettingsRepository,
    private val transactionRunner: TransactionRunner,
) : BackupRepository {

    override suspend fun ambilDataBackup(): BackupData {
        val kamar = database.kamarDao().getSemuaEntity()
        val penghuni = database.penghuniDao().getSemuaEntity()
        val tagihan = database.tagihanDao().getSemuaEntity()
        val pembayaran = database.pembayaranDao().getSemuaEntity()
        val alokasi = database.alokasiPembayaranDao().getSemuaEntity()
        val pengaturan = settingsRepository.pengaturan.first()

        return BackupData(
            tanggalBackup = LocalDateTime.now().toString(),
            kamar = kamar,
            penghuni = penghuni,
            tagihan = tagihan,
            pembayaran = pembayaran,
            alokasiPembayaran = alokasi,
            pengaturan = pengaturan,
        )
    }

    override suspend fun pulihkanData(backupData: BackupData) {
        transactionRunner.jalankan {
            // Hapus dari anak ke induk
            database.alokasiPembayaranDao().hapusSemua()
            database.pembayaranDao().hapusSemua()
            database.tagihanDao().hapusSemua()
            database.penghuniDao().hapusSemua()
            database.kamarDao().hapusSemua()

            // Isi dari induk ke anak (mempertahankan id)
            database.kamarDao().insertSemua(backupData.kamar)
            database.penghuniDao().insertSemua(backupData.penghuni)
            database.tagihanDao().insertSemua(backupData.tagihan)
            database.pembayaranDao().insertSemua(backupData.pembayaran)
            database.alokasiPembayaranDao().insertSemua(backupData.alokasiPembayaran)
        }

        // Pengaturan ditulis setelah transaksi database berhasil
        settingsRepository.perbarui { backupData.pengaturan }
    }
}
