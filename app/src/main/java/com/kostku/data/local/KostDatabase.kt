package com.kostku.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kostku.data.local.dao.AlokasiPembayaranDao
import com.kostku.data.local.dao.KamarDao
import com.kostku.data.local.dao.PembayaranDao
import com.kostku.data.local.dao.PenghuniDao
import com.kostku.data.local.dao.TagihanDao
import com.kostku.data.local.entity.AlokasiPembayaranEntity
import com.kostku.data.local.entity.KamarEntity
import com.kostku.data.local.entity.PembayaranEntity
import com.kostku.data.local.entity.PenghuniEntity
import com.kostku.data.local.entity.TagihanEntity

@Database(
    entities = [
        KamarEntity::class,
        PenghuniEntity::class,
        TagihanEntity::class,
        PembayaranEntity::class,
        AlokasiPembayaranEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(KostTypeConverters::class)
abstract class KostDatabase : RoomDatabase() {
    abstract fun kamarDao(): KamarDao
    abstract fun penghuniDao(): PenghuniDao
    abstract fun tagihanDao(): TagihanDao
    abstract fun pembayaranDao(): PembayaranDao
    abstract fun alokasiPembayaranDao(): AlokasiPembayaranDao

    companion object {
        const val NAMA_DATABASE = "kostku.db"
    }
}
