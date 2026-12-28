package com.kostku.domain.usecase

import com.kostku.data.fake.FakeBackupRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidasiBackupJsonTest {

    private val repository = FakeBackupRepository()
    private val eksporBackupJson = EksporBackupJson(repository)
    private val validasiBackupJson = ValidasiBackupJson()

    @Test
    fun `validasiBackupJson mengembalikan Valid untuk JSON benar`() = runTest {
        val jsonContent = (eksporBackupJson() as HasilBackup.Sukses).jsonContent
        val hasil = validasiBackupJson(jsonContent)

        assertTrue(hasil is HasilValidasiBackup.Valid)
        val valid = hasil as HasilValidasiBackup.Valid
        assertNotNull("BackupData tidak boleh null", valid.backupData)
    }

    @Test
    fun `validasiBackupJson mengembalikan Gagal untuk JSON rusak`() = runTest {
        val jsonRusak = "{ \"versi\": 1, \"kamar\": \"bukan_array\" }"
        val hasil = validasiBackupJson(jsonRusak)

        assertTrue(hasil is HasilValidasiBackup.Gagal)
        val gagal = hasil as HasilValidasiBackup.Gagal
        assertTrue("Pesan error harus mengandung kata tidak valid", gagal.pesan.contains("tidak valid"))
    }
}
