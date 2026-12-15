package com.kostku.ui.penghuni

import androidx.lifecycle.SavedStateHandle
import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakeSettingsRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.usecase.CheckInPenghuni
import com.kostku.domain.usecase.GalatCheckIn
import com.kostku.domain.usecase.HitungTagihanPertama
import com.kostku.ui.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModelTest {

    private val kamarRepository = FakeKamarRepository(listOf(Kamar(id = 3, nomorKamar = "03", tarifBulanan = 800_000)))
    private val penghuniRepository = FakePenghuniRepository()
    private val settingsRepository = FakeSettingsRepository(Pengaturan(jatuhTempoDefault = 10))

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun buatViewModel(kamarId: Long = 3) = CheckInViewModel(
        savedStateHandle = SavedStateHandle(mapOf(Screen.CheckIn.ARG_KAMAR_ID to kamarId)),
        kamarRepository = kamarRepository,
        penghuniRepository = penghuniRepository,
        settingsRepository = settingsRepository,
        checkInPenghuni = CheckInPenghuni(
            kamarRepository,
            penghuniRepository,
            FakeTagihanRepository(),
            FakeTransactionRunner(),
            HitungTagihanPertama(),
        ),
    )

    @Test
    fun `SC-12 jatuh tempo terisi dari pengaturan default dan tarif dari kamar`() = runTest {
        val state = buatViewModel().uiState.value

        assertEquals("10", state.tanggalJatuhTempo)
        assertEquals(10, state.jatuhTempoDefault)
        assertEquals("800000", state.tarifSewa)
        assertEquals("03", state.nomorKamar)
    }

    @Test
    fun `mengganti jatuh tempo penghuni tidak mengubah default pengaturan (BR-08)`() = runTest {
        val viewModel = buatViewModel()
        viewModel.ubahNama("Dimas")
        viewModel.ubahNoHp("081200000107")
        viewModel.ubahTanggalJatuhTempo("15")

        viewModel.simpan()

        assertNotNull(viewModel.uiState.value.pesanSelesai)
        assertEquals(15, penghuniRepository.getPenghuniAktifByKamar(3)?.tanggalJatuhTempo)
        assertEquals(10, settingsRepository.pengaturan.first().jatuhTempoDefault)
    }

    @Test
    fun `isian tidak valid menampilkan galat dan tidak menutup layar`() = runTest {
        val viewModel = buatViewModel()

        viewModel.simpan()

        val state = viewModel.uiState.value
        assertEquals(GalatCheckIn.NAMA_KOSONG, state.galatNama)
        assertEquals(GalatCheckIn.NO_HP_KOSONG, state.galatNoHp)
        assertNull(state.pesanSelesai)
    }

    @Test
    fun `Q-01 petunjuk muncul jika jatuh tempo bulan masuk sudah lewat`() = runTest {
        val viewModel = buatViewModel()
        viewModel.ubahTanggalMasuk(LocalDate.of(2027, 1, 20))
        viewModel.ubahTanggalJatuhTempo("5")
        assertEquals(LocalDate.of(2027, 1, 20), viewModel.uiState.value.jatuhTempoPertamaDiHariMasuk)

        viewModel.ubahTanggalJatuhTempo("25")
        assertNull(viewModel.uiState.value.jatuhTempoPertamaDiHariMasuk)
    }

    @Test
    fun `BR-02 kamar yang sudah terisi tidak menampilkan formulir`() = runTest {
        buatViewModel().apply {
            ubahNama("Rina")
            ubahNoHp("081200000103")
            simpan()
        }

        assertTrue(buatViewModel().uiState.value.kamarTidakBisaCheckIn)
    }
}
