package com.kostku.domain.repository

import com.kostku.domain.model.Pengaturan
import kotlinx.coroutines.flow.Flow

/** Kontrak pengaturan aplikasi (DataStore). */
interface SettingsRepository {
    val pengaturan: Flow<Pengaturan>

    /** Mengubah pengaturan dengan fungsi [transform], misalnya `perbarui { it.copy(hariSebelum = 5) }`. */
    suspend fun perbarui(transform: (Pengaturan) -> Pengaturan)
}
