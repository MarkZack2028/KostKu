package com.kostku.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TautanWhatsAppTest {

    @Test
    fun `tautan memakai nomor 62 dan pesan terenkode`() {
        assertEquals("https://wa.me/6281200000103?text=Halo%20Dimas", TautanWhatsApp.buat("6281200000103", "Halo Dimas"))
    }

    @Test
    fun `karakter khusus dan baris baru diencode`() {
        val tautan = TautanWhatsApp.buat("6281200000103", "Rp400.000 & lunas?\nTerima kasih")
        assertEquals("https://wa.me/6281200000103?text=Rp400.000%20%26%20lunas%3F%0ATerima%20kasih", tautan)
        assertFalse(tautan.contains(" "))
    }
}
