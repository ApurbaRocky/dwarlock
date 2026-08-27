package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.EvidenceDao
import com.example.data.local.SecurityEventDao
import com.example.data.local.entity.EvidenceEntity
import com.example.data.local.entity.SecurityEventEntity
import com.example.data.model.EmergencyContact
import com.example.data.model.MotionSensitivity
import com.example.data.model.ProtectionStatus
import com.example.data.model.SecurityProfile
import com.example.data.model.SirenConfig
import com.example.data.model.TelemetryState
import com.example.data.model.ThreatLevel
import com.example.security.CryptoManager
import com.example.security.DeviceAdminManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SecurityRepository(
    private val context: Context,
    private val securityEventDao: SecurityEventDao,
    private val evidenceDao: EvidenceDao
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("guardian_secure_prefs", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _securityProfile = MutableStateFlow(loadSecurityProfile())
    val securityProfile: StateFlow<SecurityProfile> = _securityProfile.asStateFlow()

    private val _telemetryState = MutableStateFlow(TelemetryState())
    val telemetryState: StateFlow<TelemetryState> = _telemetryState.asStateFlow()

    private val _isOwnerAuthenticated = MutableStateFlow(false)
    val isOwnerAuthenticated: StateFlow<Boolean> = _isOwnerAuthenticated.asStateFlow()

    val allEvents: Flow<List<SecurityEventEntity>> = securityEventDao.getAllEvents()
    val allEvidence: Flow<List<EvidenceEntity>> = evidenceDao.getAllEvidence()
    val activeThreatCount: Flow<Int> = securityEventDao.getActiveThreatCount()
    val evidenceCount: Flow<Int> = evidenceDao.getEvidenceCount()

    init {
        checkInitialProtectionStatus()
    }

    private fun loadSecurityProfile(): SecurityProfile {
        val isSetup = prefs.getBoolean("is_setup_complete", false)
        val pinHash = prefs.getString("pin_hash", "") ?: ""
        val pinSalt = prefs.getString("pin_salt", "") ?: ""
        val backupHash = prefs.getString("backup_hash", "") ?: ""
        val backupSalt = prefs.getString("backup_salt", "") ?: ""
        val secQuestion = prefs.getString("sec_question", "What was your first childhood pet's name?") ?: ""
        val secAnswerHash = prefs.getString("sec_answer_hash", "") ?: ""
        val isBiometric = prefs.getBoolean("is_biometric_enabled", true)
        val isTheftArmed = prefs.getBoolean("is_theft_motion_armed", false)
        val isIntruderCam = prefs.getBoolean("is_intruder_cam_enabled", true)
        val isPowerAlarm = prefs.getBoolean("is_power_alarm_enabled", true)
        val isAirplaneAlarm = prefs.getBoolean("is_airplane_alarm_enabled", true)
        val maxAttempts = prefs.getInt("max_attempts", 3)
        val sensitivityStr = prefs.getString("sensitivity", MotionSensitivity.MEDIUM.name) ?: MotionSensitivity.MEDIUM.name
        val gracePeriod = prefs.getInt("grace_period", 5)

        val contactName = prefs.getString("contact_name", "") ?: ""
        val contactPhone = prefs.getString("contact_phone", "") ?: ""
        val contactEmail = prefs.getString("contact_email", "") ?: ""
        val contactAutoNotify = prefs.getBoolean("contact_auto_notify", true)
        val contactSms = prefs.getBoolean("contact_sms", false)
        val contactGps = prefs.getBoolean("contact_gps", true)

        val sirenEnabled = prefs.getBoolean("siren_enabled", true)
        val sirenDuration = prefs.getInt("siren_duration", 30)
        val sirenVolume = prefs.getInt("siren_volume", 100)
        val sirenVib = prefs.getBoolean("siren_vib", true)
        val sirenFlash = prefs.getBoolean("siren_flash", true)
        val sirenTone = prefs.getString("siren_tone", "EMERGENCY_ALARM") ?: "EMERGENCY_ALARM"

        val isSafetyMode = prefs.getBoolean("is_safety_mode", false)
        val isDeviceOwner = DeviceAdminManager.isDeviceOwner(context)

        return SecurityProfile(
            isSetupComplete = isSetup,
            pinHash = pinHash,
            pinSalt = pinSalt,
            backupPasswordHash = backupHash,
            backupPasswordSalt = backupSalt,
            securityQuestion = secQuestion,
            securityAnswerHash = secAnswerHash,
            isBiometricEnabled = isBiometric,
            isTheftMotionArmed = isTheftArmed,
            isIntruderCameraEnabled = isIntruderCam,
            isPowerDisconnectAlarmEnabled = isPowerAlarm,
            isAirplaneModeDetectionEnabled = isAirplaneAlarm,
            maxWrongAttemptsAllowed = maxAttempts,
            failedAttemptCount = 0,
            motionSensitivity = try { MotionSensitivity.valueOf(sensitivityStr) } catch (e: Exception) { MotionSensitivity.MEDIUM },
            armingGracePeriodSeconds = gracePeriod,
            emergencyContact = EmergencyContact(
                name = contactName,
                phoneNumber = contactPhone,
                email = contactEmail,
                isAutoNotifyEnabled = contactAutoNotify,
                sendSmsOnIntruder = contactSms,
                sendGpsLocation = contactGps
            ),
            sirenConfig = SirenConfig(
                isEnabled = sirenEnabled,
                durationSeconds = sirenDuration,
                volumePercent = sirenVolume,
                isVibrationEnabled = sirenVib,
                isFlashlightStrobeEnabled = sirenFlash,
                toneStyle = sirenTone
            ),
            isSafetyModeActive = isSafetyMode,
            deviceOwnerProvisioned = isDeviceOwner
        )
    }

    fun completeSetup(
        pin: String,
        backupPassword: String,
        securityQuestion: String,
        securityAnswer: String,
        contact: EmergencyContact,
        sirenConfig: SirenConfig,
        sensitivity: MotionSensitivity
    ) {
        val pinSalt = CryptoManager.generateSalt()
        val pinHash = CryptoManager.hashPassword(pin, pinSalt)

        val backupSalt = CryptoManager.generateSalt()
        val backupHash = CryptoManager.hashPassword(backupPassword, backupSalt)

        val answerSalt = CryptoManager.generateSalt()
        val answerHash = CryptoManager.hashPassword(securityAnswer.trim().lowercase(), answerSalt)

        prefs.edit().apply {
            putBoolean("is_setup_complete", true)
            putString("pin_hash", pinHash)
            putString("pin_salt", pinSalt)
            putString("backup_hash", backupHash)
            putString("backup_salt", backupSalt)
            putString("sec_question", securityQuestion)
            putString("sec_answer_hash", answerHash)
            putString("sec_answer_salt", answerSalt)

            putString("contact_name", contact.name)
            putString("contact_phone", contact.phoneNumber)
            putString("contact_email", contact.email)
            putBoolean("contact_auto_notify", contact.isAutoNotifyEnabled)
            putBoolean("contact_sms", contact.sendSmsOnIntruder)
            putBoolean("contact_gps", contact.sendGpsLocation)

            putBoolean("siren_enabled", sirenConfig.isEnabled)
            putInt("siren_duration", sirenConfig.durationSeconds)
            putInt("siren_volume", sirenConfig.volumePercent)
            putBoolean("siren_vib", sirenConfig.isVibrationEnabled)
            putBoolean("siren_flash", sirenConfig.isFlashlightStrobeEnabled)
            putString("siren_tone", sirenConfig.toneStyle)

            putString("sensitivity", sensitivity.name)
            apply()
        }

        _securityProfile.value = loadSecurityProfile()
        _isOwnerAuthenticated.value = true

        scope.launch {
            logEvent(
                eventType = "SECURITY_INITIALIZED",
                threatLevel = ThreatLevel.INFO,
                title = "GuardianLock Profile Initialized",
                details = "Security profile and encryption keys generated successfully.",
                actionTaken = "Active baseline established"
            )
        }
    }

    fun verifyPin(pin: String): Boolean {
        val profile = _securityProfile.value
        if (!profile.isSetupComplete) return true
        val valid = CryptoManager.verifyPassword(pin, profile.pinSalt, profile.pinHash)
        if (valid) {
            _securityProfile.value = _securityProfile.value.copy(failedAttemptCount = 0)
            _isOwnerAuthenticated.value = true
        } else {
            val newFailed = _securityProfile.value.failedAttemptCount + 1
            _securityProfile.value = _securityProfile.value.copy(failedAttemptCount = newFailed)
            scope.launch {
                handleFailedAttempt(newFailed)
            }
        }
        return valid
    }

    fun verifyBackupPassword(password: String): Boolean {
        val profile = _securityProfile.value
        val valid = CryptoManager.verifyPassword(password, profile.backupPasswordSalt, profile.backupPasswordHash)
        if (valid) {
            _securityProfile.value = _securityProfile.value.copy(failedAttemptCount = 0)
            _isOwnerAuthenticated.value = true
        }
        return valid
    }

    fun setOwnerAuthenticated(authenticated: Boolean) {
        _isOwnerAuthenticated.value = authenticated
        if (authenticated) {
            _securityProfile.value = _securityProfile.value.copy(failedAttemptCount = 0)
        }
    }

    private suspend fun handleFailedAttempt(count: Int) {
        val max = _securityProfile.value.maxWrongAttemptsAllowed
        val threatLevel = if (count >= max) ThreatLevel.INTRUDER else ThreatLevel.WARNING
        logEvent(
            eventType = "WRONG_PASSWORD",
            threatLevel = threatLevel,
            title = "Wrong PIN Entered (Attempt #$count)",
            details = "Unauthorized unlock attempt detected. Total failed attempts: $count / Max allowed: $max",
            failedAttempts = count,
            actionTaken = if (count >= max) "Triggered Intruder Security Lock & Siren" else "Incremented security alert counter"
        )
    }

    fun setTheftMotionArmed(armed: Boolean) {
        prefs.edit().putBoolean("is_theft_motion_armed", armed).apply()
        _securityProfile.value = _securityProfile.value.copy(isTheftMotionArmed = armed)
        scope.launch {
            logEvent(
                eventType = if (armed) "THEFT_MOTION_ARMED" else "THEFT_MOTION_DISARMED",
                threatLevel = ThreatLevel.INFO,
                title = if (armed) "Theft Detection Armed" else "Theft Detection Disarmed",
                details = if (armed) "Motion sensors and pickpocket detectors active." else "Motion detection paused by owner.",
                actionTaken = if (armed) "Vigilance mode engaged" else "Sensors in standby"
            )
        }
    }

    fun setSafetyMode(active: Boolean) {
        prefs.edit().putBoolean("is_safety_mode", active).apply()
        _securityProfile.value = _securityProfile.value.copy(isSafetyModeActive = active)
        scope.launch {
            logEvent(
                eventType = "SAFETY_MODE_TRIGGERED",
                threatLevel = if (active) ThreatLevel.CRITICAL else ThreatLevel.INFO,
                title = if (active) "Safety Mode Activated" else "Safety Mode Deactivated",
                details = if (active) "Device placed in maximum lockdown and telemetry tracking state." else "Returned to normal monitoring mode.",
                actionTaken = if (active) "Maximum security posture" else "Standard protection"
            )
        }
    }

    fun updateSirenConfig(config: SirenConfig) {
        prefs.edit().apply {
            putBoolean("siren_enabled", config.isEnabled)
            putInt("siren_duration", config.durationSeconds)
            putInt("siren_volume", config.volumePercent)
            putBoolean("siren_vib", config.isVibrationEnabled)
            putBoolean("siren_flash", config.isFlashlightStrobeEnabled)
            putString("siren_tone", config.toneStyle)
            apply()
        }
        _securityProfile.value = _securityProfile.value.copy(sirenConfig = config)
    }

    fun updateMotionSensitivity(sensitivity: MotionSensitivity) {
        prefs.edit().putString("sensitivity", sensitivity.name).apply()
        _securityProfile.value = _securityProfile.value.copy(motionSensitivity = sensitivity)
    }

    fun updateSecurityProfile(profile: SecurityProfile) {
        prefs.edit().apply {
            putBoolean("is_theft_motion_armed", profile.isTheftMotionArmed)
            putBoolean("is_intruder_cam_enabled", profile.isIntruderCameraEnabled)
            putBoolean("is_power_alarm_enabled", profile.isPowerDisconnectAlarmEnabled)
            putBoolean("is_airplane_alarm_enabled", profile.isAirplaneModeDetectionEnabled)
            putInt("max_attempts", profile.maxWrongAttemptsAllowed)
            putString("sensitivity", profile.motionSensitivity.name)
            putBoolean("is_safety_mode", profile.isSafetyModeActive)
            putBoolean("is_biometric_enabled", profile.isBiometricEnabled)

            putBoolean("siren_enabled", profile.sirenConfig.isEnabled)
            putInt("siren_duration", profile.sirenConfig.durationSeconds)
            putInt("siren_volume", profile.sirenConfig.volumePercent)
            putBoolean("siren_vib", profile.sirenConfig.isVibrationEnabled)
            putBoolean("siren_flash", profile.sirenConfig.isFlashlightStrobeEnabled)
            putString("siren_tone", profile.sirenConfig.toneStyle)
            apply()
        }
        _securityProfile.value = profile
    }

    fun updateEmergencyContact(contact: EmergencyContact) {
        prefs.edit().apply {
            putString("contact_name", contact.name)
            putString("contact_phone", contact.phoneNumber)
            putString("contact_email", contact.email)
            putBoolean("contact_auto_notify", contact.isAutoNotifyEnabled)
            putBoolean("contact_sms", contact.sendSmsOnIntruder)
            putBoolean("contact_gps", contact.sendGpsLocation)
            apply()
        }
        _securityProfile.value = _securityProfile.value.copy(emergencyContact = contact)
    }

    fun updateTelemetry(update: (TelemetryState) -> TelemetryState) {
        _telemetryState.value = update(_telemetryState.value)
    }

    suspend fun logEvent(
        eventType: String,
        threatLevel: ThreatLevel,
        title: String,
        details: String,
        failedAttempts: Int = 0,
        evidencePhotoId: Long? = null,
        actionTaken: String = "Event logged"
    ): Long {
        val lat = _telemetryState.value.lastKnownLat
        val lng = _telemetryState.value.lastKnownLng
        val address = _telemetryState.value.lastKnownAddress

        val event = SecurityEventEntity(
            eventType = eventType,
            threatLevel = threatLevel.name,
            title = title,
            details = details,
            latitude = lat,
            longitude = lng,
            locationAddress = address,
            failedAttempts = failedAttempts,
            evidencePhotoId = evidencePhotoId,
            actionTaken = actionTaken
        )
        return securityEventDao.insertEvent(event)
    }

    suspend fun saveIntruderEvidence(evidence: EvidenceEntity): Long {
        val evidenceId = evidenceDao.insertEvidence(evidence)
        logEvent(
            eventType = "INTRUDER_CAPTURED",
            threatLevel = ThreatLevel.INTRUDER,
            title = "Intruder Evidence Captured",
            details = "Front camera snapped intruder face photo. Encrypted in private storage.",
            evidencePhotoId = evidenceId,
            actionTaken = "Encrypted evidence locked in vault"
        )
        return evidenceId
    }

    suspend fun deleteEvidence(id: Long) {
        evidenceDao.deleteEvidenceById(id)
    }

    suspend fun clearAllEvidence() {
        evidenceDao.clearAllEvidence()
    }

    suspend fun resolveAllEvents() {
        securityEventDao.resolveAllEvents()
    }

    suspend fun clearAllEvents() {
        securityEventDao.clearAllEvents()
    }

    private fun checkInitialProtectionStatus() {
        val isDevOwner = DeviceAdminManager.isDeviceOwner(context)
        _securityProfile.value = _securityProfile.value.copy(deviceOwnerProvisioned = isDevOwner)
    }
}
