package com.kostku.domain.usecase

import com.kostku.data.fake.FakePenyediaTanggal
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.domain.model.Tagihan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CatatWaktuDiingatkanTest {

    private val tagihanRepo = FakeTagihanRepository(
        listOf(
            Tagihan(id = 1, penghuniId = 1, periode = YearMonth.of(2027, 2), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 15)),
        ),
    )
    private val penyediaTanggal = FakePenyediaTanggal(LocalDate.of(2027, 2, 12))
    private val catat = CatatWaktuDiingatkan(tagihanRepo, penyediaTanggal)

    @Test
    fun `terakhirDiingatkan terisi dengan waktu sekarang`() = runTest {
        assertNull(tagihanRepo.observeTagihanById(1).first()?.terakhirDiingatkan)
        assertTrue(catat(1))
        assertEquals(penyediaTanggal.sekarang(), tagihanRepo.observeTagihanById(1).first()?.terakhirDiingatkan)
    }

    @Test
    fun `tagihan tidak ada mengembalikan false`() = runTest {
        assertFalse(catat(99))
    }
}
