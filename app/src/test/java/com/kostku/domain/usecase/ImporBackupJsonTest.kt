package com.kostku.domain.usecase

import com.kostku.data.fake.FakeBackupRepository
import com.kostku.data.local.entity.KamarEntity
import com.kostku.domain.model.BackupData
import com.kostku.domain.model.Pengaturan
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImporBackupJsonTest {

    private val repository = FakeBackupRepository()
    private val imporBackupJson = ImporBackupJson(repository)
    private val eksporBackupJson = EksporBackupJson(repository)

    @Test
    fun `imporBackupJson memulihkan data ke database dan pengaturan dengan benar (SC-14)`() = runTest {
        val originalData = BackupData(
            tanggalBackup = "2027-02-20T10:00:00",
            kamar = listOf(
                KamarEntity(id = 10, nomorKamar = "10", tarifBulanan = 1_000_000, catatan = "Lantai 2", isArsip = false),
            ),
            penghuni = emptyList(),
            tagihan = emptyList(),
            pembayaran = emptyList(),
            alokasiPembayaran = emptyList(),
            pengaturan = Pengaturan(namaKos = "Kos Mawar"),
        )
        repository.backupState = originalData
        val jsonContent = (eksporBackupJson() as HasilBackup.Sukses).jsonContent

        // Reset repo to empty
        repository.backupState = BackupData(tanggalBackup = "", kamar = emptyList(), penghuni = emptyList(), tagihan = emptyList(), pembayaran = emptyList(), alokasiPembayaran = emptyList(), pengaturan = Pengaturan())

        val hasilRestore = imporBackupJson(jsonContent)

        assertTrue(hasilRestore is HasilRestore.Sukses)
        assertEquals(1, repository.backupState.kamar.size)
        assertEquals("10", repository.backupState.kamar.first().nomorKamar)
        assertEquals("Kos Mawar", repository.backupState.pengaturan.namaKos)
    }

    @Test
    fun `imporBackupJson menolak berkas JSON rusak atau struktur tidak valid (SC-14 E1)`() = runTest {
        val corruptJson = "{ \"versi\": 1, \"kamar\": \"bukan_array\" }"

        val hasil = imporBackupJson(corruptJson)

        assertTrue(hasil is HasilRestore.Gagal)
        val pesan = (hasil as HasilRestore.Gagal).pesan
        assertTrue(pesan.contains("Berkas JSON tidak valid"))
    }
}
