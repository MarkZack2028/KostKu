package com.kostku.ui.penghuni

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.ui.base.UiEvent
import com.kostku.ui.components.BarisInfo
import com.kostku.ui.components.StatusBadge
import com.kostku.ui.pembayaran.DaftarRiwayatPembayaran
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.LocalDate
import java.time.YearMonth

/** Layar 6 Detail Penghuni (FR-05, UC-06 langkah 11). */
@Composable
fun DetailPenghuniScreen(
    onKembali: () -> Unit,
    onCheckOut: (Long) -> Unit,
    onCatatPembayaran: (Long) -> Unit,
    onPilihPembayaran: (Long) -> Unit,
    pesanMasuk: String?,
    onPesanDitampilkan: () -> Unit,
    viewModel: DetailPenghuniViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.TampilkanPesan -> snackbarHostState.showSnackbar(event.pesan)
                UiEvent.Kembali -> onKembali()
                is UiEvent.Navigasi -> Unit
            }
        }
    }
    LaunchedEffect(pesanMasuk) {
        pesanMasuk?.let { pesan ->
            onPesanDitampilkan()
            snackbarHostState.showSnackbar(pesan)
        }
    }

    DetailPenghuniContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onKembali = onKembali,
        onCheckOut = onCheckOut,
        onCatatPembayaran = onCatatPembayaran,
        onPilihPembayaran = onPilihPembayaran,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPenghuniContent(
    uiState: DetailPenghuniUiState,
    onKembali: () -> Unit,
    onCheckOut: (Long) -> Unit,
    onCatatPembayaran: (Long) -> Unit,
    onPilihPembayaran: (Long) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val penghuni = uiState.penghuni

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(penghuni?.nama ?: stringResource(R.string.judul_detail_penghuni)) },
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
                penghuni == null -> Text(
                    text = stringResource(R.string.penghuni_tidak_ditemukan),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Dimens.MarginLayar),
                )
                else -> IsiDetailPenghuni(
                    penghuni = penghuni,
                    uiState = uiState,
                    onCheckOut = { onCheckOut(penghuni.id) },
                    onCatatPembayaran = { onCatatPembayaran(penghuni.id) },
                    onPilihPembayaran = onPilihPembayaran,
                )
            }
        }
    }
}

@Composable
private fun IsiDetailPenghuni(
    penghuni: Penghuni,
    uiState: DetailPenghuniUiState,
    onCheckOut: () -> Unit,
    onCatatPembayaran: () -> Unit,
    onPilihPembayaran: (Long) -> Unit,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.bagian_info_penghuni),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPenghuniBadge(aktif = penghuni.isAktif)
                }
                uiState.nomorKamar?.let { BarisInfo(stringResource(R.string.label_kamar), stringResource(R.string.nama_kamar, it)) }
                BarisInfo(stringResource(R.string.label_no_hp), penghuni.noHp)
                BarisInfo(stringResource(R.string.label_tanggal_masuk), penghuni.tanggalMasuk.formatTanggal())
                penghuni.tanggalKeluar?.let { BarisInfo(stringResource(R.string.label_tanggal_keluar), it.formatTanggal()) }
                BarisInfo(stringResource(R.string.label_tarif), stringResource(R.string.tarif_per_bulan, penghuni.tarifSewa.formatRupiah()))
                BarisInfo(
                    stringResource(R.string.label_jatuh_tempo),
                    stringResource(R.string.jatuh_tempo_setiap_tanggal, penghuni.tanggalJatuhTempo),
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                modifier = Modifier.padding(Dimens.Jarak),
            ) {
                Text(stringResource(R.string.bagian_tagihan), style = MaterialTheme.typography.titleMedium)
                if (uiState.tagihan.isEmpty()) {
                    Text(stringResource(R.string.belum_ada_tagihan), style = MaterialTheme.typography.bodyMedium)
                } else {
                    BarisInfo(stringResource(R.string.label_total_sisa), uiState.totalSisa.formatRupiah())
                    DaftarTagihanSisa(uiState.tagihan, statusTagihan = uiState.statusTagihan)
                }
            }
        }

        if (uiState.bisaCatatPembayaran) {
            Button(
                onClick = onCatatPembayaran,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.UkuranSentuhMinimum),
            ) { Text(stringResource(R.string.aksi_catat_pembayaran)) }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                modifier = Modifier.padding(Dimens.Jarak),
            ) {
                Text(stringResource(R.string.bagian_riwayat_pembayaran), style = MaterialTheme.typography.titleMedium)
                if (uiState.riwayatPembayaran.isEmpty()) {
                    Text(stringResource(R.string.belum_ada_pembayaran), style = MaterialTheme.typography.bodyMedium)
                } else {
                    DaftarRiwayatPembayaran(
                        daftar = uiState.riwayatPembayaran,
                        onPilihPembayaran = onPilihPembayaran,
                    )
                }
            }
        }

        if (penghuni.isAktif) {
            OutlinedButton(
                onClick = onCheckOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.UkuranSentuhMinimum),
            ) { Text(stringResource(R.string.aksi_check_out_penghuni)) }
        }
    }
}

@Composable
private fun StatusPenghuniBadge(aktif: Boolean) {
    val warna = MaterialTheme.colorScheme
    if (aktif) {
        StatusBadge(stringResource(R.string.status_penghuni_aktif), warna.primaryContainer, warna.onPrimaryContainer)
    } else {
        StatusBadge(stringResource(R.string.status_penghuni_keluar), warna.surfaceVariant, warna.onSurfaceVariant)
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailPenghuniKeluarPreview() {
    KostKuTheme {
        DetailPenghuniContent(
            uiState = DetailPenghuniUiState(
                isLoading = false,
                penghuni = Penghuni(
                    id = 1,
                    kamarId = 3,
                    nama = "Rina",
                    noHp = "081200000103",
                    tanggalMasuk = LocalDate.of(2027, 1, 1),
                    tanggalKeluar = LocalDate.of(2027, 3, 20),
                    tarifSewa = 800_000,
                    tanggalJatuhTempo = 5,
                ),
                nomorKamar = "03",
                tagihan = listOf(
                    TagihanDenganSisa(
                        Tagihan(id = 1, penghuniId = 1, periode = YearMonth.of(2027, 1), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 1, 5)),
                        totalDibayar = 800_000,
                    ),
                    TagihanDenganSisa(
                        Tagihan(id = 3, penghuniId = 1, periode = YearMonth.of(2027, 3), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 3, 5)),
                        totalDibayar = 0,
                    ),
                ),
                statusTagihan = mapOf(1L to StatusTagihan.LUNAS, 3L to StatusTagihan.MENUNGGAK),
            ),
            onKembali = {},
            onCheckOut = {},
            onCatatPembayaran = {},
            onPilihPembayaran = {},
        )
    }
}