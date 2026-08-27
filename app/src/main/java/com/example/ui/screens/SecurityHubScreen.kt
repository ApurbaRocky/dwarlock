package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MotionSensitivity
import com.example.data.model.ProtectionStatus
import com.example.data.model.SirenConfig
import com.example.ui.components.PinEntryDialog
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
import com.example.ui.viewmodel.GuardianViewModel

@Composable
fun SecurityHubScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    val profile by viewModel.securityProfile.collectAsStateWithLifecycle()
    val status by viewModel.protectionStatus.collectAsStateWithLifecycle()
    val isOwnerAuth by viewModel.isOwnerAuthenticated.collectAsStateWithLifecycle()

    var showPinDialogForSafetyMode by remember { mutableStateOf(false) }

    if (showPinDialogForSafetyMode) {
        PinEntryDialog(
            title = if (profile.isSafetyModeActive) "Deactivate Safety Mode" else "Activate Safety Mode",
            subtitle = if (profile.isSafetyModeActive) "Enter PIN to release emergency lock" else "Enter Master PIN to engage maximum lockdown",
            onVerifyPin = { pin ->
                val ok = viewModel.verifyMasterPin(pin)
                if (ok) {
                    if (profile.isSafetyModeActive) {
                        viewModel.deactivateSafetyMode()
                    } else {
                        viewModel.activateSafetyMode(context)
                    }
                }
                ok
            },
            onBiometricClick = {
                activity?.let {
                    viewModel.authenticateWithBiometrics(it) {
                        if (profile.isSafetyModeActive) {
                            viewModel.deactivateSafetyMode()
                        } else {
                            viewModel.activateSafetyMode(context)
                        }
                        showPinDialogForSafetyMode = false
                    }
                }
            },
            onDismiss = { showPinDialogForSafetyMode = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Security Configuration",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MinimalTextPrimary
            )
            Text(
                text = "Granular hardware sensors, intruder traps, alarm settings & triggers",
                style = MaterialTheme.typography.bodyMedium,
                color = MinimalTextSecondary
            )
        }

        // 1. Safety Mode Card (Emergency Red Alert Lock)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("safety_mode_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (profile.isSafetyModeActive) MinimalAlertContainer else MinimalSurfaceVariant
                ),
                border = BorderStroke(
                    1.dp,
                    if (profile.isSafetyModeActive) MinimalAlertBorder else MinimalBorder
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (profile.isSafetyModeActive) MinimalAlertRed.copy(alpha = 0.15f)
                                        else MinimalPrimaryAccent
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (profile.isSafetyModeActive) MinimalAlertRed else MinimalPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Red Alert Safety Mode",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (profile.isSafetyModeActive) MinimalAlertText else MinimalTextPrimary
                                )
                                Text(
                                    text = if (profile.isSafetyModeActive) "Maximum Device Lock Engaged" else "Standby (Disarmed)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (profile.isSafetyModeActive) MinimalAlertRed else MinimalTextSecondary
                                )
                            }
                        }

                        Switch(
                            checked = profile.isSafetyModeActive,
                            onCheckedChange = { showPinDialogForSafetyMode = true },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MinimalAlertRed,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = MinimalSurfaceSubtle
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Safety Mode locks all application interactions, sets siren to high alert, forces continuous GPS polling, and triggers front-camera intruder capture on any interaction.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MinimalTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // 2. Hardware Movement & Snatch Sentry
        item {
            SecuritySettingItemCard(
                title = "Movement & Snatch Sentry",
                description = "Continuous accelerometer sensor monitoring detects abrupt displacement, table pickups, and pocket snatch attempts.",
                icon = Icons.Default.MotionPhotosOn,
                iconColor = MinimalPrimary,
                isEnabled = profile.isTheftMotionArmed,
                onToggle = { viewModel.updateSecurityProfile(profile.copy(isTheftMotionArmed = it)) }
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Sensor Sensitivity:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MotionSensitivity.entries.forEach { sens ->
                        val isSelected = profile.motionSensitivity == sens
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.updateSensitivity(sens) },
                            label = { Text(sens.name, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MinimalPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = MinimalSurfaceSubtle,
                                labelColor = MinimalTextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MinimalBorder,
                                selectedBorderColor = MinimalPrimary
                            )
                        )
                    }
                }
            }
        }

        // 3. Intruder Selfie & Failed Passcode Snaps
        item {
            SecuritySettingItemCard(
                title = "Intruder Camera Capture",
                description = "Silently takes encrypted front-camera photos upon wrong PIN entries, failed biometric checks, or unauthorized unlock events.",
                icon = Icons.Default.CameraAlt,
                iconColor = MinimalPrimary,
                isEnabled = profile.isIntruderCameraEnabled,
                onToggle = { viewModel.updateSecurityProfile(profile.copy(isIntruderCameraEnabled = it)) }
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Trigger after ${profile.maxWrongAttemptsAllowed} failed attempt(s)",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 3, 5).forEach { count ->
                            val isSelected = profile.maxWrongAttemptsAllowed == count
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.updateSecurityProfile(profile.copy(maxWrongAttemptsAllowed = count)) },
                                label = { Text("$count", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MinimalPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MinimalSurfaceSubtle,
                                    labelColor = MinimalTextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MinimalBorder,
                                    selectedBorderColor = MinimalPrimary
                                )
                            )
                        }
                    }
                }
            }
        }

        // 4. Power Disconnection Sentry
        item {
            SecuritySettingItemCard(
                title = "Charger Disconnect Alarm",
                description = "Triggers high-volume alarm immediately if the USB power cord or wireless charger is unplugged while device is armed.",
                icon = Icons.Default.Power,
                iconColor = MinimalPrimary,
                isEnabled = profile.isPowerDisconnectAlarmEnabled,
                onToggle = { viewModel.updateSecurityProfile(profile.copy(isPowerDisconnectAlarmEnabled = it)) }
            )
        }

        // 5. Airplane Mode / Offline Guard
        item {
            SecuritySettingItemCard(
                title = "Offline & Airplane Mode Defense",
                description = "Monitors device connectivity. Triggers siren and security capture if Airplane mode is toggled while armed.",
                icon = Icons.Default.SimCard,
                iconColor = MinimalPrimary,
                isEnabled = profile.isAirplaneModeDetectionEnabled,
                onToggle = { viewModel.updateSecurityProfile(profile.copy(isAirplaneModeDetectionEnabled = it)) }
            )
        }

        // 6. Siren & Alarm Configuration
        item {
            val isSirenActive by viewModel.isSirenActive.collectAsStateWithLifecycle()
            SecuritySettingItemCard(
                title = "Acoustic Alarm & Strobe Siren",
                description = "High-decibel dual-harmonic multi-frequency blast with immediate audio volume override, camera strobe, and haptic vibration.",
                icon = Icons.Default.NotificationsActive,
                iconColor = MinimalAlertRed,
                isEnabled = true,
                onToggle = null
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Alarm Volume: ${profile.sirenConfig.volumePercent}% (Max Gain)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextPrimary
                    )
                    Text(
                        text = "100% Boosted",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MinimalAlertRed
                    )
                }
                Slider(
                    value = profile.sirenConfig.volumePercent.toFloat(),
                    onValueChange = {
                        viewModel.updateSecurityProfile(
                            profile.copy(sirenConfig = profile.sirenConfig.copy(volumePercent = it.toInt()))
                        )
                    },
                    valueRange = 20f..100f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = MinimalAlertRed,
                        activeTrackColor = MinimalAlertRed,
                        inactiveTrackColor = MinimalBorder
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Alarm Duration: ${profile.sirenConfig.durationSeconds}s",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextPrimary
                )
                Slider(
                    value = profile.sirenConfig.durationSeconds.toFloat(),
                    onValueChange = {
                        viewModel.updateSecurityProfile(
                            profile.copy(sirenConfig = profile.sirenConfig.copy(durationSeconds = it.toInt()))
                        )
                    },
                    valueRange = 10f..120f,
                    steps = 10,
                    colors = SliderDefaults.colors(
                        thumbColor = MinimalPrimary,
                        activeTrackColor = MinimalPrimary,
                        inactiveTrackColor = MinimalBorder
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Flashlight Strobe (75ms)", fontSize = 12.sp, color = MinimalTextSecondary)
                    Switch(
                        checked = profile.sirenConfig.isFlashlightStrobeEnabled,
                        onCheckedChange = {
                            viewModel.updateSecurityProfile(
                                profile.copy(sirenConfig = profile.sirenConfig.copy(isFlashlightStrobeEnabled = it))
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MinimalPrimary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = MinimalSurfaceSubtle
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Heavy SOS Vibration", fontSize = 12.sp, color = MinimalTextSecondary)
                    Switch(
                        checked = profile.sirenConfig.isVibrationEnabled,
                        onCheckedChange = {
                            viewModel.updateSecurityProfile(
                                profile.copy(sirenConfig = profile.sirenConfig.copy(isVibrationEnabled = it))
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MinimalPrimary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = MinimalSurfaceSubtle
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (isSirenActive) {
                            viewModel.stopSiren()
                        } else {
                            viewModel.triggerEmergencySiren(context, "Direct Security Hub Test")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSirenActive) MinimalAlertRed else MinimalAlertContainer,
                        contentColor = if (isSirenActive) Color.White else MinimalAlertRed
                    )
                ) {
                    Icon(
                        imageVector = if (isSirenActive) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSirenActive) "Silence Siren Now" else "Instant Test Blast Siren",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SecuritySettingItemCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
    isEnabled: Boolean,
    onToggle: ((Boolean) -> Unit)?,
    extraContent: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("setting_card_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = BorderStroke(1.dp, MinimalBorder)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(iconColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextPrimary
                        )
                        Text(
                            text = if (isEnabled) "Active Guard" else "Disabled",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isEnabled) MinimalPrimary else MinimalTextMuted
                        )
                    }
                }

                if (onToggle != null) {
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MinimalPrimary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = MinimalSurfaceSubtle
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MinimalTextSecondary,
                lineHeight = 16.sp
            )

            extraContent?.invoke()
        }
    }
}
