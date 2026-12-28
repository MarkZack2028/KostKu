package com.kostku.ui.pengaturan

import com.kostku.data.fake.FakeJadwalPengingat
import com.kostku.data.fake.FakeSettingsRepository
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.TemaAplikasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class PengaturanViewModelTest {

    private val jadwal = FakeJadwalPengingat()

    private fun buatViewModel(awal: Pengaturan = Pengaturan()) =
        PengaturanViewModel(FakeSettingsRepository(awal), jadwal)

    private val PengaturanViewModel.pengaturan get() = uiState.value.pengaturan

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `jatuh tempo default hanya menerima 1 sampai 28 (BR-08)`() {
        val viewModel = buatViewModel(Pengaturan(jatuhTempoDefault = 10))

        viewModel.ubahJatuhTempoDefault(0)
        viewModel.ubahJatuhTempoDefault(29)
        assertEquals(10, viewModel.pengaturan.jatuhTempoDefault)

        viewModel.ubahJatuhTempoDefault(1)
        assertEquals(1, viewModel.pengaturan.jatuhTempoDefault)
        viewModel.ubahJatuhTempoDefault(28)
        assertEquals(28, viewModel.pengaturan.jatuhTempoDefault)
    }

    @Test
    fun `hari sebelum negatif ditolak`() {
        val viewModel = buatViewModel(Pengaturan(hariSebelum = 3))

        viewModel.ubahHariSebelum(-1)
        assertEquals(3, viewModel.pengaturan.hariSebelum)

        viewModel.ubahHariSebelum(0)
        assertEquals(0, viewModel.pengaturan.hariSebelum)
    }

    @Test
    fun `mengubah jam menjadwalkan ulang dan mematikan pengingat membatalkannya (FR-16)`() {
        val viewModel = buatViewModel(Pengaturan(pengingatAktif = true, jamNotifikasi = LocalTime.of(8, 0)))
        assertEquals(LocalTime.of(8, 0), jadwal.jamTerjadwal)

        viewModel.ubahJamNotifikasi(LocalTime.of(9, 30))
        assertEquals(LocalTime.of(9, 30), jadwal.jamTerjadwal)

        viewModel.ubahPengingatAktif(false)
        assertNull(jadwal.jamTerjadwal)
    }

    @Test
    fun `mengubah tema, nama kos, dan template tersimpan tanpa menjadwalkan ulang (FR-22, FR-37)`() {
        val viewModel = buatViewModel(Pengaturan(pengingatAktif = true))

        viewModel.ubahTema(TemaAplikasi.GELAP)
        viewModel.ubahNamaKos("Kos Melati")
        viewModel.ubahTemplateSebelumJatuhTempo("Sebelum")
        viewModel.ubahTemplateMenunggak("Menunggak")

        with(viewModel.pengaturan) {
            assertEquals(TemaAplikasi.GELAP, tema)
            assertEquals("Kos Melati", namaKos)
            assertEquals("Sebelum", templatePesanSebelumJatuhTempo)
            assertEquals("Menunggak", templatePesanMenunggak)
        }
        assertFalse(viewModel.uiState.value.sedangMemuat)
        assertEquals(1, jadwal.jumlahPenjadwalan)
    }

    @Test
    fun `uji pengingat menjalankan pengingat satu kali`() {
        buatViewModel().ujiPengingatSekarang()

        assertEquals(1, jadwal.jumlahDijalankan)
    }
}
