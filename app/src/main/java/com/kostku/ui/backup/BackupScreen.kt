package com.kostku.ui.backup

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate

@Composable
fun BackupScreen(
    modifier: Modifier = Modifier,
    viewModel: BackupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pendingJsonContent by remember { mutableStateOf<String?>(null) }

    val launcherCreateDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        val json = pendingJsonContent
        if (uri != null && json != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(json.toByteArray(Charsets.UTF_8))
                }
            } catch (e: Exception) {
                // Penanganan galat jika penulisan berkas gagal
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
                // Handled in ViewModel via JSON validation
            }
        }
    }

    BackupContent(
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
        onHapusPesan = viewModel::hapusPesanStatus,
        modifier = modifier,
    )
}
