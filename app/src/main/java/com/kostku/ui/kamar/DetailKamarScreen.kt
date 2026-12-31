package com.kostku.ui.kamar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.domain.model.Kamar
import com.kostku.domain.model.Penghuni
import com.kostku.ui.base.UiEvent
import com.kostku.ui.components.BarisInfo
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.LocalDate

/** Layar 3 Detail Kamar (FR-05, US-01, US-03). */
@Composable
fun DetailKamarScreen(
    onKembali: () -> Unit,
    onUbahKamar: (Long) -> Unit,
    onCheckIn: (Long) -> Unit,
    onCheckOut: (Long) -> Unit,
    onLihatPenghuni: (Long) -> Unit,
    onSelesaiHapus: (String) -> Unit,
    pesanMasuk: String?,
    onPesanDitampilkan: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailKamarViewModel = hiltViewModel(),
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
        uiState.pesanSelesai?.let(onSelesaiHapus)
    }
    LaunchedEffect(pesanMasuk) {
        pesanMasuk?.let { pesan ->
            onPesanDitampilkan()
            snackbarHostState.showSnackbar(pesan)
        }
    }

    DetailKamarContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onKembali = onKembali,
        onUbahKamar = onUbahKamar,
        onCheckIn = onCheckIn,
        onCheckOut = onCheckOut,
        onLihatPenghuni = onLihatPenghuni,
        onKonfirmasiHapus = viewModel::hapus,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailKamarContent(
    uiState: DetailKamarUiState,
    onKembali: () -> Unit,
    onUbahKamar: (Long) -> Unit,
    onCheckIn: (Long) -> Unit,
    onKonfirmasiHapus: () -> Unit,
    modifier: Modifier = Modifier,
    onCheckOut: (Long) -> Unit = {},
    onLihatPenghuni: (Long) -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var tampilkanDialogHapus by rememberSaveable { mutableStateOf(false) }
    val kamar = uiState.kamar

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        kamar?.let { stringResource(R.string.nama_kamar, it.nomorKamar) }
                            ?: stringResource(R.string.judul_detail_kamar),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.aksi_kembali))
                    }
                },
                actions = {
                    if (kamar != null) {
                        IconButton(onClick = { onUbahKamar(kamar.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.aksi_ubah_kamar))
                        }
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
                kamar == null -> Text(
                    text = stringResource(R.string.kamar_tidak_ditemukan),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Dimens.MarginLayar),
                )
                else -> IsiDetailKamar(
                    kamar = kamar,
                    uiState = uiState,
                    onCheckIn = { onCheckIn(kamar.id) },
                    onCheckOut = onCheckOut,
                    onLihatPenghuni = onLihatPenghuni,
                    onHapus = { tampilkanDialogHapus = true },
                )
            }
        }
    }

    if (tampilkanDialogHapus && kamar != null) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogHapus = false },
            title = { Text(stringResource(R.string.dialog_hapus_judul, kamar.nomorKamar)) },
            text = { Text(stringResource(R.string.dialog_hapus_isi)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilkanDialogHapus = false
                        onKonfirmasiHapus()
                    },
                ) { Text(stringResource(R.string.aksi_hapus), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogHapus = false }) { Text(stringResource(R.string.aksi_batal)) }
            },
        )
    }
}

@Composable
private fun IsiDetailKamar(
    kamar: Kamar,
    uiState: DetailKamarUiState,
    onCheckIn: () -> Unit,
    onCheckOut: (Long) -> Unit,
    onLihatPenghuni: (Long) -> Unit,
    onHapus: () -> Unit,
) {
    val penghuni = uiState.penghuniAktif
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
                        text = stringResource(R.string.bagian_info_kamar),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    StatusKamarBadge(status = uiState.status)
                }
                BarisInfo(stringResource(R.string.label_tarif), stringResource(R.string.tarif_per_bulan, kamar.tarifBulanan.formatRupiah()))
                kamar.catatan?.let { BarisInfo(stringResource(R.string.label_catatan), it) }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (penghuni != null) Modifier.clickable { onLihatPenghuni(penghuni.id) } else Modifier),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                modifier = Modifier.padding(Dimens.Jarak),
            ) {
                Text(stringResource(R.string.bagian_penghuni), style = MaterialTheme.typography.titleMedium)
                if (penghuni != null) {
                    Text(penghuni.nama, style = MaterialTheme.typography.bodyLarge)
                    BarisInfo(stringResource(R.string.label_no_hp), penghuni.noHp)
                    BarisInfo(stringResource(R.string.label_tanggal_masuk), penghuni.tanggalMasuk.formatTanggal())
                    BarisInfo(
                        stringResource(R.string.label_jatuh_tempo),
                        stringResource(R.string.jatuh_tempo_setiap_tanggal, penghuni.tanggalJatuhTempo),
                    )
                    Text(
                        text = stringResource(R.string.lihat_detail_penghuni),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Text(stringResource(R.string.belum_ada_penghuni), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (uiState.bisaCheckIn) {
            Button(
                onClick = onCheckIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.UkuranSentuhMinimum),
            ) { Text(stringResource(R.string.aksi_check_in)) }
        }

        // Check-out hanya untuk kamar yang punya penghuni aktif (UC-06).
        if (penghuni != null) {
            OutlinedButton(
                onClick = { onCheckOut(penghuni.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.UkuranSentuhMinimum),
            ) { Text(stringResource(R.string.aksi_check_out_penghuni)) }
        }

        OutlinedButton(
            onClick = onHapus,
            enabled = !uiState.isMenghapus,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.UkuranSentuhMinimum),
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Text(stringResource(R.string.aksi_hapus_kamar), modifier = Modifier.padding(start = Dimens.JarakKecil))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailKamarTerisiPreview() {
    KostKuTheme {
        DetailKamarContent(
            uiState = DetailKamarUiState(
                isLoading = false,
                kamar = Kamar(id = 7, nomorKamar = "07", tarifBulanan = 800_000, catatan = "Dekat tangga"),
                penghuniAktif = Penghuni(
                    kamarId = 7,
                    nama = "Dimas",
                    noHp = "081200000107",
                    tanggalMasuk = LocalDate.of(2027, 1, 15),
                    tarifSewa = 800_000,
                    tanggalJatuhTempo = 15,
                ),
            ),
            onKembali = {},
            onUbahKamar = {},
            onCheckIn = {},
            onKonfirmasiHapus = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailKamarKosongPreview() {
    KostKuTheme {
        DetailKamarContent(
            uiState = DetailKamarUiState(
                isLoading = false,
                kamar = Kamar(id = 4, nomorKamar = "04", tarifBulanan = 800_000),
            ),
            onKembali = {},
            onUbahKamar = {},
            onCheckIn = {},
            onKonfirmasiHapus = {},
        )
    }
}
