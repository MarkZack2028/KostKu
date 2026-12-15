package com.kostku.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberFormatterTest {

    @Test
    fun `berbagai bentuk penulisan dirapikan ke format lokal dan 62`() {
        listOf("081200000103", "0812-0000-0103", "+62 812 0000 0103", "6281200000103", "81200000103").forEach { input ->
            assertEquals(input, "081200000103", PhoneNumberFormatter.keFormatLokal(input))
            assertEquals(input, "6281200000103", PhoneNumberFormatter.keFormat62(input))
        }
    }

    @Test
    fun `nomor tidak valid ditolak`() {
        listOf("", "   ", "0812", "021555123", "08120000abc", "0812000001031234", "+1 555 1234567").forEach { input ->
            assertFalse(input, PhoneNumberFormatter.isValid(input))
            assertNull(input, PhoneNumberFormatter.keFormat62(input))
        }
    }

    @Test
    fun `batas panjang 9 sampai 12 digit setelah kode negara`() {
        assertTrue(PhoneNumberFormatter.isValid("0812345678"))
        assertTrue(PhoneNumberFormatter.isValid("0812345678901"))
        assertFalse(PhoneNumberFormatter.isValid("081234567"))
        assertFalse(PhoneNumberFormatter.isValid("08123456789012"))
    }
}
