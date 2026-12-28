package com.kostku.ui.notifikasi

import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePembayaranRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakePenyediaTanggal
import com.kostku.data.fake.FakeSettingsRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.Tagihan
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.usecase.HitungStatusTagihan
import com.kostku.domain.usecase.PeriksaDanKirimPengingat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class NotifikasiViewModelTest {

    private val tagihanRepo = FakeTagihanRepository()

    private fun buatViewModel(settings: SettingsRepository) = NotifikasiViewModel(
        PeriksaDanKirimPengingat(
            tagihanRepository = tagihanRepo,
            pembayaranRepository = FakePembayaranRepository(),
            penghuniRepository = FakePenghuniRepository(
                listOf(
                    Penghuni(id = 1, kamarId = 1, nama = "Tono", noHp = "081", tanggalMasuk = LocalDate.of(2027, 1, 1), tarifSewa = 600_000, tanggalJatuhTempo = 5),
                ),
            ),
            kamarRepository = FakeKamarRepository(listOf(Kamar(id = 1, nomorKamar = "02", tarifBulanan = 600_000))),
            settingsRepository = settings,
            hitungStatusTagihan = HitungStatusTagihan(),
            penyediaTanggal = FakePenyediaTanggal(LocalDate.of(2027, 2, 12)),
        ),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `tagihan menunggak tetap tampil walaupun pengingat dimatikan`() = runTest {
        tagihanRepo.tambahJikaBelumAda(Tagihan(id = 1, penghuniId = 1, periode = YearMonth.of(2027, 2), nominal = 600_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 5)))

        val state = buatViewModel(FakeSettingsRepository(Pengaturan(pengingatAktif = false))).uiState.value

        assertFalse(state.sedangMemuat)
        val item = state.daftarPengingat.single()
        assertEquals("Tono", item.namaPenghuni)
        assertEquals("02", item.nomorKamar)
        assertEquals(StatusTagihan.MENUNGGAK, item.status)
        assertEquals(600_000L, item.sisa)
    }

    @Test
    fun `tanpa tagihan yang perlu perhatian daftar kosong dan bukan galat`() {
        val state = buatViewModel(FakeSettingsRepository()).uiState.value

        assertFalse(state.sedangMemuat)
        assertFalse(state.gagalMemuat)
        assertTrue(state.daftarPengingat.isEmpty())
    }

    @Test
    fun `galat saat memuat ditandai, tidak disamarkan sebagai daftar kosong`() {
        val settingsRusak = object : SettingsRepository {
            override val pengaturan: Flow<Pengaturan> = flow { throw IllegalStateException("rusak") }
            override suspend fun perbarui(transform: (Pengaturan) -> Pengaturan) = Unit
        }

        val state = buatViewModel(settingsRusak).uiState.value

        assertFalse(state.sedangMemuat)
        assertTrue(state.gagalMemuat)
    }
}
