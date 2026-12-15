package com.kostku.domain.usecase

import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Penghuni
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SimpanKamarTest {

    private val kamarRepository = FakeKamarRepository()
    private val penghuniRepository = FakePenghuniRepository()
    private val transactionRunner = FakeTransactionRunner()
    private val simpanKamar = SimpanKamar(kamarRepository, penghuniRepository, transactionRunner)

    @Test
    fun `SC-01 dua puluh kamar tersimpan dan Kamar 05 kedua ditolak`() = runTest {
        (1..20).forEach { nomor ->
            val hasil = simpanKamar(InputKamar(nomorKamar = "%02d".format(nomor), tarifBulanan = "800000"))
            assertTrue(hasil is HasilSimpanKamar.Berhasil)
        }

        val duplikat = simpanKamar(InputKamar(nomorKamar = "05", tarifBulanan = "800000"))

        assertEquals(HasilSimpanKamar.Gagal(GalatKamar.NOMOR_DIPAKAI, null), duplikat)
        assertEquals(20, kamarRepository.observeKamar().first().size)
    }

    @Test
    fun `nomor kamar dinormalisasi sehingga Kamar 05 dan 05 dianggap sama`() = runTest {
        val hasil = simpanKamar(InputKamar(nomorKamar = "  Kamar 05 ", tarifBulanan = "Rp800.000"))

        val kamar = (hasil as HasilSimpanKamar.Berhasil).kamar
        assertEquals("05", kamar.nomorKamar)
        assertEquals(800_000L, kamar.tarifBulanan)
        assertEquals(
            HasilSimpanKamar.Gagal(GalatKamar.NOMOR_DIPAKAI, null),
            simpanKamar(InputKamar(nomorKamar = "kamar 05", tarifBulanan = "800000")),
        )
    }

    @Test
    fun `nomor atau tarif kosong ditolak dan tidak ada data tersimpan`() = runTest {
        val hasil = simpanKamar(InputKamar(nomorKamar = " ", tarifBulanan = ""))

        assertEquals(HasilSimpanKamar.Gagal(GalatKamar.NOMOR_KOSONG, GalatKamar.TARIF_KOSONG), hasil)
        assertTrue(kamarRepository.observeKamar().first().isEmpty())
    }

    @Test
    fun `tarif nol ditolak`() = runTest {
        val hasil = simpanKamar(InputKamar(nomorKamar = "01", tarifBulanan = "0"))

        assertEquals(HasilSimpanKamar.Gagal(null, GalatKamar.TARIF_TIDAK_VALID), hasil)
    }

    @Test
    fun `nomor milik kamar arsip ditolak dengan galat khusus`() = runTest {
        val id = kamarRepository.tambah(Kamar(nomorKamar = "20", tarifBulanan = 800_000))
        kamarRepository.arsipkan(id)

        val hasil = simpanKamar(InputKamar(nomorKamar = "20", tarifBulanan = "800000"))

        assertEquals(HasilSimpanKamar.Gagal(GalatKamar.NOMOR_DIPAKAI_KAMAR_ARSIP, null), hasil)
    }

    @Test
    fun `FR-03 ubah kamar tanpa mengganti nomor tidak dianggap duplikat`() = runTest {
        val id = kamarRepository.tambah(Kamar(nomorKamar = "03", tarifBulanan = 800_000))

        val hasil = simpanKamar(InputKamar(id = id, nomorKamar = "03", tarifBulanan = "850000", catatan = "Dekat tangga"))

        assertTrue(hasil is HasilSimpanKamar.Berhasil)
        val tersimpan = kamarRepository.observeKamarById(id).first()
        assertEquals(850_000L, tersimpan?.tarifBulanan)
        assertEquals("Dekat tangga", tersimpan?.catatan)
    }

    @Test
    fun `ubah nomor menjadi nomor kamar lain ditolak`() = runTest {
        kamarRepository.tambah(Kamar(nomorKamar = "01", tarifBulanan = 800_000))
        val id02 = kamarRepository.tambah(Kamar(nomorKamar = "02", tarifBulanan = 800_000))

        val hasil = simpanKamar(InputKamar(id = id02, nomorKamar = "01", tarifBulanan = "800000"))

        assertEquals(HasilSimpanKamar.Gagal(GalatKamar.NOMOR_DIPAKAI, null), hasil)
        assertEquals("02", kamarRepository.observeKamarById(id02).first()?.nomorKamar)
    }

    @Test
    fun `Q-12 tarif baru ikut memperbarui tarif sewa penghuni aktif dalam satu transaksi`() = runTest {
        val idKamar = kamarRepository.tambah(Kamar(nomorKamar = "07", tarifBulanan = 800_000))
        val idLama = penghuniRepository.tambah(penghuni(idKamar, "Yoga", keluar = LocalDate.of(2026, 11, 30)))
        val idAktif = penghuniRepository.tambah(penghuni(idKamar, "Dimas"))

        simpanKamar(InputKamar(id = idKamar, nomorKamar = "07", tarifBulanan = "850000"))

        assertEquals(850_000L, penghuniRepository.observePenghuniById(idAktif).first()?.tarifSewa)
        assertEquals(800_000L, penghuniRepository.observePenghuniById(idLama).first()?.tarifSewa)
        assertEquals(1, transactionRunner.jumlahTransaksi)
    }

    @Test
    fun `tarif tidak berubah maka tarif sewa penghuni tidak disentuh`() = runTest {
        val idKamar = kamarRepository.tambah(Kamar(nomorKamar = "07", tarifBulanan = 800_000))
        val idDimas = penghuniRepository.tambah(penghuni(idKamar, "Dimas").copy(tarifSewa = 750_000))

        simpanKamar(InputKamar(id = idKamar, nomorKamar = "07", tarifBulanan = "800000", catatan = "AC"))

        assertEquals(750_000L, penghuniRepository.observePenghuniById(idDimas).first()?.tarifSewa)
    }

    @Test
    fun `catatan kosong disimpan sebagai null`() = runTest {
        val hasil = simpanKamar(InputKamar(nomorKamar = "01", tarifBulanan = "800000", catatan = "   "))

        assertNull((hasil as HasilSimpanKamar.Berhasil).kamar.catatan)
    }

    private fun penghuni(kamarId: Long, nama: String, keluar: LocalDate? = null) = Penghuni(
        kamarId = kamarId,
        nama = nama,
        noHp = "081200000107",
        tanggalMasuk = LocalDate.of(2026, 6, 1),
        tanggalKeluar = keluar,
        tarifSewa = 800_000,
        tanggalJatuhTempo = 15,
    )
}
