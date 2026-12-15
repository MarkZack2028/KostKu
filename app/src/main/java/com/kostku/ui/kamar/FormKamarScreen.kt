package com.kostku.ui.kamar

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
import com.kostku.domain.usecase.GalatKamar
import com.kostku.domain.usecase.SimpanKamar
import com.kostku.ui.base.UiEvent
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatRupiah

/** Layar 4 Tambah / Edit Kamar (FR-02, FR-03). */
@Composable
fun FormKamarScreen(
    onKembali: () -> Unit,
    onSelesai: (String) -> Unit,
    viewModel: FormKamarViewModel = hiltViewModel(),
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

    FormKamarContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNomorKamarBerubah = viewModel::ubahNomorKamar,
        onTarifBerubah = viewModel::ubahTarifBulanan,
        onCatatanBerubah = viewModel::ubahCatatan,
        onSimpan = viewModel::simpan,
        onKembali = onKembali,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormKamarContent(
    uiState: FormKamarUiState,
    onNomorKamarBerubah: (String) -> Unit,
    onTarifBerubah: (String) -> Unit,
    onCatatanBerubah: (String) -> Unit,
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
                title = {
                    Text(stringResource(if (uiState.isEdit) R.string.judul_ubah_kamar else R.string.judul_tambah_kamar))
                },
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
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Dimens.Jarak),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(Dimens.MarginLayar),
                ) {
                    KamarForm(
                        nomorKamar = uiState.nomorKamar,
                        tarifBulanan = uiState.tarifBulanan,
                        catatan = uiState.catatan,
                        galatNomor = uiState.galatNomor,
                        galatTarif = uiState.galatTarif,
                        onNomorKamarBerubah = onNomorKamarBerubah,
                        onTarifBerubah = onTarifBerubah,
                        onCatatanBerubah = onCatatanBerubah,
                    )
                    AnimatedVisibility(visible = uiState.isEdit) {
                        Text(
                            text = stringResource(R.string.petunjuk_ubah_tarif),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onSimpan,
                        enabled = !uiState.isMenyimpan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Dimens.UkuranSentuhMinimum),
                    ) { Text(stringResource(R.string.aksi_simpan)) }
                    OutlinedButton(
                        onClick = onKembali,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Dimens.UkuranSentuhMinimum),
                    ) { Text(stringResource(R.string.aksi_batal)) }
                }
            }
        }
    }
}

/** Isian formulir kamar tanpa state sendiri (state hoisting): nilai dan perubahannya diatur pemanggil. */
@Composable
fun KamarForm(
    nomorKamar: String,
    tarifBulanan: String,
    catatan: String,
    galatNomor: GalatKamar?,
    galatTarif: GalatKamar?,
    onNomorKamarBerubah: (String) -> Unit,
    onTarifBerubah: (String) -> Unit,
    onCatatanBerubah: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil), modifier = modifier) {
        OutlinedTextField(
            value = nomorKamar,
            onValueChange = onNomorKamarBerubah,
            label = { Text(stringResource(R.string.field_nomor_kamar)) },
            isError = galatNomor != null,
            supportingText = { Text(galatNomor?.teks() ?: stringResource(R.string.petunjuk_nomor_kamar)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = tarifBulanan,
            onValueChange = onTarifBerubah,
            label = { Text(stringResource(R.string.field_tarif_bulanan)) },
            isError = galatTarif != null,
            supportingText = {
                val tarif = SimpanKamar.parseTarif(tarifBulanan)
                when {
                    galatTarif != null -> Text(galatTarif.teks())
                    tarif != null -> Text(tarif.formatRupiah())
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = catatan,
            onValueChange = onCatatanBerubah,
            label = { Text(stringResource(R.string.field_catatan)) },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FormKamarGalatPreview() {
    KostKuTheme {
        FormKamarContent(
            uiState = FormKamarUiState(
                nomorKamar = "05",
                tarifBulanan = "",
                galatNomor = GalatKamar.NOMOR_DIPAKAI,
                galatTarif = GalatKamar.TARIF_KOSONG,
            ),
            onNomorKamarBerubah = {},
            onTarifBerubah = {},
            onCatatanBerubah = {},
            onSimpan = {},
            onKembali = {},
        )
    }
}
