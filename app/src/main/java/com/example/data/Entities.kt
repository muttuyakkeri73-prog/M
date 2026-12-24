package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agreements")
data class AgreementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val billNo: String,
    val name: String,
    val phone: String = "",
    val village: String = "",
    val witness: String = "",
    val trees: Int = 0,
    val years: Int = 1,
    val paymentMode: String = "Cash",
    val date: String,
    val expiry: String,
    val total: Double,
    val advance: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
) {
    val balance: Double get() = (total - advance).coerceAtLeast(0.0)
}

@Entity(tableName = "farmer_advances")
data class FarmerAdvanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val amount: Double,
    val date: String,
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "labour_advances")
data class LabourAdvanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val amount: Double,
    val date: String,
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cutting_entries")
data class CuttingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val farmer: String,
    val count: Int,
    val date: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "deleted_records")
data class DeletedRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val deletedType: String, // "agreements", "farmer", "labour", "cutting"
    val displayName: String,
    val subtitle: String,
    val payloadJson: String,
    val deletedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "business_profile")
data class BusinessProfileEntity(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "Coconut Traders – Shindogi",
    val ownerName: String = "Vittal K. Yakkeri",
    val mobile: String = "9741821150",
    val address: String = "Shindogi",
    val language: String = "en",
    val appLockEnabled: Boolean = false,
    val nextBillNumber: Int = 1,
)

@Entity(tableName = "backup_snapshots")
data class BackupSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val savedAt: Long = System.currentTimeMillis(),
    val dataJson: String,
)
