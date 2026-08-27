package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "intruder_evidence")
data class EvidenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val filePath: String,
    val thumbnailPath: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val triggerCause: String, // "WRONG_PIN_ATTEMPT", "UNAUTHORIZED_APP_ACCESS", "THEFT_MOTION_ALARM", "MANUAL_SECURITY_SNAP"
    val failedAttemptCount: Int = 0,
    val isEncrypted: Boolean = true,
    val fileSize: Long = 0L,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isSyncedToCloud: Boolean = false,
    val notes: String = ""
)
