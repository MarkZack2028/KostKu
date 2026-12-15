package com.kostku.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class KostTypeConvertersTest {
    private val converter = KostTypeConverters()

    @Test
    fun `LocalDate disimpan sebagai teks ISO dan dibaca kembali`() {
        val tanggal = LocalDate.of(2027, 1, 5)
        val teks = converter.localDateToString(tanggal)
        assertEquals("2027-01-05", teks)
        assertEquals(tanggal, converter.stringToLocalDate(teks))
    }

    @Test
    fun `periode tagihan disimpan dengan format YYYY-MM (BR-06)`() {
        val periode = YearMonth.of(2027, 2)
        assertEquals("2027-02", converter.yearMonthToString(periode))
        assertEquals(periode, converter.stringToYearMonth("2027-02"))
    }

    @Test
    fun `LocalDateTime dibaca kembali tanpa kehilangan nilai`() {
        val waktu = LocalDateTime.of(2027, 2, 12, 8, 0)
        assertEquals(waktu, converter.stringToLocalDateTime(converter.localDateTimeToString(waktu)))
    }

    @Test
    fun `nilai null tetap null`() {
        assertNull(converter.localDateToString(null))
        assertNull(converter.stringToLocalDate(null))
        assertNull(converter.stringToYearMonth(null))
        assertNull(converter.stringToLocalDateTime(null))
    }
}
