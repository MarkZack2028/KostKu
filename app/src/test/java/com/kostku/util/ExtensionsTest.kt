package com.kostku.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ExtensionsTest {

    @Test
    fun `format rupiah memakai titik sebagai pemisah ribuan`() {
        assertEquals("Rp800.000", 800_000L.formatRupiah())
        assertEquals("Rp2.400.000", 2_400_000L.formatRupiah())
        assertEquals("Rp0", 0L.formatRupiah())
        assertEquals("-Rp300.000", (-300_000L).formatRupiah())
    }

    @Test
    fun `format tanggal memakai nama bulan bahasa Indonesia`() {
        assertEquals("15 Januari 2027", LocalDate.of(2027, 1, 15).formatTanggal())
    }
}
