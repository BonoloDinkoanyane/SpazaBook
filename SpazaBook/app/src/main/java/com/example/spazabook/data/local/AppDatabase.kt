package com.example.spazabook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.spazabook.data.local.dao.CustomerDao
import com.example.spazabook.data.local.dao.DashboardDao
import com.example.spazabook.data.local.dao.LedgerDao
import com.example.spazabook.data.local.dao.PendingOperationDao
import com.example.spazabook.data.local.dao.ProfileDao
import com.example.spazabook.data.local.dao.StockDao
import com.example.spazabook.data.local.entity.CustomerEntity
import com.example.spazabook.data.local.entity.DashboardEntity
import com.example.spazabook.data.local.entity.LedgerEntryEntity
import com.example.spazabook.data.local.entity.PendingOperationEntity
import com.example.spazabook.data.local.entity.ProfileEntity
import com.example.spazabook.data.local.entity.StockItemEntity

@Database(
    entities = [
        CustomerEntity::class,
        StockItemEntity::class,
        DashboardEntity::class,
        PendingOperationEntity::class,
        ProfileEntity::class,
        LedgerEntryEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun customerDao(): CustomerDao
    abstract fun stockDao(): StockDao
    abstract fun dashboardDao(): DashboardDao
    abstract fun pendingOperationDao(): PendingOperationDao
    abstract fun profileDao(): ProfileDao
    abstract fun ledgerDao(): LedgerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spazabook.db"
                )
                    // Dev-only: no released schema yet, so just drop and rebuild
                    // on a version bump instead of writing migrations. Revisit
                    // before Play Store release.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}