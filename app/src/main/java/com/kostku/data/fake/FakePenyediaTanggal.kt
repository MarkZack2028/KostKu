package com.kostku.data.fake

import com.kostku.util.PenyediaTanggal
import java.time.LocalDate
import java.time.LocalDateTime

/** Implementasi [PenyediaTanggal] untuk unit test dan preview: tanggal bisa diatur lewat [tanggal]. */
class FakePenyediaTanggal(var tanggal: LocalDate) : PenyediaTanggal {
    override fun hariIni(): LocalDate = tanggal

    /** Tengah hari pada [tanggal], supaya tes mendapat waktu yang pasti. */
    override fun sekarang(): LocalDateTime = tanggal.atTime(12, 0)
}
