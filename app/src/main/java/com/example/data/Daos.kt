package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgreementDao {
    @Query("SELECT * FROM agreements ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<AgreementEntity>>

    @Query("SELECT * FROM agreements ORDER BY createdAt DESC, id DESC")
    suspend fun getAll(): List<AgreementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AgreementEntity): Long

    @Update
    suspend fun update(entity: AgreementEntity)

    @Query("DELETE FROM agreements WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM agreements")
    suspend fun deleteAll()
}

@Dao
interface FarmerAdvanceDao {
    @Query("SELECT * FROM farmer_advances ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<FarmerAdvanceEntity>>

    @Query("SELECT * FROM farmer_advances ORDER BY createdAt DESC, id DESC")
    suspend fun getAll(): List<FarmerAdvanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FarmerAdvanceEntity): Long

    @Query("DELETE FROM farmer_advances WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM farmer_advances")
    suspend fun deleteAll()
}

@Dao
interface LabourAdvanceDao {
    @Query("SELECT * FROM labour_advances ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<LabourAdvanceEntity>>

    @Query("SELECT * FROM labour_advances ORDER BY createdAt DESC, id DESC")
    suspend fun getAll(): List<LabourAdvanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: LabourAdvanceEntity): Long

    @Query("DELETE FROM labour_advances WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM labour_advances")
    suspend fun deleteAll()
}

@Dao
interface CuttingDao {
    @Query("SELECT * FROM cutting_entries ORDER BY date DESC, createdAt DESC, id DESC")
    fun observeAll(): Flow<List<CuttingEntity>>

    @Query("SELECT * FROM cutting_entries ORDER BY date DESC, createdAt DESC, id DESC")
    suspend fun getAll(): List<CuttingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CuttingEntity): Long

    @Query("DELETE FROM cutting_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cutting_entries")
    suspend fun deleteAll()
}

@Dao
interface DeletedRecordDao {
    @Query("SELECT * FROM deleted_records ORDER BY deletedAt DESC, id DESC")
    fun observeAll(): Flow<List<DeletedRecordEntity>>

    @Query("SELECT * FROM deleted_records ORDER BY deletedAt DESC, id DESC")
    suspend fun getAll(): List<DeletedRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DeletedRecordEntity): Long

    @Query("DELETE FROM deleted_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM deleted_records")
    suspend fun deleteAll()
}

@Dao
interface BusinessProfileDao {
    @Query("SELECT * FROM business_profile WHERE id = 1")
    fun observeProfile(): Flow<BusinessProfileEntity?>

    @Query("SELECT * FROM business_profile WHERE id = 1")
    suspend fun getProfile(): BusinessProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: BusinessProfileEntity)
}

@Dao
interface BackupSnapshotDao {
    @Query("SELECT * FROM backup_snapshots ORDER BY savedAt DESC, id DESC")
    fun observeAll(): Flow<List<BackupSnapshotEntity>>

    @Insert
    suspend fun insert(snapshot: BackupSnapshotEntity)

    @Query(
        "DELETE FROM backup_snapshots WHERE id NOT IN (" +
            "SELECT id FROM backup_snapshots ORDER BY savedAt DESC, id DESC LIMIT 7" +
            ")"
    )
    suspend fun trimToLastSeven()

    @Query("DELETE FROM backup_snapshots")
    suspend fun deleteAll()
}
