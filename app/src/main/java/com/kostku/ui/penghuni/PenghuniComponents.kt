package com.kostku.ui.penghuni

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kostku.R
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.domain.usecase.GalatCheckIn
import com.kostku.domain.usecase.GalatCheckOut
import com.kostku.ui.tagihan.StatusTagihanBadge
import com.kostku.ui.theme.Dimens
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal

/** Teks galat formulir check-in. */
@Composable
internal fun GalatCheckIn.teks(): String = stringResource(
    when (this) {
        GalatCheckIn.NAMA_KOSONG -> R.string.galat_nama_kosong
        GalatCheckIn.NO_HP_KOSONG -> R.string.galat_no_hp_kosong
        GalatCheckIn.NO_HP_TIDAK_VALID -> R.string.galat_no_hp_tidak_valid
        GalatCheckIn.TANGGAL_MASUK_KOSONG -> R.string.galat_tanggal_masuk_kosong
        GalatCheckIn.TARIF_KOSONG -> R.string.galat_tarif_kosong
        GalatCheckIn.TARIF_TIDAK_VALID -> R.string.galat_tarif_tidak_valid
        GalatCheckIn.JATUH_TEMPO_KOSONG -> R.string.galat_jatuh_tempo_kosong
        GalatCheckIn.JATUH_TEMPO_DI_LUAR_RENTANG -> R.string.galat_jatuh_tempo_rentang
    },
)

/** Teks galat tanggal check-out. */
@Composable
internal fun GalatCheckOut.teks(): String = stringResource(
    when (this) {
        GalatCheckOut.TANGGAL_KELUAR_KOSONG -> R.string.galat_tanggal_keluar_kosong
        GalatCheckOut.TANGGAL_KELUAR_SEBELUM_MASUK -> R.string.galat_tanggal_keluar_sebelum_masuk
    },
)

/**
 * Daftar tagihan dengan nominal dan sisanya (UC-06 langkah 4). Jika [statusTagihan] (dari
 * `HitungStatusTagihan`, F-04) memuat id tagihan, badge BR-07 ikut ditampilkan.
 */
@Composable
internal fun DaftarTagihanSisa(
    daftar: List<TagihanDenganSisa>,
    modifier: Modifier = Modifier,
    statusTagihan: Map<Long, StatusTagihan> = emptyMap(),
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil), modifier = modifier) {
        daftar.forEachIndexed { indeks, item ->
            if (indeks > 0) HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.tagihan.periode.formatPeriode(), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(
                            R.string.tagihan_nominal_jatuh_tempo,
                            item.tagihan.nominal.formatRupiah(),
                            item.tagihan.tanggalJatuhTempo.formatTanggal(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                statusTagihan[item.tagihan.id]?.let { status ->
                    StatusTagihanBadge(status = status, modifier = Modifier.padding(end = Dimens.JarakKecil))
                }
                Text(
                    text = if (item.belumLunas) {
                        stringResource(R.string.tagihan_sisa, item.sisa.formatRupiah())
                    } else {
                        stringResource(R.string.tagihan_tanpa_sisa)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (item.belumLunas) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
