package com.kostku.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FilterKamarTest {

    private val kamar = listOf(
        Kamar(id = 1, nomorKamar = "10", tarifBulanan = 800_000),
        Kamar(id = 2, nomorKamar = "2", tarifBulanan = 800_000),
        Kamar(id = 3, nomorKamar = "07", tarifBulanan = 800_000),
    )
    private val dimas = Penghuni(
        id = 1,
        kamarId = 3,
        nama = "Dimas",
        noHp = "081200000107",
        tanggalMasuk = LocalDate.of(2027, 1, 15),
        tarifSewa = 800_000,
        tanggalJatuhTempo = 15,
    )
    private val daftar = kamar.denganPenghuniAktif(listOf(dimas))

    @Test
    fun `BR-01 kamar tanpa penghuni aktif KOSONG, dengan penghuni aktif TERISI`() {
        val status = daftar.associate { it.kamar.nomorKamar to it.status }

        assertEquals(StatusKamar.TERISI, status["07"])
        assertEquals(StatusKamar.KOSONG, status["10"])
        assertEquals(StatusKamar.KOSONG, status["2"])
    }

    @Test
    fun `FR-08 penghuni yang sudah check-out tidak membuat kamar terisi`() {
        val keluar = dimas.copy(tanggalKeluar = LocalDate.of(2027, 3, 20))

        val hasil = kamar.denganPenghuniAktif(listOf(keluar))

        assertTrue(hasil.all { it.status == StatusKamar.KOSONG })
    }

    @Test
    fun `filter terisi dan kosong`() {
        assertEquals(listOf("07"), saringKamar(daftar, FilterKamar.TERISI, "").map { it.kamar.nomorKamar })
        assertEquals(listOf("2", "10"), saringKamar(daftar, FilterKamar.KOSONG, "").map { it.kamar.nomorKamar })
    }

    @Test
    fun `urutan nomor kamar natural`() {
        assertEquals(listOf("2", "07", "10"), saringKamar(daftar, FilterKamar.SEMUA, "").map { it.kamar.nomorKamar })
    }

    @Test
    fun `pencarian mencocokkan nama penghuni atau nomor kamar dengan atau tanpa awalan Kamar`() {
        assertEquals(listOf("07"), saringKamar(daftar, FilterKamar.SEMUA, "dim").map { it.kamar.nomorKamar })
        assertEquals(listOf("07"), saringKamar(daftar, FilterKamar.SEMUA, "Kamar 07").map { it.kamar.nomorKamar })
        assertTrue(saringKamar(daftar, FilterKamar.KOSONG, "Dimas").isEmpty())
    }
}
