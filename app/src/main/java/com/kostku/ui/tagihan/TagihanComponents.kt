package com.kostku.ui.tagihan

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kostku.R
import com.kostku.domain.model.FilterTagihan
import com.kostku.domain.model.StatusTagihan
import com.kostku.ui.components.StatusBadge
import com.kostku.ui.theme.kostColors

/**
 * Badge status tagihan (BR-07) yang dipakai bersama di layar Tagihan, Detail Penghuni, dan daftar kamar.
 * Status selalu berupa teks, tidak hanya warna. [akanJatuhTempo] mengganti teks BELUM menjadi
 * "JATUH TEMPO" sebagai penanda tampilan saja (keputusan D-01), bukan status keempat.
 */
@Composable
fun StatusTagihanBadge(
    status: StatusTagihan,
    modifier: Modifier = Modifier,
    akanJatuhTempo: Boolean = false,
) {
    val warna = MaterialTheme.kostColors
    when {
        status == StatusTagihan.LUNAS -> StatusBadge(
            teks = stringResource(R.string.status_tagihan_lunas),
            warnaLatar = warna.lunasContainer,
            warnaTeks = warna.lunas,
            modifier = modifier,
        )
        status == StatusTagihan.MENUNGGAK -> StatusBadge(
            teks = stringResource(R.string.status_tagihan_menunggak),
            warnaLatar = warna.menunggakContainer,
            warnaTeks = warna.menunggak,
            modifier = modifier,
        )
        akanJatuhTempo -> StatusBadge(
            teks = stringResource(R.string.status_tagihan_jatuh_tempo),
            warnaLatar = warna.jatuhTempoContainer,
            warnaTeks = warna.jatuhTempo,
            modifier = modifier,
        )
        else -> StatusBadge(
            teks = stringResource(R.string.status_tagihan_belum),
            warnaLatar = warna.belumContainer,
            warnaTeks = warna.jatuhTempo,
            modifier = modifier,
        )
    }
}

/** Teks chip filter di layar Tagihan, lengkap dengan jumlahnya. */
@Composable
internal fun FilterTagihan.label(jumlah: Int): String = stringResource(
    when (this) {
        FilterTagihan.SEMUA -> R.string.filter_tagihan_semua
        FilterTagihan.AKAN_JATUH_TEMPO -> R.string.filter_tagihan_akan_jatuh_tempo
        FilterTagihan.BELUM_BAYAR -> R.string.filter_tagihan_belum_bayar
        FilterTagihan.MENUNGGAK -> R.string.filter_tagihan_menunggak
        FilterTagihan.LUNAS -> R.string.filter_tagihan_lunas
    },
    jumlah,
)
