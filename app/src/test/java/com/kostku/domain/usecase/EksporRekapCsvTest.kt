package com.kostku.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class EksporRekapCsvTest {

    private val ekspor = EksporRekapCsv()

    @Test
    fun `SC-11 ekspor CSV Februari 2027 memuat total dan semua transaksi`() {
        val baris = listOf(
            BarisRekapCsv(LocalDate.of(2027, 2, 2), "Tono (Kamar 05)", "TUNAI", 800_000, "Tunggakan Januari"),
            BarisRekapCsv(LocalDate.of(2027, 2, 4), "Rina (Kamar 03)", "TRANSFER", 800_000, null),
            BarisRekapCsv(LocalDate.of(2027, 2, 10), "Dimas (Kamar 07)", "TUNAI", 400_000, "Sebagian"),
            BarisRekapCsv(LocalDate.of(2027, 2, 20), "Dimas (Kamar 07)", "TUNAI", 400_000, "Pelunasan"),
        )

        val hasil = ekspor(
            bulan = YearMonth.of(2027, 2),
            totalPemasukan = 2_400_000,
            totalSisaTagihan = 800_000,
            baris = baris,
        )

        assertTrue(hasil.contains("Periode,2027-02"))
        assertTrue(hasil.contains("Total Pemasukan,2400000"))
        assertTrue(hasil.contains("Total Sisa Tagihan,800000"))
        assertTrue(hasil.contains("Jumlah Transaksi,4"))
        assertTrue(hasil.contains("2027-02-02,Tono (Kamar 05),TUNAI,800000,Tunggakan Januari"))
        assertTrue(hasil.contains("2027-02-04,Rina (Kamar 03),TRANSFER,800000,"))
    }

    @Test
    fun `bulan tanpa transaksi menghasilkan CSV dengan jumlah transaksi nol`() {
        val hasil = ekspor(
            bulan = YearMonth.of(2027, 5),
            totalPemasukan = 0,
            totalSisaTagihan = 0,
            baris = emptyList(),
        )

        assertTrue(hasil.contains("Total Pemasukan,0"))
        assertTrue(hasil.contains("Jumlah Transaksi,0"))
        assertTrue(hasil.contains("Tanggal Bayar,Penghuni & Kamar,Metode,Nominal,Catatan"))
    }

    @Test
    fun `nilai dengan koma atau tanda kutip di-escape sesuai format CSV`() {
        assertEquals("\"Transfer, BCA\"", EksporRekapCsv.escapeCsv("Transfer, BCA"))
        assertEquals("\"Catatan \"\"lunas\"\"\"", EksporRekapCsv.escapeCsv("Catatan \"lunas\""))
        assertEquals("Tunai", EksporRekapCsv.escapeCsv("Tunai"))
    }

    @Test
    fun `nama berkas menggunakan format periode YYYY-MM`() {
        assertEquals("kostku_rekap_2027-02.csv", EksporRekapCsv.namaBerkas(YearMonth.of(2027, 2)))
    }
}