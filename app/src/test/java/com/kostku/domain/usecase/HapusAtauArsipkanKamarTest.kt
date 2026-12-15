package com.kostku.domain.usecase

import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Penghuni
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** SC-10 dan BR-12: tolak, arsipkan, atau hapus permanen. */
class HapusAtauArsipkanKamarTest {

    private val kamarRepository = FakeKamarRepository()
    private val penghuniRepository = FakePenghuniRepository()
    private val hapus = HapusAtauArsipkanKamar(kamarRepository, penghuniRepository, FakeTransactionRunner())

    @Test
    fun `kamar 07 yang masih ditempati Dimas ditolak dan tidak berubah`() = runTest {
        val id07 = kamarRepository.tambah(Kamar(nomorKamar = "07", tarifBulanan = 800_000))
        penghuniRepository.tambah(penghuni(id07, "Dimas", masuk = LocalDate.of(2027, 1, 15)))

        val hasil = hapus(id07)

        assertEquals(HasilHapusKamar.DitolakAdaPenghuniAktif, hasil)
        val kamar = kamarRepository.observeKamarById(id07).first()
        assertEquals(false, kamar?.isArsip)
    }

    @Test
    fun `kamar 20 yang kosong tetapi pernah dihuni Yoga diarsipkan dan riwayat tetap ada`() = runTest {
        val id20 = kamarRepository.tambah(Kamar(nomorKamar = "20", tarifBulanan = 800_000))
        penghuniRepository.tambah(
            penghuni(id20, "Yoga", masuk = LocalDate.of(2026, 6, 1), keluar = LocalDate.of(2026, 11, 30)),
        )

        val hasil = hapus(id20)

        assertEquals(HasilHapusKamar.Diarsipkan, hasil)
        assertTrue(kamarRepository.observeKamar().first().none { it.id == id20 })
        assertEquals(true, kamarRepository.observeKamarById(id20).first()?.isArsip)
        assertEquals(1, penghuniRepository.observeRiwayatByKamar(id20).first().size)
    }

    @Test
    fun `kamar tanpa riwayat dihapus permanen`() = runTest {
        val id = kamarRepository.tambah(Kamar(nomorKamar = "21", tarifBulanan = 800_000))

        val hasil = hapus(id)

        assertEquals(HasilHapusKamar.DihapusPermanen, hasil)
        assertNull(kamarRepository.observeKamarById(id).first())
    }

    private fun penghuni(kamarId: Long, nama: String, masuk: LocalDate, keluar: LocalDate? = null) = Penghuni(
        kamarId = kamarId,
        nama = nama,
        noHp = "081200000107",
        tanggalMasuk = masuk,
        tanggalKeluar = keluar,
        tarifSewa = 800_000,
        tanggalJatuhTempo = 15,
    )
}
