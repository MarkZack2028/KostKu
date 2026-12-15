package com.kostku.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.kostku.R

/**
 * Lima tab bottom navigation sesuai desain: Beranda, Kamar, Tagihan, Laporan, Pengaturan.
 * Ikon sementara dari material-icons-core sampai ikon desain tersedia.
 */
enum class TabUtama(
    val screen: Screen,
    @param:StringRes val labelRes: Int,
    val ikon: ImageVector,
) {
    BERANDA(Screen.Beranda, R.string.tab_beranda, Icons.Filled.Home),
    KAMAR(Screen.Kamar, R.string.tab_kamar, Icons.Filled.AccountBox),
    TAGIHAN(Screen.Tagihan, R.string.tab_tagihan, Icons.AutoMirrored.Filled.List),
    REKAP(Screen.Rekap, R.string.tab_laporan, Icons.Filled.DateRange),
    PENGATURAN(Screen.Pengaturan, R.string.tab_pengaturan, Icons.Filled.Settings),
    ;

    companion object {
        val semuaRute: Set<String> = entries.map { it.screen.route }.toSet()
    }
}
