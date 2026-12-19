package com.kostku.ui.pembayaran

import androidx.lifecycle.SavedStateHandle
import com.kostku.data.fake.FakePembayaranRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakePenyediaTanggal
import com.kostku.data.fake.FakePenyimpananFotoBukti
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Tagihan
import com.kostku.domain.usecase.CatatPembayaran
import com.kostku.domain.usecase.GalatPembayaran
import com.kostku.ui.base.UiEvent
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
import java.io.ByteArrayInputStream
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class CatatPembayaranViewModelTest {

    /** Andi: Januari sampai Maret 2027 belum dibayar (SC-06). */
    private val andi = Penghuni(
        id = 12, kamarId = 12, nama = "Andi", noHp = "081200000112",
        tanggalMasuk = LocalDate.of(2027, 1, 1), tarifSewa = 800_000, tanggalJatuhTempo = 5,
    )
    private val tagihan = listOf(
        Tagihan(id = 1, penghuniId = 12, periode = YearMonth.of(2027, 1), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 1, 5)),
        Tagihan(id = 2, penghuniId = 12, periode = YearMonth.of(2027, 2), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 5)),
        Tagihan(id = 3, penghuniId = 12, periode = YearMonth.of(2027, 3), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 3, 5)),
    )
    private val penghuniRepository = FakePenghuniRepository(listOf(andi))
    private val tagihanRepository = FakeTagihanRepository(tagihan)
    private val pembayaranRepository = FakePembayaranRepository { 12L }
    private val penyimpananFotoBukti = FakePenyimpananFotoBukti()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun buatViewModel() = CatatPembayaranViewModel(
        savedStateHandle = SavedStateHandle(mapOf(Screen.CatatPembayaran.ARG_PENGHUNI_ID to 12L)),
        penghuniRepository = penghuniRepository,
        tagihanRepository = tagihanRepository,
        pembayaranRepository = pembayaranRepository,
        penyediaTanggal = FakePenyediaTanggal(LocalDate.of(2027, 3, 10)),
        catatPembayaran = CatatPembayaran(tagihanRepository, pembayaranRepository, FakeTransactionRunner()),
        penyimpananFotoBukti = penyimpananFotoBukti,
    )

    @Test
    fun `tagihan tertua dipilih otomatis dan nominal terisi sebesar sisanya`() = runTest {
        val state = buatViewModel().uiState.value

        assertEquals(setOf(1L), state.tagihanDipilih)
        assertEquals("800000", state.nominal)
        assertEquals(LocalDate.of(2027, 3, 10), state.tanggalBayar)
        assertEquals(3, state.tagihanBelumLunas.size)
    }

    @Test
    fun `SC-06 memilih tiga tagihan mengisi nominal Rp2400000 lalu menyimpan satu pembayaran`() = runTest {
        val viewModel = buatViewModel()
        viewModel.pilihTagihan(2)
        viewModel.pilihTagihan(3)

        assertEquals("2400000", viewModel.uiState.value.nominal)
        viewModel.simpan()

        assertNotNull(viewModel.uiState.value.pesanSelesai)
        val pembayaran = pembayaranRepository.observePembayaranByPenghuni(12).first()
        assertEquals(1, pembayaran.size)
        assertEquals(3, pembayaranRepository.observeAlokasi(pembayaran.single().id).first().size)
    }

    @Test
    fun `SC-07 nominal melebihi sisa menampilkan galat dan tidak menyimpan`() = runTest {
        val viewModel = buatViewModel()
        viewModel.ubahNominal("900000")

        viewModel.simpan()

        assertEquals(GalatPembayaran.NOMINAL_MELEBIHI_SISA, viewModel.uiState.value.galat)
        assertNull(viewModel.uiState.value.pesanSelesai)
        assertTrue(pembayaranRepository.observePembayaranByPenghuni(12).first().isEmpty())
    }

    @Test
    fun `SC-07 nominal kosong menampilkan galat dan mengubah nominal menghapus galat`() = runTest {
        val viewModel = buatViewModel()
        viewModel.ubahNominal("")

        viewModel.simpan()
        assertEquals(GalatPembayaran.NOMINAL_TIDAK_POSITIF, viewModel.uiState.value.galat)

        viewModel.ubahNominal("100000")
        assertNull(viewModel.uiState.value.galat)
    }

    @Test
    fun `kolom nominal hanya menerima angka`() = runTest {
        val viewModel = buatViewModel()

        viewModel.ubahNominal("Rp 1.500,-")

        assertEquals("1500", viewModel.uiState.value.nominal)
    }

    @Test
    fun `membatalkan semua pilihan mengosongkan nominal dan simpan ditolak`() = runTest {
        val viewModel = buatViewModel()
        viewModel.pilihTagihan(1)

        assertEquals("", viewModel.uiState.value.nominal)
        viewModel.simpan()

        assertEquals(GalatPembayaran.TAGIHAN_BELUM_DIPILIH, viewModel.uiState.value.galat)
    }

    @Test
    fun `metode pembayaran yang dipilih ikut tersimpan`() = runTest {
        val viewModel = buatViewModel()
        viewModel.ubahMetode(MetodePembayaran.TRANSFER)

        viewModel.simpan()

        assertEquals(MetodePembayaran.TRANSFER, pembayaranRepository.observePembayaranByPenghuni(12).first().single().metode)
    }

    @Test
    fun `SC-04 foto bukti yang diambil ikut tersimpan saat simpan`() = runTest {
        val viewModel = buatViewModel()
        val path = viewModel.buatPathFotoBaru()
        viewModel.ubahFotoPath(path)

        viewModel.simpan()

        assertEquals(path, pembayaranRepository.observePembayaranByPenghuni(12).first().single().fotoPath)
    }

    @Test
    fun `F-06 hapusFoto mengosongkan fotoPath dan menghapus berkas sementara`() = runTest {
        val viewModel = buatViewModel()
        val path = viewModel.buatPathFotoBaru()
        viewModel.ubahFotoPath(path)

        viewModel.hapusFoto()

        assertNull(viewModel.uiState.value.fotoPath)
        assertTrue(path in penyimpananFotoBukti.berkasDihapus)
    }

    @Test
    fun `F-06 gambar valid dari galeri mengisi fotoPath dan ikut tersimpan saat simpan`() = runTest {
        val viewModel = buatViewModel()
        val isiGambar = byteArrayOf(1, 2, 3, 4)

        viewModel.pilihFotoDariGaleri { ByteArrayInputStream(isiGambar) }

        val pathTersalin = viewModel.uiState.value.fotoPath
        assertNotNull(pathTersalin)
        viewModel.simpan()
        assertEquals(pathTersalin, pembayaranRepository.observePembayaranByPenghuni(12).first().single().fotoPath)
    }

    @Test
    fun `F-06 gambar kosong dari galeri membiarkan fotoPath null dan mengirim pesan`() = runTest {
        val viewModel = buatViewModel()

        viewModel.pilihFotoDariGaleri { ByteArrayInputStream(ByteArray(0)) }

        assertNull(viewModel.uiState.value.fotoPath)
        val event = viewModel.events.first()
        assertTrue(event is UiEvent.TampilkanPesan)
    }

    @Test
    fun `F-06 buka stream null membiarkan fotoPath null dan mengirim pesan`() = runTest {
        val viewModel = buatViewModel()

        viewModel.pilihFotoDariGaleri { null }

        assertNull(viewModel.uiState.value.fotoPath)
        val event = viewModel.events.first()
        assertTrue(event is UiEvent.TampilkanPesan)
    }

    @Test
    fun `F-06 memilih gambar dari galeri setelah foto kamera menghapus berkas lama`() = runTest {
        val viewModel = buatViewModel()
        val pathKamera = viewModel.buatPathFotoBaru()
        viewModel.ubahFotoPath(pathKamera)

        viewModel.pilihFotoDariGaleri { ByteArrayInputStream(byteArrayOf(1, 2, 3)) }

        assertNotNull(viewModel.uiState.value.fotoPath)
        assertTrue(pathKamera in penyimpananFotoBukti.berkasDihapus)
    }
}