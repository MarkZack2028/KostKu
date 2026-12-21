package com.kostku.domain.usecase

import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/** Satu baris transaksi untuk ekspor CSV. */
data class BarisRekapCsv(
    val tanggalBayar: LocalDate,
    val penghuniDanKamar: String,
    val metode: String,
    val nominal: Long,
    val catatan: String?,
)

/**
 * Menyusun berkas CSV rekap pemasukan bulanan.
 * Murni Kotlin agar bisa dites tanpa Android.
 */
class EksporRekapCsv @Inject constructor() {

    operator fun invoke(
        bulan: YearMonth,
        totalPemasukan: Long,
        totalSisaTagihan: Long,
        baris: List<BarisRekapCsv>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Periode,${escapeCsv(bulan.toString())}")
        sb.appendLine("Total Pemasukan,$totalPemasukan")
        sb.appendLine("Total Sisa Tagihan,$totalSisaTagihan")
        sb.appendLine("Jumlah Transaksi,${baris.size}")
        sb.appendLine()
        sb.appendLine("Tanggal Bayar,Penghuni & Kamar,Metode,Nominal,Catatan")

        baris.forEach { item ->
            sb.append(escapeCsv(item.tanggalBayar.toString()))
            sb.append(',')
            sb.append(escapeCsv(item.penghuniDanKamar))
            sb.append(',')
            sb.append(escapeCsv(item.metode))
            sb.append(',')
            sb.append(item.nominal)
            sb.append(',')
            sb.appendLine(escapeCsv(item.catatan.orEmpty()))
        }
        return sb.toString()
    }

    companion object {
        fun namaBerkas(bulan: YearMonth): String = "kostku_rekap_$bulan.csv"

        /** Membungkus nilai dengan tanda kutip jika mengandung koma, tanda kutip, atau baris baru. */
        fun escapeCsv(nilai: String): String {
            val perluKutip = nilai.contains(',') || nilai.contains('"') || nilai.contains('\n') || nilai.contains('\r')
            if (!perluKutip) return nilai
            return "\"${nilai.replace("\"", "\"\"")}\""
        }
    }
}