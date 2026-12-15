package com.kostku.di

import android.content.Context
import androidx.room.Room
import com.kostku.data.local.KostDatabase
import com.kostku.data.local.dao.AlokasiPembayaranDao
import com.kostku.data.local.dao.KamarDao
import com.kostku.data.local.dao.PembayaranDao
import com.kostku.data.local.dao.PenghuniDao
import com.kostku.data.local.dao.TagihanDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideKostDatabase(@ApplicationContext context: Context): KostDatabase =
        Room.databaseBuilder(context, KostDatabase::class.java, KostDatabase.NAMA_DATABASE).build()

    @Provides
    fun provideKamarDao(db: KostDatabase): KamarDao = db.kamarDao()

    @Provides
    fun providePenghuniDao(db: KostDatabase): PenghuniDao = db.penghuniDao()

    @Provides
    fun provideTagihanDao(db: KostDatabase): TagihanDao = db.tagihanDao()

    @Provides
    fun providePembayaranDao(db: KostDatabase): PembayaranDao = db.pembayaranDao()

    @Provides
    fun provideAlokasiPembayaranDao(db: KostDatabase): AlokasiPembayaranDao = db.alokasiPembayaranDao()
}
