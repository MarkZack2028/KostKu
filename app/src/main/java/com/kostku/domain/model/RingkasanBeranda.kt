package com.kostku.domain.model

import java.time.LocalDate

/**
 * Ringkasan untuk layar Beranda. Semua nilai dihitung dari data, tidak disimpan (BR-01, BR-07, BR-11).
 * [jumlahPerluPerhatian] juga menjadi angka badge lonceng (keputusan D-12).
 */
data class RingkasanBeranda(
    /** Total pembayaran yang tanggal transaksinya jatuh di bulan berjalan (BR-11). */
    val pemasukanBulanIni: Long,
    /** Jumlah sisa semua tagihan berstatus MENUNGGAK. */
    val totalTunggakan: Long,
    val totalKamar: Int,
    val kamarTerisi: Int,
    val kamarKosong: Int,
    val penghuniAktif: Int,
    /** Banyaknya tagihan menunggak ditambah yang akan jatuh tempo, sebelum dibatasi tampilan. */
    val jumlahPerluPerhatian: Int,
    /** Menunggak lebih dulu, lalu yang jatuh temponya paling dekat. Dibatasi [HitungRingkasanBeranda.BATAS_PERLU_PERHATIAN]. */
    val perluPerhatian: List<TagihanPerhatian>,
    /** Pembayaran terbaru lebih dulu, dibatasi [HitungRingkasanBeranda.BATAS_AKTIVITAS]. */
    val aktivitasTerbaru: List<AktivitasPembayaran>,
)

/** Satu tagihan di bagian "Perlu Perhatian". [akanJatuhTempo] hanya penanda tampilan (keputusan D-01). */
data class TagihanPerhatian(
    val tagihanId: Long,
    val penghuniId: Long,
    val namaPenghuni: String,
    val nomorKamar: String?,
    val tanggalJatuhTempo: LocalDate,
    val sisa: Long,
    val status: StatusTagihan,
    val akanJatuhTempo: Boolean,
)

/**
 * Satu baris "Aktivitas Pembayaran Terbaru". Nama dan kamar diambil dari alokasi pertama pembayaran
 * (satu pembayaran bisa dibagi ke beberapa tagihan, keputusan Q-02), null jika alokasi tidak ditemukan.
 */
data class AktivitasPembayaran(
    val pembayaranId: Long,
    val namaPenghuni: String?,
    val nomorKamar: String?,
    val tanggalBayar: LocalDate,
    val metode: MetodePembayaran,
    val nominal: Long,
)
