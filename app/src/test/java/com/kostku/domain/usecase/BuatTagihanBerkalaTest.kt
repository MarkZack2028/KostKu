package com.kostku.domain.usecase

import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakeSettingsRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Pengaturan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class BuatTagihanBerkalaTest {

    /** Dimas: masuk 15 Januari 2027, jatuh tempo tanggal 15 (SC-03). */
    private val dimas = Penghuni(
        id = 7, kamarId = 7, nama = "Dimas", noHp = "081200000107",
        tanggalMasuk = LocalDate.of(2027, 1, 15), tarifSewa = 800_000, tanggalJatuhTempo = 15,
    )
    private val penghuniRepository = FakePenghuniRepository(listOf(dimas))
    private val tagihanRepository = FakeTagihanRepository()
    private val buat = BuatTagihanBerkala(
        penghuniRepository,
        tagihanRepository,
        FakeSettingsRepository(Pengaturan(hariSebelum = 3)),
        FakeTransactionRunner(),
    )

    private suspend fun periodeTagihan(penghuniId: Long = 7) =
        tagihanRepository.observeTagihanByPenghuni(penghuniId).first().map { it.periode }

    @Test
    fun `SC-03 tagihan Februari belum dibuat pada 31 Januari`() = runTest {
        val hasil = buat(LocalDate.of(2027, 1, 31))

        assertEquals(0, hasil.jumlahDibuat)
    }

    @Test
    fun `SC-03 tagihan Februari dibuat saat siklus Februari mulai dengan jatuh tempo 15 Februari`() = runTest {
        val hasil = buat(LocalDate.of(2027, 2, 1))

        assertEquals(1, hasil.jumlahDibuat)
        val tagihan = tagihanRepository.getTagihan(7, YearMonth.of(2027, 2))
        assertEquals(800_000L, tagihan?.nominal)
        assertEquals(LocalDate.of(2027, 2, 15), tagihan?.tanggalJatuhTempo)
    }

    @Test
    fun `SC-03 BR-14 pemeriksaan berulang tetap menghasilkan satu tagihan Februari`() = runTest {
        buat(LocalDate.of(2027, 2, 1))
        val kedua = buat(LocalDate.of(2027, 2, 1))
        val ketiga = buat(LocalDate.of(2027, 2, 12))

        assertEquals(0, kedua.jumlahDibuat)
        assertEquals(0, ketiga.jumlahDibuat)
        assertEquals(listOf(YearMonth.of(2027, 2)), periodeTagihan())
    }

    @Test
    fun `tagihan periode yang terlewat dibuat sekaligus saat aplikasi lama tidak dibuka`() = runTest {
        buat(LocalDate.of(2027, 4, 2))

        assertEquals(
            listOf(YearMonth.of(2027, 2), YearMonth.of(2027, 3), YearMonth.of(2027, 4)),
            periodeTagihan(),
        )
    }

    @Test
    fun `FR-33 penghuni yang sudah check-out tidak mendapat tagihan baru`() = runTest {
        penghuniRepository.ubah(dimas.copy(tanggalKeluar = LocalDate.of(2027, 1, 31)))

        val hasil = buat(LocalDate.of(2027, 3, 1))

        assertEquals(0, hasil.jumlahDibuat)
        assertNull(tagihanRepository.getTagihan(7, YearMonth.of(2027, 2)))
    }

    @Test
    fun `Q-12 nominal tagihan baru mengikuti tarif sewa penghuni saat ini`() = runTest {
        penghuniRepository.ubah(dimas.copy(tarifSewa = 850_000))

        buat(LocalDate.of(2027, 2, 1))

        assertEquals(850_000L, tagihanRepository.getTagihan(7, YearMonth.of(2027, 2))?.nominal)
    }

    @Test
    fun `Q-04 jatuh tempo tanggal 2 dengan H-3 membuat tagihan sejak akhir bulan sebelumnya`() {
        assertEquals(
            LocalDate.of(2027, 1, 30),
            BuatTagihanBerkala.tanggalPembuatan(YearMonth.of(2027, 2), tanggalJatuhTempo = 2, hariSebelum = 3),
        )
    }

    @Test
    fun `Q-04 jatuh tempo tanggal 15 dengan H-3 membuat tagihan pada tanggal 1`() {
        assertEquals(
            LocalDate.of(2027, 2, 1),
            BuatTagihanBerkala.tanggalPembuatan(YearMonth.of(2027, 2), tanggalJatuhTempo = 15, hariSebelum = 3),
        )
    }
}
