package com.kostku.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kostku.ui.navigation.KostKuNavHost
import com.kostku.ui.navigation.Screen
import com.kostku.ui.navigation.TabUtama
import com.kostku.ui.theme.Dimens
import com.kostku.ui.theme.kostColors

/** Kerangka aplikasi: Scaffold dengan bottom navigation yang hanya tampil di tab utama. */
@Composable
fun KostKuRoot(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    intentNavTo: String? = null,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destinasi = backStackEntry?.destination
    val tampilkanBottomBar = destinasi?.route in TabUtama.semuaRute

    LaunchedEffect(intentNavTo) {
        if (intentNavTo == "tagihan") {
            navController.navigate(Screen.Tagihan.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (tampilkanBottomBar) {
                Column {
                    HorizontalDivider(thickness = Dimens.TebalBorder, color = MaterialTheme.kostColors.borderNavigasi)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = Dimens.TanpaElevasi,
                    ) {
                        TabUtama.entries.forEach { tab ->
                            val terpilih = destinasi?.hierarchy?.any { it.route == tab.screen.route } == true
                            NavigationBarItem(
                                selected = terpilih,
                                onClick = {
                                    navController.navigate(tab.screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.ikon, contentDescription = null) },
                                label = {
                                    Text(stringResource(tab.labelRes), style = MaterialTheme.typography.labelMedium)
                                },
                                // Desain: tab aktif hijau primer tanpa indikator pil, tab lain abu sekunder.
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        KostKuNavHost(
            navController = navController,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
    }
}
