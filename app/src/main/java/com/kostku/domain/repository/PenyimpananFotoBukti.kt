package com.kostku.domain.repository

/**
 * F-06: kontrak penyimpanan berkas foto bukti pembayaran (FR-13, FR-14, BR-10).
 * Murni Kotlin (tanpa Android) agar ViewModel dan use case bisa dites dengan fake.
 *
 * Implementasi:
 * - `PenyimpananFotoBuktiAndroid` (data/local): berkas sungguhan di filesDir/bukti_pembayaran/.
 * - `FakePenyimpananFotoBukti` (data/fake): daftar path di memori untuk unit test.
 */
interface PenyimpananFotoBukti {
    /** Menyiapkan path berkas baru yang unik untuk diisi kamera. Berkasnya belum berisi foto. */
    fun buatPathBaru(): String

    /** True jika berkas foto di [path] masih ada (UC-11 E1: berkas bisa hilang dari penyimpanan). */
    fun fileAda(path: String): Boolean

    /** Menghapus berkas di [path], misalnya foto yang dibatalkan sebelum pembayaran disimpan. */
    fun hapus(path: String)
}