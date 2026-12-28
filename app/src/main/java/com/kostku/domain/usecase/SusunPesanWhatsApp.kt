package com.kostku.domain.usecase

import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.StatusTagihan
import javax.inject.Inject

/** Nilai yang mengisi placeholder template pesan, sudah berupa teks siap tampil. */
data class DataPesanWhatsApp(
    val nama: String,
    val kamar: String,
    val periode: String,
    val sisa: String,
    val jatuhTempo: String,
    val namaKos: String,
)

/**
 * Menyusun teks pesan WhatsApp dari template di [Pengaturan] (FR-37). Tagihan MENUNGGAK memakai
 * template menunggak, selain itu template sebelum jatuh tempo. Murni Kotlin, bisa dites tanpa Android.
 */
class SusunPesanWhatsApp @Inject constructor() {

    operator fun invoke(status: StatusTagihan, pengaturan: Pengaturan, data: DataPesanWhatsApp): String {
        val template = when (status) {
            StatusTagihan.MENUNGGAK -> pengaturan.templatePesanMenunggak
            else -> pengaturan.templatePesanSebelumJatuhTempo
        }
        return isiPlaceholder(template, data)
    }

    /** Mengganti setiap placeholder. Placeholder yang tidak dikenal dibiarkan apa adanya. */
    fun isiPlaceholder(template: String, data: DataPesanWhatsApp): String = template
        .replace("{nama}", data.nama)
        .replace("{kamar}", data.kamar)
        .replace("{periode}", data.periode)
        .replace("{sisa}", data.sisa)
        .replace("{jatuhTempo}", data.jatuhTempo)
        .replace("{namaKos}", data.namaKos)
}
