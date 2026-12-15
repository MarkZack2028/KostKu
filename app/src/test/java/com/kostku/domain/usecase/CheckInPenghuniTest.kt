package com.kostku.domain.usecase

import com.kostku.data.fake.FakeKamarRepository
import com.kostku.data.fake.FakePenghuniRepository
import com.kostku.data.fake.FakeTagihanRepository
import com.kostku.data.fake.FakeTransactionRunner
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusKamar
import com.kostku.domain.model.denganPenghuniAktif
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CheckInPenghuniTest {

    private val kamarRepository = FakeKamarRepository(
        listOf(
            Kamar(id = 3, nomorKamar = "03", tarifBulanan = 800_000),
            Kamar(id = 7, nomorKamar = "07", tarifBulanan = 800_000),
            Kamar(id = 20, nomorKamar = "20", tarifBulanan = 800_000, isArsip = true),
        ),
    )
    private val penghuniRepository = FakePenghuniRepository()
    private val tagihanRepository = FakeTagihanRepository()
    private val transactionRunner = FakeTransactionRunner()
    private val checkIn = CheckInPenghuni(
        kamarRepository,
        penghuniRepository,
        tagihanRepository,
        transactionRunner,
        HitungTagihanPertama(),
    )

    private fun inputRina(
        kamarId: Long = 3,
        nama: String = "Rina",
        noHp: String = "081200000103",
        tanggalMasuk: LocalDate? = LocalDate.of(2027, 1, 1),
        tarif: String = "800000",
        jatuhTempo: String = "5",
    ) = InputCheckIn(kamarId, nama, noHp, tanggalMasuk, tarif, jatuhTempo)

    private suspend fun statusKamar(kamarId: Long): StatusKamar =
        kamarRepository.observeKamar().first()
            .denganPenghuniAktif(penghuniRepository.observePenghuniAktif().first())
            .first { it.kamar.id == kamarId }
            .status

    @Test
    fun `SC-02 check-in Rina membuat kamar TERISI dan tagihan 2027-01 terbentuk otomatis`() = runTest {
        assertEquals(StatusKamar.KOSONG, statusKamar(3))

        val hasil = checkIn(inputRina())

        val berhasil = hasil as HasilCheckIn.Berhasil
        assertEquals(StatusKamar.TERISI, statusKamar(3))
        assertEquals(5, berhasil.penghuni.tanggalJatuhTempo)
        val tagihan = tagihanRepository.observeTagihanByPenghuni(berhasil.penghuni.id).first().single()
        assertEquals(YearMonth.of(2027, 1), tagihan.periode)
        assertEquals(800_000L, tagihan.nominal)
        assertEquals(LocalDate.of(2027, 1, 5), tagihan.tanggalJatuhTempo)
        assertEquals("penghuni dan tagihan dalam satu transaksi", 1, transactionRunner.jumlahTransaksi)
    }

    @Test
    fun `SC-03 jatuh tempo khusus 15 tersimpan untuk Dimas`() = runTest {
        val hasil = checkIn(
            inputRina(kamarId = 7, nama = "Dimas", noHp = "081200000107", tanggalMasuk = LocalDate.of(2027, 1, 15), jatuhTempo = "15"),
        )

        val berhasil = hasil as HasilCheckIn.Berhasil
        assertEquals(15, berhasil.penghuni.tanggalJatuhTempo)
        assertEquals(LocalDate.of(2027, 1, 15), berhasil.tagihanPertama.tanggalJatuhTempo)
    }

    @Test
    fun `BR-02 check-in ke kamar TERISI ditolak dan tidak ada data baru`() = runTest {
        checkIn(inputRina())

        val hasil = checkIn(inputRina(nama = "Andi", noHp = "081200000104"))

        assertEquals(HasilCheckIn.DitolakKamarTerisi, hasil)
        assertEquals(1, penghuniRepository.observePenghuniAktif().first().size)
        assertEquals(1, tagihanRepository.observeSemuaTagihan().first().size)
    }

    @Test
    fun `kamar arsip atau tidak ada tidak bisa di-check-in`() = runTest {
        assertEquals(HasilCheckIn.KamarTidakTersedia, checkIn(inputRina(kamarId = 20)))
        assertEquals(HasilCheckIn.KamarTidakTersedia, checkIn(inputRina(kamarId = 99)))
        assertTrue(penghuniRepository.observePenghuniAktif().first().isEmpty())
    }

    @Test
    fun `BR-08 jatuh tempo 0 dan 29 ditolak, 1 dan 28 diterima`() = runTest {
        assertEquals(
            HasilCheckIn.Gagal(galatJatuhTempo = GalatCheckIn.JATUH_TEMPO_DI_LUAR_RENTANG),
            checkIn(inputRina(jatuhTempo = "0")),
        )
        assertEquals(
            HasilCheckIn.Gagal(galatJatuhTempo = GalatCheckIn.JATUH_TEMPO_DI_LUAR_RENTANG),
            checkIn(inputRina(jatuhTempo = "29")),
        )
        assertTrue(checkIn(inputRina(jatuhTempo = "1")) is HasilCheckIn.Berhasil)
        assertTrue(checkIn(inputRina(kamarId = 7, jatuhTempo = "28")) is HasilCheckIn.Berhasil)
    }

    @Test
    fun `isian kosong atau tidak valid ditolak per kolom tanpa menyimpan apa pun`() = runTest {
        val hasil = checkIn(inputRina(nama = "  ", noHp = "0812", tanggalMasuk = null, tarif = "0", jatuhTempo = ""))

        assertEquals(
            HasilCheckIn.Gagal(
                galatNama = GalatCheckIn.NAMA_KOSONG,
                galatNoHp = GalatCheckIn.NO_HP_TIDAK_VALID,
                galatTanggalMasuk = GalatCheckIn.TANGGAL_MASUK_KOSONG,
                galatTarif = GalatCheckIn.TARIF_TIDAK_VALID,
                galatJatuhTempo = GalatCheckIn.JATUH_TEMPO_KOSONG,
            ),
            hasil,
        )
        assertTrue(penghuniRepository.observePenghuniAktif().first().isEmpty())
        assertTrue(tagihanRepository.observeSemuaTagihan().first().isEmpty())
    }

    @Test
    fun `nama dan nomor HP dirapikan sebelum disimpan`() = runTest {
        val hasil = checkIn(inputRina(nama = "  Rina   Amelia ", noHp = "+62 812-0000-0103"))

        val penghuni = (hasil as HasilCheckIn.Berhasil).penghuni
        assertEquals("Rina Amelia", penghuni.nama)
        assertEquals("081200000103", penghuni.noHp)
    }

    @Test
    fun `kamar yang penghuninya sudah check-out bisa di-check-in lagi`() = runTest {
        penghuniRepository.tambah(
            Penghuni(
                kamarId = 3,
                nama = "Lama",
                noHp = "081200000001",
                tanggalMasuk = LocalDate.of(2026, 1, 1),
                tanggalKeluar = LocalDate.of(2026, 12, 31),
                tarifSewa = 750_000,
                tanggalJatuhTempo = 1,
            ),
        )

        assertTrue(checkIn(inputRina()) is HasilCheckIn.Berhasil)
    }
}
