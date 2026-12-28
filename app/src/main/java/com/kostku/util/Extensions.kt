package com.kostku.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")
private val formatTanggalPanjang: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", localeIndonesia)
private val formatJam: DateTimeFormatter = DateTimeFormatter.ofPattern("HH.mm", localeIndonesia)
private val formatPeriodePanjang: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", localeIndonesia)

/** 800000 menjadi "Rp800.000". Dipakai semua layar yang menampilkan uang. */
fun Long.formatRupiah(): String {
    val angka = String.format(Locale.US, "%,d", kotlin.math.abs(this)).replace(',', '.')
    return if (this < 0) "-Rp$angka" else "Rp$angka"
}

/** 2027-01-15 menjadi "15 Januari 2027". */
fun LocalDate.formatTanggal(): String = format(formatTanggalPanjang)

/** Periode 2027-01 menjadi "Januari 2027". */
fun YearMonth.formatPeriode(): String = format(formatPeriodePanjang)

/** 2027-01-15T09:30 menjadi "15 Januari 2027, 09.30". */
fun LocalDateTime.formatWaktu(): String = "${toLocalDate().formatTanggal()}, ${format(formatJam)}"
