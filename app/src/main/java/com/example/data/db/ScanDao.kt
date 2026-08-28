package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM scans ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanRecord>>

    @Query("SELECT * FROM scans WHERE id = :id")
    suspend fun getScanById(id: Long): ScanRecord?

    @Query("SELECT * FROM scans WHERE status = :status ORDER BY timestamp DESC")
    fun getScansByStatus(status: ScanStatus): Flow<List<ScanRecord>>

    @Query("SELECT COUNT(*) FROM scans")
    fun getScanCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scans WHERE status = 'COMPLIANT'")
    fun getCompliantCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scans WHERE status = 'VIOLATION_DETECTED'")
    fun getViolationCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: ScanRecord): Long

    @Update
    suspend fun updateScan(scan: ScanRecord)

    @Query("DELETE FROM scans WHERE id = :id")
    suspend fun deleteScanById(id: Long)

    @Query("DELETE FROM scans")
    suspend fun clearAllScans()
}
