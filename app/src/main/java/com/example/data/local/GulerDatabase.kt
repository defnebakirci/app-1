package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CartItemEntity::class,
        FavoriteEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        AccountingEntryEntity::class,
        CariEntity::class,
        InvoiceEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class GulerDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao
    abstract fun accountingDao(): AccountingDao

    companion object {
        @Volatile
        private var INSTANCE: GulerDatabase? = null

        fun getInstance(context: Context): GulerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GulerDatabase::class.java,
                    "guler_yapi_store.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
