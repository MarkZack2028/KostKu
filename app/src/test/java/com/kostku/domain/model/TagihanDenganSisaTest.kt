package com.kostku.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class TagihanDenganSisaTest {

    private fun tagihan(id: Long, bulan: Int) = Tagihan(
        id = id,
        penghuniId = 2,
        periode = YearMonth.of(2027, bulan),
        nominal = 800_000,
        tanggalJatuhTempo = LocalDate.of(2027, bulan, 15),
    )

    @Test
    fun `sisa dihitung dari nominal dikurangi total pembayaran dan diurutkan dari periode tertua`() {
        val daftar = listOf(tagihan(2, 2), tagihan(1, 1))
            .denganSisa(listOf(TotalDibayar(tagihanId = 1, total = 800_000), TotalDibayar(tagihanId = 2, total = 400_000)))

        assertEquals(listOf(1L, 2L), daftar.map { it.tagihan.id })
        assertFalse(daftar[0].belumLunas)
        assertTrue(daftar[1].belumLunas)
        assertEquals(400_000L, daftar[1].sisa)
        assertEquals(400_000L, daftar.totalSisa())
    }

    @Test
    fun `tagihan tanpa pembayaran bersisa penuh`() {
        val daftar = listOf(tagihan(3, 3)).denganSisa(emptyList())

        assertEquals(800_000L, daftar.single().sisa)
    }
}
