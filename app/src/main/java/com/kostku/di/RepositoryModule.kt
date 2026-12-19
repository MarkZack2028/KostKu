package com.kostku.di

import com.kostku.data.local.PenyimpananFotoBuktiAndroid
import com.kostku.data.local.RoomTransactionRunner
import com.kostku.data.preferences.SettingsDataStore
import com.kostku.data.repository.BackupRepositoryImpl
import com.kostku.data.repository.KamarRepositoryImpl
import com.kostku.data.repository.PembayaranRepositoryImpl
import com.kostku.data.repository.PenghuniRepositoryImpl
import com.kostku.data.repository.TagihanRepositoryImpl
import com.kostku.domain.repository.BackupRepository
import com.kostku.domain.repository.KamarRepository
import com.kostku.domain.repository.PembayaranRepository
import com.kostku.domain.repository.PenghuniRepository
import com.kostku.domain.repository.PenyimpananFotoBukti
import com.kostku.domain.repository.SettingsRepository
import com.kostku.domain.repository.TagihanRepository
import com.kostku.domain.repository.TransactionRunner
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Menghubungkan setiap interface repository ke implementasi Room atau DataStore. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindKamarRepository(impl: KamarRepositoryImpl): KamarRepository

    @Binds
    @Singleton
    abstract fun bindPenghuniRepository(impl: PenghuniRepositoryImpl): PenghuniRepository

    @Binds
    @Singleton
    abstract fun bindTagihanRepository(impl: TagihanRepositoryImpl): TagihanRepository

    @Binds
    @Singleton
    abstract fun bindPembayaranRepository(impl: PembayaranRepositoryImpl): PembayaranRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsDataStore): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRunner(impl: RoomTransactionRunner): TransactionRunner

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository

    @Binds
    @Singleton
    abstract fun bindPenyimpananFotoBukti(impl: PenyimpananFotoBuktiAndroid): PenyimpananFotoBukti
}