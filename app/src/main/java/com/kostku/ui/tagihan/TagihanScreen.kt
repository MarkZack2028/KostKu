package com.kostku.ui.tagihan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.BuildConfig
import com.kostku.R
import com.kostku.domain.model.FilterTagihan
import com.kostku.domain.model.StatusTagihan
import com.kostku.ui.base.UiEvent
import com.kostku.ui.components.BarisInfo
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import com.kostku.util.formatWaktu
import java.time.LocalDate
import java.time.YearMonth

/** Layar 8 Tagihan (tab, FR-11, FR-29, UC-07 A1): daftar tagihan dengan status, sisa, dan filter. */
@Composable
fun TagihanScreen(
    onPilihPenghuni: (Long) -> Unit,
    onKirimWhatsApp: (Long) -> Unit,
    viewModel: TagihanViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.TampilkanPesan -> snackbarHostState.showSnackbar(event.pesan)
                UiEvent.Kembali, is UiEvent.Navigasi -> Unit
            }
        }
    }

    TagihanContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onFilterDipilih = viewModel::pilihFilter,
        onPilihPenghuni = onPilihPenghuni,
        onKirimWhatsApp = onKirimWhatsApp,
        onBuatTagihan = viewModel::buatTagihanSekarang,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagihanContent(
    uiState: TagihanUiState,
    onFilterDipilih: (FilterTagihan) -> Unit,
    onPilihPenghuni: (Long) -> Unit,
    onKirimWhatsApp: (Long) -> Unit,
    onBuatTagihan: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    tampilkanTombolBuat: Boolean = BuildConfig.DEBUG,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(stringResource(R.string.judul_tagihan)) }) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                !uiState.adaTagihan -> TagihanKosong(tampilkanTombolBuat, onBuatTagihan)
                else -> LazyColumn(
                    contentPadding = PaddingValues(Dimens.MarginLayar),
                    verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item { RingkasanTagihan(uiState) }
                    item { ChipFilter(uiState, onFilterDipilih) }
                    if (tampilkanTombolBuat) {
                        item { TombolBuatTagihan(onBuatTagihan) }
                    }
                    if (uiState.daftar.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.tagihan_tidak_cocok),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Dimens.Jarak),
                            )
                        }
                    } else {
                        items(uiState.daftar, key = { it.tagihanId }) { item ->
                            KartuTagihan(
                                item = item,
                                onClick = { onPilihPenghuni(item.penghuniId) },
                                onKirimWhatsApp = { onKirimWhatsApp(item.tagihanId) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RingkasanTagihan(uiState: TagihanUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
            modifier = Modifier.padding(Dimens.Jarak),
        ) {
            BarisInfo(stringResource(R.string.label_total_sisa), uiState.totalSisa.formatRupiah())
            BarisInfo(stringResource(R.string.label_jumlah_menunggak), uiState.jumlahMenunggak.toString())
        }
    }
}

@Composable
private fun ChipFilter(uiState: TagihanUiState, onFilterDipilih: (FilterTagihan) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
        items(FilterTagihan.entries) { filter ->
            FilterChip(
                selected = uiState.filter == filter,
                onClick = { onFilterDipilih(filter) },
                label = { Text(filter.label(uiState.jumlahPerFilter[filter] ?: 0)) },
            )
        }
    }
}

@Composable
private fun TombolBuatTagihan(onBuatTagihan: () -> Unit) {
    OutlinedButton(
        onClick = onBuatTagihan,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.UkuranSentuhMinimum),
    ) { Text(stringResource(R.string.aksi_buat_tagihan_debug)) }
}

@Composable
private fun KartuTagihan(item: TagihanItemUi, onClick: () -> Unit, onKirimWhatsApp: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.Jarak),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val judul = item.nomorKamar
                    ?.let { stringResource(R.string.nama_dan_kamar, item.namaPenghuni, it) }
                    ?: item.namaPenghuni
                Text(judul, style = MaterialTheme.typography.titleMedium)
                Text(item.periode.formatPeriode(), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = stringResource(
                        R.string.tagihan_nominal_jatuh_tempo,
                        item.nominal.formatRupiah(),
                        item.tanggalJatuhTempo.formatTanggal(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.tagihan_dibayar_sisa, item.totalDibayar.formatRupiah(), item.sisa.formatRupiah()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                item.terakhirDiingatkan?.let { waktu ->
                    Text(
                        text = stringResource(R.string.tagihan_terakhir_diingatkan, waktu.formatWaktu()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
                StatusTagihanBadge(status = item.status, akanJatuhTempo = item.akanJatuhTempo)
                if (item.bisaDiingatkan) {
                    OutlinedButton(
                        onClick = onKirimWhatsApp,
                        modifier = Modifier.heightIn(min = Dimens.UkuranSentuhMinimum),
                    ) { Text(stringResource(R.string.aksi_kirim_whatsapp)) }
                }
            }
        }
    }
}

@Composable
private fun TagihanKosong(tampilkanTombolBuat: Boolean, onBuatTagihan: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.Jarak, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.MarginLayar),
    ) {
        Text(stringResource(R.string.tagihan_kosong_judul), style = MaterialTheme.typography.titleLarge)
        Text(
            text = stringResource(R.string.tagihan_kosong_isi),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (tampilkanTombolBuat) TombolBuatTagihan(onBuatTagihan)
    }
}

@Preview(showBackground = true)
@Composable
private fun TagihanPreview() {
    KostKuTheme {
        TagihanContent(
            uiState = TagihanUiState(
                isLoading = false,
                adaTagihan = true,
                totalSisa = 1_200_000,
                jumlahMenunggak = 1,
                jumlahPerFilter = FilterTagihan.entries.associateWith { 1 },
                daftar = listOf(
                    TagihanItemUi(
                        tagihanId = 1, penghuniId = 1, namaPenghuni = "Tono", nomorKamar = "05",
                        periode = YearMonth.of(2027, 2), nominal = 800_000, totalDibayar = 0, sisa = 800_000,
                        tanggalJatuhTempo = LocalDate.of(2027, 2, 5), status = StatusTagihan.MENUNGGAK, akanJatuhTempo = false,
                    ),
                    TagihanItemUi(
                        tagihanId = 2, penghuniId = 2, namaPenghuni = "Dimas", nomorKamar = "07",
                        periode = YearMonth.of(2027, 2), nominal = 800_000, totalDibayar = 400_000, sisa = 400_000,
                        tanggalJatuhTempo = LocalDate.of(2027, 2, 15), status = StatusTagihan.BELUM, akanJatuhTempo = true,
                    ),
                ),
            ),
            onFilterDipilih = {},
            onPilihPenghuni = {},
            onKirimWhatsApp = {},
            onBuatTagihan = {},
            tampilkanTombolBuat = true,
        )
    }
}
