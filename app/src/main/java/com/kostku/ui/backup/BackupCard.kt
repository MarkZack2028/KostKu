package com.kostku.ui.backup

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import java.time.LocalDate

@Composable
fun BackupCard(
    modifier: Modifier = Modifier,
    viewModel: BackupViewModel = hiltViewModel(),
    onPesanSukses: (String) -> Unit = {},
    onPesanError: (String) -> Unit = {},
    slotEksporCsv: @Composable () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingJsonContent by remember { mutableStateOf<String?>(null) }

    val pesanBerhasilPulih = stringResource(R.string.backup_berhasil_pulih)
    LaunchedEffect(uiState.pesanSukses, uiState.pesanError) {
        uiState.pesanSukses?.let { pesanKey ->
            val pesan = if (pesanKey == "backup_berhasil_pulih") {
                pesanBerhasilPulih
            } else {
                pesanKey
            }
            onPesanSukses(pesan)
            viewModel.hapusPesanStatus()
        }
        uiState.pesanError?.let { pesan ->
            onPesanError(pesan)
            viewModel.hapusPesanStatus()
        }
    }

    val launcherCreateDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        val json = pendingJsonContent
        if (uri != null && json != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(json.toByteArray(Charsets.UTF_8))
                }
                onPesanSukses(context.getString(R.string.backup_berhasil_disimpan))
            } catch (e: Exception) {
                onPesanError(context.getString(R.string.backup_gagal_disimpan, e.localizedMessage ?: ""))
            }
        }
        pendingJsonContent = null
    }

    val launcherOpenDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                }
                var namaBerkas = "backup.json"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        namaBerkas = cursor.getString(nameIndex)
                    }
                }
                if (jsonString != null) {
                    viewModel.pilihBerkasRestore(jsonString, namaBerkas)
                }
            } catch (e: Exception) {
                onPesanError(context.getString(R.string.backup_gagal_disimpan, e.localizedMessage ?: ""))
            }
        }
    }

    BackupCardContent(
        modifier = modifier,
        uiState = uiState,
        onMulaiEkspor = {
            viewModel.mulaiEkspor { jsonContent ->
                pendingJsonContent = jsonContent
                val namaBerkas = "kostku_backup_${LocalDate.now()}.json"
                launcherCreateDocument.launch(namaBerkas)
            }
        },
        onMulaiRestore = {
            launcherOpenDocument.launch(arrayOf("application/json", "text/plain", "*/*"))
        },
        onKonfirmasiRestore = viewModel::konfirmasiRestore,
        onBatalkanRestore = viewModel::batalkanKonfirmasi,
        slotEksporCsv = slotEksporCsv,
    )
}

@Composable
fun BackupCardContent(
    uiState: BackupUiState,
    onMulaiEkspor: () -> Unit,
    onMulaiRestore: () -> Unit,
    onKonfirmasiRestore: () -> Unit,
    onBatalkanRestore: () -> Unit,
    modifier: Modifier = Modifier,
    slotEksporCsv: @Composable () -> Unit = {},
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.MarginLayar),
                verticalArrangement = Arrangement.spacedBy(Dimens.Jarak),
            ) {
                Text(
                    text = stringResource(R.string.manajemen_data_lokal_judul),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                // Cadangkan Data (JSON)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.sedangProses, onClick = onMulaiEkspor)
                        .padding(vertical = Dimens.JarakKecil),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.cadangkan_data_judul),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }

                // Pulihkan Data (JSON)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.sedangProses, onClick = onMulaiRestore)
                        .padding(vertical = Dimens.JarakKecil),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.pulihkan_data_judul),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }

                // Slot F-09 (slot tambahan)
                slotEksporCsv()
            }
        }

        if (uiState.sedangProses) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
            )
        }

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
private fun BackupCardContentPreview() {
    KostKuTheme {
        BackupCardContent(
            uiState = BackupUiState(),
            onMulaiEkspor = {},
            onMulaiRestore = {},
            onKonfirmasiRestore = {},
            onBatalkanRestore = {},
        )
    }
}
