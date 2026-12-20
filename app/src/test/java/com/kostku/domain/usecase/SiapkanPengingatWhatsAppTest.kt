package com.kostku.domain.usecase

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
import com.kostku.domain.model.PratinjauWhatsApp
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.Tagihan
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class SiapkanPengingatWhatsAppTest {

    private val februari = YearMonth.of(2027, 2)
    private val kamarRepo = FakeKamarRepository(listOf(Kamar(id = 1, nomorKamar = "07", tarifBulanan = 800_000)))
    private val penghuniRepo = FakePenghuniRepository(
        listOf(
            penghuni(id = 1, nama = "Dimas", noHp = "0812-3456-7890"),
            penghuni(id = 2, nama = "Andi", noHp = ""),
            penghuni(id = 3, nama = "Budi", noHp = "0812-3456-7891", keluar = LocalDate.of(2027, 2, 10)),
        ),
    )
    private val tagihanRepo = FakeTagihanRepository(
        listOf(
            tagihan(id = 1, penghuniId = 1),
            tagihan(id = 2, penghuniId = 2),
            tagihan(id = 3, penghuniId = 3),
        ),
    )
    private val pembayaranRepo = FakePembayaranRepository()
    private val penyediaTanggal = FakePenyediaTanggal(LocalDate.of(2027, 2, 12))
    private val settingsRepo = FakeSettingsRepository(Pengaturan(namaKos = "Kos Melati"))

    private val siapkan = SiapkanPengingatWhatsApp(
        tagihanRepository = tagihanRepo,
        pembayaranRepository = pembayaranRepo,
        penghuniRepository = penghuniRepo,
        kamarRepository = kamarRepo,
        settingsRepository = settingsRepo,
        hitungStatusTagihan = HitungStatusTagihan(),
        susunPesanWhatsApp = SusunPesanWhatsApp(),
        penyediaTanggal = penyediaTanggal,
    )

    private fun penghuni(id: Long, nama: String, noHp: String, keluar: LocalDate? = null) = Penghuni(
        id = id, kamarId = 1, nama = nama, noHp = noHp, tanggalMasuk = LocalDate.of(2027, 1, 1),
        tanggalKeluar = keluar, tarifSewa = 800_000, tanggalJatuhTempo = 15,
    )

    private fun tagihan(id: Long, penghuniId: Long) = Tagihan(
        id = id, penghuniId = penghuniId, periode = februari, nominal = 800_000,
        tanggalJatuhTempo = LocalDate.of(2027, 2, 15),
    )

    @Test
    fun `nomor valid menghasilkan Siap dengan nomor format 62 dan pesan terisi`() = runTest {
        val hasil = siapkan(1) as PratinjauWhatsApp.Siap
        assertEquals("6281234567890", hasil.nomorTujuan)
        assertEquals("081234567890", hasil.nomorTampil)
        assertEquals(StatusTagihan.BELUM, hasil.status)
        assertTrue(hasil.pesan.contains("Dimas"))
        assertTrue(hasil.pesan.contains("Rp800.000"))
        assertTrue(hasil.pesan.contains("15 Februari 2027"))
    }

    @Test
    fun `tagihan menunggak memakai template menunggak`() = runTest {
        settingsRepo.perbarui { it.copy(templatePesanMenunggak = "TELAT {nama}") }
        penyediaTanggal.tanggal = LocalDate.of(2027, 2, 16)
        val hasil = siapkan(1) as PratinjauWhatsApp.Siap
        assertEquals(StatusTagihan.MENUNGGAK, hasil.status)
        assertEquals("TELAT Dimas", hasil.pesan)
    }

    @Test
    fun `sisa pada pesan memperhitungkan pembayaran sebagian`() = runTest {
        pembayaranRepo.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2027, 2, 10), nominal = 300_000, metode = MetodePembayaran.entries.first()),
            listOf(AlokasiPembayaran(tagihanId = 1, nominal = 300_000)),
        )
        val hasil = siapkan(1) as PratinjauWhatsApp.Siap
        assertTrue(hasil.pesan.contains("Rp500.000"))
    }

    @Test
    fun `nomor kosong menghasilkan NomorTidakValid dengan pesan tetap tersedia`() = runTest {
        val hasil = siapkan(2) as PratinjauWhatsApp.NomorTidakValid
        assertEquals(2L, hasil.penghuniId)
        assertTrue(hasil.pesan.contains("Andi"))
    }

    @Test
    fun `penghuni check-out yang masih menunggak tetap bisa diingatkan`() = runTest {
        penyediaTanggal.tanggal = LocalDate.of(2027, 2, 20)
        val hasil = siapkan(3) as PratinjauWhatsApp.Siap
        assertEquals(StatusTagihan.MENUNGGAK, hasil.status)
    }

    @Test
    fun `tagihan lunas menghasilkan SudahLunas`() = runTest {
        pembayaranRepo.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2027, 2, 10), nominal = 800_000, metode = MetodePembayaran.entries.first()),
            listOf(AlokasiPembayaran(tagihanId = 1, nominal = 800_000)),
        )
        assertTrue(siapkan(1) is PratinjauWhatsApp.SudahLunas)
    }

    @Test
    fun `tagihan tidak ada menghasilkan TidakDitemukan`() = runTest {
        assertTrue(siapkan(99) is PratinjauWhatsApp.TidakDitemukan)
    }
}
