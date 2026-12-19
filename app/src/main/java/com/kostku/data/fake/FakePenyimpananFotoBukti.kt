package com.kostku.data.fake

import com.kostku.domain.repository.PenyimpananFotoBukti
import java.io.InputStream

/**
 * Implementasi [PenyimpananFotoBukti] di memori untuk unit test dan preview.
 * Berkas dianggap "ada" jika path-nya tercatat di [berkasAda].
 */
class FakePenyimpananFotoBukti(
    berkasAwal: Set<String> = emptySet(),
) : PenyimpananFotoBukti {
    private val berkasAda = berkasAwal.toMutableSet()
    private var nomorBerikutnya = 1

    /** Path yang sudah dihapus, untuk diperiksa di test. */
    val berkasDihapus = mutableListOf<String>()

    override fun buatPathBaru(): String {
        val path = "/fake/bukti_pembayaran/bukti_${nomorBerikutnya++}.jpg"
        berkasAda += path
        return path
    }

    override suspend fun salinDariStream(masukan: InputStream): String? {
        val isi = masukan.use { it.readBytes() }
        return if (isi.isEmpty()) null else buatPathBaru()
    }

    override fun fileAda(path: String): Boolean = path in berkasAda

    override fun hapus(path: String) {
        berkasAda -= path
        berkasDihapus += path
    }
}