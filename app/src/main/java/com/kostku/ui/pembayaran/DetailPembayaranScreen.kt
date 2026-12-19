package com.kostku.ui.pembayaran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Pembayaran
import com.kostku.ui.components.BarisInfo
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.LocalDate
import java.time.YearMonth

/** Layar 11 Detail Pembayaran (US-09, UC-11, FR-12, FR-14). */
@Composable
fun DetailPembayaranScreen(
    onKembali: () -> Unit,
    viewModel: DetailPembayaranViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DetailPembayaranContent(
        uiState = uiState,
        onKembali = onKembali,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPembayaranContent(
    uiState: DetailPembayaranUiState,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pembayaran = uiState.pembayaran
    var perbesarFoto by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_detail_pembayaran)) },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.aksi_kembali))
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                pembayaran == null -> Text(
                    text = stringResource(R.string.pembayaran_tidak_ditemukan),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Dimens.MarginLayar),
                )
                else -> IsiDetailPembayaran(
                    pembayaran = pembayaran,
                    uiState = uiState,
                    onPerbesarFoto = { perbesarFoto = true },
                )
            }
        }
    }

    val fotoPath = pembayaran?.fotoPath
    if (perbesarFoto && fotoPath != null && uiState.statusFoto == StatusFotoBukti.TERSEDIA) {
        Dialog(onDismissRequest = { perbesarFoto = false }) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                    modifier = Modifier.padding(Dimens.Jarak),
                ) {
                    FotoBuktiLokal(fotoPath = fotoPath, tinggi = Dimens.TinggiMaksFotoDetail)
                    TextButton(
                        onClick = { perbesarFoto = false },
                        modifier = Modifier
                            .align(Alignment.End)
                            .heightIn(min = Dimens.UkuranSentuhMinimum),
                    ) { Text(stringResource(R.string.aksi_tutup)) }
                }
            }
        }
    }
}

@Composable
private fun IsiDetailPembayaran(
    pembayaran: Pembayaran,
    uiState: DetailPembayaranUiState,
    onPerbesarFoto: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.Jarak),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.MarginLayar),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                modifier = Modifier.padding(Dimens.Jarak),
            ) {
                BarisInfo(stringResource(R.string.label_nominal_pembayaran), pembayaran.nominal.formatRupiah())
                BarisInfo(stringResource(R.string.label_tanggal_bayar), pembayaran.tanggalBayar.formatTanggal())
                BarisInfo(stringResource(R.string.label_metode_pembayaran), pembayaran.metode.label())
                pembayaran.catatan?.let {
                    BarisInfo(stringResource(R.string.label_catatan_pembayaran), it)
                }
            }
        }

        if (uiState.alokasi.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                    modifier = Modifier.padding(Dimens.Jarak),
                ) {
                    Text(stringResource(R.string.bagian_alokasi_tagihan), style = MaterialTheme.typography.titleMedium)
                    uiState.alokasi.forEach { item ->
                        val label = item.periode?.formatPeriode() ?: "-"
                        BarisInfo(label, item.nominal.formatRupiah())
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                modifier = Modifier.padding(Dimens.Jarak),
            ) {
                Text(stringResource(R.string.bagian_bukti_pembayaran), style = MaterialTheme.typography.titleMedium)
                when (uiState.statusFoto) {
                    StatusFotoBukti.TERSEDIA -> {
                        pembayaran.fotoPath?.let { path ->
                            FotoBuktiLokal(
                                fotoPath = path,
                                tinggi = Dimens.TinggiPratinjauFoto,
                                onKlik = onPerbesarFoto,
                            )
                            Text(
                                text = stringResource(R.string.petunjuk_ketuk_perbesar),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    StatusFotoBukti.TIDAK_ADA -> Text(
                        text = stringResource(R.string.tidak_ada_foto_bukti),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    StatusFotoBukti.BERKAS_HILANG -> Text(
                        text = stringResource(R.string.berkas_foto_hilang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailPembayaranTanpaFotoPreview() {
    KostKuTheme {
        DetailPembayaranContent(
            uiState = DetailPembayaranUiState(
                isLoading = false,
                pembayaran = Pembayaran(
                    id = 1,
                    tanggalBayar = LocalDate.of(2027, 2, 4),
                    nominal = 800_000,
                    metode = MetodePembayaran.TRANSFER,
                ),
                alokasi = listOf(AlokasiItemUi(tagihanId = 1, periode = YearMonth.of(2027, 2), nominal = 800_000)),
                statusFoto = StatusFotoBukti.TIDAK_ADA,
            ),
            onKembali = {},
        )
    }
}