package com.kostku.ui.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.kostku.R
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme

@Composable
fun BackupContent(
    uiState: BackupUiState,
    onMulaiEkspor: () -> Unit,
    onMulaiRestore: () -> Unit,
    onKonfirmasiRestore: () -> Unit,
    onBatalkanRestore: () -> Unit,
    onHapusPesan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pesanSukses, uiState.pesanError) {
        uiState.pesanSukses?.let { pesan ->
            snackbarHostState.showSnackbar(pesan)
            onHapusPesan()
        }
        uiState.pesanError?.let { pesan ->
            snackbarHostState.showSnackbar(pesan)
            onHapusPesan()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.MarginLayar)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Jarak),
        ) {
            // Kartu Cadangkan Data
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.MarginLayar),
                ) {
                    Text(
                        text = stringResource(R.string.cadangkan_data_judul),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(Dimens.JarakKecil))
                    Text(
                        text = stringResource(R.string.cadangkan_data_deskripsi),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(Dimens.Jarak))
                    Button(
                        onClick = onMulaiEkspor,
                        enabled = !uiState.sedangProses,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.aksi_cadangkan_data))
                    }
                }
            }

            // Kartu Pulihkan Data
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.MarginLayar),
                ) {
                    Text(
                        text = stringResource(R.string.pulihkan_data_judul),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(Dimens.JarakKecil))
                    Text(
                        text = stringResource(R.string.pulihkan_data_deskripsi),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(Dimens.Jarak))
                    OutlinedButton(
                        onClick = onMulaiRestore,
                        enabled = !uiState.sedangProses,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.aksi_pulihkan_data))
                    }
                }
            }
        }

        if (uiState.sedangProses) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(Dimens.MarginLayar),
        )

        if (uiState.tampilkanDialogKonfirmasi) {
            AlertDialog(
                onDismissRequest = onBatalkanRestore,
                title = {
                    Text(text = stringResource(R.string.dialog_konfirmasi_restore_judul))
                },
                text = {
                    Text(text = stringResource(R.string.dialog_konfirmasi_restore_isi))
                },
                confirmButton = {
                    Button(onClick = onKonfirmasiRestore) {
                        Text(text = stringResource(R.string.dialog_konfirmasi_restore_tombol))
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = onBatalkanRestore) {
                        Text(text = stringResource(R.string.aksi_batal))
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BackupContentPreview() {
    KostKuTheme {
        BackupContent(
            uiState = BackupUiState(),
            onMulaiEkspor = {},
            onMulaiRestore = {},
            onKonfirmasiRestore = {},
            onBatalkanRestore = {},
            onHapusPesan = {},
        )
    }
}
