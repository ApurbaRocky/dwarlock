package com.example.data.model

data class DiagnosticItem(
    val title: String,
    val description: String,
    val isSatisfied: Boolean,
    val isCritical: Boolean,
    val actionLabel: String? = null,
    val category: DiagnosticCategory
)

enum class DiagnosticCategory {
    PERMISSIONS,
    SYSTEM_POLICY,
    HARDWARE_SENSORS,
    INTEGRITY
}

data class DiagnosticsReport(
    val isDeviceAdminActive: Boolean = false,
    val isDeviceOwnerProvisioned: Boolean = false,
    val isCameraPermissionGranted: Boolean = false,
    val isLocationPermissionGranted: Boolean = false,
    val isNotificationPermissionGranted: Boolean = false,
    val isBiometricEnrolled: Boolean = false,
    val isIgnoringBatteryOptimizations: Boolean = false,
    val isDebugOrRootSuspicious: Boolean = false,
    val batteryImpactRating: String = "OPTIMAL (0.8% / hr)",
    val overallHealthScore: Int = 85,
    val items: List<DiagnosticItem> = emptyList()
)
