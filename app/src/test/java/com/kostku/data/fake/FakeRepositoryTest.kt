package com.kostku.data.fake

import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TotalDibayar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FakeRepositoryTest {

    @Test
    fun `kamar arsip tidak tampil kecuali diminta`() = runTest {
        val repo = FakeKamarRepository()
        val id03 = repo.tambah(Kamar(nomorKamar = "Kamar 03", tarifBulanan = 800_000))
        repo.tambah(Kamar(nomorKamar = "Kamar 01", tarifBulanan = 800_000))
        repo.arsipkan(id03)

        assertEquals(listOf("Kamar 01"), repo.observeKamar().first().map { it.nomorKamar })
        assertEquals(2, repo.observeKamar(termasukArsip = true).first().size)
        assertTrue(repo.isNomorKamarDipakai("Kamar 03"))
    }

    @Test
    fun `tagihan ganda untuk penghuni dan periode yang sama ditolak (BR-14)`() = runTest {
        val repo = FakeTagihanRepository()
        val tagihan = Tagihan(
            penghuniId = 1,
            periode = YearMonth.of(2027, 1),
            nominal = 800_000,
            tanggalJatuhTempo = LocalDate.of(2027, 1, 5),
        )

        assertNotNull(repo.tambahJikaBelumAda(tagihan))
        assertNull(repo.tambahJikaBelumAda(tagihan))
        assertEquals(1, repo.observeSemuaTagihan().first().size)
    }

    @Test
    fun `satu pembayaran dialokasikan ke tiga tagihan (SC-06, keputusan Q-02)`() = runTest {
        val repo = FakePembayaranRepository()
        val pembayaranId = repo.simpan(
            Pembayaran(tanggalBayar = LocalDate.of(2027, 3, 10), nominal = 2_400_000, metode = MetodePembayaran.TUNAI),
            listOf(
                AlokasiPembayaran(tagihanId = 1, nominal = 800_000),
                AlokasiPembayaran(tagihanId = 2, nominal = 800_000),
                AlokasiPembayaran(tagihanId = 3, nominal = 800_000),
            ),
        )

        val alokasi = repo.observeAlokasi(pembayaranId).first()
        assertEquals(3, alokasi.size)
        assertTrue(alokasi.all { it.pembayaranId == pembayaranId })
        assertEquals(
            listOf(TotalDibayar(1, 800_000), TotalDibayar(2, 800_000), TotalDibayar(3, 800_000)),
            repo.observeTotalDibayarPerTagihan().first().sortedBy { it.tagihanId },
        )
    }

    @Test
    fun `pengaturan diperbarui lewat fungsi transform`() = runTest {
        val repo = FakeSettingsRepository()
        repo.perbarui { it.copy(hariSebelum = 5) }
        assertEquals(5, repo.pengaturan.first().hariSebelum)
    }
}
