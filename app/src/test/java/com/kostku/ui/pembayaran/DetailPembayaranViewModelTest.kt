package com.kostku.ui.pembayaran

import androidx.lifecycle.SavedStateHandle
import com.kostku.data.fake.FakePembayaranRepository
import com.kostku.data.fake.FakePenyimpananFotoBukti
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Tagihan
import com.kostku.ui.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class DetailPembayaranViewModelTest {

    private val tagihanFeb = Tagihan(
        id = 1,
        penghuniId = 1,
        periode = YearMonth.of(2027, 2),
        nominal = 800_000,
        tanggalJatuhTempo = LocalDate.of(2027, 2, 5),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun buatViewModel(
        pembayaranId: Long,
        pembayaranRepository: FakePembayaranRepository,
        penyimpananFotoBukti: FakePenyimpananFotoBukti,
    ) = DetailPembayaranViewModel(
        savedStateHandle = SavedStateHandle(mapOf(Screen.DetailPembayaran.ARG_PEMBAYARAN_ID to pembayaranId)),
        pembayaranRepository = pembayaranRepository,
        tagihanRepository = FakeTagihanRepository(listOf(tagihanFeb)),
        penyimpananFotoBukti = penyimpananFotoBukti,
    )

    @Test
    fun `SC-04 detail pembayaran menampilkan data pembayaran alokasi dan foto tersedia`() = runTest {
        val path = "/fake/bukti_pembayaran/bukti_1.jpg"
        val repo = FakePembayaranRepository()
        val id = repo.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2027, 2, 4), nominal = 800_000, metode = MetodePembayaran.TRANSFER, fotoPath = path),
            listOf(AlokasiPembayaran(tagihanId = 1, nominal = 800_000)),
        )

        val state = buatViewModel(id, repo, FakePenyimpananFotoBukti(setOf(path))).uiState.value

        assertEquals(800_000L, state.pembayaran?.nominal)
        assertEquals(1, state.alokasi.size)
        assertEquals(YearMonth.of(2027, 2), state.alokasi.single().periode)
        assertEquals(StatusFotoBukti.TERSEDIA, state.statusFoto)
    }

    @Test
    fun `BR-10 detail pembayaran tanpa foto menandai tidak ada foto bukti`() = runTest {
        val repo = FakePembayaranRepository()
        val id = repo.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2027, 2, 4), nominal = 800_000, metode = MetodePembayaran.TUNAI, fotoPath = null),
            listOf(AlokasiPembayaran(tagihanId = 1, nominal = 800_000)),
        )

        val state = buatViewModel(id, repo, FakePenyimpananFotoBukti()).uiState.value

        assertEquals(StatusFotoBukti.TIDAK_ADA, state.statusFoto)
    }

    @Test
    fun `UC-11 E1 detail pembayaran menandai berkas hilang jika file foto tidak ada`() = runTest {
        val repo = FakePembayaranRepository()
        val id = repo.simpan(
            Pembayaran(
                tanggalBayar = LocalDate.of(2027, 2, 4),
                nominal = 800_000,
                metode = MetodePembayaran.TRANSFER,
                fotoPath = "/fake/bukti_hilang.jpg",
            ),
            listOf(AlokasiPembayaran(tagihanId = 1, nominal = 800_000)),
        )

        val state = buatViewModel(id, repo, FakePenyimpananFotoBukti()).uiState.value

        assertEquals(StatusFotoBukti.BERKAS_HILANG, state.statusFoto)
    }

    @Test
    fun `pembayaran tidak ditemukan menghasilkan pembayaran null`() = runTest {
        val state = buatViewModel(999L, FakePembayaranRepository(), FakePenyimpananFotoBukti()).uiState.value

        assertNull(state.pembayaran)
    }
}