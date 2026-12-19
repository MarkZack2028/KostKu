package com.kostku.domain.usecase

import com.kostku.domain.model.AktivitasPembayaran
import com.kostku.domain.model.AlokasiPembayaran
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.RingkasanBeranda
import com.kostku.domain.model.StatusKamar
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TagihanPerhatian
import com.kostku.domain.model.TotalDibayar
import com.kostku.domain.model.denganPenghuniAktif
import com.kostku.domain.model.denganSisa
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/** Data mentah yang dibutuhkan [HitungRingkasanBeranda]. Semua daftar boleh kosong. */
data class MasukanBeranda(
    /** Semua kamar termasuk yang diarsipkan, agar nomor kamar penghuni lama tetap ditemukan. */
    val kamar: List<Kamar>,
    /** Semua penghuni, aktif maupun sudah check-out (tagihan mereka tetap dihitung, BR-04). */
    val penghuni: List<Penghuni>,
    val tagihan: List<Tagihan>,
    val totalDibayar: List<TotalDibayar>,
    /** Pembayaran yang dipertimbangkan; pemasukan bulan ini disaring dari daftar ini berdasarkan tanggal bayar. */
    val pembayaran: List<Pembayaran>,
    /** Alokasi per id pembayaran, hanya untuk pembayaran yang akan ditampilkan sebagai aktivitas. */
    val alokasiPerPembayaran: Map<Long, List<AlokasiPembayaran>>,
    val hariSebelum: Int,
)

/**
 * Menghitung ringkasan Beranda (frame Figma 62:5): pemasukan bulan ini (BR-11), total tunggakan (BR-07),
 * jumlah kamar dan penghuni (BR-01), tagihan yang perlu perhatian (D-01, D-12), dan pembayaran terbaru.
 * Fungsi murni tanpa Android, jadi bisa dites langsung.
 */
class HitungRingkasanBeranda @Inject constructor(
    private val hitungStatusTagihan: HitungStatusTagihan,
) {

    operator fun invoke(masukan: MasukanBeranda, hariIni: LocalDate): RingkasanBeranda {
        val kamarAktif = masukan.kamar.filterNot { it.isArsip }
        val penghuniAktif = masukan.penghuni.filter { it.isAktif }
        val kamarTerisi = kamarAktif.denganPenghuniAktif(penghuniAktif).count { it.status == StatusKamar.TERISI }

        val penghuniPerId = masukan.penghuni.associateBy { it.id }
        val nomorKamarPerId = masukan.kamar.associate { it.id to it.nomorKamar }

        val perhatian = masukan.tagihan.denganSisa(masukan.totalDibayar).mapNotNull { item ->
            val pemilik = penghuniPerId[item.tagihan.penghuniId] ?: return@mapNotNull null
            val status = hitungStatusTagihan(item, hariIni)
            TagihanPerhatian(
                tagihanId = item.tagihan.id,
                penghuniId = pemilik.id,
                namaPenghuni = pemilik.nama,
                nomorKamar = nomorKamarPerId[pemilik.kamarId],
                tanggalJatuhTempo = item.tagihan.tanggalJatuhTempo,
                sisa = item.sisa,
                status = status,
                akanJatuhTempo = hitungStatusTagihan.akanJatuhTempo(item, hariIni, masukan.hariSebelum),
            )
        }

        val perluPerhatian = perhatian
            .filter { it.status == StatusTagihan.MENUNGGAK || it.akanJatuhTempo }
            .sortedWith(
                compareByDescending<TagihanPerhatian> { it.status.tingkatKeparahan() }
                    .thenBy { it.tanggalJatuhTempo }
                    .thenBy { it.namaPenghuni },
            )

        val bulanIni = YearMonth.from(hariIni)
        val pemasukanBulanIni = masukan.pembayaran
            .filter { YearMonth.from(it.tanggalBayar) == bulanIni }
            .sumOf { it.nominal }

        return RingkasanBeranda(
            pemasukanBulanIni = pemasukanBulanIni,
            totalTunggakan = perhatian.filter { it.status == StatusTagihan.MENUNGGAK }.sumOf { it.sisa },
            totalKamar = kamarAktif.size,
            kamarTerisi = kamarTerisi,
            kamarKosong = kamarAktif.size - kamarTerisi,
            penghuniAktif = penghuniAktif.size,
            jumlahPerluPerhatian = perluPerhatian.size,
            perluPerhatian = perluPerhatian.take(BATAS_PERLU_PERHATIAN),
            aktivitasTerbaru = aktivitasTerbaru(masukan, penghuniPerId, nomorKamarPerId),
        )
    }

    /** Pembayaran yang ditampilkan sebagai aktivitas: terbaru lebih dulu, dibatasi [BATAS_AKTIVITAS]. */
    fun pembayaranTerbaru(daftar: List<Pembayaran>): List<Pembayaran> = daftar
        .sortedWith(compareByDescending<Pembayaran> { it.tanggalBayar }.thenByDescending { it.id })
        .take(BATAS_AKTIVITAS)

    private fun aktivitasTerbaru(
        masukan: MasukanBeranda,
        penghuniPerId: Map<Long, Penghuni>,
        nomorKamarPerId: Map<Long, String>,
    ): List<AktivitasPembayaran> {
        val penghuniPerTagihan = masukan.tagihan.associate { it.id to penghuniPerId[it.penghuniId] }
        return pembayaranTerbaru(masukan.pembayaran)
            .map { pembayaran ->
                val tagihanId = masukan.alokasiPerPembayaran[pembayaran.id]?.firstOrNull()?.tagihanId
                val pemilik = tagihanId?.let { penghuniPerTagihan[it] }
                AktivitasPembayaran(
                    pembayaranId = pembayaran.id,
                    namaPenghuni = pemilik?.nama,
                    nomorKamar = pemilik?.let { nomorKamarPerId[it.kamarId] },
                    tanggalBayar = pembayaran.tanggalBayar,
                    metode = pembayaran.metode,
                    nominal = pembayaran.nominal,
                )
            }
    }

    companion object {
        /** Frame Figma 62:5 menampilkan dua kartu; satu lebih untuk ruang, sisanya lewat "Lihat Semua". */
        const val BATAS_PERLU_PERHATIAN = 3
        const val BATAS_AKTIVITAS = 2
    }
}
