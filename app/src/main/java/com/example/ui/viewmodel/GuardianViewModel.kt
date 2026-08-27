package com.example.ui.viewmodel

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.PowerManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.EvidenceEntity
import com.example.data.local.entity.SecurityEventEntity
import com.example.data.model.DiagnosticCategory
import com.example.data.model.DiagnosticItem
import com.example.data.model.DiagnosticsReport
import com.example.data.model.EmergencyContact
import com.example.data.model.MotionSensitivity
import com.example.data.model.ProtectionStatus
import com.example.data.model.SecurityProfile
import com.example.data.model.SirenConfig
import com.example.data.model.TelemetryState
import com.example.data.model.ThreatLevel
import com.example.data.repository.SecurityRepository
import com.example.hardware.IntruderCameraManager
import com.example.hardware.LocationTrackerManager
import com.example.hardware.SirenAlarmEngine
import com.example.security.AntiTamperDetector
import com.example.security.BiometricAuthManager
import com.example.security.DeviceAdminManager
import com.example.service.SecurityMonitorService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuardianViewModel(
    private val repository: SecurityRepository,
    private val sirenAlarmEngine: SirenAlarmEngine,
    private val intruderCameraManager: IntruderCameraManager,
    private val locationTrackerManager: LocationTrackerManager
) : ViewModel() {

    val securityProfile: StateFlow<SecurityProfile> = repository.securityProfile
    val telemetryState: StateFlow<TelemetryState> = repository.telemetryState
    val isOwnerAuthenticated: StateFlow<Boolean> = repository.isOwnerAuthenticated

    val allEvents: StateFlow<List<SecurityEventEntity>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentEvents: StateFlow<List<SecurityEventEntity>> = allEvents

    val allEvidence: StateFlow<List<EvidenceEntity>> = repository.allEvidence
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeThreatCount: StateFlow<Int> = repository.activeThreatCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _isSirenActive = MutableStateFlow(false)
    val isSirenActive: StateFlow<Boolean> = _isSirenActive.asStateFlow()

    private val _diagnosticsReport = MutableStateFlow(DiagnosticsReport())
    val diagnosticsReport: StateFlow<DiagnosticsReport> = _diagnosticsReport.asStateFlow()

    private val _selectedEvidencePhoto = MutableStateFlow<Bitmap?>(null)
    val selectedEvidencePhoto: StateFlow<Bitmap?> = _selectedEvidencePhoto.asStateFlow()

    private val _uiToastMessage = MutableStateFlow<String?>(null)
    val uiToastMessage: StateFlow<String?> = _uiToastMessage.asStateFlow()

    val protectionStatus: StateFlow<ProtectionStatus> = combine(
        securityProfile,
        diagnosticsReport,
        activeThreatCount
    ) { profile, diagnostics, threats ->
        when {
            profile.isSafetyModeActive -> ProtectionStatus.SAFETY_MODE_ACTIVE
            threats > 0 -> ProtectionStatus.SAFETY_MODE_ACTIVE
            !diagnostics.isCameraPermissionGranted || !diagnostics.isLocationPermissionGranted -> ProtectionStatus.PARTIALLY_PROTECTED
            profile.deviceOwnerProvisioned -> ProtectionStatus.DEVICE_OWNER_ACTIVE
            profile.isTheftMotionArmed -> ProtectionStatus.PROTECTED
            else -> ProtectionStatus.DISARMED
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProtectionStatus.DISARMED)

    fun clearToast() {
        _uiToastMessage.value = null
    }

    fun showToast(msg: String) {
        _uiToastMessage.value = msg
    }

    fun verifyPin(pin: String): Boolean {
        val success = repository.verifyPin(pin)
        if (!success) {
            val count = securityProfile.value.failedAttemptCount
            if (count >= securityProfile.value.maxWrongAttemptsAllowed) {
                // Activate intruder emergency sequence
                startSiren()
                testIntruderCameraCapture(cause = "EXCEEDED_WRONG_PIN_ATTEMPTS")
            }
        }
        return success
    }

    fun verifyBackupPassword(password: String): Boolean {
        return repository.verifyBackupPassword(password)
    }

    fun authenticateWithBiometrics(activity: FragmentActivity, onSuccess: () -> Unit = {}) {
        BiometricAuthManager.authenticate(
            activity = activity,
            title = "GuardianLock Owner Authentication",
            subtitle = "Zero-Knowledge Biometric Verification",
            description = "Verify with enrolled fingerprint/face to access security vault",
            onSuccess = {
                repository.setOwnerAuthenticated(true)
                showToast("Owner Identity Verified")
                onSuccess()
                viewModelScope.launch {
                    repository.logEvent(
                        eventType = "BIOMETRIC_VERIFIED",
                        threatLevel = ThreatLevel.INFO,
                        title = "Owner Biometric Authenticated",
                        details = "Hardware biometric matched device credentials.",
                        actionTaken = "Granted security vault access"
                    )
                }
            },
            onError = { code, err ->
                showToast("Biometric verification: $err")
            },
            onFailed = {
                showToast("Biometric unrecognized")
                viewModelScope.launch {
                    repository.logEvent(
                        eventType = "BIOMETRIC_FAILED",
                        threatLevel = ThreatLevel.WARNING,
                        title = "Biometric Match Failed",
                        details = "Unrecognized biometric attempt on security lock.",
                        actionTaken = "Logged event"
                    )
                }
            }
        )
    }

    fun setOwnerAuthenticated(authenticated: Boolean) {
        repository.setOwnerAuthenticated(authenticated)
    }

    fun verifyMasterPin(pin: String): Boolean {
        return verifyPin(pin)
    }

    fun armSystem(context: Context) {
        toggleTheftMotion(context, true)
    }

    fun disarmSystem() {
        repository.setTheftMotionArmed(false)
        repository.setSafetyMode(false)
        stopSiren()
        showToast("Defense Standby — System Disarmed")
    }

    fun triggerEmergencySiren(context: Context, cause: String = "Manual Emergency Blast") {
        startSiren()
        viewModelScope.launch {
            repository.logEvent(
                eventType = "MANUAL_SIREN_TRIGGERED",
                threatLevel = ThreatLevel.CRITICAL,
                title = "Emergency Siren Blast Activated",
                details = "Trigger cause: $cause",
                actionTaken = "Sounding max decibel siren & strobe"
            )
        }
    }

    fun activateSafetyMode(context: Context) {
        toggleSafetyMode(true)
    }

    fun deactivateSafetyMode() {
        toggleSafetyMode(false)
    }

    fun updateSecurityProfile(profile: SecurityProfile) {
        repository.updateSecurityProfile(profile)
        showToast("Security configuration updated")
    }

    fun updateSensitivity(sensitivity: MotionSensitivity) {
        updateMotionSensitivity(sensitivity)
    }

    fun toggleTheftMotion(context: Context, arm: Boolean) {
        repository.setTheftMotionArmed(arm)
        if (arm) {
            SecurityMonitorService.startService(context)
            showToast("Theft Detection Armed (5s grace period)")
        } else {
            SecurityMonitorService.stopService(context)
            showToast("Theft Detection Disarmed")
        }
    }

    fun toggleSafetyMode(active: Boolean) {
        repository.setSafetyMode(active)
        if (active) {
            startSiren()
            showToast("🔴 SAFETY MODE ACTIVATED")
        } else {
            stopSiren()
            showToast("Safety Mode Deactivated")
        }
    }

    fun startSiren() {
        val config = securityProfile.value.sirenConfig
        sirenAlarmEngine.startSiren(config) {
            _isSirenActive.value = false
            repository.updateTelemetry { it.copy(isSirenPlaying = false) }
        }
        _isSirenActive.value = true
        repository.updateTelemetry { it.copy(isSirenPlaying = true) }
    }

    fun stopSiren() {
        sirenAlarmEngine.stopSiren()
        _isSirenActive.value = false
        repository.updateTelemetry { it.copy(isSirenPlaying = false) }
        showToast("Alarm Siren Silenced")
    }

    fun lockDevice(context: Context) {
        val locked = DeviceAdminManager.lockDevice(context)
        if (locked) {
            showToast("Device locked via Device Policy")
            viewModelScope.launch {
                repository.logEvent(
                    eventType = "DEVICE_LOCKED",
                    threatLevel = ThreatLevel.INFO,
                    title = "Screen Locked by GuardianLock",
                    details = "DevicePolicyManager.lockNow() executed successfully.",
                    actionTaken = "Screen turned off and locked"
                )
            }
        } else {
            showToast("Device Administrator required to force lock device")
        }
    }

    fun testIntruderCameraCapture(cause: String = "MANUAL_SECURITY_SNAP") {
        viewModelScope.launch {
            val loc = locationTrackerManager.getCurrentLocation()
            val failedCount = securityProfile.value.failedAttemptCount
            intruderCameraManager.captureIntruderEvidence(
                triggerCause = cause,
                failedAttemptCount = failedCount,
                latitude = loc?.latitude,
                longitude = loc?.longitude,
                onCaptured = { entity ->
                    viewModelScope.launch {
                        repository.saveIntruderEvidence(entity)
                        showToast("Intruder Evidence Captured & Encrypted")
                    }
                },
                onError = { err ->
                    showToast("Camera capture fallback: $err")
                }
            )
        }
    }

    fun refreshLocation() {
        viewModelScope.launch {
            val loc = locationTrackerManager.getCurrentLocation()
            if (loc != null) {
                val address = locationTrackerManager.reverseGeocode(loc.latitude, loc.longitude)
                repository.updateTelemetry {
                    it.copy(
                        lastKnownLat = loc.latitude,
                        lastKnownLng = loc.longitude,
                        lastKnownAddress = address,
                        locationAccuracyMeters = loc.accuracy
                    )
                }
            }
        }
    }

    fun updateSirenConfig(config: SirenConfig) {
        repository.updateSirenConfig(config)
        showToast("Siren settings updated")
    }

    fun updateMotionSensitivity(sensitivity: MotionSensitivity) {
        repository.updateMotionSensitivity(sensitivity)
        showToast("Motion sensitivity set to ${sensitivity.label}")
    }

    fun updateEmergencyContact(contact: EmergencyContact) {
        repository.updateEmergencyContact(contact)
        showToast("Emergency contact updated")
    }

    fun deleteEvidence(id: Long) {
        viewModelScope.launch {
            repository.deleteEvidence(id)
            showToast("Evidence removed from vault")
        }
    }

    fun clearAllEvidence() {
        viewModelScope.launch {
            repository.clearAllEvidence()
            showToast("Evidence vault wiped")
        }
    }

    fun resolveAllEvents() {
        viewModelScope.launch {
            repository.resolveAllEvents()
            showToast("All security alerts marked resolved")
        }
    }

    fun clearAllEvents() {
        viewModelScope.launch {
            repository.clearAllEvents()
            showToast("Security audit log cleared")
        }
    }

    fun completeOnboarding(
        pin: String,
        backupPassword: String,
        question: String,
        answer: String,
        contact: EmergencyContact,
        sirenConfig: SirenConfig,
        sensitivity: MotionSensitivity
    ) {
        repository.completeSetup(pin, backupPassword, question, answer, contact, sirenConfig, sensitivity)
        showToast("GuardianLock Protection Profile Armed!")
    }

    fun decryptPhotoForViewing(filePath: String) {
        viewModelScope.launch {
            val bitmap = intruderCameraManager.decryptEvidencePhoto(filePath)
            _selectedEvidencePhoto.value = bitmap
        }
    }

    fun closePhotoViewer() {
        _selectedEvidencePhoto.value = null
    }

    fun refreshDiagnostics(context: Context) {
        val hasCamera = ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val hasFineLoc = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasNotif = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

        val isAdmin = DeviceAdminManager.isDeviceAdminActive(context)
        val isDevOwner = DeviceAdminManager.isDeviceOwner(context)
        val isBiometric = BiometricAuthManager.isBiometricAvailable(context) == BiometricAuthManager.BiometricStatus.AVAILABLE
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isIgnoringBattery = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else true

        val isDebugTampered = AntiTamperDetector.checkIsDebugOrRooted(context)

        val items = listOf(
            DiagnosticItem("Camera Hardware Permission", "Allows intruder snapshot on wrong password", hasCamera, true, "Grant Camera", DiagnosticCategory.PERMISSIONS),
            DiagnosticItem("GPS Location Permission", "Tracks device coordinates on theft alarm", hasFineLoc, true, "Grant Location", DiagnosticCategory.PERMISSIONS),
            DiagnosticItem("Push Notifications", "Shows persistent shield & alert status", hasNotif, false, "Grant Notifications", DiagnosticCategory.PERMISSIONS),
            DiagnosticItem("Device Administrator Policy", "Enables instant screen lock & brute force detection", isAdmin, true, "Activate Admin", DiagnosticCategory.SYSTEM_POLICY),
            DiagnosticItem("Android Enterprise / Device Owner", "Hardware reset protection & tamper resilience", isDevOwner, false, "View ADB Guide", DiagnosticCategory.SYSTEM_POLICY),
            DiagnosticItem("Biometric Sensor Enrolled", "Hardware TEE fingerprint/face verification", isBiometric, false, "Enroll Fingerprint", DiagnosticCategory.HARDWARE_SENSORS),
            DiagnosticItem("Battery Optimization Exemption", "Guarantees reliable background motion sensing", isIgnoringBattery, false, "Optimize Battery", DiagnosticCategory.INTEGRITY),
            DiagnosticItem("Integrity / Anti-Root Check", if (isDebugTampered) "Debug/Root environment detected" else "Firmware environment secure", !isDebugTampered, false, null, DiagnosticCategory.INTEGRITY)
        )

        val score = (items.count { it.isSatisfied }.toFloat() / items.size * 100).toInt()

        _diagnosticsReport.value = DiagnosticsReport(
            isDeviceAdminActive = isAdmin,
            isDeviceOwnerProvisioned = isDevOwner,
            isCameraPermissionGranted = hasCamera,
            isLocationPermissionGranted = hasFineLoc,
            isNotificationPermissionGranted = hasNotif,
            isBiometricEnrolled = isBiometric,
            isIgnoringBatteryOptimizations = isIgnoringBattery,
            isDebugOrRootSuspicious = isDebugTampered,
            batteryImpactRating = if (securityProfile.value.isTheftMotionArmed) "BALANCED (~1.2%/hr)" else "MINIMAL (<0.4%/hr)",
            overallHealthScore = score,
            items = items
        )
    }

    fun simulateRemoteCommand(command: String, context: Context) {
        viewModelScope.launch {
            when (command) {
                "LOCK_NOW" -> {
                    lockDevice(context)
                    repository.logEvent(
                        eventType = "REMOTE_LOCK_COMMAND",
                        threatLevel = ThreatLevel.WARNING,
                        title = "Remote Lock Received via Cloud",
                        details = "Command origin: Authenticated Owner Web Console.",
                        actionTaken = "Screen locked"
                    )
                }
                "TRIGGER_SIREN" -> {
                    startSiren()
                    repository.logEvent(
                        eventType = "REMOTE_SIREN_COMMAND",
                        threatLevel = ThreatLevel.CRITICAL,
                        title = "Remote Siren Triggered",
                        details = "Emergency alarm sounded from remote dashboard.",
                        actionTaken = "Sounding max volume alarm"
                    )
                }
                "LOCATE_DEVICE" -> {
                    refreshLocation()
                    showToast("Remote GPS Telemetry Synced")
                    repository.logEvent(
                        eventType = "REMOTE_LOCATE_COMMAND",
                        threatLevel = ThreatLevel.INFO,
                        title = "Remote Location Telemetry Synced",
                        details = "Coordinates dispatched to owner cloud account.",
                        actionTaken = "Telemetry updated"
                    )
                }
                "MARK_STOLEN" -> {
                    toggleSafetyMode(true)
                    repository.logEvent(
                        eventType = "REMOTE_STOLEN_COMMAND",
                        threatLevel = ThreatLevel.CRITICAL,
                        title = "Device Marked as STOLEN",
                        details = "Owner flagged device stolen from Remote Web Console.",
                        actionTaken = "Maximum safety lockdown + siren engaged"
                    )
                }
            }
        }
    }
}
