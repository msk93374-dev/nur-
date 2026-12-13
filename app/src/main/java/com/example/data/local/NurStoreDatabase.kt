package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        StockMovementEntity::class,
        OrderEntity::class,
        KhataCustomerEntity::class,
        KhataTransactionEntity::class,
        AccountingEntryEntity::class,
        EmiPlanEntity::class,
        EmiInstallmentEntity::class,
        EmployeeEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NurStoreDatabase : RoomDatabase() {
    abstract fun storeDao(): StoreDao

    companion object {
        @Volatile
        private var INSTANCE: NurStoreDatabase? = null

        fun getInstance(context: Context): NurStoreDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NurStoreDatabase::class.java,
                    "nur_store_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
