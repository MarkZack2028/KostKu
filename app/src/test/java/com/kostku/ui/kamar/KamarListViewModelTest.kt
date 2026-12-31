package com.kostku.ui.kamar

import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePembayaranRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakePenyediaTanggal
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.domain.model.FilterKamar
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusDenah
import com.kostku.domain.model.StatusKamar
import com.kostku.domain.model.Tagihan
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class KamarListViewModelTest {

    private val kamarRepository = FakeKamarRepository(
        listOf(
            Kamar(id = 1, nomorKamar = "03", tarifBulanan = 800_000),
            Kamar(id = 2, nomorKamar = "07", tarifBulanan = 800_000),
            Kamar(id = 3, nomorKamar = "20", tarifBulanan = 800_000, isArsip = true),
        ),
    )
    private val penghuniRepository = FakePenghuniRepository(
        listOf(
            Penghuni(
                id = 1,
                kamarId = 2,
                nama = "Dimas",
                noHp = "081200000107",
                tanggalMasuk = LocalDate.of(2027, 1, 15),
                tarifSewa = 800_000,
                tanggalJatuhTempo = 15,
            ),
        ),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `daftar menampilkan kamar aktif dengan status dan jumlah per filter`() = runTest {
        val viewModel = KamarListViewModel(kamarRepository, penghuniRepository, FakeTagihanRepository(), FakePembayaranRepository(), HitungStatusTagihan(), FakePenyediaTanggal(LocalDate.of(2027, 2, 12)))

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(listOf("03", "07"), state.daftar.map { it.nomorKamar })
        assertEquals(StatusKamar.TERISI, state.daftar.first { it.nomorKamar == "07" }.status)
        assertEquals("Dimas", state.daftar.first { it.nomorKamar == "07" }.namaPenghuni)
        assertEquals(Triple(2, 1, 1), Triple(state.jumlahSemua, state.jumlahTerisi, state.jumlahKosong))
    }

    @Test
    fun `filter kosong dan pencarian memperbarui daftar tanpa mengubah jumlah`() = runTest {
        val viewModel = KamarListViewModel(kamarRepository, penghuniRepository, FakeTagihanRepository(), FakePembayaranRepository(), HitungStatusTagihan(), FakePenyediaTanggal(LocalDate.of(2027, 2, 12)))

        viewModel.pilihFilter(FilterKamar.KOSONG)
        assertEquals(listOf("03"), viewModel.uiState.value.daftar.map { it.nomorKamar })

        viewModel.pilihFilter(FilterKamar.SEMUA)
        viewModel.ubahKueri("dimas")
        assertEquals(listOf("07"), viewModel.uiState.value.daftar.map { it.nomorKamar })
        assertEquals(2, viewModel.uiState.value.jumlahSemua)
    }

    @Test
    fun `kamar baru langsung tampil dengan status KOSONG`() = runTest {
        val viewModel = KamarListViewModel(kamarRepository, penghuniRepository, FakeTagihanRepository(), FakePembayaranRepository(), HitungStatusTagihan(), FakePenyediaTanggal(LocalDate.of(2027, 2, 12)))

        kamarRepository.tambah(Kamar(nomorKamar = "05", tarifBulanan = 800_000))

        val baru = viewModel.uiState.value.daftar.first { it.nomorKamar == "05" }
        assertEquals(StatusKamar.KOSONG, baru.status)
    }

    @Test
    fun `tanpa kamar sama sekali layar menampilkan ajakan menambah kamar`() = runTest {
        val viewModel = KamarListViewModel(FakeKamarRepository(), FakePenghuniRepository(), FakeTagihanRepository(), FakePembayaranRepository(), HitungStatusTagihan(), FakePenyediaTanggal(LocalDate.of(2027, 2, 12)))

        assertTrue(viewModel.uiState.value.belumAdaKamar)
    }

    @Test
    fun `denah menandai kamar menunggak dan legenda tidak terpengaruh filter`() = runTest {
        val tagihanRepository = FakeTagihanRepository(
            listOf(
                Tagihan(
                    id = 1,
                    penghuniId = 1,
                    periode = YearMonth.of(2027, 1),
                    nominal = 800_000,
                    tanggalJatuhTempo = LocalDate.of(2027, 1, 15),
                ),
            ),
        )
        val viewModel = KamarListViewModel(kamarRepository, penghuniRepository, tagihanRepository, FakePembayaranRepository(), HitungStatusTagihan(), FakePenyediaTanggal(LocalDate.of(2027, 2, 12)))

        viewModel.pilihTampilan(TampilanKamar.DENAH)
        viewModel.pilihFilter(FilterKamar.TERISI)

        val state = viewModel.uiState.value
        assertEquals(TampilanKamar.DENAH, state.tampilan)
        assertEquals(listOf(StatusDenah.MENUNGGAK), state.daftar.map { it.statusDenah })
        assertEquals(1, state.jumlahPerStatusDenah[StatusDenah.MENUNGGAK])
        assertEquals(1, state.jumlahPerStatusDenah[StatusDenah.KOSONG])
        assertEquals(0, state.jumlahPerStatusDenah[StatusDenah.LUNAS])
    }
}
