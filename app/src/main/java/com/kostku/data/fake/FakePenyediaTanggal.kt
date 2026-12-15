package com.kostku.data.fake

import com.kostku.util.PenyediaTanggal
import java.time.LocalDate

/** Implementasi [PenyediaTanggal] untuk unit test dan preview: tanggal bisa diatur lewat [tanggal]. */
class FakePenyediaTanggal(var tanggal: LocalDate) : PenyediaTanggal {
    override fun hariIni(): LocalDate = tanggal
}
