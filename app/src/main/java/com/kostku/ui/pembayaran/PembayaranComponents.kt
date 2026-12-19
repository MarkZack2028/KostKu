package com.kostku.ui.pembayaran

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.kostku.R
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.domain.usecase.GalatPembayaran
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuShape
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
internal fun DaftarRiwayatPembayaran(
    daftar: List<Pembayaran>,
    modifier: Modifier = Modifier,
    onPilihPembayaran: (Long) -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil), modifier = modifier) {
        daftar.forEachIndexed { indeks, pembayaran ->
            if (indeks > 0) HorizontalDivider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.UkuranSentuhMinimum)
                    .clickable { onPilihPembayaran(pembayaran.id) },
            ) {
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
                if (pembayaran.fotoPath != null) {
                    Text(
                        text = stringResource(R.string.label_ada_bukti),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

/**
 * menampilkan foto bukti dari penyimpanan lokal tanpa library tambahan.
 * Gambar diperkecil saat dibaca di Dispatchers.IO agar hemat memori.
 */
@Composable
internal fun FotoBuktiLokal(
    fotoPath: String,
    tinggi: Dp,
    modifier: Modifier = Modifier,
    onKlik: (() -> Unit)? = null,
) {
    val hasil by produceState<HasilMuatFoto>(initialValue = HasilMuatFoto.Memuat, key1 = fotoPath) {
        value = withContext(Dispatchers.IO) {
            val opsiBatas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(fotoPath, opsiBatas)
            val ukuran = BitmapFactory.Options().apply {
                inSampleSize = hitungSampleSize(opsiBatas.outWidth, opsiBatas.outHeight, UKURAN_MAKS_PIKSEL)
            }
            val bitmap = BitmapFactory.decodeFile(fotoPath, ukuran)
            if (bitmap != null) HasilMuatFoto.Berhasil(bitmap.asImageBitmap()) else HasilMuatFoto.Gagal
        }
    }

    val klikModifier = if (onKlik != null) Modifier.clickable(onClick = onKlik) else Modifier
    when (val state = hasil) {
        HasilMuatFoto.Memuat -> Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.fillMaxWidth().height(tinggi),
        ) { CircularProgressIndicator() }
        is HasilMuatFoto.Berhasil -> Image(
            bitmap = state.gambar,
            contentDescription = stringResource(R.string.desc_foto_bukti),
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxWidth()
                .height(tinggi)
                .clip(KostKuShape.Kontrol)
                .then(klikModifier),
        )
        HasilMuatFoto.Gagal -> Text(
            text = stringResource(R.string.berkas_foto_hilang),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
    }
}

private sealed interface HasilMuatFoto {
    data object Memuat : HasilMuatFoto
    data class Berhasil(val gambar: ImageBitmap) : HasilMuatFoto
    data object Gagal : HasilMuatFoto
}

private fun hitungSampleSize(lebar: Int, tinggi: Int, targetMaks: Int): Int {
    var sample = 1
    while (lebar / sample > targetMaks || tinggi / sample > targetMaks) {
        sample *= 2
    }
    return sample
}

private const val UKURAN_MAKS_PIKSEL = 1280