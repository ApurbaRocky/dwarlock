package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.GuardianApplication
import com.example.data.model.ThreatLevel
import com.example.service.SecurityMonitorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootAndPowerReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent?) {
        val app = context.applicationContext as? GuardianApplication ?: return
        val repo = app.securityRepository

        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED -> {
                scope.launch {
                    repo.logEvent(
                        eventType = "REBOOT_DETECTED",
                        threatLevel = ThreatLevel.INFO,
                        title = "Device Reboot Completed",
                        details = "Device restarted. GuardianLock security services restored.",
                        actionTaken = "Restored protection profile"
                    )

                    // Auto restart security service if theft detection was armed
                    if (repo.securityProfile.value.isTheftMotionArmed) {
                        SecurityMonitorService.startService(context)
                    }
                }
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                scope.launch {
                    repo.updateTelemetry { it.copy(isPowerConnected = false) }
                    val profile = repo.securityProfile.value
                    if (profile.isTheftMotionArmed && profile.isPowerDisconnectAlarmEnabled) {
                        repo.logEvent(
                            eventType = "CHARGER_UNPLUGGED",
                            threatLevel = ThreatLevel.CRITICAL,
                            title = "Charger Disconnected Alarm!",
                            details = "Power cable removed while Theft Protection is armed.",
                            actionTaken = "Triggered theft alarm sequence"
                        )
                        repo.updateTelemetry { it.copy(isSirenPlaying = true) }
                        // Trigger siren
                        app.sirenAlarmEngine.startSiren(profile.sirenConfig) {
                            repo.updateTelemetry { it.copy(isSirenPlaying = false) }
                        }
                    }
                }
            }
            Intent.ACTION_POWER_CONNECTED -> {
                scope.launch {
                    repo.updateTelemetry { it.copy(isPowerConnected = true) }
                }
            }
            Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                val isAirplaneMode = intent.getBooleanExtra("state", false)
                if (isAirplaneMode) {
                    scope.launch {
                        repo.logEvent(
                            eventType = "AIRPLANE_MODE_ENABLED",
                            threatLevel = ThreatLevel.WARNING,
                            title = "Airplane Mode Activated",
                            details = "Network radios were switched off. Potential anti-tracking attempt.",
                            actionTaken = "Logged security state"
                        )
                    }
                }
            }
        }
    }
}
