package com.kostku.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class StatusDenahTest {

    @Test
    fun `kamar kosong selalu KOSONG apa pun status tagihannya`() {
        (StatusTagihan.entries + null).forEach { tagihan ->
            assertEquals(StatusDenah.KOSONG, StatusDenah.dari(StatusKamar.KOSONG, tagihan))
        }
    }

    @Test
    fun `kamar terisi mengikuti status tagihan terburuk`() {
        assertEquals(StatusDenah.LUNAS, StatusDenah.dari(StatusKamar.TERISI, StatusTagihan.LUNAS))
        assertEquals(StatusDenah.BELUM, StatusDenah.dari(StatusKamar.TERISI, StatusTagihan.BELUM))
        assertEquals(StatusDenah.MENUNGGAK, StatusDenah.dari(StatusKamar.TERISI, StatusTagihan.MENUNGGAK))
    }

    @Test
    fun `penghuni tanpa tagihan dianggap LUNAS`() {
        assertEquals(StatusDenah.LUNAS, StatusDenah.dari(StatusKamar.TERISI, null))
    }

    @Test
    fun `jumlah per status memuat status yang nol`() {
        val jumlah = listOf(StatusDenah.KOSONG, StatusDenah.MENUNGGAK, StatusDenah.KOSONG).jumlahPerStatus()

        assertEquals(StatusDenah.entries, jumlah.keys.toList())
        assertEquals(listOf(2, 0, 0, 1), jumlah.values.toList())
    }
}
