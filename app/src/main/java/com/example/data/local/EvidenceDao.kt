package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.EvidenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvidenceDao {
    @Query("SELECT * FROM intruder_evidence ORDER BY timestamp DESC")
    fun getAllEvidence(): Flow<List<EvidenceEntity>>

    @Query("SELECT * FROM intruder_evidence WHERE id = :id LIMIT 1")
    suspend fun getEvidenceById(id: Long): EvidenceEntity?

    @Query("SELECT COUNT(*) FROM intruder_evidence")
    fun getEvidenceCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(evidence: EvidenceEntity): Long

    @Query("DELETE FROM intruder_evidence WHERE id = :id")
    suspend fun deleteEvidenceById(id: Long)

    @Query("DELETE FROM intruder_evidence")
    suspend fun clearAllEvidence()
}
