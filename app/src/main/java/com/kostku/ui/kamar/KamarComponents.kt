package com.kostku.ui.kamar

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kostku.R
import com.kostku.domain.model.StatusKamar
import com.kostku.domain.usecase.GalatKamar
import com.kostku.ui.components.StatusBadge

/** Badge KOSONG atau TERISI (BR-01). */
@Composable
fun StatusKamarBadge(status: StatusKamar, modifier: Modifier = Modifier) {
    val warna = MaterialTheme.colorScheme
    when (status) {
        StatusKamar.KOSONG -> StatusBadge(
            teks = stringResource(R.string.status_kamar_kosong),
            warnaLatar = warna.tertiaryContainer,
            warnaTeks = warna.onTertiaryContainer,
            modifier = modifier,
        )
        StatusKamar.TERISI -> StatusBadge(
            teks = stringResource(R.string.status_kamar_terisi),
            warnaLatar = warna.primaryContainer,
            warnaTeks = warna.onPrimaryContainer,
            modifier = modifier,
        )
    }
}

/** Teks galat formulir kamar. */
@Composable
internal fun GalatKamar.teks(): String = stringResource(
    when (this) {
        GalatKamar.NOMOR_KOSONG -> R.string.galat_nomor_kosong
        GalatKamar.NOMOR_DIPAKAI -> R.string.galat_nomor_dipakai
        GalatKamar.NOMOR_DIPAKAI_KAMAR_ARSIP -> R.string.galat_nomor_dipakai_arsip
        GalatKamar.TARIF_KOSONG -> R.string.galat_tarif_kosong
        GalatKamar.TARIF_TIDAK_VALID -> R.string.galat_tarif_tidak_valid
    },
)
