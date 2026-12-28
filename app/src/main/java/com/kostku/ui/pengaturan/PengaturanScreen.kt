package com.kostku.ui.pengaturan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kostku.BuildConfig
import com.kostku.R
import com.kostku.domain.model.TemaAplikasi
import com.kostku.ui.backup.BackupCard
import com.kostku.ui.base.UiEvent
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalTime

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PengaturanScreen(
    viewModel: PengaturanViewModel = hiltViewModel(),
    pesanMasuk: String? = null,
    onPesanDitampilkan: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val pengaturan = uiState.pengaturan
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is UiEvent.TampilkanPesan ->
                    snackbarHostState.showSnackbar(event.pesan)
                else -> {}
            }
        }
    }

    LaunchedEffect(pesanMasuk) {
        if (!pesanMasuk.isNullOrBlank()) {
            snackbarHostState.showSnackbar(pesanMasuk)
            onPesanDitampilkan()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "Pengaturan contoh akan tersimpan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // A. PENGATURAN TAGIHAN
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "A. Pengaturan Tagihan",
                        style = MaterialTheme.typography.titleMedium
                    )

                    var jatuhTempo by remember(pengaturan.jatuhTempoDefault) {
                        mutableStateOf(pengaturan.jatuhTempoDefault.toString())
                    }

                    OutlinedTextField(
                        value = jatuhTempo,
                        onValueChange = { jatuhTempo = it },
                        label = { Text("Jatuh Tempo Bawaan (1–28)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            jatuhTempo.toIntOrNull()?.let {
                                viewModel.ubahJatuhTempoDefault(it)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Tanggal")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Aktifkan Pengingat Tagihan")
                        Switch(
                            checked = pengaturan.pengingatAktif,
                            onCheckedChange = {
                                viewModel.ubahPengingatAktif(it)
                            }
                        )
                    }

                    var hariSebelum by remember(pengaturan.hariSebelum) {
                        mutableStateOf(pengaturan.hariSebelum.toString())
                    }

                    OutlinedTextField(
                        value = hariSebelum,
                        onValueChange = { hariSebelum = it },
                        label = { Text("Hari Sebelum Jatuh Tempo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            hariSebelum.toIntOrNull()?.let {
                                viewModel.ubahHariSebelum(it)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Hari")
                    }

                    var jam by remember(pengaturan.jamNotifikasi) {
                        mutableStateOf(pengaturan.jamNotifikasi.toString())
                    }

                    OutlinedTextField(
                        value = jam,
                        onValueChange = { jam = it },
                        label = { Text("Jam Notifikasi (HH:mm)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            runCatching { LocalTime.parse(jam) }
                                .getOrNull()
                                ?.let { viewModel.ubahJamNotifikasi(it) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Jam")
                    }
                }
            }

            // B. TAMPILAN
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "B. Tampilan",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TombolTema(
                            label = "☀ Mode Terang",
                            terpilih = pengaturan.tema == TemaAplikasi.TERANG,
                            onClick = { viewModel.ubahTema(TemaAplikasi.TERANG) },
                            modifier = Modifier.weight(1f)
                        )
                        TombolTema(
                            label = "☾ Mode Gelap",
                            terpilih = pengaturan.tema == TemaAplikasi.GELAP,
                            onClick = { viewModel.ubahTema(TemaAplikasi.GELAP) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TombolTema(
                        label = "Ikuti Sistem",
                        terpilih = pengaturan.tema == TemaAplikasi.SISTEM,
                        onClick = { viewModel.ubahTema(TemaAplikasi.SISTEM) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // PESAN WHATSAPP (D-04, FR-37)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Pesan WhatsApp",
                        style = MaterialTheme.typography.titleMedium
                    )

                    var namaKos by remember(pengaturan.namaKos) {
                        mutableStateOf(pengaturan.namaKos)
                    }

                    OutlinedTextField(
                        value = namaKos,
                        onValueChange = { namaKos = it },
                        label = { Text("Nama Kos") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (namaKos.isNotBlank()) {
                                viewModel.ubahNamaKos(namaKos)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Nama Kos")
                    }

                    var templateSebelum by remember(pengaturan.templatePesanSebelumJatuhTempo) {
                        mutableStateOf(pengaturan.templatePesanSebelumJatuhTempo)
                    }

                    OutlinedTextField(
                        value = templateSebelum,
                        onValueChange = { templateSebelum = it },
                        label = { Text("Pesan Sebelum Jatuh Tempo") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )

                    Button(
                        onClick = { viewModel.ubahTemplateSebelumJatuhTempo(templateSebelum) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Pesan Sebelum Jatuh Tempo")
                    }

                    var templateMenunggak by remember(pengaturan.templatePesanMenunggak) {
                        mutableStateOf(pengaturan.templatePesanMenunggak)
                    }

                    OutlinedTextField(
                        value = templateMenunggak,
                        onValueChange = { templateMenunggak = it },
                        label = { Text("Pesan Tagihan Menunggak") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )

                    Button(
                        onClick = { viewModel.ubahTemplateMenunggak(templateMenunggak) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Pesan Menunggak")
                    }
                }
            }

            // C. MANAJEMEN DATA LOKAL (BACKUP & RESTORE)
            BackupCard(
                onPesanSukses = { pesan -> scope.launch { snackbarHostState.showSnackbar(pesan) } },
                onPesanError = { pesan -> scope.launch { snackbarHostState.showSnackbar(pesan) } },
            )

            // UJI PENGINGAT (hanya versi debug)
            if (BuildConfig.DEBUG) {
                Button(
                    onClick = { viewModel.ujiPengingatSekarang() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.aksi_uji_pengingat_debug))
                }
            }

            // D. INFORMASI APLIKASI
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "D. Informasi Aplikasi",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Nama Aplikasi")
                        Text("KostKu")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Versi")
                        Text(BuildConfig.VERSION_NAME)
                    }

                    Text(
                        "Aplikasi pencatatan kamar, penghuni, dan tagihan kos agar lebih mudah dikelola.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TombolTema(
    label: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (terpilih) warna.primary else warna.secondaryContainer,
            contentColor = if (terpilih) warna.onPrimary else warna.onSecondaryContainer
        )
    ) {
        Text(label)
    }
}