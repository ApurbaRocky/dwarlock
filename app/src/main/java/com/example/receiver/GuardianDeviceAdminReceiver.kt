package com.example.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.GuardianApplication
import com.example.data.model.ThreatLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GuardianDeviceAdminReceiver : DeviceAdminReceiver() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(context, "GuardianLock Device Admin Protection Enabled", Toast.LENGTH_SHORT).show()
        val app = context.applicationContext as? GuardianApplication ?: return
        scope.launch {
            app.securityRepository.logEvent(
                eventType = "DEVICE_ADMIN_ENABLED",
                threatLevel = ThreatLevel.INFO,
                title = "Device Administrator Activated",
                details = "GuardianLock gained remote lock and screen policy capabilities.",
                actionTaken = "Policy enforced"
            )
        }
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        val app = context.applicationContext as? GuardianApplication ?: return
        scope.launch {
            app.securityRepository.logEvent(
                eventType = "DEVICE_ADMIN_DISABLED",
                threatLevel = ThreatLevel.CRITICAL,
                title = "Device Admin Rights Revoked",
                details = "Protection weakened: Device Administrator privileges were revoked.",
                actionTaken = "Alert dispatched to security dashboard"
            )
        }
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "WARNING: Disabling GuardianLock removes automatic screen lock, intruder defense, and theft siren alarms!"
    }

    override fun onPasswordFailed(context: Context, intent: Intent) {
        super.onPasswordFailed(context, intent)
        val app = context.applicationContext as? GuardianApplication ?: return
        scope.launch {
            app.securityRepository.logEvent(
                eventType = "SYSTEM_LOCK_FAILED",
                threatLevel = ThreatLevel.WARNING,
                title = "System Lock Screen Failed Attempt",
                details = "Incorrect PIN/Pattern entered on device lock screen.",
                actionTaken = "Increased vigilance"
            )
        }
    }

    override fun onPasswordSucceeded(context: Context, intent: Intent) {
        super.onPasswordSucceeded(context, intent)
    }
}
