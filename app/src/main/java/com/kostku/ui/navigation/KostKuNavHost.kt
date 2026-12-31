package com.kostku.ui.navigation

import com.kostku.ui.pembayaran.DetailPembayaranScreen
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kostku.R
import com.kostku.ui.beranda.BerandaScreen
import com.kostku.ui.components.PlaceholderScreen
import com.kostku.ui.components.SediakanTransisiBersama
import com.kostku.ui.components.batasBersama
import com.kostku.ui.kamar.DetailKamarScreen
import com.kostku.ui.kamar.FormKamarScreen
import com.kostku.ui.kamar.KamarListScreen
import com.kostku.ui.kamar.kunciTransisiKamar
import com.kostku.ui.pembayaran.CatatPembayaranScreen
import com.kostku.ui.pengaturan.PengaturanScreen
import com.kostku.ui.rekap.RekapScreen
import com.kostku.ui.penghuni.CheckInScreen
import com.kostku.ui.penghuni.CheckOutScreen
import com.kostku.ui.penghuni.DetailPenghuniScreen
import com.kostku.ui.tagihan.TagihanScreen
import com.kostku.ui.notifikasi.NotifikasiScreen
import com.kostku.ui.whatsapp.PratinjauWhatsAppScreen
import com.kostku.ui.theme.Dimens

