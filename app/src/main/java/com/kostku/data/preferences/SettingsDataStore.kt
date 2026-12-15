package com.kostku.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.kostku.domain.model.Pengaturan
import com.kostku.domain.model.TemaAplikasi
import com.kostku.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

/** Implementasi [SettingsRepository] berbasis DataStore Preferences. */
@Singleton
class SettingsDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val pengaturan: Flow<Pengaturan> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { it.toPengaturan() }

    override suspend fun perbarui(transform: (Pengaturan) -> Pengaturan) {
        dataStore.edit { prefs ->
            val baru = transform(prefs.toPengaturan())
            prefs[Keys.JATUH_TEMPO_DEFAULT] = baru.jatuhTempoDefault
            prefs[Keys.PENGINGAT_AKTIF] = baru.pengingatAktif
            prefs[Keys.HARI_SEBELUM] = baru.hariSebelum
            prefs[Keys.JAM_NOTIFIKASI] = baru.jamNotifikasi.toString()
            prefs[Keys.TEMA] = baru.tema.name
            prefs[Keys.NAMA_KOS] = baru.namaKos
            prefs[Keys.TEMPLATE_SEBELUM_JATUH_TEMPO] = baru.templatePesanSebelumJatuhTempo
            prefs[Keys.TEMPLATE_MENUNGGAK] = baru.templatePesanMenunggak
        }
    }

    private fun Preferences.toPengaturan(): Pengaturan {
        val bawaan = Pengaturan()
        return Pengaturan(
            jatuhTempoDefault = this[Keys.JATUH_TEMPO_DEFAULT] ?: bawaan.jatuhTempoDefault,
            pengingatAktif = this[Keys.PENGINGAT_AKTIF] ?: bawaan.pengingatAktif,
            hariSebelum = this[Keys.HARI_SEBELUM] ?: bawaan.hariSebelum,
            jamNotifikasi = this[Keys.JAM_NOTIFIKASI]?.let(LocalTime::parse) ?: bawaan.jamNotifikasi,
            tema = this[Keys.TEMA]
                ?.let { nama -> TemaAplikasi.entries.firstOrNull { it.name == nama } }
                ?: bawaan.tema,
            namaKos = this[Keys.NAMA_KOS] ?: bawaan.namaKos,
            templatePesanSebelumJatuhTempo =
                this[Keys.TEMPLATE_SEBELUM_JATUH_TEMPO] ?: bawaan.templatePesanSebelumJatuhTempo,
            templatePesanMenunggak = this[Keys.TEMPLATE_MENUNGGAK] ?: bawaan.templatePesanMenunggak,
        )
    }

    private object Keys {
        val JATUH_TEMPO_DEFAULT = intPreferencesKey("jatuh_tempo_default")
        val PENGINGAT_AKTIF = booleanPreferencesKey("pengingat_aktif")
        val HARI_SEBELUM = intPreferencesKey("hari_sebelum")
        val JAM_NOTIFIKASI = stringPreferencesKey("jam_notifikasi")
        val TEMA = stringPreferencesKey("tema")
        val NAMA_KOS = stringPreferencesKey("nama_kos")
        val TEMPLATE_SEBELUM_JATUH_TEMPO = stringPreferencesKey("template_pesan_sebelum_jatuh_tempo")
        val TEMPLATE_MENUNGGAK = stringPreferencesKey("template_pesan_menunggak")
    }
}
