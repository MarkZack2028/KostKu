package com.kostku.domain.usecase

import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TotalDibayar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HitungRingkasanBerandaTest {

    private val hitung = HitungRingkasanBeranda(HitungStatusTagihan())
    private val hariIni = LocalDate.of(2026, 12, 8)

    private val kamar = listOf(
        Kamar(id = 1, nomorKamar = "01", tarifBulanan = 800_000),
        Kamar(id = 3, nomorKamar = "03", tarifBulanan = 800_000),
        Kamar(id = 4, nomorKamar = "04", tarifBulanan = 800_000),
        Kamar(id = 5, nomorKamar = "05", tarifBulanan = 800_000),
        Kamar(id = 9, nomorKamar = "09", tarifBulanan = 800_000, isArsip = true),
    )

    private fun penghuni(id: Long, kamarId: Long, nama: String, keluar: LocalDate? = null) = Penghuni(
        id = id, kamarId = kamarId, nama = nama, noHp = "081200000000",
        tanggalMasuk = LocalDate.of(2026, 1, 1), tanggalKeluar = keluar,
        tarifSewa = 800_000, tanggalJatuhTempo = 1,
    )

    private val penghuni = listOf(
        penghuni(1, kamarId = 1, nama = "Rina"),
        penghuni(2, kamarId = 3, nama = "Dimas"),
        penghuni(3, kamarId = 4, nama = "Andi"),
        penghuni(4, kamarId = 9, nama = "Lama", keluar = LocalDate.of(2026, 6, 1)),
    )

    private fun tagihan(id: Long, penghuniId: Long, jatuhTempo: LocalDate, nominal: Long = 800_000) = Tagihan(
        id = id, penghuniId = penghuniId, periode = YearMonth.of(2026, 12),
        nominal = nominal, tanggalJatuhTempo = jatuhTempo,
    )

    private fun masukan(
        tagihan: List<Tagihan> = emptyList(),
        totalDibayar: List<TotalDibayar> = emptyList(),
        pembayaran: List<Pembayaran> = emptyList(),
        alokasi: Map<Long, List<AlokasiPembayaran>> = emptyMap(),
        hariSebelum: Int = 3,
    ) = MasukanBeranda(kamar, penghuni, tagihan, totalDibayar, pembayaran, alokasi, hariSebelum)

    @Test
    fun `kamar dan penghuni dihitung dari penghuni aktif, kamar arsip tidak dihitung`() {
        val ringkasan = hitung(masukan(), hariIni)

        assertEquals(4, ringkasan.totalKamar)
        assertEquals(3, ringkasan.kamarTerisi)
        assertEquals(1, ringkasan.kamarKosong)
        assertEquals(3, ringkasan.penghuniAktif)
    }

    @Test
    fun `total tunggakan hanya menjumlah sisa tagihan menunggak`() {
        val ringkasan = hitung(
            masukan(
                tagihan = listOf(
                    tagihan(1, penghuniId = 2, jatuhTempo = LocalDate.of(2026, 12, 1)), // menunggak, sisa 800.000
                    tagihan(2, penghuniId = 3, jatuhTempo = LocalDate.of(2026, 12, 10)), // belum
                    tagihan(3, penghuniId = 1, jatuhTempo = LocalDate.of(2026, 12, 5)), // lunas
                ),
                totalDibayar = listOf(TotalDibayar(tagihanId = 3, total = 800_000)),
            ),
            hariIni,
        )

        assertEquals(800_000, ringkasan.totalTunggakan)
    }

    @Test
    fun `tunggakan sebagian hanya menghitung sisanya`() {
        val ringkasan = hitung(
            masukan(
                tagihan = listOf(tagihan(1, penghuniId = 2, jatuhTempo = LocalDate.of(2026, 12, 3))),
                totalDibayar = listOf(TotalDibayar(tagihanId = 1, total = 400_000)),
            ),
            hariIni,
        )

        assertEquals(400_000, ringkasan.totalTunggakan)
    }

    @Test
    fun `perlu perhatian memuat menunggak lebih dulu lalu akan jatuh tempo, tagihan jauh dan lunas tidak masuk`() {
        val ringkasan = hitung(
            masukan(
                tagihan = listOf(
                    tagihan(1, penghuniId = 3, jatuhTempo = LocalDate.of(2026, 12, 10)), // andi: 2 hari lagi
                    tagihan(2, penghuniId = 2, jatuhTempo = LocalDate.of(2026, 12, 1)), // dimas: menunggak
                    tagihan(3, penghuniId = 1, jatuhTempo = LocalDate.of(2026, 12, 25)), // rina: masih jauh
                ),
            ),
            hariIni,
        )

        assertEquals(listOf("Dimas", "Andi"), ringkasan.perluPerhatian.map { it.namaPenghuni })
        assertEquals(StatusTagihan.MENUNGGAK, ringkasan.perluPerhatian[0].status)
        assertEquals(true, ringkasan.perluPerhatian[1].akanJatuhTempo)
        assertEquals(2, ringkasan.jumlahPerluPerhatian)
    }

    @Test
    fun `jumlah perlu perhatian menghitung semua walau tampilan dibatasi`() {
        val banyak = (1L..5L).map { tagihan(it, penghuniId = 2, jatuhTempo = LocalDate.of(2026, 11, it.toInt())) }
        val ringkasan = hitung(masukan(tagihan = banyak), hariIni)

        assertEquals(5, ringkasan.jumlahPerluPerhatian)
        assertEquals(HitungRingkasanBeranda.BATAS_PERLU_PERHATIAN, ringkasan.perluPerhatian.size)
    }

    @Test
    fun `tagihan penghuni yang sudah check-out tetap dihitung sebagai tunggakan`() {
        val ringkasan = hitung(
            masukan(tagihan = listOf(tagihan(1, penghuniId = 4, jatuhTempo = LocalDate.of(2026, 11, 20)))),
            hariIni,
        )

        assertEquals(800_000, ringkasan.totalTunggakan)
        assertEquals("09", ringkasan.perluPerhatian.single().nomorKamar)
    }

    @Test
    fun `pemasukan bulan ini hanya menjumlah pembayaran dengan tanggal bayar di bulan berjalan`() {
        val ringkasan = hitung(
            masukan(
                pembayaran = listOf(
                    Pembayaran(id = 1, tanggalBayar = LocalDate.of(2026, 12, 5), nominal = 800_000, metode = MetodePembayaran.TRANSFER),
                    Pembayaran(id = 2, tanggalBayar = LocalDate.of(2026, 12, 4), nominal = 850_000, metode = MetodePembayaran.TUNAI),
                    Pembayaran(id = 3, tanggalBayar = LocalDate.of(2026, 11, 30), nominal = 700_000, metode = MetodePembayaran.TUNAI),
                ),
            ),
            hariIni,
        )

        assertEquals(1_650_000, ringkasan.pemasukanBulanIni)
    }

    @Test
    fun `aktivitas terbaru urut dari tanggal terbaru, dibatasi, dan memuat nama dari alokasi`() {
        val pembayaran = listOf(
            Pembayaran(id = 1, tanggalBayar = LocalDate.of(2026, 12, 4), nominal = 850_000, metode = MetodePembayaran.TUNAI),
            Pembayaran(id = 2, tanggalBayar = LocalDate.of(2026, 12, 5), nominal = 800_000, metode = MetodePembayaran.TRANSFER),
            Pembayaran(id = 3, tanggalBayar = LocalDate.of(2026, 12, 1), nominal = 800_000, metode = MetodePembayaran.TUNAI),
        )
        val ringkasan = hitung(
            masukan(
                tagihan = listOf(
                    tagihan(10, penghuniId = 1, jatuhTempo = LocalDate.of(2026, 12, 5)),
                    tagihan(11, penghuniId = 2, jatuhTempo = LocalDate.of(2026, 12, 4)),
                ),
                pembayaran = pembayaran,
                alokasi = mapOf(
                    2L to listOf(AlokasiPembayaran(pembayaranId = 2, tagihanId = 10, nominal = 800_000)),
                    1L to listOf(AlokasiPembayaran(pembayaranId = 1, tagihanId = 11, nominal = 850_000)),
                ),
            ),
            hariIni,
        )

        val aktivitas = ringkasan.aktivitasTerbaru
        assertEquals(listOf(2L, 1L), aktivitas.map { it.pembayaranId })
        assertEquals("Rina", aktivitas[0].namaPenghuni)
        assertEquals("01", aktivitas[0].nomorKamar)
        assertEquals(MetodePembayaran.TRANSFER, aktivitas[0].metode)
        assertEquals("Dimas", aktivitas[1].namaPenghuni)
    }

    @Test
    fun `aktivitas tanpa alokasi tetap muncul tanpa nama`() {
        val ringkasan = hitung(
            masukan(
                pembayaran = listOf(
                    Pembayaran(id = 1, tanggalBayar = LocalDate.of(2026, 12, 4), nominal = 100_000, metode = MetodePembayaran.TUNAI),
                ),
            ),
            hariIni,
        )

        val aktivitas = ringkasan.aktivitasTerbaru.single()
        assertNull(aktivitas.namaPenghuni)
        assertNull(aktivitas.nomorKamar)
    }

    @Test
    fun `data kosong menghasilkan ringkasan nol`() {
        val ringkasan = hitung(MasukanBeranda(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyMap(), 3), hariIni)

        assertEquals(0, ringkasan.pemasukanBulanIni)
        assertEquals(0, ringkasan.totalTunggakan)
        assertEquals(0, ringkasan.totalKamar)
        assertEquals(0, ringkasan.jumlahPerluPerhatian)
        assertEquals(emptyList<Any>(), ringkasan.aktivitasTerbaru)
    }
}
