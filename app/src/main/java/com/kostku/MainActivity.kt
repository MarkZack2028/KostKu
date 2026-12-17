package com.kostku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kostku.ui.KostKuRoot
import com.kostku.ui.theme.KostKuTheme
import com.kostku.worker.PenjadwalTagihanBerkala
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var penjadwalTagihanBerkala: PenjadwalTagihanBerkala

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KostKuTheme {
                KostKuRoot()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // F-11: periksa tagihan berkala setiap aplikasi dibuka (FR-27).
        penjadwalTagihanBerkala.jalankanSekarang()
    }
}
