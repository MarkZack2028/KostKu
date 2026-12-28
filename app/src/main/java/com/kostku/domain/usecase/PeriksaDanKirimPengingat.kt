package com.kostku.domain.usecase

import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.denganSisa
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.util.PenyediaTanggal
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Memeriksa tagihan yang jatuh tempo dalam [hariSebelum] hari atau sudah menunggak (BR-09, FR-18).
 * Mengembalikan [HasilPengingat] tanpa berinteraksi dengan Android (murni Kotlin).
 * Mencakup semua penghuni termasuk yang sudah check-out (keputusan Q-09).
 */
class PeriksaDanKirimPengingat @Inject constructor(
    private val tagihanRepository: TagihanRepository,
    private val pembayaranRepository: PembayaranRepository,
    private val penghuniRepository: PenghuniRepository,
    private val kamarRepository: KamarRepository,
    private val settingsRepository: SettingsRepository,
    private val hitungStatusTagihan: HitungStatusTagihan,
    private val penyediaTanggal: PenyediaTanggal,
) {
    suspend operator fun invoke(): HasilPengingat {
        if (!settingsRepository.pengaturan.first().pengingatAktif) return HasilPengingat.TidakAda

        val items = daftarPengingat()
        return if (items.isEmpty()) {
            HasilPengingat.TidakAda
        } else {
            HasilPengingat.Ada(
                jumlahTagihan = items.size,
                ringkasanItem = items,
            )
        }
    }

    /**
     * Tagihan yang menunggak atau akan jatuh tempo, tanpa melihat `pengingatAktif`. Saklar itu hanya
     * mengatur notifikasi harian; layar Notifikasi tetap menampilkan daftar yang sama dengan badge
     * lonceng di Beranda (D-12).
     */
    suspend fun daftarPengingat(): List<ItemPengingat> {
        val hariSebelum = settingsRepository.pengaturan.first().hariSebelum
        val tagihanList = tagihanRepository.observeSemuaTagihan().first()
        val totalDibayarList = pembayaranRepository.observeTotalDibayarPerTagihan().first()
        val penghuniList = penghuniRepository.observeSemuaPenghuni().first()
        val kamarList = kamarRepository.observeKamar(termasukArsip = true).first()

        val hariIni = penyediaTanggal.hariIni()
        val penghuniPerId = penghuniList.associateBy { it.id }
        val nomorKamarPerId = kamarList.associate { it.id to it.nomorKamar }

        return tagihanList.denganSisa(totalDibayarList).mapNotNull { item ->
            if (!item.belumLunas) return@mapNotNull null
            val pemilik = penghuniPerId[item.tagihan.penghuniId] ?: return@mapNotNull null
            val status = hitungStatusTagihan(item, hariIni)
            val akanJatuhTempo = hitungStatusTagihan.akanJatuhTempo(item, hariIni, hariSebelum)

            if (status == StatusTagihan.MENUNGGAK || akanJatuhTempo) {
                ItemPengingat(
                    namaPenghuni = pemilik.nama,
                    nomorKamar = nomorKamarPerId[pemilik.kamarId],
                    periode = item.tagihan.periode,
                    status = status,
                    sisa = item.sisa,
                )
            } else {
                null
            }
        }
    }
}
