package com.kostku.ui.pengaturan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kostku.BuildConfig
import com.kostku.R
import com.kostku.ui.base.UiEvent
import com.kostku.ui.theme.Dimens
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaturanScreen(
    viewModel: PengaturanViewModel = hiltViewModel(),
    pesanMasuk: String? = null,
    onPesanDitampilkan: () -> Unit = {},
    onBukaBackup: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is UiEvent.TampilkanPesan -> snackbarHostState.showSnackbar(event.pesan)
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_pengaturan)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Dimens.MarginLayar),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.placeholder_layar, stringResource(R.string.tab_pengaturan), "F-08"),
                modifier = Modifier.padding(bottom = Dimens.Jarak),
            )

            Button(onClick = onBukaBackup) {
                Text(stringResource(R.string.judul_backup))
            }

            if (BuildConfig.DEBUG) {
                Button(
                    onClick = { viewModel.ujiPengingatSekarang() },
                    modifier = Modifier.padding(top = Dimens.Jarak),
                ) {
                    Text(stringResource(R.string.aksi_uji_pengingat_debug))
                }
            }
        }
    }
}