/**
 * Peta semua rute. File bersama: setiap pemilik fitur mengganti PlaceholderScreen miliknya
 * dengan layar sebenarnya, tanpa mengubah rute fitur lain.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun KostKuNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    // Pembungkus ini memungkinkan kotak di denah kamar membesar menjadi layar Detail Kamar.
    SharedTransitionLayout(modifier = modifier) {
        PetaRute(navController = navController, transisi = this)
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun PetaRute(
    navController: NavHostController,
    transisi: SharedTransitionScope,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Beranda.route,
        modifier = modifier,
    ) {
        composable(Screen.Beranda.route) {
            BerandaScreen(
                onBukaPengingat = { navController.navigate(Screen.Notifikasi.route) },
                onTambahKamar = { navController.navigate(Screen.FormKamar.buatRute()) },
                onKeDaftarKamar = { navController.keTab(Screen.Kamar) },
                onKeTagihan = { navController.keTab(Screen.Tagihan) },
                onKeLaporan = { navController.keTab(Screen.Rekap) },
                onPilihPenghuni = { penghuniId -> navController.navigate(Screen.DetailPenghuni.buatRute(penghuniId)) },
            )
        }
        composable(Screen.Notifikasi.route) {
            NotifikasiScreen(
                onKembali = { navController.popBackStack() },
            )
        }
        composable(Screen.Kamar.route) { entry ->
            val pesan by entry.pesanMasuk()
            SediakanTransisiBersama(transisi, this) {
                KamarListScreen(
                    onTambahKamar = { navController.navigate(Screen.FormKamar.buatRute()) },
                    onPilihKamar = { kamarId -> navController.navigate(Screen.DetailKamar.buatRute(kamarId)) },
                    pesanMasuk = pesan,
                    onPesanDitampilkan = { entry.hapusPesanMasuk() },
                )
            }
        }
        composable(Screen.Tagihan.route) {
            TagihanScreen(
                onPilihPenghuni = { penghuniId -> navController.navigate(Screen.DetailPenghuni.buatRute(penghuniId)) },
                onKirimWhatsApp = { tagihanId -> navController.navigate(Screen.PratinjauWhatsApp.buatRute(tagihanId)) },
            )
        }
        composable(
            route = Screen.PratinjauWhatsApp.route,
            arguments = listOf(navArgument(Screen.PratinjauWhatsApp.ARG_TAGIHAN_ID) { type = NavType.LongType }),
        ) {
            PratinjauWhatsAppScreen(
                onKembali = { navController.popBackStack() },
                onLengkapiNomor = { penghuniId -> navController.navigate(Screen.DetailPenghuni.buatRute(penghuniId)) },
            )
        }
        composable(Screen.Rekap.route) {
            RekapScreen()
        }
        composable(Screen.Pengaturan.route) {
            PengaturanScreen()
        }
        composable(
            route = Screen.DetailKamar.route,
            arguments = listOf(navArgument(Screen.DetailKamar.ARG_KAMAR_ID) { type = NavType.LongType }),
        ) { entry ->
            val pesan by entry.pesanMasuk()
            val kamarId = requireNotNull(entry.arguments?.getLong(Screen.DetailKamar.ARG_KAMAR_ID)) {
                "Argumen ${Screen.DetailKamar.ARG_KAMAR_ID} wajib ada untuk membuka detail kamar."
            }
            SediakanTransisiBersama(transisi, this) {
                DetailKamarScreen(
                    onKembali = { navController.popBackStack() },
                    onUbahKamar = { kamarId -> navController.navigate(Screen.FormKamar.buatRute(kamarId)) },
                    onCheckIn = { kamarId -> navController.navigate(Screen.CheckIn.buatRute(kamarId)) },
                    onCheckOut = { penghuniId -> navController.navigate(Screen.CheckOut.buatRute(penghuniId)) },
                    onLihatPenghuni = { penghuniId -> navController.navigate(Screen.DetailPenghuni.buatRute(penghuniId)) },
                    onSelesaiHapus = { pesanSelesai -> navController.kembaliDenganPesan(pesanSelesai) },
                    pesanMasuk = pesan,
                    onPesanDitampilkan = { entry.hapusPesanMasuk() },
                    modifier = Modifier.batasBersama(kunciTransisiKamar(kamarId)),
                )
            }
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
            FormKamarScreen(
                onKembali = { navController.popBackStack() },
                onSelesai = { pesanSelesai -> navController.kembaliDenganPesan(pesanSelesai) },
            )
        }
        composable(
            route = Screen.CheckIn.route,
            arguments = listOf(navArgument(Screen.CheckIn.ARG_KAMAR_ID) { type = NavType.LongType }),
        ) {
            CheckInScreen(
                onKembali = { navController.popBackStack() },
                onSelesai = { pesanSelesai -> navController.kembaliDenganPesan(pesanSelesai) },
            )
        }
        composable(
            route = Screen.CheckOut.route,
            arguments = listOf(navArgument(Screen.CheckOut.ARG_PENGHUNI_ID) { type = NavType.LongType }),
        ) {
            CheckOutScreen(
                onKembali = { navController.popBackStack() },
                onSelesai = { pesanSelesai -> navController.kembaliDenganPesan(pesanSelesai) },
            )
        }
        composable(
            route = Screen.DetailPenghuni.route,
            arguments = listOf(navArgument(Screen.DetailPenghuni.ARG_PENGHUNI_ID) { type = NavType.LongType }),
        ) { entry ->
            val pesan by entry.pesanMasuk()
            DetailPenghuniScreen(
                onKembali = { navController.popBackStack() },
                onCheckOut = { penghuniId -> navController.navigate(Screen.CheckOut.buatRute(penghuniId)) },
                onCatatPembayaran = { penghuniId -> navController.navigate(Screen.CatatPembayaran.buatRute(penghuniId)) },
                onPilihPembayaran = { pembayaranId -> navController.navigate(Screen.DetailPembayaran.buatRute(pembayaranId)) },
                pesanMasuk = pesan,
                onPesanDitampilkan = { entry.hapusPesanMasuk() },
            )
        }
        composable(
            route = Screen.CatatPembayaran.route,
            arguments = listOf(navArgument(Screen.CatatPembayaran.ARG_PENGHUNI_ID) { type = NavType.LongType }),
        ) {
            CatatPembayaranScreen(
                onKembali = { navController.popBackStack() },
                onSelesai = { pesanSelesai -> navController.kembaliDenganPesan(pesanSelesai) },
            )
        }
        composable(Screen.DetailPembayaran.route,
            arguments = listOf(navArgument(Screen.DetailPembayaran.ARG_PEMBAYARAN_ID) { type = NavType.LongType }),
        ) {
            DetailPembayaranScreen(
                onKembali = { navController.popBackStack() },
            )
        }
    }
}

/** Pindah ke tab utama dengan cara yang sama seperti bottom navigation (status tab tersimpan). */
private fun NavHostController.keTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Kunci SavedStateHandle untuk pesan yang dibawa saat kembali ke layar sebelumnya. */
private const val KUNCI_PESAN = "pesan_masuk"

/** Kembali ke layar sebelumnya sambil membawa [pesan] untuk ditampilkan sebagai snackbar di sana. */
private fun NavHostController.kembaliDenganPesan(pesan: String) {
    previousBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN, pesan)
    popBackStack()
}

@Composable
private fun NavBackStackEntry.pesanMasuk(): State<String?> =
    savedStateHandle.getStateFlow<String?>(KUNCI_PESAN, null).collectAsStateWithLifecycle()

private fun NavBackStackEntry.hapusPesanMasuk() {
    savedStateHandle[KUNCI_PESAN] = null
}
