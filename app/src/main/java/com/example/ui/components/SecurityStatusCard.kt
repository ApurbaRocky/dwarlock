package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProtectionStatus
import com.example.data.model.TelemetryState
import com.example.ui.theme.MinimalAlertBorder
import com.example.ui.theme.MinimalAlertContainer
import com.example.ui.theme.MinimalAlertRed
import com.example.ui.theme.MinimalAlertText
import com.example.ui.theme.MinimalBg
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalPrimary
import com.example.ui.theme.MinimalPrimaryAccent
import com.example.ui.theme.MinimalPrimaryContainer
import com.example.ui.theme.MinimalPrimaryDark
import com.example.ui.theme.MinimalSuccessContainer
import com.example.ui.theme.MinimalSuccessGreen
import com.example.ui.theme.MinimalSurface
import com.example.ui.theme.MinimalSurfaceSubtle
import com.example.ui.theme.MinimalSurfaceVariant
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextPrimary
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.theme.MinimalWarningAmber
import com.example.ui.theme.MinimalWarningContainer

@Composable
fun SecurityStatusCard(
    status: ProtectionStatus,
    telemetry: TelemetryState,
    isSirenActive: Boolean,
    onToggleArm: () -> Unit,
    onTriggerSiren: () -> Unit,
    onStopSiren: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val isAlertState = status == ProtectionStatus.SAFETY_MODE_ACTIVE || status == ProtectionStatus.PROTECTION_LOST
    val isArmedState = status == ProtectionStatus.PROTECTED || status == ProtectionStatus.DEVICE_OWNER_ACTIVE

    val cardBg = when {
        status == ProtectionStatus.SAFETY_MODE_ACTIVE -> MinimalAlertContainer
        isArmedState -> MinimalPrimary
        else -> MinimalSurfaceVariant
    }
    val cardBorder = when {
        status == ProtectionStatus.SAFETY_MODE_ACTIVE -> MinimalAlertBorder
        isArmedState -> Color.Transparent
        else -> MinimalBorder
    }
    val contentColor = when {
        status == ProtectionStatus.SAFETY_MODE_ACTIVE -> MinimalAlertText
        isArmedState -> Color.White
        else -> MinimalTextPrimary
    }
    val badgeBg = when {
        status == ProtectionStatus.SAFETY_MODE_ACTIVE -> MinimalAlertRed
        isArmedState -> Color.White.copy(alpha = 0.2f)
        else -> MinimalBorder
    }
    val badgeTextColor = when {
        status == ProtectionStatus.SAFETY_MODE_ACTIVE -> Color.White
        isArmedState -> Color.White
        else -> MinimalTextSecondary
    }
    val levelText = when {
        status == ProtectionStatus.SAFETY_MODE_ACTIVE -> "EMERGENCY"
        isArmedState -> "SYSTEM LEVEL: 3"
        else -> "STANDBY"
    }

    val statusTitle = when (status) {
        ProtectionStatus.SAFETY_MODE_ACTIVE -> "Safety Mode Active"
        ProtectionStatus.PROTECTED -> "Secure & Armed"
        ProtectionStatus.DEVICE_OWNER_ACTIVE -> "Enterprise Owner Active"
        ProtectionStatus.PARTIALLY_PROTECTED -> "Partially Protected"
        ProtectionStatus.DISARMED -> "Defense Standby"
        ProtectionStatus.PROTECTION_LOST -> "Protection Weakened"
    }

    val statusSubtext = when (status) {
        ProtectionStatus.SAFETY_MODE_ACTIVE -> "Device is on maximum red alert lock. Siren and telemetry broadcast active."
        ProtectionStatus.PROTECTED -> "All 12 anti-theft sensors and biometric protections active. Monitored 24/7."
        ProtectionStatus.DEVICE_OWNER_ACTIVE -> "Android Enterprise device policies strictly enforced."
        ProtectionStatus.PARTIALLY_PROTECTED -> "Some security permissions required for full hardware sentry."
        ProtectionStatus.DISARMED -> "Motion and perimeter theft sentry in standby mode."
        ProtectionStatus.PROTECTION_LOST -> "Permissions or device admin privileges require attention."
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("security_status_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg as Color),
        border = BorderStroke(1.dp, cardBorder as Color)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            // Top Row: Shield Icon + System Level Badge + Siren indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isArmedState) Color.White.copy(alpha = 0.2f) else MinimalPrimaryAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAlertState) Icons.Default.Warning else Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (isArmedState) Color.White else (if (isAlertState) MinimalAlertRed else MinimalPrimary),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isSirenActive) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MinimalAlertRed)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Siren Active",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "SIREN ON",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeBg as Color)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = levelText as String,
                            color = badgeTextColor as Color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Status Heading
            Text(
                text = statusTitle,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor as Color,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = statusSubtext,
                fontSize = 13.sp,
                color = if (isArmedState) Color.White.copy(alpha = 0.85f) else MinimalTextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Minimal Live Sensor Telemetry Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isArmedState) Color.White.copy(alpha = 0.15f) else MinimalSurface)
                    .border(
                        1.dp,
                        if (isArmedState) Color.White.copy(alpha = 0.2f) else MinimalBorder,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                TelemetryItem(
                    icon = Icons.Default.MotionPhotosOn,
                    label = "Motion Δ",
                    value = "%.1f m/s²".format(telemetry.currentAcceleration),
                    isDarkBg = isArmedState,
                    isAlert = telemetry.currentAcceleration > 3.0f
                )
                TelemetryItem(
                    icon = Icons.Default.Power,
                    label = "Power",
                    value = if (telemetry.isPowerConnected) "Connected" else "Battery",
                    isDarkBg = isArmedState,
                    isAlert = false
                )
                TelemetryItem(
                    icon = Icons.Default.GpsFixed,
                    label = "GPS Fix",
                    value = if (telemetry.lastKnownLat != null) "Accurate" else "Active",
                    isDarkBg = isArmedState,
                    isAlert = false
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Clean Minimal Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElevatedButton(
                    onClick = onToggleArm,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("arm_toggle_button"),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = if (isArmedState) Color.White else MinimalPrimary,
                        contentColor = if (isArmedState) MinimalPrimaryDark else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(
                        imageVector = if (isArmedState) Icons.Default.Lock else Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArmedState) "Disarm Sentry" else "Arm Theft Guard",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                OutlinedButton(
                    onClick = if (isSirenActive) onStopSiren else onTriggerSiren,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("siren_toggle_button"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSirenActive) MinimalAlertContainer else Color.Transparent,
                        contentColor = if (isSirenActive) MinimalAlertRed else (if (isArmedState) Color.White else MinimalTextPrimary)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSirenActive) MinimalAlertBorder else (if (isArmedState) Color.White.copy(alpha = 0.4f) else MinimalBorder)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSirenActive) "Stop Siren" else "Test Siren",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    isDarkBg: Boolean,
    isAlert: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isAlert) MinimalAlertRed else (if (isDarkBg) Color.White.copy(alpha = 0.8f) else MinimalPrimary),
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDarkBg) Color.White.copy(alpha = 0.8f) else MinimalTextSecondary
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isAlert) MinimalAlertRed else (if (isDarkBg) Color.White else MinimalTextPrimary)
        )
    }
}
