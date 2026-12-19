package com.kostku.ui.backup

import com.kostku.data.fake.FakeBackupRepository
import com.kostku.data.local.entity.KamarEntity
import com.kostku.domain.model.BackupData
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.usecase.EksporBackupJson
import com.kostku.domain.usecase.HasilBackup
import com.kostku.domain.usecase.ImporBackupJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BackupViewModelTest {

    private val repository = FakeBackupRepository(
        BackupData(
            tanggalBackup = "2027-02-20T10:00:00",
            kamar = listOf(KamarEntity(id = 1, nomorKamar = "01", tarifBulanan = 800_000, catatan = null, isArsip = false)),
            penghuni = emptyList(),
            tagihan = emptyList(),
            pembayaran = emptyList(),
            alokasiPembayaran = emptyList(),
            pengaturan = Pengaturan(namaKos = "Kos Mawar"),
        ),
    )
    private val eksporBackupJson = EksporBackupJson(repository)
    private val imporBackupJson = ImporBackupJson(repository)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `mulaiEkspor memanggil callback dengan string JSON`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson)
        var jsonHasil: String? = null

        viewModel.mulaiEkspor { jsonHasil = it }

        assertTrue(jsonHasil != null)
        assertTrue(jsonHasil!!.contains("\"nomorKamar\": \"01\""))
        assertFalse(viewModel.uiState.value.sedangProses)
    }

    @Test
    fun `pilihBerkasRestore menampilkan dialog konfirmasi dan simpan info berkas`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson)

        viewModel.pilihBerkasRestore("{ \"versi\": 1 }", "backup.json")

        val state = viewModel.uiState.value
        assertTrue(state.tampilkanDialogKonfirmasi)
        assertEquals("{ \"versi\": 1 }", state.kontenJsonDipilih)
        assertEquals("backup.json", state.namaBerkasDipilih)
    }

    @Test
    fun `batalkanKonfirmasi menyembunyikan dialog konfirmasi`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson)
        viewModel.pilihBerkasRestore("{ \"versi\": 1 }", "backup.json")

        viewModel.batalkanKonfirmasi()

        val state = viewModel.uiState.value
        assertFalse(state.tampilkanDialogKonfirmasi)
        assertNull(state.kontenJsonDipilih)
    }

    @Test
    fun `konfirmasiRestore memulihkan data dan menampilkan pesan sukses (SC-14)`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson)
        val validJson = (eksporBackupJson() as HasilBackup.Sukses).jsonContent

        viewModel.pilihBerkasRestore(validJson, "backup.json")
        viewModel.konfirmasiRestore()

        val state = viewModel.uiState.value
        assertFalse(state.tampilkanDialogKonfirmasi)
        assertFalse(state.sedangProses)
        assertEquals("Seluruh data berhasil dipulihkan", state.pesanSukses)
        assertNull(state.pesanError)
    }

    @Test
    fun `konfirmasiRestore dengan JSON invalid menampilkan pesan error (SC-14 E1)`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson)
        val invalidJson = "invalid json format"

        viewModel.pilihBerkasRestore(invalidJson, "backup.json")
        viewModel.konfirmasiRestore()

        val state = viewModel.uiState.value
        assertFalse(state.sedangProses)
        assertNull(state.pesanSukses)
        assertTrue(state.pesanError?.contains("Berkas JSON tidak valid") == true)
    }
}
