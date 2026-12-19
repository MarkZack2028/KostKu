package com.kostku.domain.usecase

import com.kostku.data.fake.FakePembayaranRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.denganSisa
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CatatPembayaranTest {

    private val rina = 1L
    private val dimas = 7L
    private val andi = 12L
    private val tono = 5L

    private fun tagihan(id: Long, penghuniId: Long, periode: YearMonth, jatuhTempo: Int, nominal: Long = 800_000) =
        Tagihan(id = id, penghuniId = penghuniId, periode = periode, nominal = nominal, tanggalJatuhTempo = periode.atDay(jatuhTempo))

    private val semuaTagihan = listOf(
        tagihan(1, rina, YearMonth.of(2027, 2), 5),
        tagihan(2, dimas, YearMonth.of(2027, 2), 15),
        tagihan(3, andi, YearMonth.of(2027, 1), 5),
        tagihan(4, andi, YearMonth.of(2027, 2), 5),
        tagihan(5, andi, YearMonth.of(2027, 3), 5),
        tagihan(6, tono, YearMonth.of(2027, 3), 5),
    )
    private val tagihanRepository = FakeTagihanRepository(semuaTagihan)
    private val pembayaranRepository = FakePembayaranRepository { tagihanId -> semuaTagihan.firstOrNull { it.id == tagihanId }?.penghuniId }
    private val catat = CatatPembayaran(tagihanRepository, pembayaranRepository, FakeTransactionRunner())

    private suspend fun riwayat(penghuniId: Long) = pembayaranRepository.observePembayaranByPenghuni(penghuniId).first()

    private suspend fun sisa(penghuniId: Long, tagihanId: Long): Long =
        tagihanRepository.observeTagihanByPenghuni(penghuniId).first()
            .denganSisa(pembayaranRepository.observeTotalDibayarPerTagihan().first())
            .first { it.tagihan.id == tagihanId }.sisa

    @Test
    fun `SC-04 pembayaran penuh Rp800000 transfer melunasi tagihan Februari Rina`() = runTest {
        val hasil = catat(rina, setOf(1), 800_000, LocalDate.of(2027, 2, 4), MetodePembayaran.TRANSFER)

        assertTrue(hasil is HasilCatatPembayaran.Berhasil)
        assertEquals(0L, sisa(rina, 1))
        val tersimpan = riwayat(rina).single()
        assertEquals(MetodePembayaran.TRANSFER, tersimpan.metode)
        assertEquals(LocalDate.of(2027, 2, 4), tersimpan.tanggalBayar)
    }

    @Test
    fun `SC-05 pembayaran sebagian menyisakan Rp400000 lalu pembayaran kedua melunasi`() = runTest {
        catat(dimas, setOf(2), 400_000, LocalDate.of(2027, 2, 10), MetodePembayaran.TUNAI)
        assertEquals(400_000L, sisa(dimas, 2))

        catat(dimas, setOf(2), 400_000, LocalDate.of(2027, 2, 20), MetodePembayaran.TUNAI)

        assertEquals(0L, sisa(dimas, 2))
        assertEquals(2, riwayat(dimas).size)
    }

    @Test
    fun `SC-06 Rp2400000 untuk tiga tagihan menjadi satu pembayaran dengan tiga alokasi Rp800000`() = runTest {
        val hasil = catat(andi, setOf(3, 4, 5), 2_400_000, LocalDate.of(2027, 3, 10), MetodePembayaran.TUNAI)

        val berhasil = hasil as HasilCatatPembayaran.Berhasil
        assertEquals(1, riwayat(andi).size)
        assertEquals(listOf(3L, 4L, 5L), berhasil.alokasi.map { it.tagihanId })
        assertEquals(listOf(800_000L, 800_000L, 800_000L), berhasil.alokasi.map { it.nominal })
        listOf(3L, 4L, 5L).forEach { assertEquals(0L, sisa(andi, it)) }
    }

    @Test
    fun `SC-06 Rp1200000 untuk tiga tagihan melunasi Januari dan menyisakan Rp400000 di Februari`() = runTest {
        val hasil = catat(andi, setOf(3, 4, 5), 1_200_000, LocalDate.of(2027, 3, 10), MetodePembayaran.TUNAI)

        val berhasil = hasil as HasilCatatPembayaran.Berhasil
        assertEquals(listOf(3L, 4L), berhasil.alokasi.map { it.tagihanId })
        assertEquals(0L, sisa(andi, 3))
        assertEquals(400_000L, sisa(andi, 4))
        assertEquals(800_000L, sisa(andi, 5))
    }

    @Test
    fun `alokasi dibagi mulai dari periode tertua walau urutan pilihan acak`() = runTest {
        val urutAcak = setOf(5L, 3L, 4L)

        val berhasil = catat(andi, urutAcak, 900_000, LocalDate.of(2027, 3, 10), MetodePembayaran.TUNAI) as HasilCatatPembayaran.Berhasil

        assertEquals(listOf(3L, 4L), berhasil.alokasi.map { it.tagihanId })
        assertEquals(listOf(800_000L, 100_000L), berhasil.alokasi.map { it.nominal })
    }

    @Test
    fun `SC-07 nominal Rp500000 melebihi sisa Rp300000 ditolak dan tidak ada data tersimpan`() = runTest {
        pembayaranRepository.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2027, 3, 2), nominal = 500_000, metode = MetodePembayaran.TUNAI),
            listOf(AlokasiPembayaran(tagihanId = 6, nominal = 500_000)),
        )

        val hasil = catat(tono, setOf(6), 500_000, LocalDate.of(2027, 3, 20), MetodePembayaran.TUNAI)

        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.NOMINAL_MELEBIHI_SISA), hasil)
        assertEquals(1, riwayat(tono).size)
        assertEquals(300_000L, sisa(tono, 6))
    }

    @Test
    fun `SC-07 nominal nol atau kosong ditolak`() = runTest {
        val nol = catat(tono, setOf(6), 0, LocalDate.of(2027, 3, 20), MetodePembayaran.TUNAI)
        val kosong = catat(tono, setOf(6), null, LocalDate.of(2027, 3, 20), MetodePembayaran.TUNAI)

        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.NOMINAL_TIDAK_POSITIF), nol)
        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.NOMINAL_TIDAK_POSITIF), kosong)
        assertTrue(riwayat(tono).isEmpty())
    }

    @Test
    fun `SC-07 nominal tepat sama dengan sisa diterima dan tagihan menjadi lunas`() = runTest {
        pembayaranRepository.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2027, 3, 2), nominal = 500_000, metode = MetodePembayaran.TUNAI),
            listOf(AlokasiPembayaran(tagihanId = 6, nominal = 500_000)),
        )

        catat(tono, setOf(6), 300_000, LocalDate.of(2027, 3, 20), MetodePembayaran.TUNAI)

        assertEquals(0L, sisa(tono, 6))
    }

    @Test
    fun `Q-03 tanpa bayar di muka total nominal tidak boleh melebihi total sisa semua tagihan dipilih`() = runTest {
        val hasil = catat(andi, setOf(3, 4, 5), 2_400_001, LocalDate.of(2027, 3, 10), MetodePembayaran.TUNAI)

        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.NOMINAL_MELEBIHI_SISA), hasil)
    }

    @Test
    fun `tanpa tagihan dipilih ditolak`() = runTest {
        val hasil = catat(rina, emptySet(), 800_000, LocalDate.of(2027, 2, 4), MetodePembayaran.TUNAI)

        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.TAGIHAN_BELUM_DIPILIH), hasil)
    }

    @Test
    fun `tagihan milik penghuni lain tidak bisa dibayar lewat penghuni ini`() = runTest {
        val hasil = catat(rina, setOf(2), 800_000, LocalDate.of(2027, 2, 4), MetodePembayaran.TUNAI)

        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.TAGIHAN_BELUM_DIPILIH), hasil)
        assertEquals(800_000L, sisa(dimas, 2))
    }

    @Test
    fun `tanggal bayar kosong ditolak`() = runTest {
        val hasil = catat(rina, setOf(1), 800_000, null, MetodePembayaran.TUNAI)

        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.TANGGAL_BAYAR_KOSONG), hasil)
    }

    @Test
    fun `tagihan yang sudah lunas tidak bisa dibayar lagi`() = runTest {
        catat(rina, setOf(1), 800_000, LocalDate.of(2027, 2, 4), MetodePembayaran.TUNAI)

        val hasil = catat(rina, setOf(1), 100_000, LocalDate.of(2027, 2, 5), MetodePembayaran.TUNAI)

        assertEquals(HasilCatatPembayaran.Gagal(GalatPembayaran.TAGIHAN_BELUM_DIPILIH), hasil)
        assertEquals(1, riwayat(rina).size)
    }

    @Test
    fun `SC-04 pembayaran dengan fotoPath menyimpan path foto bukti`() = runTest {
        val hasil = catat(
            rina,
            setOf(1),
            800_000,
            LocalDate.of(2027, 2, 4),
            MetodePembayaran.TRANSFER,
            fotoPath = "/fake/bukti_pembayaran/bukti_1.jpg",
        )

        assertTrue(hasil is HasilCatatPembayaran.Berhasil)
        assertEquals("/fake/bukti_pembayaran/bukti_1.jpg", riwayat(rina).single().fotoPath)
    }

    @Test
    fun `BR-10 pembayaran tanpa foto bukti tetap tersimpan dengan fotoPath null`() = runTest {
        val hasil = catat(
            rina,
            setOf(1),
            800_000,
            LocalDate.of(2027, 2, 4),
            MetodePembayaran.TRANSFER,
            fotoPath = "   ",
        )

        assertTrue(hasil is HasilCatatPembayaran.Berhasil)
        assertEquals(null, riwayat(rina).single().fotoPath)
    }
}
