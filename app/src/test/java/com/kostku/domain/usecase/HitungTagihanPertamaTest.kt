package com.kostku.domain.usecase

import com.kostku.domain.model.Penghuni
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HitungTagihanPertamaTest {

    private val hitung = HitungTagihanPertama()

    private fun penghuni(masuk: LocalDate, jatuhTempo: Int) = Penghuni(
        id = 1,
        kamarId = 3,
        nama = "Rina",
        noHp = "081200000103",
        tanggalMasuk = masuk,
        tarifSewa = 800_000,
        tanggalJatuhTempo = jatuhTempo,
    )

    @Test
    fun `SC-02 masuk 1 Januari jatuh tempo 5 menghasilkan tagihan 2027-01 jatuh tempo 5 Januari`() {
        val tagihan = hitung(penghuni(LocalDate.of(2027, 1, 1), 5))

        assertEquals(1L, tagihan.penghuniId)
        assertEquals(YearMonth.of(2027, 1), tagihan.periode)
        assertEquals(800_000L, tagihan.nominal)
        assertEquals(LocalDate.of(2027, 1, 5), tagihan.tanggalJatuhTempo)
    }

    @Test
    fun `SC-03 masuk 15 Januari jatuh tempo 15 menghasilkan jatuh tempo 15 Januari`() {
        val tagihan = hitung(penghuni(LocalDate.of(2027, 1, 15), 15))

        assertEquals(YearMonth.of(2027, 1), tagihan.periode)
        assertEquals(LocalDate.of(2027, 1, 15), tagihan.tanggalJatuhTempo)
    }

    @Test
    fun `Q-01 jatuh tempo bulan masuk sudah lewat maka jatuh tempo pada hari check-in tanpa prorata`() {
        val tagihan = hitung(penghuni(LocalDate.of(2027, 1, 20), 5))

        assertEquals(YearMonth.of(2027, 1), tagihan.periode)
        assertEquals(LocalDate.of(2027, 1, 20), tagihan.tanggalJatuhTempo)
        assertEquals(800_000L, tagihan.nominal)
    }

    @Test
    fun `BR-06 periode mengikuti bulan masuk, bukan bulan jatuh tempo`() {
        val tagihan = hitung(penghuni(LocalDate.of(2027, 2, 28), 28))

        assertEquals(YearMonth.of(2027, 2), tagihan.periode)
        assertEquals(LocalDate.of(2027, 2, 28), tagihan.tanggalJatuhTempo)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `penghuni yang belum tersimpan ditolak`() {
        hitung(penghuni(LocalDate.of(2027, 1, 1), 5).copy(id = 0))
    }
}
