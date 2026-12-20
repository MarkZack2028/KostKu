package com.kostku.ui.navigation

/**
 * Semua rute navigasi KostKu. File bersama: ubah seminimal mungkin dan kabari anggota lain.
 * Rute berargumen menyediakan fungsi `buatRute(...)` agar pemanggil tidak menyusun string sendiri.
 */
sealed class Screen(val route: String) {
    // Tab utama (bottom navigation)
    data object Beranda : Screen("beranda")
    data object Kamar : Screen("kamar")
    data object Tagihan : Screen("tagihan")

    /** Rekap pemasukan. Judul layar boleh "Laporan" sesuai desain (keputusan D-11). */
    data object Rekap : Screen("rekap")
    data object Pengaturan : Screen("pengaturan")

    // Layar turunan
    data object DetailKamar : Screen("kamar/detail/{kamarId}") {
        const val ARG_KAMAR_ID = "kamarId"
        fun buatRute(kamarId: Long) = "kamar/detail/$kamarId"
    }

    /** Tambah kamar jika kamarId = [KAMAR_BARU], ubah kamar jika berisi id. */
    data object FormKamar : Screen("kamar/form?kamarId={kamarId}") {
        const val ARG_KAMAR_ID = "kamarId"
        const val KAMAR_BARU = -1L
        fun buatRute(kamarId: Long = KAMAR_BARU) = "kamar/form?kamarId=$kamarId"
    }

    data object CheckIn : Screen("penghuni/checkin/{kamarId}") {
        const val ARG_KAMAR_ID = "kamarId"
        fun buatRute(kamarId: Long) = "penghuni/checkin/$kamarId"
    }

    /** Check-out penghuni aktif (F-02, layar 7). */
    data object CheckOut : Screen("penghuni/checkout/{penghuniId}") {
        const val ARG_PENGHUNI_ID = "penghuniId"
        fun buatRute(penghuniId: Long) = "penghuni/checkout/$penghuniId"
    }

    data object DetailPenghuni : Screen("penghuni/detail/{penghuniId}") {
        const val ARG_PENGHUNI_ID = "penghuniId"
        fun buatRute(penghuniId: Long) = "penghuni/detail/$penghuniId"
    }

    data object CatatPembayaran : Screen("pembayaran/catat/{penghuniId}") {
        const val ARG_PENGHUNI_ID = "penghuniId"
        fun buatRute(penghuniId: Long) = "pembayaran/catat/$penghuniId"
    }

    data object DetailPembayaran : Screen("pembayaran/detail/{pembayaranId}") {
        const val ARG_PEMBAYARAN_ID = "pembayaranId"
        fun buatRute(pembayaranId: Long) = "pembayaran/detail/$pembayaranId"
    }

    /** Pratinjau pesan WhatsApp untuk satu tagihan (F-12, layar 14). */
    data object PratinjauWhatsApp : Screen("tagihan/whatsapp/{tagihanId}") {
        const val ARG_TAGIHAN_ID = "tagihanId"
        fun buatRute(tagihanId: Long) = "tagihan/whatsapp/$tagihanId"
    }

    data object Backup : Screen("pengaturan/backup")
}
