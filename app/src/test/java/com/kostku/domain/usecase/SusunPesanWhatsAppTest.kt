package com.kostku.domain.usecase

import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.StatusTagihan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SusunPesanWhatsAppTest {

    private val susun = SusunPesanWhatsApp()
    private val data = DataPesanWhatsApp(
        nama = "Dimas",
        kamar = "kamar 07",
        periode = "Februari 2027",
        sisa = "Rp400.000",
        jatuhTempo = "15 Februari 2027",
        namaKos = "Kos Melati",
    )

    @Test
    fun `semua placeholder diganti`() {
        val hasil = susun.isiPlaceholder("{namaKos}: {nama}, {kamar}, {periode}, {sisa}, {jatuhTempo}", data)
        assertEquals("Kos Melati: Dimas, kamar 07, Februari 2027, Rp400.000, 15 Februari 2027", hasil)
    }

    @Test
    fun `placeholder yang tidak dikenal dibiarkan`() {
        assertEquals("Halo {xyz}", susun.isiPlaceholder("Halo {xyz}", data))
    }

    @Test
    fun `status BELUM memakai template sebelum jatuh tempo`() {
        val pengaturan = Pengaturan(templatePesanSebelumJatuhTempo = "SEBELUM {nama}", templatePesanMenunggak = "TELAT {nama}")
        assertEquals("SEBELUM Dimas", susun(StatusTagihan.BELUM, pengaturan, data))
    }

    @Test
    fun `status MENUNGGAK memakai template menunggak`() {
        val pengaturan = Pengaturan(templatePesanSebelumJatuhTempo = "SEBELUM {nama}", templatePesanMenunggak = "TELAT {nama}")
        assertEquals("TELAT Dimas", susun(StatusTagihan.MENUNGGAK, pengaturan, data))
    }

    @Test
    fun `template default tidak menyisakan placeholder`() {
        listOf(StatusTagihan.BELUM, StatusTagihan.MENUNGGAK).forEach { status ->
            val hasil = susun(status, Pengaturan(), data)
            assertFalse(Pengaturan.PLACEHOLDER.any { hasil.contains(it) })
            assertTrue(hasil.contains("Rp400.000"))
        }
    }
}
