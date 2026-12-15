package com.kostku.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")
private val formatTanggalPanjang: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", localeIndonesia)

/** 800000 menjadi "Rp800.000". Dipakai semua layar yang menampilkan uang. */
fun Long.formatRupiah(): String {
    val angka = String.format(Locale.US, "%,d", kotlin.math.abs(this)).replace(',', '.')
    return if (this < 0) "-Rp$angka" else "Rp$angka"
}

/** 2027-01-15 menjadi "15 Januari 2027". */
fun LocalDate.formatTanggal(): String = format(formatTanggalPanjang)
