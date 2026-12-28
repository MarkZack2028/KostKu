package com.kostku.data.fake

import com.kostku.worker.JadwalPengingat
import java.time.LocalTime

/** Implementasi [JadwalPengingat] di memori untuk unit test: hanya mencatat jadwal terakhir. */
class FakeJadwalPengingat : JadwalPengingat {
    /** Jam pengingat yang sedang terjadwal, atau null jika dibatalkan. */
    var jamTerjadwal: LocalTime? = null
        private set
    var jumlahPenjadwalan: Int = 0
        private set
    var jumlahDijalankan: Int = 0
        private set

    override fun jadwalkanPengingatHarian(jamNotifikasi: LocalTime) {
        jamTerjadwal = jamNotifikasi
        jumlahPenjadwalan++
    }

    override fun batalkanPengingatHarian() {
        jamTerjadwal = null
    }

    override fun jalankanSekarang() {
        jumlahDijalankan++
    }
}
