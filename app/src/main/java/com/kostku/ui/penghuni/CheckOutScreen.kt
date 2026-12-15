package com.kostku.ui.penghuni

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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.TextButton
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
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.ui.base.UiEvent
import com.kostku.ui.components.BarisInfo
import com.kostku.ui.components.TanggalField
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.LocalDate
import java.time.YearMonth

/** Layar 7 Check-out Penghuni (FR-07, US-05). */
@Composable
fun CheckOutScreen(
    onKembali: () -> Unit,
    onSelesai: (String) -> Unit,
    viewModel: CheckOutViewModel = hiltViewModel(),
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
    LaunchedEffect(uiState.pesanSelesai) {
        uiState.pesanSelesai?.let(onSelesai)
    }

    CheckOutContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onTanggalKeluarBerubah = viewModel::ubahTanggalKeluar,
        onCheckOut = viewModel::mintaKonfirmasi,
        onKonfirmasi = viewModel::konfirmasi,
        onBatalKonfirmasi = viewModel::batalKonfirmasi,
        onKembali = onKembali,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckOutContent(
    uiState: CheckOutUiState,
    onTanggalKeluarBerubah: (LocalDate) -> Unit,
    onCheckOut: () -> Unit,
    onKonfirmasi: () -> Unit,
    onBatalKonfirmasi: () -> Unit,
    onKembali: () -> Unit,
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
                title = { Text(stringResource(R.string.judul_check_out)) },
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
                penghuni == null || (!penghuni.isAktif && uiState.pesanSelesai == null) -> Text(
                    text = stringResource(R.string.penghuni_tidak_aktif),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Dimens.MarginLayar),
                )
                else -> IsiCheckOut(
                    penghuni = penghuni,
                    uiState = uiState,
                    onTanggalKeluarBerubah = onTanggalKeluarBerubah,
                    onCheckOut = onCheckOut,
                    onKembali = onKembali,
                )
            }
        }
    }

    if (uiState.tampilkanKonfirmasi && penghuni != null) {
        AlertDialog(
            onDismissRequest = onBatalKonfirmasi,
            title = { Text(stringResource(R.string.dialog_check_out_judul, penghuni.nama)) },
            text = {
                Text(
                    stringResource(
                        R.string.dialog_check_out_isi,
                        uiState.tanggalKeluar?.formatTanggal().orEmpty(),
                        uiState.nomorKamar.orEmpty(),
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = onKonfirmasi) { Text(stringResource(R.string.aksi_check_out)) }
            },
            dismissButton = {
                TextButton(onClick = onBatalKonfirmasi) { Text(stringResource(R.string.aksi_batal)) }
            },
        )
    }
}

@Composable
private fun IsiCheckOut(
    penghuni: Penghuni,
    uiState: CheckOutUiState,
    onTanggalKeluarBerubah: (LocalDate) -> Unit,
    onCheckOut: () -> Unit,
    onKembali: () -> Unit,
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
                Text(penghuni.nama, style = MaterialTheme.typography.titleMedium)
                uiState.nomorKamar?.let { BarisInfo(stringResource(R.string.label_kamar), stringResource(R.string.nama_kamar, it)) }
                BarisInfo(stringResource(R.string.label_tanggal_masuk), penghuni.tanggalMasuk.formatTanggal())
                BarisInfo(stringResource(R.string.label_tarif), stringResource(R.string.tarif_per_bulan, penghuni.tarifSewa.formatRupiah()))
            }
        }

        // UC-06 langkah 4: ringkasan tagihan belum lunas (include UC-07).
        if (uiState.tagihanBelumLunas.isEmpty()) {
            Text(stringResource(R.string.tidak_ada_sisa_tagihan), style = MaterialTheme.typography.bodyMedium)
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                    modifier = Modifier.padding(Dimens.Jarak),
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Text(
                        text = stringResource(R.string.peringatan_sisa_tagihan, uiState.totalSisa.formatRupiah()),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    DaftarTagihanSisa(uiState.tagihanBelumLunas)
                }
            }
        }

        TanggalField(
            label = stringResource(R.string.field_tanggal_keluar),
            tanggal = uiState.tanggalKeluar,
            onTanggalDipilih = onTanggalKeluarBerubah,
            isError = uiState.galatTanggalKeluar != null,
            teksBantuan = uiState.galatTanggalKeluar?.teks(),
        )
        Text(
            text = stringResource(R.string.catatan_check_out),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onCheckOut,
            enabled = !uiState.isMenyimpan && uiState.pesanSelesai == null,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.UkuranSentuhMinimum),
        ) { Text(stringResource(R.string.aksi_check_out)) }
        OutlinedButton(
            onClick = onKembali,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.UkuranSentuhMinimum),
        ) { Text(stringResource(R.string.aksi_batal)) }
    }
}

@Preview(showBackground = true)
@Composable
private fun CheckOutMenunggakPreview() {
    KostKuTheme {
        CheckOutContent(
            uiState = CheckOutUiState(
                isLoading = false,
                penghuni = Penghuni(
                    id = 1,
                    kamarId = 3,
                    nama = "Rina",
                    noHp = "081200000103",
                    tanggalMasuk = LocalDate.of(2027, 1, 1),
                    tarifSewa = 800_000,
                    tanggalJatuhTempo = 5,
                ),
                nomorKamar = "03",
                tagihanBelumLunas = listOf(
                    TagihanDenganSisa(
                        Tagihan(
                            id = 3,
                            penghuniId = 1,
                            periode = YearMonth.of(2027, 3),
                            nominal = 800_000,
                            tanggalJatuhTempo = LocalDate.of(2027, 3, 5),
                        ),
                        totalDibayar = 0,
                    ),
                ),
                tanggalKeluar = LocalDate.of(2027, 3, 20),
            ),
            onTanggalKeluarBerubah = {},
            onCheckOut = {},
            onKonfirmasi = {},
            onBatalKonfirmasi = {},
            onKembali = {},
        )
    }
}
