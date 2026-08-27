package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.entity.SecurityEventEntity
import com.example.data.model.ProtectionStatus
import com.example.data.model.ThreatLevel
import com.example.ui.components.PinEntryDialog
import com.example.ui.components.SecurityDisclosureBanner
import com.example.ui.components.SecurityStatusCard
import com.example.ui.navigation.GuardianScreen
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: GuardianViewModel,
    onNavigate: (GuardianScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    val status by viewModel.protectionStatus.collectAsStateWithLifecycle()
    val profile by viewModel.securityProfile.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetryState.collectAsStateWithLifecycle()
    val isSirenActive by viewModel.isSirenActive.collectAsStateWithLifecycle()
    val recentEvents by viewModel.recentEvents.collectAsStateWithLifecycle()

    var showPinDialogForDisarm by remember { mutableStateOf(false) }

    if (showPinDialogForDisarm) {
        PinEntryDialog(
            title = "Confirm Disarm",
            subtitle = "Enter Master PIN to stand down active anti-theft sentry",
            onVerifyPin = { pin ->
                val ok = viewModel.verifyMasterPin(pin)
                if (ok) {
                    viewModel.disarmSystem()
                }
                ok
            },
            onBiometricClick = {
                activity?.let {
                    viewModel.authenticateWithBiometrics(it) {
                        viewModel.disarmSystem()
                        showPinDialogForDisarm = false
                    }
                }
            },
            onDismiss = { showPinDialogForDisarm = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Zero-Knowledge & Security Disclosure Banner
        item {
            SecurityDisclosureBanner()
        }

        // 2. Main Hero Security Status Card
        item {
            SecurityStatusCard(
                status = status,
                telemetry = telemetry,
                isSirenActive = isSirenActive,
                onToggleArm = {
                    if (status == ProtectionStatus.PROTECTED || status == ProtectionStatus.SAFETY_MODE_ACTIVE) {
                        showPinDialogForDisarm = true
                    } else {
                        viewModel.armSystem(context)
                    }
                },
                onTriggerSiren = {
                    viewModel.triggerEmergencySiren(context, "Manual Test Siren Blast")
                },
                onStopSiren = {
                    viewModel.stopSiren()
                }
            )
        }

        // 3. Defense Modules Grid Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DEFENSE MODULES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextSecondary,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Configure",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalPrimary,
                    modifier = Modifier.clickable { onNavigate(GuardianScreen.SECURITY) }
                )
            }
        }

        // 4. Defense Modules 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DefenseModuleCard(
                        title = "Motion Sentry",
                        subtitle = if (profile.isTheftMotionArmed) "Armed • Accelerometer" else "Standby (Disarmed)",
                        icon = Icons.Default.MotionPhotosOn,
                        isActive = profile.isTheftMotionArmed,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuardianScreen.SECURITY) }
                    )
                    DefenseModuleCard(
                        title = "Intruder Cam",
                        subtitle = if (profile.isIntruderCameraEnabled) "Active • Front Camera" else "Disabled",
                        icon = Icons.Default.CameraAlt,
                        isActive = profile.isIntruderCameraEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuardianScreen.EVIDENCE) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DefenseModuleCard(
                        title = "Power Sentry",
                        subtitle = if (profile.isPowerDisconnectAlarmEnabled) "Active • Cable Monitor" else "Disabled",
                        icon = Icons.Default.Power,
                        isActive = profile.isPowerDisconnectAlarmEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuardianScreen.SECURITY) }
                    )
                    DefenseModuleCard(
                        title = "Offline Guard",
                        subtitle = if (profile.isAirplaneModeDetectionEnabled) "Active • Airplane Monitor" else "Disabled",
                        icon = Icons.Default.SimCard,
                        isActive = profile.isAirplaneModeDetectionEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuardianScreen.SECURITY) }
                    )
                }
            }
        }

        // 5. Recent Activity Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AUDIT & RECENT EVENTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextSecondary,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "View All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalPrimary,
                    modifier = Modifier.clickable { onNavigate(GuardianScreen.EVENTS) }
                )
            }
        }

        // 6. Recent Events List
        if (recentEvents.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurfaceVariant),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No security alerts recorded yet.",
                            fontSize = 13.sp,
                            color = MinimalTextSecondary
                        )
                        Text(
                            text = "Device integrity and sentry protection are in nominal state.",
                            fontSize = 11.sp,
                            color = MinimalTextMuted
                        )
                    }
                }
            }
        } else {
            items(recentEvents.take(4)) { event ->
                CleanMinimalEventItem(
                    event = event,
                    onClick = { onNavigate(GuardianScreen.EVENTS) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DefenseModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("module_card_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MinimalSurfaceVariant else MinimalSurface
        ),
        border = BorderStroke(1.dp, MinimalBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isActive) MinimalPrimaryAccent else MinimalSurfaceSubtle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isActive) MinimalPrimary else MinimalTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isActive) MinimalPrimary else MinimalBorder)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MinimalTextPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = if (isActive) MinimalTextSecondary else MinimalTextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CleanMinimalEventItem(
    event: SecurityEventEntity,
    onClick: () -> Unit
) {
    val timeFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val formattedTime = remember(event.timestamp) { timeFormat.format(Date(event.timestamp)) }

    val (indicatorColor, chipBg, chipText) = when (event.threatLevel) {
        ThreatLevel.CRITICAL.name, ThreatLevel.INTRUDER.name -> Triple(MinimalAlertRed, MinimalAlertContainer, MinimalAlertText)
        ThreatLevel.WARNING.name -> Triple(MinimalWarningAmber, MinimalWarningContainer, MinimalWarningAmber)
        else -> Triple(MinimalPrimary, MinimalPrimaryContainer, MinimalPrimaryDark)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("event_item_${event.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = BorderStroke(1.dp, MinimalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left color indicator pill
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(indicatorColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = event.details,
                    fontSize = 11.sp,
                    color = MinimalTextSecondary,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(chipBg)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = event.threatLevel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = chipText
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = formattedTime,
                    fontSize = 10.sp,
                    color = MinimalTextMuted
                )
            }
        }
    }
}
