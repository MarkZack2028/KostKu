package com.kostku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kostku.R
import com.kostku.ui.components.PlaceholderScreen

/**
 * Peta semua rute. File bersama: setiap pemilik fitur mengganti PlaceholderScreen miliknya
 * dengan layar sebenarnya, tanpa mengubah rute fitur lain.
 */
@Composable
fun KostKuNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Beranda.route,
        modifier = modifier,
    ) {
        composable(Screen.Beranda.route) {
            PlaceholderScreen(stringResource(R.string.tab_beranda), "Beranda")
        }
        composable(Screen.Kamar.route) {
            PlaceholderScreen(stringResource(R.string.tab_kamar), "F-01")
        }
        composable(Screen.Tagihan.route) {
            PlaceholderScreen(stringResource(R.string.tab_tagihan), "F-04")
        }
        composable(Screen.Rekap.route) {
            PlaceholderScreen(stringResource(R.string.judul_laporan), "F-07")
        }
        composable(Screen.Pengaturan.route) {
            PlaceholderScreen(stringResource(R.string.tab_pengaturan), "F-08")
        }
        composable(
            route = Screen.DetailKamar.route,
            arguments = listOf(navArgument(Screen.DetailKamar.ARG_KAMAR_ID) { type = NavType.LongType }),
        ) {
            PlaceholderScreen(stringResource(R.string.judul_detail_kamar), "F-01")
        }
        composable(
            route = Screen.FormKamar.route,
            arguments = listOf(
                navArgument(Screen.FormKamar.ARG_KAMAR_ID) {
                    type = NavType.LongType
                    defaultValue = Screen.FormKamar.KAMAR_BARU
                },
            ),
        ) {
            PlaceholderScreen(stringResource(R.string.judul_form_kamar), "F-01")
        }
        composable(
            route = Screen.CheckIn.route,
            arguments = listOf(navArgument(Screen.CheckIn.ARG_KAMAR_ID) { type = NavType.LongType }),
        ) {
            PlaceholderScreen(stringResource(R.string.judul_check_in), "F-02")
        }
        composable(
            route = Screen.DetailPenghuni.route,
            arguments = listOf(navArgument(Screen.DetailPenghuni.ARG_PENGHUNI_ID) { type = NavType.LongType }),
        ) {
            PlaceholderScreen(stringResource(R.string.judul_detail_penghuni), "F-02")
        }
        composable(
            route = Screen.CatatPembayaran.route,
            arguments = listOf(navArgument(Screen.CatatPembayaran.ARG_PENGHUNI_ID) { type = NavType.LongType }),
        ) {
            PlaceholderScreen(stringResource(R.string.judul_catat_pembayaran), "F-03")
        }
        composable(
            route = Screen.DetailPembayaran.route,
            arguments = listOf(navArgument(Screen.DetailPembayaran.ARG_PEMBAYARAN_ID) { type = NavType.LongType }),
        ) {
            PlaceholderScreen(stringResource(R.string.judul_detail_pembayaran), "F-03, F-06")
        }
        composable(Screen.Backup.route) {
            PlaceholderScreen(stringResource(R.string.judul_backup), "F-10")
        }
    }
}
