package com.kostku.di

import com.kostku.worker.JadwalPengingat
import com.kostku.worker.PenjadwalPengingat
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Menghubungkan [JadwalPengingat] ke implementasi WorkManager. */
@Module
@InstallIn(SingletonComponent::class)
abstract class PengingatModule {
    @Binds
    abstract fun bindJadwalPengingat(impl: PenjadwalPengingat): JadwalPengingat
}
