package com.kostku.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Bentuk dari Figma (DESIGN.md §2): kartu 16, kontrol 12, badge/chip/tombol bulat penuh. */
object KostKuShape {
    /** Kartu, bagian ringkasan, kartu aksi cepat. */
    val Kartu = RoundedCornerShape(16.dp)

    /** Input, tombol, kartu ringkasan kecil, kotak ikon, tombol di footer kartu. */
    val Kontrol = RoundedCornerShape(12.dp)

    /** Badge status, chip filter, tombol bulat (kembali, lonceng), avatar ikon. */
    val Pil = RoundedCornerShape(percent = 50)
}

internal val KostKuShapes = Shapes(
    extraSmall = KostKuShape.Kontrol,
    small = KostKuShape.Kontrol,
    medium = KostKuShape.Kartu,
    large = KostKuShape.Kartu,
    extraLarge = KostKuShape.Kartu,
)
