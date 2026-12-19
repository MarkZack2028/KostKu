package com.kostku.domain.usecase

import com.kostku.data.fake.FakeBackupRepository
import com.kostku.data.local.entity.KamarEntity
import com.kostku.data.local.entity.PenghuniEntity
import com.kostku.domain.model.BackupData
import com.kostku.domain.model.Pengaturan
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EksporBackupJsonTest {

    @Test
    fun `eksporBackupJson menghasilkan JSON valid berisi seluruh entitas data (SC-14)`() = runTest {
        val initialData = BackupData(
            tanggalBackup = "2027-02-20T10:00:00",
            kamar = listOf(
                KamarEntity(id = 1, nomorKamar = "01", tarifBulanan = 800_000, catatan = "Bagus", isArsip = false),
            ),
            penghuni = listOf(
                PenghuniEntity(
                    id = 1,
                    kamarId = 1,
                    nama = "Dimas",
                    noHp = "081234567890",
                    tanggalMasuk = LocalDate.of(2027, 1, 1),
                    tanggalKeluar = null,
                    tarifSewa = 800_000,
                    tanggalJatuhTempo = 5,
                ),
            ),
            tagihan = emptyList(),
            pembayaran = emptyList(),
            alokasiPembayaran = emptyList(),
            pengaturan = Pengaturan(namaKos = "Kos Sejahtera"),
        )
        val repository = FakeBackupRepository(initialData)
        val useCase = EksporBackupJson(repository)

        val hasil = useCase()

        assertTrue(hasil is HasilBackup.Sukses)
        val json = (hasil as HasilBackup.Sukses).jsonContent
        assertTrue(json.contains("\"nomorKamar\": \"01\""))
        assertTrue(json.contains("\"nama\": \"Dimas\""))
        assertTrue(json.contains("\"namaKos\": \"Kos Sejahtera\""))
    }
}
