package com.kostku.data.local

import android.content.Context
import com.kostku.domain.repository.PenyimpananFotoBukti
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementasi [PenyimpananFotoBukti] dengan berkas di penyimpanan internal aplikasi.
 * Foldernya `filesDir/bukti_pembayaran/`, sama dengan yang didaftarkan di `res/xml/file_paths.xml`,
 * jadi foto tetap ada saat offline dan tidak terhapus ketika cache dibersihkan.
 */
@Singleton
class PenyimpananFotoBuktiAndroid @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PenyimpananFotoBukti {

    private val folder: File
        get() = File(context.filesDir, NAMA_FOLDER).apply { mkdirs() }

    override fun buatPathBaru(): String =
        File(folder, "bukti_${System.currentTimeMillis()}.jpg").absolutePath

    override suspend fun salinDariStream(masukan: InputStream): String? = withContext(Dispatchers.IO) {
        val path = buatPathBaru()
        val berkasTujuan = File(path)
        try {
            masukan.use { input ->
                berkasTujuan.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (fileAda(path)) {
                path
            } else {
                hapus(path)
                null
            }
        } catch (_: IOException) {
            hapus(path)
            null
        }
    }

    override fun fileAda(path: String): Boolean {
        val berkas = File(path)
        return berkas.exists() && berkas.length() > 0
    }

    override fun hapus(path: String) {
        File(path).takeIf { it.exists() }?.delete()
    }

    private companion object {
        /** Harus sama dengan `path` di `res/xml/file_paths.xml`. */
        const val NAMA_FOLDER = "bukti_pembayaran"
    }
}