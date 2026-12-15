package com.kostku.di

import com.kostku.util.PenyediaTanggal
import com.kostku.util.PenyediaTanggalSistem
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Menghubungkan [PenyediaTanggal] ke jam sistem untuk aplikasi produksi. */
@Module
@InstallIn(SingletonComponent::class)
abstract class WaktuModule {
    @Binds
    @Singleton
    abstract fun bindPenyediaTanggal(impl: PenyediaTanggalSistem): PenyediaTanggal
}
