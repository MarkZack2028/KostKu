package com.kostku.ui.backup

import com.kostku.data.fake.FakeBackupRepository
import com.kostku.data.local.entity.KamarEntity
import com.kostku.domain.model.BackupData
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.usecase.EksporBackupJson
import com.kostku.domain.usecase.HasilBackup
import com.kostku.domain.usecase.ImporBackupJson
import com.kostku.domain.usecase.ValidasiBackupJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    private val validasiBackupJson = ValidasiBackupJson()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `mulaiEkspor memanggil callback dengan string JSON`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson, validasiBackupJson)
        var jsonHasil: String? = null

        viewModel.mulaiEkspor { jsonHasil = it }

        assertNotNull("Hasil JSON tidak boleh null", jsonHasil)
        val json = requireNotNull(jsonHasil) { "JSON hasil ekspor wajib ada" }
        assertTrue(json.contains("\"nomorKamar\": \"01\""))
        assertFalse(viewModel.uiState.value.sedangProses)
    }

    @Test
    fun `pilihBerkasRestore dengan JSON valid menampilkan dialog konfirmasi dan simpan info berkas (UC-16)`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson, validasiBackupJson)
        val validJson = (eksporBackupJson() as HasilBackup.Sukses).jsonContent

        viewModel.pilihBerkasRestore(validJson, "backup.json")

        val state = viewModel.uiState.value
        assertTrue(state.tampilkanDialogKonfirmasi)
        assertEquals(validJson, state.kontenJsonDipilih)
        assertEquals("backup.json", state.namaBerkasDipilih)
    }

    @Test
    fun `pilihBerkasRestore dengan JSON invalid menolak dan menampilkan pesan error SEBELUM dialog konfirmasi (UC-16)`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson, validasiBackupJson)
        val invalidJson = "{ \"versi\": 1 }"

        viewModel.pilihBerkasRestore(invalidJson, "backup.json")

        val state = viewModel.uiState.value
        assertFalse(state.tampilkanDialogKonfirmasi)
        assertNotNull("Pesan error tidak boleh null", state.pesanError)
        val errorMsg = requireNotNull(state.pesanError) { "Pesan error wajib ada" }
        assertTrue(errorMsg.contains("tidak valid"))
    }

    @Test
    fun `batalkanKonfirmasi menyembunyikan dialog konfirmasi`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson, validasiBackupJson)
        val validJson = (eksporBackupJson() as HasilBackup.Sukses).jsonContent
        viewModel.pilihBerkasRestore(validJson, "backup.json")

        viewModel.batalkanKonfirmasi()

        val state = viewModel.uiState.value
        assertFalse(state.tampilkanDialogKonfirmasi)
        assertNull(state.kontenJsonDipilih)
    }

    @Test
    fun `konfirmasiRestore memulihkan data dan menampilkan pesan sukses (SC-14)`() = runTest {
        val viewModel = BackupViewModel(eksporBackupJson, imporBackupJson, validasiBackupJson)
        val validJson = (eksporBackupJson() as HasilBackup.Sukses).jsonContent

        viewModel.pilihBerkasRestore(validJson, "backup.json")
        viewModel.konfirmasiRestore()

        val state = viewModel.uiState.value
        assertFalse(state.tampilkanDialogKonfirmasi)
        assertFalse(state.sedangProses)
        assertEquals("backup_berhasil_pulih", state.pesanSukses)
        assertNull(state.pesanError)
    }
}
