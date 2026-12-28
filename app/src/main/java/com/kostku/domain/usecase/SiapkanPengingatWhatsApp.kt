package com.kostku.domain.usecase

import com.kostku.domain.model.PratinjauWhatsApp
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.util.PenyediaTanggal
import com.kostku.util.PhoneNumberFormatter
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Menyiapkan pengingat WhatsApp untuk satu tagihan (UC-17, SC-15).
 *
 * - Tagihan lunas tidak diingatkan (BR-16).
 * - Penghuni yang sudah check-out tetap bisa diingatkan selama masih menunggak (BR-16).
 * - Nomor HP tidak valid menghasilkan [PratinjauWhatsApp.NomorTidakValid], bukan tombol tersembunyi (Q-11).
 */
class SiapkanPengingatWhatsApp @Inject constructor(
    private val tagihanRepository: TagihanRepository,
    private val pembayaranRepository: PembayaranRepository,
    private val penghuniRepository: PenghuniRepository,
    private val kamarRepository: KamarRepository,
    private val settingsRepository: SettingsRepository,
    private val hitungStatusTagihan: HitungStatusTagihan,
    private val susunPesanWhatsApp: SusunPesanWhatsApp,
    private val penyediaTanggal: PenyediaTanggal,
) {
    suspend operator fun invoke(tagihanId: Long): PratinjauWhatsApp {
        val tagihan = tagihanRepository.observeTagihanById(tagihanId).first()
            ?: return PratinjauWhatsApp.TidakDitemukan
        val penghuni = penghuniRepository.observePenghuniById(tagihan.penghuniId).first()
            ?: return PratinjauWhatsApp.TidakDitemukan

        val totalDibayar = pembayaranRepository.observeTotalDibayarPerTagihan().first()
            .firstOrNull { it.tagihanId == tagihan.id }?.total ?: 0L
        val item = TagihanDenganSisa(tagihan, totalDibayar)
        if (!item.belumLunas) return PratinjauWhatsApp.SudahLunas

        val status: StatusTagihan = hitungStatusTagihan(item, penyediaTanggal.hariIni())
        val pengaturan = settingsRepository.pengaturan.first()
        val nomorKamar = kamarRepository.observeKamar(termasukArsip = true).first()
            .firstOrNull { it.id == penghuni.kamarId }?.nomorKamar

        val pesan = susunPesanWhatsApp(
            status = status,
            pengaturan = pengaturan,
            data = DataPesanWhatsApp(
                nama = penghuni.nama,
                kamar = nomorKamar?.let { "kamar $it" } ?: "-",
                periode = tagihan.periode.formatPeriode(),
                sisa = item.sisa.formatRupiah(),
                jatuhTempo = tagihan.tanggalJatuhTempo.formatTanggal(),
                namaKos = pengaturan.namaKos,
            ),
        )

        val nomorTujuan = PhoneNumberFormatter.keFormat62(penghuni.noHp)
        return if (nomorTujuan == null) {
            PratinjauWhatsApp.NomorTidakValid(
                tagihanId = tagihan.id,
                penghuniId = penghuni.id,
                namaPenghuni = penghuni.nama,
                nomorTersimpan = penghuni.noHp,
                pesan = pesan,
                status = status,
                terakhirDiingatkan = tagihan.terakhirDiingatkan,
            )
        } else {
            PratinjauWhatsApp.Siap(
                tagihanId = tagihan.id,
                namaPenghuni = penghuni.nama,
                nomorTampil = PhoneNumberFormatter.keFormatLokal(penghuni.noHp) ?: penghuni.noHp,
                nomorTujuan = nomorTujuan,
                pesan = pesan,
                status = status,
                terakhirDiingatkan = tagihan.terakhirDiingatkan,
            )
        }
    }
}
