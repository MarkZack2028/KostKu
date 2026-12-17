package com.kostku.domain.usecase

import com.kostku.domain.model.FilterTagihan
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TagihanDenganSisa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HitungStatusTagihanTest {

    private val hitung = HitungStatusTagihan()

    /** Tagihan 2027-02 Dimas: Rp800.000, jatuh tempo 15 Februari (SC-05). */
    private fun tagihanDimas(dibayar: Long, id: Long = 1) = TagihanDenganSisa(
        Tagihan(id = id, penghuniId = 7, periode = YearMonth.of(2027, 2), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 15)),
        totalDibayar = dibayar,
    )

    @Test
    fun `SC-05 bayar sebagian sebelum jatuh tempo berstatus BELUM`() {
        assertEquals(StatusTagihan.BELUM, hitung(tagihanDimas(400_000), LocalDate.of(2027, 2, 10)))
    }

    @Test
    fun `SC-05 pada hari jatuh tempo status masih BELUM`() {
        assertEquals(StatusTagihan.BELUM, hitung(tagihanDimas(400_000), LocalDate.of(2027, 2, 15)))
    }

    @Test
    fun `SC-05 sehari setelah jatuh tempo berubah sendiri menjadi MENUNGGAK`() {
        assertEquals(StatusTagihan.MENUNGGAK, hitung(tagihanDimas(400_000), LocalDate.of(2027, 2, 16)))
    }

    @Test
    fun `SC-05 setelah dilunasi status LUNAS walau lewat jatuh tempo`() {
        assertEquals(StatusTagihan.LUNAS, hitung(tagihanDimas(800_000), LocalDate.of(2027, 2, 20)))
    }

    @Test
    fun `BR-07 tagihan belum dibayar sama sekali yang lewat jatuh tempo MENUNGGAK`() {
        assertEquals(StatusTagihan.MENUNGGAK, hitung(tagihanDimas(0), LocalDate.of(2027, 3, 1)))
    }

    @Test
    fun `SC-08 tagihan Dimas H-3 ditandai akan jatuh tempo tetapi tetap berstatus BELUM`() {
        val hariIni = LocalDate.of(2027, 2, 12)
        val item = tagihanDimas(0)
        assertEquals(StatusTagihan.BELUM, hitung(item, hariIni))
        assertTrue(hitung.akanJatuhTempo(item, hariIni, hariSebelum = 3))
    }

    @Test
    fun `tagihan yang masih jauh dari jatuh tempo tidak ditandai akan jatuh tempo`() {
        assertFalse(hitung.akanJatuhTempo(tagihanDimas(0), LocalDate.of(2027, 2, 11), hariSebelum = 3))
    }

    @Test
    fun `tagihan menunggak atau lunas tidak ditandai akan jatuh tempo`() {
        assertFalse(hitung.akanJatuhTempo(tagihanDimas(0), LocalDate.of(2027, 2, 20), hariSebelum = 3))
        assertFalse(hitung.akanJatuhTempo(tagihanDimas(800_000), LocalDate.of(2027, 2, 14), hariSebelum = 3))
    }

    @Test
    fun `SC-08 status terburuk kamar adalah MENUNGGAK lalu BELUM lalu LUNAS`() {
        val hariIni = LocalDate.of(2027, 2, 12)
        val lunas = TagihanDenganSisa(
            Tagihan(id = 9, penghuniId = 7, periode = YearMonth.of(2027, 1), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 1, 15)),
            totalDibayar = 800_000,
        )
        val menunggak = TagihanDenganSisa(
            Tagihan(id = 8, penghuniId = 7, periode = YearMonth.of(2027, 1), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 5)),
            totalDibayar = 0,
        )

        assertEquals(StatusTagihan.LUNAS, hitung.statusTerburuk(listOf(lunas), hariIni))
        assertEquals(StatusTagihan.BELUM, hitung.statusTerburuk(listOf(lunas, tagihanDimas(0)), hariIni))
        assertEquals(StatusTagihan.MENUNGGAK, hitung.statusTerburuk(listOf(lunas, tagihanDimas(0), menunggak), hariIni))
        assertNull(hitung.statusTerburuk(emptyList(), hariIni))
    }

    @Test
    fun `filter Akan Jatuh Tempo hanya cocok dengan penanda, bukan status`() {
        assertTrue(FilterTagihan.AKAN_JATUH_TEMPO.cocok(StatusTagihan.BELUM, akanJatuhTempo = true))
        assertFalse(FilterTagihan.AKAN_JATUH_TEMPO.cocok(StatusTagihan.BELUM, akanJatuhTempo = false))
        assertTrue(FilterTagihan.BELUM_BAYAR.cocok(StatusTagihan.BELUM, akanJatuhTempo = true))
        assertTrue(FilterTagihan.MENUNGGAK.cocok(StatusTagihan.MENUNGGAK, akanJatuhTempo = false))
        assertFalse(FilterTagihan.LUNAS.cocok(StatusTagihan.BELUM, akanJatuhTempo = false))
    }
}
