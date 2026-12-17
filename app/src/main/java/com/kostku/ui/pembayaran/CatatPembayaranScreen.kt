package com.kostku.ui.pembayaran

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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.domain.model.MetodePembayaran
import com.kostku.domain.model.Penghuni
import com.kostku.domain.model.Tagihan
import com.kostku.domain.model.TagihanDenganSisa
import com.kostku.domain.usecase.GalatPembayaran
import com.kostku.ui.base.UiEvent
import com.kostku.ui.components.BarisInfo
import com.kostku.ui.components.TanggalField
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.LocalDate
import java.time.YearMonth

/** Layar 10 Catat Pembayaran (US-06, UC-09). */
@Composable
fun CatatPembayaranScreen(
    onKembali: () -> Unit,
    onSelesai: (String) -> Unit,
    viewModel: CatatPembayaranViewModel = hiltViewModel(),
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

    CatatPembayaranContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onPilihTagihan = viewModel::pilihTagihan,
        onNominalBerubah = viewModel::ubahNominal,
        onTanggalBayarBerubah = viewModel::ubahTanggalBayar,
        onMetodeBerubah = viewModel::ubahMetode,
        onSimpan = viewModel::simpan,
        onKembali = onKembali,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatPembayaranContent(
    uiState: CatatPembayaranUiState,
    onPilihTagihan: (Long) -> Unit,
    onNominalBerubah: (String) -> Unit,
    onTanggalBayarBerubah: (LocalDate) -> Unit,
    onMetodeBerubah: (MetodePembayaran) -> Unit,
    onSimpan: () -> Unit,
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
                title = { Text(stringResource(R.string.judul_catat_pembayaran)) },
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
                uiState.tagihanBelumLunas.isEmpty() && uiState.pesanSelesai == null -> Text(
                    text = stringResource(R.string.tidak_ada_tagihan_belum_lunas),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Dimens.MarginLayar),
                )
                else -> IsiFormPembayaran(
                    penghuni = penghuni,
                    uiState = uiState,
                    onPilihTagihan = onPilihTagihan,
                    onNominalBerubah = onNominalBerubah,
                    onTanggalBayarBerubah = onTanggalBayarBerubah,
                    onMetodeBerubah = onMetodeBerubah,
                    onSimpan = onSimpan,
                )
            }
        }
    }
}

@Composable
private fun IsiFormPembayaran(
    penghuni: Penghuni,
    uiState: CatatPembayaranUiState,
    onPilihTagihan: (Long) -> Unit,
    onNominalBerubah: (String) -> Unit,
    onTanggalBayarBerubah: (LocalDate) -> Unit,
    onMetodeBerubah: (MetodePembayaran) -> Unit,
    onSimpan: () -> Unit,
) {
    val galat = uiState.galat
    val galatNominal = galat?.takeIf {
        it == GalatPembayaran.NOMINAL_TIDAK_POSITIF || it == GalatPembayaran.NOMINAL_MELEBIHI_SISA
    }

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
                if (!penghuni.isAktif) {
                    Text(stringResource(R.string.status_penghuni_keluar), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                modifier = Modifier.padding(Dimens.Jarak),
            ) {
                Text(stringResource(R.string.bagian_pilih_tagihan), style = MaterialTheme.typography.titleMedium)
                uiState.tagihanBelumLunas.forEach { item ->
                    BarisTagihanPilihan(
                        item = item,
                        dipilih = item.tagihan.id in uiState.tagihanDipilih,
                        onPilih = { onPilihTagihan(item.tagihan.id) },
                    )
                }
                if (galat == GalatPembayaran.TAGIHAN_BELUM_DIPILIH) {
                    Text(galat.teks(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                BarisInfo(stringResource(R.string.label_total_sisa_dipilih), uiState.totalSisaDipilih.formatRupiah())
            }
        }

        OutlinedTextField(
            value = uiState.nominal,
            onValueChange = onNominalBerubah,
            label = { Text(stringResource(R.string.label_nominal_pembayaran)) },
            prefix = { Text(stringResource(R.string.prefiks_rupiah)) },
            isError = galatNominal != null,
            supportingText = {
                Text(
                    if (galatNominal != null) {
                        galatNominal.teks()
                    } else {
                        stringResource(R.string.bantuan_nominal, uiState.totalSisaDipilih.formatRupiah())
                    },
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        TanggalField(
            label = stringResource(R.string.label_tanggal_bayar),
            tanggal = uiState.tanggalBayar,
            onTanggalDipilih = onTanggalBayarBerubah,
            isError = galat == GalatPembayaran.TANGGAL_BAYAR_KOSONG,
            teksBantuan = galat?.takeIf { it == GalatPembayaran.TANGGAL_BAYAR_KOSONG }?.teks(),
        )

        Text(stringResource(R.string.label_metode_pembayaran), style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil)) {
            MetodePembayaran.entries.forEach { metode ->
                FilterChip(
                    selected = uiState.metode == metode,
                    onClick = { onMetodeBerubah(metode) },
                    label = { Text(metode.label()) },
                    modifier = Modifier.heightIn(min = Dimens.UkuranSentuhMinimum),
                )
            }
        }

        Button(
            onClick = onSimpan,
            enabled = !uiState.isMenyimpan,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.UkuranSentuhMinimum),
        ) { Text(stringResource(R.string.aksi_simpan_pembayaran)) }
    }
}

@Composable
private fun BarisTagihanPilihan(item: TagihanDenganSisa, dipilih: Boolean, onPilih: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.UkuranSentuhMinimum)
            .toggleable(value = dipilih, role = Role.Checkbox, onValueChange = { onPilih() }),
    ) {
        Checkbox(checked = dipilih, onCheckedChange = null)
        Column(modifier = Modifier.weight(1f).padding(start = Dimens.JarakKecil)) {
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
        Text(
            text = stringResource(R.string.tagihan_sisa, item.sisa.formatRupiah()),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CatatPembayaranPreview() {
    val dimas = Penghuni(
        id = 7, kamarId = 7, nama = "Dimas", noHp = "081200000107",
        tanggalMasuk = LocalDate.of(2027, 1, 15), tarifSewa = 800_000, tanggalJatuhTempo = 15,
    )
    val tagihan = TagihanDenganSisa(
        Tagihan(id = 2, penghuniId = 7, periode = YearMonth.of(2027, 2), nominal = 800_000, tanggalJatuhTempo = LocalDate.of(2027, 2, 15)),
        totalDibayar = 400_000,
    )
    KostKuTheme {
        CatatPembayaranContent(
            uiState = CatatPembayaranUiState(
                isLoading = false,
                penghuni = dimas,
                tagihanBelumLunas = listOf(tagihan),
                tagihanDipilih = setOf(2L),
                nominal = "500000",
                tanggalBayar = LocalDate.of(2027, 2, 20),
                galat = GalatPembayaran.NOMINAL_MELEBIHI_SISA,
            ),
            onPilihTagihan = {},
            onNominalBerubah = {},
            onTanggalBayarBerubah = {},
            onMetodeBerubah = {},
            onSimpan = {},
            onKembali = {},
        )
    }
}
