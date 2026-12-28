
package com.kostku.ui.notifikasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.domain.model.StatusTagihan
import com.kostku.domain.usecase.ItemPengingat
import com.kostku.util.formatPeriode
import com.kostku.util.formatRupiah

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NotifikasiScreen(
    onKembali: () -> Unit,
    viewModel: NotifikasiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifikasi") },
                navigationIcon = {
                    TextButton(onClick = onKembali) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Semua Notifikasi",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Informasi pengingat tagihan KostKu.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.sedangMemuat -> {
                    CircularProgressIndicator()
                }

                uiState.gagalMemuat -> {
                    Text("Notifikasi gagal dimuat.")
                    TextButton(onClick = viewModel::muatNotifikasi) {
                        Text("Coba Lagi")
                    }
                }

                uiState.daftarPengingat.isEmpty() -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Belum ada notifikasi")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Belum ada tagihan yang mendekati jatuh tempo " +
                                        "atau sudah menunggak."
                            )
                        }
                    }
                }

                else -> {
                    Text(
                        text = "${uiState.daftarPengingat.size} pengingat tagihan",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.daftarPengingat) { item ->
                            ItemNotifikasi(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemNotifikasi(item: ItemPengingat) {
    val statusText = when (item.status) {
        StatusTagihan.MENUNGGAK -> "Tagihan menunggak"
        StatusTagihan.BELUM -> "Mendekati jatuh tempo"
        StatusTagihan.LUNAS -> "Lunas"
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("Penghuni: ${item.namaPenghuni}")
            Text("Kamar: ${item.nomorKamar ?: "-"}")
            Text("Periode: ${item.periode.formatPeriode()}")
            Text("Sisa tagihan: ${item.sisa.formatRupiah()}")
        }
    }
}
