package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StoreEntity::class,
        InventoryItemEntity::class,
        OrderEntity::class,
        ClaimTicketEntity::class,
        TaskNotificationEntity::class,
        SupportMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class OmsDatabase : RoomDatabase() {
    abstract fun omsDao(): OmsDao

    companion object {
        @Volatile
        private var INSTANCE: OmsDatabase? = null

        fun getInstance(context: Context): OmsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OmsDatabase::class.java,
                    "wisdom_oms.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
