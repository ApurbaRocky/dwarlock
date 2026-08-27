package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "security_events")
data class SecurityEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventType: String, // "UNAUTHORIZED_ACCESS", "WRONG_PASSWORD", "INTRUDER_DETECTED", "THEFT_MOTION", "SAFETY_MODE_TRIGGERED", "DEVICE_LOCKED", "REBOOT_DETECTED", "CHARGER_UNPLUGGED", "ADMIN_TAMPER_DETECTED"
    val threatLevel: String, // "INFO", "WARNING", "CRITICAL", "INTRUDER"
    val title: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAddress: String? = null,
    val failedAttempts: Int = 0,
    val evidencePhotoId: Long? = null,
    val actionTaken: String,
    val isResolved: Boolean = false
)
