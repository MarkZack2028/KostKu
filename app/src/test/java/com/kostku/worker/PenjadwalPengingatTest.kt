package com.kostku.worker

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

class PenjadwalPengingatTest {

    @Test
    fun `hitungInitialDelay sebelum jam target di hari yang sama`() {
        val jamTarget = LocalTime.of(8, 0)
        val sekarang = LocalDateTime.of(2027, 2, 12, 6, 0, 0)
        val delay = PenjadwalPengingat.hitungInitialDelay(jamTarget, sekarang)
        assertEquals(Duration.ofHours(2), delay)
    }

    @Test
    fun `hitungInitialDelay sesudah jam target geser ke hari berikutnya`() {
        val jamTarget = LocalTime.of(8, 0)
        val sekarang = LocalDateTime.of(2027, 2, 12, 9, 0, 0)
        val delay = PenjadwalPengingat.hitungInitialDelay(jamTarget, sekarang)
        assertEquals(Duration.ofHours(23), delay)
    }
}
