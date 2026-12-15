package com.kostku.domain.usecase

import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.denganSisa
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CheckOutPenghuniTest {

    private val rina = Penghuni(
        id = 1,
        kamarId = 3,
        nama = "Rina",
        noHp = "081200000103",
        tanggalMasuk = LocalDate.of(2027, 1, 1),
        tarifSewa = 800_000,
        tanggalJatuhTempo = 5,
    )
    private val tagihanMaret = Tagihan(
        id = 3,
        penghuniId = 1,
        periode = YearMonth.of(2027, 3),
        nominal = 800_000,
        tanggalJatuhTempo = LocalDate.of(2027, 3, 5),
    )
    private val penghuniRepository = FakePenghuniRepository(listOf(rina))
    private val tagihanRepository = FakeTagihanRepository(listOf(tagihanMaret))
    private val checkOut = CheckOutPenghuni(penghuniRepository, FakeTransactionRunner())

    @Test
    fun `SC-09 Rina check-out 20 Maret, kamar KOSONG, tagihan Maret tetap tersimpan`() = runTest {
        val hasil = checkOut(1, LocalDate.of(2027, 3, 20))

        assertTrue(hasil is HasilCheckOut.Berhasil)
        // BR-03: tanggal keluar tercatat dan kamar tidak punya penghuni aktif lagi.
        assertNull(penghuniRepository.getPenghuniAktifByKamar(3))
        // BR-04: penghuni yang check-out tetap bisa diambil beserta tagihannya.
        val tersimpan = penghuniRepository.observePenghuniById(1).first()
        assertEquals(LocalDate.of(2027, 3, 20), tersimpan?.tanggalKeluar)
        // FR-34: tagihan belum lunas tetap ada dengan sisa penuh.
        val sisa = tagihanRepository.observeTagihanByPenghuni(1).first().denganSisa(emptyList())
        assertEquals(800_000L, sisa.single().sisa)
    }

    @Test
    fun `check-out pada hari masuk diterima`() = runTest {
        assertTrue(checkOut(1, LocalDate.of(2027, 1, 1)) is HasilCheckOut.Berhasil)
    }

    @Test
    fun `tanggal keluar sebelum tanggal masuk atau kosong ditolak tanpa perubahan`() = runTest {
        assertEquals(
            HasilCheckOut.Gagal(GalatCheckOut.TANGGAL_KELUAR_SEBELUM_MASUK),
            checkOut(1, LocalDate.of(2026, 12, 31)),
        )
        assertEquals(HasilCheckOut.Gagal(GalatCheckOut.TANGGAL_KELUAR_KOSONG), checkOut(1, null))
        assertEquals(rina, penghuniRepository.getPenghuniAktifByKamar(3))
    }

    @Test
    fun `penghuni yang sudah check-out tidak bisa check-out lagi`() = runTest {
        checkOut(1, LocalDate.of(2027, 3, 20))

        assertEquals(HasilCheckOut.PenghuniTidakAktif, checkOut(1, LocalDate.of(2027, 4, 1)))
        assertEquals(LocalDate.of(2027, 3, 20), penghuniRepository.observePenghuniById(1).first()?.tanggalKeluar)
        assertEquals(HasilCheckOut.PenghuniTidakAktif, checkOut(99, LocalDate.of(2027, 4, 1)))
    }
}
