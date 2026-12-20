package com.kostku.util

import java.net.URLEncoder

/**
 * Menyusun tautan WhatsApp `wa.me` dengan pesan terisi (FR-38). Murni Kotlin, bisa dites tanpa Android.
 * Tautan ini hanya membuka WhatsApp; pemilik tetap menekan kirim sendiri (BR-17).
 */
object TautanWhatsApp {
    private const val BASIS = "https://wa.me/"

    /** [nomor62] harus sudah berformat 62, misalnya "6281200000103". */
    fun buat(nomor62: String, pesan: String): String {
        val pesanTerenkode = URLEncoder.encode(pesan, "UTF-8").replace("+", "%20")
        return "$BASIS$nomor62?text=$pesanTerenkode"
    }
}
