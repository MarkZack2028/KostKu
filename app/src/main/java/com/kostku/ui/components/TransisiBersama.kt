package com.kostku.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.kostku.ui.theme.KostKuShape

/** Dua cakupan yang dibutuhkan transisi elemen bersama antarlayar. */
@OptIn(ExperimentalSharedTransitionApi::class)
private class CakupanTransisi(
    val transisi: SharedTransitionScope,
    val visibilitas: AnimatedVisibilityScope,
)

private val LocalCakupanTransisi = staticCompositionLocalOf<CakupanTransisi?> { null }

/** Membuat [content] (satu layar di NavHost) bisa memakai [batasBersama]. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SediakanTransisiBersama(
    transisi: SharedTransitionScope,
    visibilitas: AnimatedVisibilityScope,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalCakupanTransisi provides CakupanTransisi(transisi, visibilitas),
        content = content,
    )
}

/**
 * Menandai elemen yang berubah menjadi elemen lain ber-[kunci] sama di layar tujuan, sehingga
 * tampak membesar atau mengecil. Di luar NavHost (preview, tes) modifier ini tidak berefek.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.batasBersama(kunci: String): Modifier {
    val cakupan = LocalCakupanTransisi.current ?: return this
    return with(cakupan.transisi) {
        this@batasBersama.sharedBounds(
            sharedContentState = rememberSharedContentState(key = kunci),
            animatedVisibilityScope = cakupan.visibilitas,
            clipInOverlayDuringTransition = OverlayClip(KostKuShape.Kartu),
        )
    }
}
