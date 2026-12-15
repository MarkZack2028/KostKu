package com.kostku.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.kostku.R
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuTheme

/** Layar sementara untuk rute yang belum dikerjakan pemilik fiturnya. */
@Composable
fun PlaceholderScreen(
    judul: String,
    fitur: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.MarginLayar),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.placeholder_layar, judul, fitur),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceholderScreenPreview() {
    KostKuTheme {
        PlaceholderScreen(judul = "Kamar", fitur = "F-01")
    }
}
