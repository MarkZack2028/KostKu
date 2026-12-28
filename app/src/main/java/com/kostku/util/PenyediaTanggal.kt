package com.kostku.util

import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Sumber tanggal "hari ini". Status tagihan (BR-07) dan pembuatan tagihan berkala (F-11) bergantung
 * pada tanggal, jadi tanggal diambil lewat interface ini agar bisa diganti [FakePenyediaTanggal]
 * di unit test (misalnya untuk SC-05: 15 Februari masih BELUM, 16 Februari MENUNGGAK).
 */
interface PenyediaTanggal {
    fun hariIni(): LocalDate

    /** Tanggal dan jam saat ini, dipakai mencatat waktu terakhir diingatkan (F-12, BR-17). */
    fun sekarang(): LocalDateTime
}

/** Implementasi produksi: membaca jam sistem perangkat. */
class PenyediaTanggalSistem @Inject constructor() : PenyediaTanggal {
    override fun hariIni(): LocalDate = LocalDate.now()

    override fun sekarang(): LocalDateTime = LocalDateTime.now()
}
