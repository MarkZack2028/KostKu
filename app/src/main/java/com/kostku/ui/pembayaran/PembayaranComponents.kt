package com.kostku.ui.pembayaran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kostku.R
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.usecase.GalatPembayaran
import com.kostku.ui.theme.Dimens
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal

/** Teks galat pembayaran (BR-13, SC-07). */
@Composable
internal fun GalatPembayaran.teks(): String = stringResource(
    when (this) {
        GalatPembayaran.TAGIHAN_BELUM_DIPILIH -> R.string.galat_tagihan_belum_dipilih
        GalatPembayaran.NOMINAL_TIDAK_POSITIF -> R.string.galat_nominal_tidak_positif
        GalatPembayaran.NOMINAL_MELEBIHI_SISA -> R.string.galat_nominal_melebihi_sisa
        GalatPembayaran.TANGGAL_BAYAR_KOSONG -> R.string.galat_tanggal_bayar_kosong
    },
)

@Composable
internal fun MetodePembayaran.label(): String = stringResource(
    when (this) {
        MetodePembayaran.TUNAI -> R.string.metode_tunai
        MetodePembayaran.TRANSFER -> R.string.metode_transfer
    },
)

/**
 * Riwayat pembayaran, terbaru di atas (FR-12, UC-11). Satu baris per transaksi, jadi pembayaran
 * yang melunasi beberapa tagihan sekaligus tampil sebagai satu baris (SC-06).
 */
@Composable
internal fun DaftarRiwayatPembayaran(daftar: List<Pembayaran>, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil), modifier = modifier) {
        daftar.forEachIndexed { indeks, pembayaran ->
            if (indeks > 0) HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(pembayaran.nominal.formatRupiah(), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(
                            R.string.riwayat_tanggal_metode,
                            pembayaran.tanggalBayar.formatTanggal(),
                            pembayaran.metode.label(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
