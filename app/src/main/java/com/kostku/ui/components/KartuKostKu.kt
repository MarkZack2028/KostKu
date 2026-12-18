package com.kostku.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuShape
import com.kostku.ui.theme.kostColors

/** Bayangan tipis desain (hitam 5%); `shadowElevation` bawaan Surface terlalu tebal. */
@Composable
fun Modifier.bayanganKartu(): Modifier {
    val warna = MaterialTheme.kostColors.bayangan
    return shadow(
        elevation = Dimens.ElevasiKartu,
        shape = KostKuShape.Kartu,
        clip = false,
        ambientColor = warna,
        spotColor = warna,
    )
}

/**
 * Kartu dasar desain KostKu: radius 16, border 1 (alfa 50%), bayangan 1. Padding dalam bawaan 17
 * (border 1 + padding 16 di Figma; border Surface tidak menambah inset). Dipakai semua layar agar tampilan kartu seragam.
 * Jika [onClick] diisi, seluruh kartu bisa diketuk.
 */
@Composable
fun KartuKostKu(
    modifier: Modifier = Modifier,
    warna: Color = MaterialTheme.colorScheme.surface,
    denganBorder: Boolean = true,
    paddingDalam: Dp = Dimens.PaddingKartu,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = if (denganBorder) BorderStroke(Dimens.TebalBorder, MaterialTheme.kostColors.borderKartu) else null
    val isi: @Composable () -> Unit = {
        Column(modifier = Modifier.padding(paddingDalam), content = content)
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.bayanganKartu(),
            shape = KostKuShape.Kartu,
            color = warna,
            border = border,
            content = isi,
        )
    } else {
        Surface(
            modifier = modifier.bayanganKartu(),
            shape = KostKuShape.Kartu,
            color = warna,
            border = border,
            content = isi,
        )
    }
}
