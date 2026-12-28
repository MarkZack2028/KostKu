package com.kostku.domain.usecase

import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePembayaranRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakePenyediaTanggal
import com.kostku.data.fake.FakeSettingsRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.Tagihan
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PeriksaDanKirimPengingatTest {

    private val kamarRepo = FakeKamarRepository(
        listOf(
            Kamar(id = 1, nomorKamar = "01", tarifBulanan = 500_000),
            Kamar(id = 2, nomorKamar = "02", tarifBulanan = 600_000),
        )
    )
    private val penghuniRepo = FakePenghuniRepository(
        listOf(
            Penghuni(id = 1, kamarId = 1, nama = "Dimas", noHp = "081", tanggalMasuk = LocalDate.of(2027, 1, 1), tarifSewa = 500_000, tanggalJatuhTempo = 15),
            Penghuni(id = 2, kamarId = 2, nama = "Tono", noHp = "082", tanggalMasuk = LocalDate.of(2027, 1, 1), tanggalKeluar = LocalDate.of(2027, 2, 10), tarifSewa = 600_000, tanggalJatuhTempo = 5),
        )
    )
    private val tagihanRepo = FakeTagihanRepository()
    private val pembayaranRepo = FakePembayaranRepository()
    private val settingsRepo = FakeSettingsRepository(Pengaturan(pengingatAktif = true, hariSebelum = 3))
    private val penyediaTanggal = FakePenyediaTanggal(LocalDate.of(2027, 2, 12))
    private val hitungStatusTagihan = HitungStatusTagihan()

    private val periksa = PeriksaDanKirimPengingat(
        tagihanRepository = tagihanRepo,
        pembayaranRepository = pembayaranRepo,
        penghuniRepository = penghuniRepo,
        kamarRepository = kamarRepo,
        settingsRepository = settingsRepo,
        hitungStatusTagihan = hitungStatusTagihan,
        penyediaTanggal = penyediaTanggal,
    )

    @Test
    fun `pengingat tidak aktif menghasilkan TidakAda`() = runTest {
        settingsRepo.perbarui { it.copy(pengingatAktif = false) }
        val hasil = periksa()
        assertTrue(hasil is HasilPengingat.TidakAda)
    }

    @Test
    fun `daftarPengingat tetap berisi tagihan saat pengingat dimatikan (D-12)`() = runTest {
        settingsRepo.perbarui { it.copy(pengingatAktif = false) }
        tagihanRepo.tambahJikaBelumAda(Tagihan(id = 1, penghuniId = 1, periode = YearMonth.of(2027, 2), nominal = 500_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 15)))

        assertEquals(listOf("Dimas"), periksa.daftarPengingat().map { it.namaPenghuni })
        assertTrue(periksa() is HasilPengingat.TidakAda)
    }

    @Test
    fun `tidak ada tagihan cocok menghasilkan TidakAda`() = runTest {
        val hasil = periksa()
        assertTrue(hasil is HasilPengingat.TidakAda)
    }

    @Test
    fun `mendeteksi tagihan akan jatuh tempo dan menunggak termasuk check-out (SC-08, Q-09)`() = runTest {
        tagihanRepo.tambahJikaBelumAda(Tagihan(id = 1, penghuniId = 1, periode = YearMonth.of(2027, 2), nominal = 500_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 15)))
        tagihanRepo.tambahJikaBelumAda(Tagihan(id = 2, penghuniId = 2, periode = YearMonth.of(2027, 2), nominal = 600_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 5)))

        val hasil = periksa()
        assertTrue(hasil is HasilPengingat.Ada)
        val ada = hasil as HasilPengingat.Ada
        assertEquals(2, ada.jumlahTagihan)
        assertEquals(2, ada.ringkasanItem.size)
    }
}
