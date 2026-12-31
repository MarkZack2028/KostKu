package com.kostku.ui.kamar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.kostku.R
import com.kostku.domain.model.StatusDenah
import com.kostku.domain.model.StatusKamar
import com.kostku.domain.model.StatusTagihan
import com.kostku.ui.components.batasBersama
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuShape
import com.kostku.ui.theme.KostKuTheme
import com.kostku.ui.theme.kostColors
import com.kostku.util.formatRupiah

/** Kunci transisi yang menghubungkan kotak denah dengan layar Detail Kamar. */
internal fun kunciTransisiKamar(kamarId: Long): String = "kamar-$kamarId"

/** Denah kamar: setiap kamar tampil sebagai kotak berwarna sesuai [StatusDenah], dengan legenda di atasnya. */
@Composable
internal fun DenahKamar(
    daftar: List<KamarItemUi>,
    jumlahPerStatus: Map<StatusDenah, Int>,
    onPilihKamar: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        LegendaDenah(jumlahPerStatus = jumlahPerStatus)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = Dimens.UkuranKotakDenah),
            contentPadding = PaddingValues(
                start = Dimens.MarginLayar,
                end = Dimens.MarginLayar,
                bottom = Dimens.RuangBawahFab,
            ),
            horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
            verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(items = daftar, key = { it.id }) { item ->
                KotakKamar(
                    item = item,
                    onClick = { onPilihKamar(item.id) },
                    modifier = Modifier
                        .animateItem()
                        .batasBersama(kunciTransisiKamar(item.id)),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LegendaDenah(jumlahPerStatus: Map<StatusDenah, Int>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.JarakSedang),
        verticalArrangement = Arrangement.spacedBy(Dimens.JarakMini),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Dimens.MarginLayar, end = Dimens.MarginLayar, bottom = Dimens.JarakSedang),
    ) {
        jumlahPerStatus.forEach { (status, jumlah) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.JarakMini),
            ) {
                val warna = status.warna()
                Box(
                    modifier = Modifier
                        .size(Dimens.UkuranIkonPil)
                        .background(warna.latar, KostKuShape.Pil)
                        .border(Dimens.TebalBorder, warna.garis, KostKuShape.Pil),
                )
                Text(
                    text = stringResource(R.string.legenda_denah, status.teks(), jumlah),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** Status ditulis juga sebagai teks, tidak hanya warna (aksesibilitas). */
@Composable
private fun KotakKamar(item: KamarItemUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val warna = item.statusDenah.warna()
    val latar by animateColorAsState(targetValue = warna.latar, label = "warnaLatarKotak")
    val konten by animateColorAsState(targetValue = warna.konten, label = "warnaKontenKotak")
    Surface(
        onClick = onClick,
        shape = KostKuShape.Kartu,
        color = latar,
        contentColor = konten,
        border = BorderStroke(Dimens.TebalBorder, warna.garis),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .heightIn(min = Dimens.UkuranKotakDenah)
                .padding(Dimens.JarakSedang),
        ) {
            Column {
                TeksSatuBaris(stringResource(R.string.nama_kamar, item.nomorKamar), MaterialTheme.typography.titleMedium)
                TeksSatuBaris(
                    item.namaPenghuni ?: item.tarifBulanan.formatRupiah(),
                    MaterialTheme.typography.bodySmall,
                )
            }
            TeksSatuBaris(item.statusDenah.teks(), MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun TeksSatuBaris(teks: String, gaya: TextStyle) {
    Text(text = teks, style = gaya, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

private data class WarnaDenah(val latar: Color, val konten: Color, val garis: Color)

@Composable
private fun StatusDenah.warna(): WarnaDenah {
    val skema = MaterialTheme.colorScheme
    val kost = MaterialTheme.kostColors
    return when (this) {
        StatusDenah.KOSONG -> WarnaDenah(skema.surface, skema.onSurfaceVariant, skema.outline)
        StatusDenah.LUNAS -> WarnaDenah(kost.lunasContainer, kost.lunas, kost.lunas)
        StatusDenah.BELUM -> WarnaDenah(kost.belumContainer, kost.jatuhTempo, kost.jatuhTempo)
        StatusDenah.MENUNGGAK -> WarnaDenah(kost.menunggakContainer, kost.menunggak, kost.menunggak)
    }
}

@Composable
private fun StatusDenah.teks(): String = stringResource(
    when (this) {
        StatusDenah.KOSONG -> R.string.denah_kosong
        StatusDenah.LUNAS -> R.string.denah_lunas
        StatusDenah.BELUM -> R.string.denah_belum
        StatusDenah.MENUNGGAK -> R.string.denah_menunggak
    },
)

@Preview(showBackground = true)
@Composable
private fun DenahKamarPreview() {
    KostKuTheme {
        DenahKamar(
            daftar = listOf(
                KamarItemUi(1, "03", 800_000, StatusKamar.TERISI, "Rina", StatusTagihan.LUNAS),
                KamarItemUi(2, "04", 800_000, StatusKamar.KOSONG, null),
                KamarItemUi(3, "07", 800_000, StatusKamar.TERISI, "Dimas", StatusTagihan.BELUM),
                KamarItemUi(4, "12", 800_000, StatusKamar.TERISI, "Andi", StatusTagihan.MENUNGGAK),
            ),
            jumlahPerStatus = StatusDenah.entries.associateWith { 1 },
            onPilihKamar = {},
        )
    }
}
