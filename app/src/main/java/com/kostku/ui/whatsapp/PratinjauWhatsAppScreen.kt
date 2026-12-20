package com.kostku.ui.whatsapp

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.domain.model.PratinjauWhatsApp
import com.kostku.domain.model.StatusTagihan
import com.kostku.ui.base.UiEvent
import com.kostku.ui.components.BarisInfo
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.TautanWhatsApp
import com.kostku.util.formatWaktu
import java.time.LocalDateTime

/** Layar 14 Pratinjau Pesan WhatsApp (F-12, UC-17, SC-15). Aplikasi hanya membuka WhatsApp (BR-17). */
@Composable
fun PratinjauWhatsAppScreen(
    onKembali: () -> Unit,
    onLengkapiNomor: (Long) -> Unit,
    viewModel: PratinjauWhatsAppViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val konteks = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val pesanSalin = stringResource(R.string.whatsapp_pesan_disalin)
    val pesanTidakTerpasang = stringResource(R.string.whatsapp_tidak_terpasang)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.TampilkanPesan -> snackbarHostState.showSnackbar(event.pesan)
                UiEvent.Kembali, is UiEvent.Navigasi -> Unit
            }
        }
    }

    PratinjauWhatsAppContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onKembali = onKembali,
        onBukaWhatsApp = { siap ->
            viewModel.catatDiingatkan()
            if (!bukaWhatsApp(konteks, siap.nomorTujuan, siap.pesan)) {
                clipboard.setText(AnnotatedString(siap.pesan))
                viewModel.tampilkanPesan(pesanTidakTerpasang)
            }
        },
        onSalinPesan = { pesan ->
            clipboard.setText(AnnotatedString(pesan))
            viewModel.tampilkanPesan(pesanSalin)
        },
        onLengkapiNomor = onLengkapiNomor,
    )
}

/** Membuka WhatsApp dengan pesan terisi. Mengembalikan false jika tidak ada aplikasi yang bisa membukanya. */
private fun bukaWhatsApp(konteks: Context, nomor62: String, pesan: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TautanWhatsApp.buat(nomor62, pesan)))
    return try {
        konteks.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PratinjauWhatsAppContent(
    uiState: PratinjauWhatsAppUiState,
    onKembali: () -> Unit,
    onBukaWhatsApp: (PratinjauWhatsApp.Siap) -> Unit,
    onSalinPesan: (String) -> Unit,
    onLengkapiNomor: (Long) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.judul_pratinjau_whatsapp)) },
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
            val pratinjau = uiState.pratinjau
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                pratinjau is PratinjauWhatsApp.Siap -> IsiPratinjau(
                    nama = pratinjau.namaPenghuni,
                    nomor = pratinjau.nomorTampil,
                    pesan = pratinjau.pesan,
                    terakhirDiingatkan = pratinjau.terakhirDiingatkan,
                    peringatanNomor = null,
                    aksi = {
                        Button(
                            onClick = { onBukaWhatsApp(pratinjau) },
                            modifier = Modifier.tombol(),
                        ) { Text(stringResource(R.string.aksi_buka_whatsapp)) }
                        OutlinedButton(
                            onClick = { onSalinPesan(pratinjau.pesan) },
                            modifier = Modifier.tombol(),
                        ) { Text(stringResource(R.string.aksi_salin_pesan)) }
                    },
                )
                pratinjau is PratinjauWhatsApp.NomorTidakValid -> IsiPratinjau(
                    nama = pratinjau.namaPenghuni,
                    nomor = pratinjau.nomorTersimpan.ifBlank { stringResource(R.string.whatsapp_nomor_belum_tersedia) },
                    pesan = pratinjau.pesan,
                    terakhirDiingatkan = pratinjau.terakhirDiingatkan,
                    peringatanNomor = stringResource(R.string.whatsapp_nomor_tidak_valid),
                    aksi = {
                        Button(
                            onClick = { onLengkapiNomor(pratinjau.penghuniId) },
                            modifier = Modifier.tombol(),
                        ) { Text(stringResource(R.string.aksi_lengkapi_nomor)) }
                        OutlinedButton(
                            onClick = { onSalinPesan(pratinjau.pesan) },
                            modifier = Modifier.tombol(),
                        ) { Text(stringResource(R.string.aksi_salin_pesan)) }
                    },
                )
                pratinjau is PratinjauWhatsApp.SudahLunas -> PesanTengah(stringResource(R.string.whatsapp_sudah_lunas))
                else -> PesanTengah(stringResource(R.string.whatsapp_tagihan_tidak_ditemukan))
            }
        }
    }
}

@Composable
private fun Modifier.tombol(): Modifier = fillMaxWidth().heightIn(min = Dimens.UkuranSentuhMinimum)

@Composable
private fun IsiPratinjau(
    nama: String,
    nomor: String,
    pesan: String,
    terakhirDiingatkan: LocalDateTime?,
    peringatanNomor: String?,
    aksi: @Composable () -> Unit,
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
                BarisInfo(stringResource(R.string.label_penerima), nama)
                BarisInfo(stringResource(R.string.label_nomor_hp), nomor)
                BarisInfo(
                    stringResource(R.string.label_terakhir_diingatkan),
                    terakhirDiingatkan?.formatWaktu() ?: stringResource(R.string.belum_pernah_diingatkan),
                )
            }
        }
        if (peringatanNomor != null) {
            Text(
                text = peringatanNomor,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
                modifier = Modifier.padding(Dimens.Jarak),
            ) {
                Text(stringResource(R.string.label_isi_pesan), style = MaterialTheme.typography.labelLarge)
                Text(pesan, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(
            text = stringResource(R.string.whatsapp_petunjuk),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        aksi()
    }
}

@Composable
private fun PesanTengah(teks: String) {
    Box(modifier = Modifier.fillMaxSize().padding(Dimens.MarginLayar), contentAlignment = Alignment.Center) {
        Text(teks, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true)
@Composable
private fun PratinjauWhatsAppPreview() {
    KostKuTheme {
        PratinjauWhatsAppContent(
            uiState = PratinjauWhatsAppUiState(
                isLoading = false,
                pratinjau = PratinjauWhatsApp.Siap(
                    tagihanId = 1,
                    namaPenghuni = "Dimas",
                    nomorTampil = "081234567890",
                    nomorTujuan = "6281234567890",
                    pesan = "Halo Dimas, sisa tagihan kos kamar 07 untuk Februari 2027 adalah Rp400.000. Jatuh tempo: 15 Februari 2027. Terima kasih.",
                    status = StatusTagihan.BELUM,
                    terakhirDiingatkan = null,
                ),
            ),
            onKembali = {},
            onBukaWhatsApp = {},
            onSalinPesan = {},
            onLengkapiNomor = {},
        )
    }
}
