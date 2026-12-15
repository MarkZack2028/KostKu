package com.kostku.data.fake

import com.kostku.domain.model.Pengaturan
import com.kostku.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Implementasi [SettingsRepository] di memori untuk unit test dan preview Compose. */
class FakeSettingsRepository(awal: Pengaturan = Pengaturan()) : SettingsRepository {
    private val data = MutableStateFlow(awal)

    override val pengaturan: Flow<Pengaturan> = data.asStateFlow()

    override suspend fun perbarui(transform: (Pengaturan) -> Pengaturan) = data.update(transform)
}
