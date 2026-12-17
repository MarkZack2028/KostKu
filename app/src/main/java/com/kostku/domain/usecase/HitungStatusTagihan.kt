package com.kostku.domain.usecase

import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.TagihanDenganSisa
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Menghitung status tagihan (BR-07, FR-11, FR-29). Status tidak disimpan di database, jadi berubah
 * sendiri seiring waktu tanpa aksi pemilik (SC-05).
 *
 * - LUNAS: total pembayaran sudah mencapai nominal (sisa Rp0).
 * - MENUNGGAK: masih ada sisa dan [hariIni] sudah melewati jatuh tempo.
 * - BELUM: masih ada sisa dan jatuh tempo belum lewat. Pada hari jatuh tempo itu sendiri statusnya masih BELUM.
 *
 * Penanda "Jatuh tempo" ([akanJatuhTempo]) hanya untuk tampilan, bukan nilai [StatusTagihan] (keputusan D-01).
 * Fungsi murni tanpa Android, jadi bisa dites langsung.
 */
class HitungStatusTagihan @Inject constructor() {

    operator fun invoke(item: TagihanDenganSisa, hariIni: LocalDate): StatusTagihan = when {
        !item.belumLunas -> StatusTagihan.LUNAS
        hariIni.isAfter(item.tagihan.tanggalJatuhTempo) -> StatusTagihan.MENUNGGAK
        else -> StatusTagihan.BELUM
    }

    /**
     * True jika tagihan berstatus BELUM dan jatuh temponya paling lama [hariSebelum] hari lagi
     * (keputusan D-01, Q-10). Tagihan yang sudah menunggak atau lunas tidak termasuk.
     */
    fun akanJatuhTempo(item: TagihanDenganSisa, hariIni: LocalDate, hariSebelum: Int): Boolean {
        if (invoke(item, hariIni) != StatusTagihan.BELUM) return false
        val sisaHari = ChronoUnit.DAYS.between(hariIni, item.tagihan.tanggalJatuhTempo)
        return sisaHari <= hariSebelum
    }

    /**
     * Status paling buruk dari sekumpulan tagihan, untuk badge di daftar kamar (UC-01 A1, UC-07 langkah 2):
     * MENUNGGAK, lalu BELUM, lalu LUNAS. Null jika tidak ada tagihan.
     */
    fun statusTerburuk(daftar: List<TagihanDenganSisa>, hariIni: LocalDate): StatusTagihan? =
        daftar.map { invoke(it, hariIni) }.maxByOrNull { it.tingkatKeparahan() }
}

/** Semakin besar semakin buruk: LUNAS 0, BELUM 1, MENUNGGAK 2. Dipakai untuk status terburuk dan urutan daftar. */
fun StatusTagihan.tingkatKeparahan(): Int = when (this) {
    StatusTagihan.LUNAS -> 0
    StatusTagihan.BELUM -> 1
    StatusTagihan.MENUNGGAK -> 2
}
