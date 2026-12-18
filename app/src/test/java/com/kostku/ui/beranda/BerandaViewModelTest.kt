package com.kostku.ui.beranda

import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePembayaranRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakePenyediaTanggal
import com.kostku.data.fake.FakeSettingsRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.Tagihan
import com.kostku.domain.usecase.HitungRingkasanBeranda
import com.kostku.domain.usecase.HitungStatusTagihan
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class BerandaViewModelTest {

    private val hariIni = LocalDate.of(2026, 12, 8)

    private val kamarRepository = FakeKamarRepository(
        listOf(
            Kamar(id = 1, nomorKamar = "01", tarifBulanan = 800_000),
            Kamar(id = 3, nomorKamar = "03", tarifBulanan = 800_000),
            Kamar(id = 5, nomorKamar = "05", tarifBulanan = 800_000),
        ),
    )
    private val penghuniRepository = FakePenghuniRepository(
        listOf(
            penghuni(id = 1, kamarId = 1, nama = "Rina"),
            penghuni(id = 2, kamarId = 3, nama = "Dimas"),
        ),
    )
    private val tagihanRepository = FakeTagihanRepository(
        listOf(
            tagihan(id = 10, penghuniId = 1, jatuhTempo = LocalDate.of(2026, 12, 5)),
            tagihan(id = 11, penghuniId = 2, jatuhTempo = LocalDate.of(2026, 12, 1)),
        ),
    )
    private val pembayaranRepository = FakePembayaranRepository { tagihanId ->
        if (tagihanId == 10L) 1L else 2L
    }

    private fun penghuni(id: Long, kamarId: Long, nama: String) = Penghuni(
        id = id, kamarId = kamarId, nama = nama, noHp = "081200000000",
        tanggalMasuk = LocalDate.of(2026, 1, 1), tarifSewa = 800_000, tanggalJatuhTempo = 1,
    )

    private fun tagihan(id: Long, penghuniId: Long, jatuhTempo: LocalDate) = Tagihan(
        id = id, penghuniId = penghuniId, periode = YearMonth.of(2026, 12),
        nominal = 800_000, tanggalJatuhTempo = jatuhTempo,
    )

    private fun buatViewModel(pengaturan: Pengaturan = Pengaturan(namaKos = "Kos Melati")) = BerandaViewModel(
        kamarRepository = kamarRepository,
        penghuniRepository = penghuniRepository,
        tagihanRepository = tagihanRepository,
        pembayaranRepository = pembayaranRepository,
        settingsRepository = FakeSettingsRepository(pengaturan),
        hitungRingkasanBeranda = HitungRingkasanBeranda(HitungStatusTagihan()),
        penyediaTanggal = FakePenyediaTanggal(hariIni),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `ringkasan memuat jumlah kamar, penghuni, tunggakan, dan nama kos dari pengaturan`() = runTest {
        val state = buatViewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals("Kos Melati", state.namaKos)
        val ringkasan = requireNotNull(state.ringkasan) { "Ringkasan seharusnya sudah terisi setelah data dimuat" }
        assertEquals(3, ringkasan.totalKamar)
        assertEquals(2, ringkasan.kamarTerisi)
        assertEquals(1, ringkasan.kamarKosong)
        assertEquals(2, ringkasan.penghuniAktif)
        // Dimas menunggak (jatuh tempo 1 Des), Rina belum bayar tetapi jatuh tempo 5 Des juga sudah lewat.
        assertEquals(1_600_000, ringkasan.totalTunggakan)
        assertEquals(listOf(StatusTagihan.MENUNGGAK, StatusTagihan.MENUNGGAK), ringkasan.perluPerhatian.map { it.status })
    }

    @Test
    fun `pembayaran baru memperbarui pemasukan, tunggakan, dan aktivitas tanpa memuat ulang`() = runTest {
        val viewModel = buatViewModel()
        assertEquals(0L, viewModel.uiState.value.ringkasan?.pemasukanBulanIni)

        pembayaranRepository.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2026, 12, 6), nominal = 800_000, metode = MetodePembayaran.TRANSFER),
            listOf(AlokasiPembayaran(tagihanId = 10, nominal = 800_000)),
        )

        val ringkasan = requireNotNull(viewModel.uiState.value.ringkasan) { "Ringkasan harus tetap ada" }
        assertEquals(800_000, ringkasan.pemasukanBulanIni)
        assertEquals(800_000, ringkasan.totalTunggakan)
        val aktivitas = ringkasan.aktivitasTerbaru.single()
        assertEquals("Rina", aktivitas.namaPenghuni)
        assertEquals("01", aktivitas.nomorKamar)
    }

    @Test
    fun `badge notifikasi mengikuti jumlah tagihan menunggak dan akan jatuh tempo`() = runTest {
        val state = buatViewModel().uiState.value

        assertNotNull(state.ringkasan)
        assertTrue((state.ringkasan?.jumlahPerluPerhatian ?: 0) == 2)
    }
}
