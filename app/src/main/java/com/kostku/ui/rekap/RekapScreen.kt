
package com.kostku.ui.rekap

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.kostku.R
import com.kostku.ui.base.UiEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.ui.theme.Dimens
import com.kostku.util.formatRupiah
import com.kostku.util.formatTanggal
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val HijauKost = Color(0xFF16845B)
private val HijauMuda = Color(0xFFE8F5EF)
private val AbuAbu = Color(0xFF777777)
private val LatarAbu = Color(0xFFF6F8F7)

@Composable
fun RekapScreen(
    viewModel: RekapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingCsv by remember { mutableStateOf<String?>(null) }

    val launcherBuatCsv = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? ->
        val isi = pendingCsv
        pendingCsv = null
        if (uri != null && isi != null) {
            val berhasil = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(isi.toByteArray(Charsets.UTF_8))
                } != null
            }.getOrDefault(false)
            viewModel.laporkanHasilEkspor(berhasil)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is UiEvent.TampilkanPesan) {
                snackbarHostState.showSnackbar(event.pesan)
            }
        }
    }

    RekapContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onPilihBulan = viewModel::pilihBulan,
        onUbahUrutan = viewModel::ubahUrutan,
        onEksporCsv = {
            val (namaBerkas, isiCsv) = viewModel.siapkanCsv()
            pendingCsv = isiCsv
            launcherBuatCsv.launch(namaBerkas)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekapContent(
    uiState: RekapUiState,
    onPilihBulan: (YearMonth) -> Unit,
    onUbahUrutan: () -> Unit,
    onEksporCsv: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Laporan Pemasukan",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        containerColor = LatarAbu
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                PemilihBulan(
                    bulan = uiState.bulan,
                    onPilihBulan = onPilihBulan
                )
            }

            item {
                RingkasanPemasukan(uiState)
            }

            item {
                StatistikTambahan(uiState)
            }

            item {
                GrafikPemasukan(uiState.grafikPemasukan)
            }

            item {
                OutlinedButton(
                    onClick = onEksporCsv,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.UkuranSentuhMinimum),
                ) {
                    Text(stringResource(R.string.aksi_ekspor_csv))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rincian Transaksi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedButton(
                        onClick = onUbahUrutan
                    ) {
                        Text(
                            if (uiState.urutTerbesar) {
                                "Terbesar ↓"
                            } else {
                                "Terkecil ↑"
                            }
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                item {
                    Text(
                        text = "Memuat data...",
                        modifier = Modifier.padding(16.dp),
                        color = AbuAbu
                    )
                }
            } else if (uiState.daftarPembayaran.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada transaksi",
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Belum ada pembayaran pada periode ini.",
                                color = AbuAbu,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.daftarPembayaran,
                    key = { it.id }
                ) { pembayaran ->
                    KartuTransaksi(pembayaran)
                }
            }
        }
    }
}

@Composable
private fun PemilihBulan(
    bulan: YearMonth,
    onPilihBulan: (YearMonth) -> Unit
) {
    var bulanTerbuka by remember { mutableStateOf(false) }
    var tahunTerbuka by remember { mutableStateOf(false) }

    val locale = Locale("id", "ID")
    val namaBulan = bulan.month.getDisplayName(
        TextStyle.FULL,
        locale
    ).replaceFirstChar { it.uppercase(locale) }

    val tahunSekarang = YearMonth.now().year
    val daftarTahun = (tahunSekarang - 5..tahunSekarang + 1).toList()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Periode Laporan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { bulanTerbuka = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(namaBulan)
                    }

                    DropdownMenu(
                        expanded = bulanTerbuka,
                        onDismissRequest = { bulanTerbuka = false }
                    ) {
                        java.time.Month.values().forEach { itemBulan ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        itemBulan.getDisplayName(
                                            TextStyle.FULL,
                                            locale
                                        ).replaceFirstChar {
                                            it.uppercase(locale)
                                        }
                                    )
                                },
                                onClick = {
                                    onPilihBulan(
                                        YearMonth.of(
                                            bulan.year,
                                            itemBulan
                                        )
                                    )
                                    bulanTerbuka = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { tahunTerbuka = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(bulan.year.toString())
                    }

                    DropdownMenu(
                        expanded = tahunTerbuka,
                        onDismissRequest = { tahunTerbuka = false }
                    ) {
                        daftarTahun.forEach { tahun ->
                            DropdownMenuItem(
                                text = { Text(tahun.toString()) },
                                onClick = {
                                    onPilihBulan(
                                        YearMonth.of(
                                            tahun,
                                            bulan.month
                                        )
                                    )
                                    tahunTerbuka = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RingkasanPemasukan(
    uiState: RekapUiState
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = HijauKost
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Total Pemasukan",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = uiState.totalPemasukan.formatRupiah(),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Total pemasukan bulan terpilih",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun StatistikTambahan(
    uiState: RekapUiState
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sisa Tagihan",
                    color = AbuAbu,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = uiState.totalSisaTagihan.formatRupiah(),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Total Transaksi",
                    color = AbuAbu,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "${uiState.totalTransaksi} transaksi",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun GrafikPemasukan(
    data: List<GrafikPemasukanUi>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Grafik Pemasukan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (data.isEmpty()) {
                Text(
                    text = "Belum ada data grafik.",
                    color = AbuAbu
                )
            } else {
                val nilaiMaksimal = data.maxOfOrNull { it.total }
                    ?.coerceAtLeast(1L) ?: 1L

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    data.forEach { item ->
                        val tinggi = (
                                item.total.toFloat() /
                                        nilaiMaksimal.toFloat()
                                ).coerceIn(0f, 1f)

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height((110f * tinggi).coerceAtLeast(4f).dp)
                                    .background(
                                        color = HijauKost,
                                        shape = RoundedCornerShape(
                                            topStart = 6.dp,
                                            topEnd = 6.dp
                                        )
                                    )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = item.bulan.month.getDisplayName(
                                    TextStyle.SHORT,
                                    Locale("id", "ID")
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = AbuAbu
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuTransaksi(
    pembayaran: PembayaranRekapUi
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pembayaran.nominal.formatRupiah(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HijauKost
                )

                Box(
                    modifier = Modifier
                        .background(
                            HijauMuda,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        )
                ) {
                    Text(
                        text = pembayaran.metode.name,
                        color = HijauKost,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = pembayaran.tanggalBayar.formatTanggal(),
                color = AbuAbu,
                style = MaterialTheme.typography.bodySmall
            )

            pembayaran.catatan?.let { catatan ->
                Text(
                    text = "Catatan: $catatan",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (pembayaran.rincian.isNotEmpty()) {
                Divider(color = LatarAbu)

                Text(
                    text = "Data Penghuni",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                pembayaran.rincian.forEach { rincian ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = rincian.namaPenghuni,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = "Kamar ${rincian.nomorKamar}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AbuAbu
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = rincian.nominal.formatRupiah(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
