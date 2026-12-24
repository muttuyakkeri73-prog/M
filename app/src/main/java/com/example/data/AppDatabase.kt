package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AgreementEntity::class,
        FarmerAdvanceEntity::class,
        LabourAdvanceEntity::class,
        CuttingEntity::class,
        DeletedRecordEntity::class,
        BusinessProfileEntity::class,
        BackupSnapshotEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun agreementDao(): AgreementDao
    abstract fun farmerAdvanceDao(): FarmerAdvanceDao
    abstract fun labourAdvanceDao(): LabourAdvanceDao
    abstract fun cuttingDao(): CuttingDao
    abstract fun deletedRecordDao(): DeletedRecordDao
    abstract fun businessProfileDao(): BusinessProfileDao
    abstract fun backupSnapshotDao(): BackupSnapshotDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "coconut_traders.db",
                ).build().also { INSTANCE = it }
            }
    }
}
