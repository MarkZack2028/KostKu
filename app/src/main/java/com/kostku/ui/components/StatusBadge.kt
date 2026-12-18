package com.kostku.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.KostKuShape

/**
 * Badge status yang dipakai bersama (kamar, tagihan). Status selalu ditulis sebagai teks,
 * tidak hanya warna (aksesibilitas). Perubahan warna dianimasikan.
 */
@Composable
fun StatusBadge(
    teks: String,
    warnaLatar: Color,
    warnaTeks: Color,
    modifier: Modifier = Modifier,
) {
    val latar by animateColorAsState(targetValue = warnaLatar, label = "warnaLatarBadge")
    val konten by animateColorAsState(targetValue = warnaTeks, label = "warnaTeksBadge")
    Text(
        text = teks,
        color = konten,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .background(latar, KostKuShape.Pil)
            .padding(horizontal = Dimens.JarakSedang, vertical = Dimens.JarakMini),
    )
}
