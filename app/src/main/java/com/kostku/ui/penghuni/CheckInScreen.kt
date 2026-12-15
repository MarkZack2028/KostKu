package com.kostku.ui.penghuni

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.domain.usecase.GalatCheckIn
import com.kostku.domain.usecase.SimpanKamar
import com.kostku.ui.base.UiEvent
import com.kostku.ui.components.TanggalField
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.LocalDate

/** Layar 5 Check-in Penghuni (FR-06, US-04). */
@Composable
fun CheckInScreen(
    onKembali: () -> Unit,
    onSelesai: (String) -> Unit,
    viewModel: CheckInViewModel = hiltViewModel(),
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

    CheckInContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNamaBerubah = viewModel::ubahNama,
        onNoHpBerubah = viewModel::ubahNoHp,
        onTanggalMasukBerubah = viewModel::ubahTanggalMasuk,
        onTarifBerubah = viewModel::ubahTarifSewa,
        onJatuhTempoBerubah = viewModel::ubahTanggalJatuhTempo,
        onSimpan = viewModel::simpan,
        onKembali = onKembali,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInContent(
    uiState: CheckInUiState,
    onNamaBerubah: (String) -> Unit,
    onNoHpBerubah: (String) -> Unit,
    onTanggalMasukBerubah: (LocalDate) -> Unit,
    onTarifBerubah: (String) -> Unit,
    onJatuhTempoBerubah: (String) -> Unit,
    onSimpan: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_check_in)) },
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
                uiState.kamarTidakBisaCheckIn -> Text(
                    text = stringResource(R.string.check_in_tidak_tersedia),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Dimens.MarginLayar),
                )
                else -> FormulirCheckIn(
                    uiState = uiState,
                    onNamaBerubah = onNamaBerubah,
                    onNoHpBerubah = onNoHpBerubah,
                    onTanggalMasukBerubah = onTanggalMasukBerubah,
                    onTarifBerubah = onTarifBerubah,
                    onJatuhTempoBerubah = onJatuhTempoBerubah,
                    onSimpan = onSimpan,
                    onKembali = onKembali,
                )
            }
        }
    }
}

@Composable
private fun FormulirCheckIn(
    uiState: CheckInUiState,
    onNamaBerubah: (String) -> Unit,
    onNoHpBerubah: (String) -> Unit,
    onTanggalMasukBerubah: (LocalDate) -> Unit,
    onTarifBerubah: (String) -> Unit,
    onJatuhTempoBerubah: (String) -> Unit,
    onSimpan: () -> Unit,
    onKembali: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.MarginLayar),
    ) {
        uiState.nomorKamar?.let { nomor ->
            Text(stringResource(R.string.nama_kamar, nomor), style = MaterialTheme.typography.titleMedium)
        }
        OutlinedTextField(
            value = uiState.nama,
            onValueChange = onNamaBerubah,
            label = { Text(stringResource(R.string.field_nama_penghuni)) },
            isError = uiState.galatNama != null,
            supportingText = uiState.galatNama?.let { galat -> { Text(galat.teks()) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = uiState.noHp,
            onValueChange = onNoHpBerubah,
            label = { Text(stringResource(R.string.field_no_hp)) },
            isError = uiState.galatNoHp != null,
            supportingText = { Text(uiState.galatNoHp?.teks() ?: stringResource(R.string.petunjuk_no_hp)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        TanggalField(
            label = stringResource(R.string.field_tanggal_masuk),
            tanggal = uiState.tanggalMasuk,
            onTanggalDipilih = onTanggalMasukBerubah,
            isError = uiState.galatTanggalMasuk != null,
            teksBantuan = uiState.galatTanggalMasuk?.teks(),
        )
        OutlinedTextField(
            value = uiState.tarifSewa,
            onValueChange = onTarifBerubah,
            label = { Text(stringResource(R.string.field_tarif_bulanan)) },
            isError = uiState.galatTarif != null,
            supportingText = {
                val tarif = SimpanKamar.parseTarif(uiState.tarifSewa)
                when {
                    uiState.galatTarif != null -> Text(uiState.galatTarif.teks())
                    tarif != null -> Text(tarif.formatRupiah())
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = uiState.tanggalJatuhTempo,
            onValueChange = onJatuhTempoBerubah,
            label = { Text(stringResource(R.string.field_jatuh_tempo)) },
            isError = uiState.galatJatuhTempo != null,
            supportingText = {
                Text(
                    uiState.galatJatuhTempo?.teks()
                        ?: uiState.jatuhTempoDefault?.let { stringResource(R.string.petunjuk_jatuh_tempo_default, it) }
                        .orEmpty(),
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        // Keputusan Q-01: petunjuk saat jatuh tempo bulan masuk sudah lewat.
        AnimatedVisibility(visible = uiState.jatuhTempoPertamaDiHariMasuk != null) {
            uiState.jatuhTempoPertamaDiHariMasuk?.let { tanggal ->
                Text(
                    text = stringResource(R.string.petunjuk_jatuh_tempo_lewat, tanggal.formatTanggal(), tanggal.dayOfMonth),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Button(
            onClick = onSimpan,
            enabled = !uiState.isMenyimpan,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Dimens.JarakKecil)
                .heightIn(min = Dimens.UkuranSentuhMinimum),
        ) { Text(stringResource(R.string.aksi_simpan_check_in)) }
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
private fun CheckInPreview() {
    KostKuTheme {
        CheckInContent(
            uiState = CheckInUiState(
                isLoading = false,
                nomorKamar = "07",
                nama = "Dimas",
                noHp = "08120000",
                tanggalMasuk = LocalDate.of(2027, 1, 20),
                tarifSewa = "800000",
                tanggalJatuhTempo = "5",
                jatuhTempoDefault = 5,
                galatNoHp = GalatCheckIn.NO_HP_TIDAK_VALID,
            ),
            onNamaBerubah = {},
            onNoHpBerubah = {},
            onTanggalMasukBerubah = {},
            onTarifBerubah = {},
            onJatuhTempoBerubah = {},
            onSimpan = {},
            onKembali = {},
        )
    }
}
