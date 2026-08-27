package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SecurityEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityEventDao {
    @Query("SELECT * FROM security_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<SecurityEventEntity>>

    @Query("SELECT * FROM security_events WHERE threatLevel = :threatLevel ORDER BY timestamp DESC")
    fun getEventsByThreat(threatLevel: String): Flow<List<SecurityEventEntity>>

    @Query("SELECT * FROM security_events ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEvents(limit: Int): Flow<List<SecurityEventEntity>>

    @Query("SELECT COUNT(*) FROM security_events WHERE threatLevel IN ('CRITICAL', 'INTRUDER') AND isResolved = 0")
    fun getActiveThreatCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SecurityEventEntity): Long

    @Update
    suspend fun updateEvent(event: SecurityEventEntity)

    @Query("UPDATE security_events SET isResolved = 1 WHERE isResolved = 0")
    suspend fun resolveAllEvents()

    @Query("DELETE FROM security_events WHERE id = :id")
    suspend fun deleteEventById(id: Long)

    @Query("DELETE FROM security_events")
    suspend fun clearAllEvents()
}
