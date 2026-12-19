package com.kostku

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.kostku.ui.KostKuRoot
import com.kostku.ui.theme.KostKuTheme
import com.kostku.worker.PenjadwalTagihanBerkala
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.TemaAplikasi
import com.kostku.domain.repository.SettingsRepository
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var penjadwalTagihanBerkala: PenjadwalTagihanBerkala
    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Handle permission result gracefully without crashing if denied
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val navigateTo = intent?.getStringExtra("navigate_to")


        setContent {
            val pengaturan by settingsRepository.pengaturan.collectAsState(
                initial = Pengaturan()
            )

            val darkTheme = when (pengaturan.tema) {
                TemaAplikasi.SISTEM -> isSystemInDarkTheme()
                TemaAplikasi.TERANG -> false
                TemaAplikasi.GELAP -> true
            }

            KostKuTheme(darkTheme = darkTheme) {
                KostKuRoot(intentNavTo = navigateTo)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // F-11: periksa tagihan berkala setiap aplikasi dibuka (FR-27).
        penjadwalTagihanBerkala.jalankanSekarang()
    }
}
