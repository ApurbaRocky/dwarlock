package com.example.data.model

enum class ProtectionStatus {
    PROTECTED,           // All guards active and armed
    PARTIALLY_PROTECTED, // Some permissions or sensors disarmed
    DEVICE_OWNER_ACTIVE, // Managed Enterprise / Device Owner Level active
    SAFETY_MODE_ACTIVE,  // Red Alert High-threat locked state
    DISARMED,            // Standby / Disarmed by verified owner
    PROTECTION_LOST      // Critical tamper / permission revoked
}

enum class ThreatLevel {
    INFO,
    WARNING,
    CRITICAL,
    INTRUDER
}

enum class MotionSensitivity(val threshold: Float, val label: String) {
    LOW(6.5f, "Low (Car / Transit Friendly)"),
    MEDIUM(4.0f, "Medium (Balanced Desk/Table)"),
    HIGH(2.2f, "High (Instant Sensitive)")
}

data class SirenConfig(
    val isEnabled: Boolean = true,
    val durationSeconds: Int = 30,
    val volumePercent: Int = 100,
    val isVibrationEnabled: Boolean = true,
    val isFlashlightStrobeEnabled: Boolean = true,
    val toneStyle: String = "EMERGENCY_ALARM" // "EMERGENCY_ALARM", "HIGH_PULSE", "RAPID_SWEEP"
)

data class EmergencyContact(
    val name: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val isAutoNotifyEnabled: Boolean = true,
    val sendSmsOnIntruder: Boolean = false,
    val sendGpsLocation: Boolean = true
)

data class SecurityProfile(
    val isSetupComplete: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val backupPasswordHash: String = "",
    val backupPasswordSalt: String = "",
    val securityQuestion: String = "What was your first childhood pet's name?",
    val securityAnswerHash: String = "",
    val isBiometricEnabled: Boolean = true,
    val isTheftMotionArmed: Boolean = false,
    val isIntruderCameraEnabled: Boolean = true,
    val isPowerDisconnectAlarmEnabled: Boolean = true,
    val isAirplaneModeDetectionEnabled: Boolean = true,
    val maxWrongAttemptsAllowed: Int = 3,
    val failedAttemptCount: Int = 0,
    val motionSensitivity: MotionSensitivity = MotionSensitivity.MEDIUM,
    val armingGracePeriodSeconds: Int = 5,
    val emergencyContact: EmergencyContact = EmergencyContact(),
    val sirenConfig: SirenConfig = SirenConfig(),
    val isSafetyModeActive: Boolean = false,
    val deviceOwnerProvisioned: Boolean = false
)

data class TelemetryState(
    val currentAcceleration: Float = 0f,
    val lastMotionDetectedTime: Long = 0L,
    val isPowerConnected: Boolean = true,
    val batteryLevel: Int = 100,
    val isBatteryCharging: Boolean = false,
    val isScreenOn: Boolean = true,
    val lastKnownLat: Double? = null,
    val lastKnownLng: Double? = null,
    val lastKnownAddress: String = "Retrieving GPS coordinates...",
    val locationAccuracyMeters: Float = 0f,
    val isSirenPlaying: Boolean = false,
    val activeThreatCount: Int = 0
)
