package com.kostku.util

/**
 * Memeriksa dan merapikan nomor HP Indonesia. Murni Kotlin sehingga bisa dites tanpa Android.
 * Dipakai check-in (F-02) untuk validasi, dan pengingat WhatsApp (F-12) untuk format 62.
 *
 * Nomor dianggap valid jika, setelah spasi, tanda hubung, titik, dan kurung dibuang, berbentuk
 * `08…`, `628…`, `+628…`, atau `8…` dengan 9 sampai 12 digit setelah kode negara.
 */
object PhoneNumberFormatter {
    private const val KODE_NEGARA = "62"
    private val PANJANG_NOMOR_PELANGGAN = 9..12
    private val pemisahDiizinkan = setOf(' ', '-', '.', '(', ')')

    /** "0812-0000-0103" menjadi "6281200000103". Mengembalikan null jika nomor tidak valid. */
    fun keFormat62(input: String): String? = nomorPelanggan(input)?.let { KODE_NEGARA + it }

    /** "+62 812 0000 0103" menjadi "081200000103", bentuk yang disimpan di database. Null jika tidak valid. */
    fun keFormatLokal(input: String): String? = nomorPelanggan(input)?.let { "0$it" }

    fun isValid(input: String): Boolean = nomorPelanggan(input) != null

    /** Bagian nomor setelah kode negara, misalnya "81200000103". */
    private fun nomorPelanggan(input: String): String? {
        val bersih = input.trim().filterNot { it in pemisahDiizinkan }
        val tanpaAwalan = when {
            bersih.startsWith("+$KODE_NEGARA") -> bersih.removePrefix("+$KODE_NEGARA")
            bersih.startsWith(KODE_NEGARA) -> bersih.removePrefix(KODE_NEGARA)
            bersih.startsWith("0") -> bersih.removePrefix("0")
            else -> bersih
        }
        return tanpaAwalan.takeIf { nomor ->
            nomor.all(Char::isDigit) && nomor.startsWith("8") && nomor.length in PANJANG_NOMOR_PELANGGAN
        }
    }
}
