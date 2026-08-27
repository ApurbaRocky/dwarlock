package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.GuardianApplication
import com.example.MainActivity
import com.example.data.model.ThreatLevel
import com.example.hardware.MotionTheftDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SecurityMonitorService : Service() {

    private var motionDetector: MotionTheftDetector? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildForegroundNotification()
        startForeground(NOTIFICATION_ID, notification)

        val app = applicationContext as? GuardianApplication
        val repo = app?.securityRepository

        if (repo != null) {
            val profile = repo.securityProfile.value
            motionDetector = MotionTheftDetector(
                context = this,
                onMotionDetected = { delta ->
                    scope.launch {
                        repo.logEvent(
                            eventType = "THEFT_MOTION",
                            threatLevel = ThreatLevel.CRITICAL,
                            title = "Motion Spike Detected! (Δ $delta)",
                            details = "Suspicious movement detected while device was stationary.",
                            actionTaken = "Triggered theft siren & screen lock"
                        )
                        repo.updateTelemetry { it.copy(isSirenPlaying = true) }
                        // Trigger siren
                        app.sirenAlarmEngine.startSiren(profile.sirenConfig) {
                            repo.updateTelemetry { it.copy(isSirenPlaying = false) }
                        }
                    }
                },
                onTelemetryUpdate = { accel ->
                    repo.updateTelemetry { it.copy(currentAcceleration = accel) }
                }
            )
            motionDetector?.startListening(
                sensitivity = profile.motionSensitivity,
                gracePeriodSeconds = profile.armingGracePeriodSeconds
            )
        }

        return START_STICKY
    }

    override fun onDestroy() {
        motionDetector?.stopListening()
        motionDetector = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "GuardianLock Active Shield",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors sensors and protects device against theft in background"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("GuardianLock Active")
            .setContentText("Theft & Motion Protection Armed • Tap to view dashboard")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "guardianlock_shield_channel"
        const val NOTIFICATION_ID = 1001

        fun startService(context: Context) {
            val intent = Intent(context, SecurityMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, SecurityMonitorService::class.java)
            context.stopService(intent)
        }
    }
}
