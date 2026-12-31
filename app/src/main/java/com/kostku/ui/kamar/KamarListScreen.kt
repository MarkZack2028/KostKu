package com.kostku.ui.kamar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kostku.R
import com.kostku.domain.model.FilterKamar
import com.kostku.domain.model.StatusKamar
import com.kostku.ui.base.UiEvent
import com.kostku.ui.tagihan.StatusTagihanBadge
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme
import com.kostku.util.formatRupiah

/**
 * Layar 2 Daftar Kamar (FR-01, US-01), bisa diganti ke tampilan [DenahKamar]. [pesanMasuk] adalah pesan dari layar lain,
 * misalnya setelah kamar disimpan atau dihapus, yang ditampilkan sebagai snackbar.
 */
@Composable
fun KamarListScreen(
    onTambahKamar: () -> Unit,
    onPilihKamar: (Long) -> Unit,
    pesanMasuk: String?,
    onPesanDitampilkan: () -> Unit,
    viewModel: KamarListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is UiEvent.TampilkanPesan) snackbarHostState.showSnackbar(event.pesan)
        }
    }
    LaunchedEffect(pesanMasuk) {
        pesanMasuk?.let { pesan ->
            onPesanDitampilkan()
            snackbarHostState.showSnackbar(pesan)
        }
    }

    KamarListContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onKueriBerubah = viewModel::ubahKueri,
        onFilterDipilih = viewModel::pilihFilter,
        onTampilanDipilih = viewModel::pilihTampilan,
        onTambahKamar = onTambahKamar,
        onPilihKamar = onPilihKamar,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KamarListContent(
    uiState: KamarListUiState,
    onKueriBerubah: (String) -> Unit,
    onFilterDipilih: (FilterKamar) -> Unit,
    onTambahKamar: () -> Unit,
    onPilihKamar: (Long) -> Unit,
    onTampilanDipilih: (TampilanKamar) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.judul_daftar_kamar)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!uiState.belumAdaKamar) {
                ExtendedFloatingActionButton(
                    onClick = onTambahKamar,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.aksi_tambah_kamar)) },
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (uiState.belumAdaKamar) {
                KamarKosong(onTambahKamar = onTambahKamar)
                return@Column
            }
            PilihanTampilan(terpilih = uiState.tampilan, onTampilanDipilih = onTampilanDipilih)
            KolomCariKamar(kueri = uiState.kueri, onKueriBerubah = onKueriBerubah)
            ChipFilterKamar(uiState = uiState, onFilterDipilih = onFilterDipilih)
            AnimatedVisibility(visible = !uiState.isLoading && uiState.daftar.isEmpty()) {
                Text(
                    text = stringResource(R.string.kamar_tidak_cocok),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(Dimens.MarginLayar),
                )
            }
            when (uiState.tampilan) {
                TampilanKamar.DAFTAR -> DaftarKamar(daftar = uiState.daftar, onPilihKamar = onPilihKamar)
                TampilanKamar.DENAH -> DenahKamar(
                    daftar = uiState.daftar,
                    jumlahPerStatus = uiState.jumlahPerStatusDenah,
                    onPilihKamar = onPilihKamar,
                )
            }
        }
    }
}

@Composable
private fun DaftarKamar(daftar: List<KamarItemUi>, onPilihKamar: (Long) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = Dimens.MarginLayar,
            end = Dimens.MarginLayar,
            bottom = Dimens.RuangBawahFab,
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(items = daftar, key = { it.id }) { item ->
            KartuKamar(
                item = item,
                onClick = { onPilihKamar(item.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihanTampilan(terpilih: TampilanKamar, onTampilanDipilih: (TampilanKamar) -> Unit) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Dimens.MarginLayar, end = Dimens.MarginLayar, bottom = Dimens.JarakKecil),
    ) {
        TampilanKamar.entries.forEachIndexed { indeks, tampilan ->
            SegmentedButton(
                selected = terpilih == tampilan,
                onClick = { onTampilanDipilih(tampilan) },
                shape = SegmentedButtonDefaults.itemShape(index = indeks, count = TampilanKamar.entries.size),
                label = {
                    Text(
                        stringResource(
                            when (tampilan) {
                                TampilanKamar.DAFTAR -> R.string.tampilan_daftar
                                TampilanKamar.DENAH -> R.string.tampilan_denah
                            },
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun KolomCariKamar(kueri: String, onKueriBerubah: (String) -> Unit) {
    OutlinedTextField(
        value = kueri,
        onValueChange = onKueriBerubah,
        placeholder = { Text(stringResource(R.string.cari_kamar)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (kueri.isNotEmpty()) {
                IconButton(onClick = { onKueriBerubah("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.hapus_pencarian))
                }
            }
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.MarginLayar),
    )
}

@Composable
private fun ChipFilterKamar(uiState: KamarListUiState, onFilterDipilih: (FilterKamar) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.JarakKecil),
        modifier = Modifier.padding(horizontal = Dimens.MarginLayar, vertical = Dimens.JarakKecil),
    ) {
        FilterKamar.entries.forEach { filter ->
            val label = when (filter) {
                FilterKamar.SEMUA -> stringResource(R.string.filter_semua, uiState.jumlahSemua)
                FilterKamar.TERISI -> stringResource(R.string.filter_terisi, uiState.jumlahTerisi)
                FilterKamar.KOSONG -> stringResource(R.string.filter_kosong, uiState.jumlahKosong)
            }
            FilterChip(
                selected = uiState.filter == filter,
                onClick = { onFilterDipilih(filter) },
                label = { Text(label) },
            )
        }
    }
}

@Composable
private fun KartuKamar(item: KamarItemUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.Jarak),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.nama_kamar, item.nomorKamar),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.tarif_per_bulan, item.tarifBulanan.formatRupiah()),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = item.namaPenghuni?.let { stringResource(R.string.penghuni_kamar, it) }
                        ?: stringResource(R.string.belum_ada_penghuni),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Dimens.JarakMini)) {
                StatusKamarBadge(status = item.status)
                item.statusTagihanTerburuk?.let { StatusTagihanBadge(status = it) }
            }
        }
    }
}

@Composable
private fun KamarKosong(onTambahKamar: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.Jarak, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.MarginLayar),
    ) {
        Text(stringResource(R.string.kamar_kosong_judul), style = MaterialTheme.typography.titleLarge)
        Text(
            text = stringResource(R.string.kamar_kosong_isi),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onTambahKamar) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(stringResource(R.string.aksi_tambah_kamar), modifier = Modifier.padding(start = Dimens.JarakKecil))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun KamarListPreview() {
    KostKuTheme {
        KamarListContent(
            uiState = KamarListUiState(
                isLoading = false,
                daftar = listOf(
                    KamarItemUi(1, "03", 800_000, StatusKamar.TERISI, "Rina"),
                    KamarItemUi(2, "04", 800_000, StatusKamar.KOSONG, null),
                ),
                jumlahSemua = 2,
                jumlahTerisi = 1,
                jumlahKosong = 1,
            ),
            onKueriBerubah = {},
            onFilterDipilih = {},
            onTambahKamar = {},
            onPilihKamar = {},
            onTampilanDipilih = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun KamarListKosongPreview() {
    KostKuTheme {
        KamarListContent(
            uiState = KamarListUiState(isLoading = false),
            onKueriBerubah = {},
            onFilterDipilih = {},
            onTambahKamar = {},
            onPilihKamar = {},
            onTampilanDipilih = {},
        )
    }
}
