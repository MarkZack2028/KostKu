package com.kostku.domain.model

/** Chip filter di daftar kamar: Semua, Terisi, Kosong. */
enum class FilterKamar {
    SEMUA,
    TERISI,
    KOSONG,
    ;

    fun cocok(item: KamarDenganPenghuni): Boolean = when (this) {
        SEMUA -> true
        TERISI -> item.status == StatusKamar.TERISI
        KOSONG -> item.status == StatusKamar.KOSONG
    }
}

private val awalanKamar = Regex("^kamar\\s*", RegexOption.IGNORE_CASE)

/**
 * Menyaring daftar kamar menurut [filter] dan [kueri], lalu mengurutkannya menurut nomor kamar.
 * [kueri] dicocokkan dengan nomor kamar atau nama penghuni aktif, tanpa membedakan huruf besar.
 * Awalan "Kamar" di kueri diabaikan, sehingga "Kamar 05" dan "05" memberi hasil yang sama.
 */
fun saringKamar(
    daftar: List<KamarDenganPenghuni>,
    filter: FilterKamar,
    kueri: String,
): List<KamarDenganPenghuni> {
    val kataKunci = kueri.trim().replace(awalanKamar, "")
    return daftar
        .filter { filter.cocok(it) }
        .filter { item ->
            kataKunci.isEmpty() ||
                item.kamar.nomorKamar.contains(kataKunci, ignoreCase = true) ||
                item.penghuniAktif?.nama?.contains(kataKunci, ignoreCase = true) == true
        }
        .sortedWith { a, b -> bandingkanNomorKamar(a.kamar.nomorKamar, b.kamar.nomorKamar) }
}

/**
 * Urutan natural nomor kamar: angka di depan dibandingkan sebagai bilangan, sehingga "2"
 * berada sebelum "10". Jika angkanya sama atau tidak ada, nomor dibandingkan sebagai teks.
 */
fun bandingkanNomorKamar(a: String, b: String): Int {
    val angkaA = a.takeWhile(Char::isDigit).toLongOrNull()
    val angkaB = b.takeWhile(Char::isDigit).toLongOrNull()
    return if (angkaA != null && angkaB != null && angkaA != angkaB) {
        angkaA.compareTo(angkaB)
    } else {
        a.compareTo(b, ignoreCase = true)
    }
}
