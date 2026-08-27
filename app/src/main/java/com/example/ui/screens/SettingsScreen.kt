package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EmergencyContact
import com.example.security.DeviceAdminManager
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
fun SettingsScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile by viewModel.securityProfile.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnosticsReport.collectAsStateWithLifecycle()

    var showEmergencyEditDialog by remember { mutableStateOf(false) }
    var showDeviceOwnerGuide by remember { mutableStateOf(false) }
    var showLimitationsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshDiagnostics(context)
    }

    if (showEmergencyEditDialog) {
        var name by remember { mutableStateOf(profile.emergencyContact.name) }
        var phone by remember { mutableStateOf(profile.emergencyContact.phoneNumber) }
        var email by remember { mutableStateOf(profile.emergencyContact.email) }

        AlertDialog(
            onDismissRequest = { showEmergencyEditDialog = false },
            containerColor = MinimalSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text("Emergency Contact Settings", color = MinimalTextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Contact Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MinimalPrimary,
                            unfocusedBorderColor = MinimalBorder,
                            focusedTextColor = MinimalTextPrimary,
                            unfocusedTextColor = MinimalTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MinimalPrimary,
                            unfocusedBorderColor = MinimalBorder,
                            focusedTextColor = MinimalTextPrimary,
                            unfocusedTextColor = MinimalTextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Emergency Email") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MinimalPrimary,
                            unfocusedBorderColor = MinimalBorder,
                            focusedTextColor = MinimalTextPrimary,
                            unfocusedTextColor = MinimalTextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                ElevatedButton(
                    onClick = {
                        viewModel.updateEmergencyContact(
                            EmergencyContact(
                                name = name,
                                phoneNumber = phone,
                                email = email,
                                isAutoNotifyEnabled = true,
                                sendSmsOnIntruder = true,
                                sendGpsLocation = true
                            )
                        )
                        showEmergencyEditDialog = false
                    },
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MinimalPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Contact", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showEmergencyEditDialog = false },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel", color = MinimalTextSecondary)
                }
            }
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
                text = "Security & Governance",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MinimalTextPrimary
            )
            Text(
                text = "System policy, diagnostics, credentials, and enterprise administration",
                style = MaterialTheme.typography.bodyMedium,
                color = MinimalTextSecondary
            )
        }

        // 1. Device Security Health & Anti-Tamper Auditor
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("health_diagnostics_card"),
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
                                    .background(MinimalPrimaryAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Security, null, tint = MinimalPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Protection Diagnostics",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextPrimary
                                )
                                Text(
                                    text = "Integrity Score: ${diagnostics.overallHealthScore}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (diagnostics.overallHealthScore >= 80) MinimalPrimary else MinimalWarningAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { viewModel.refreshDiagnostics(context) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MinimalBorder)
                        ) {
                            Text("Audit", color = MinimalPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    diagnostics.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (item.isSatisfied) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (item.isSatisfied) MinimalPrimary else MinimalWarningAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextPrimary
                                    )
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }

                            if (!item.isSatisfied && item.actionLabel != null) {
                                TextButton(
                                    onClick = {
                                        if (item.title.contains("Admin")) {
                                            context.startActivity(DeviceAdminManager.getDeviceAdminIntent(context))
                                        } else {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.fromParts("package", context.packageName, null)
                                            }
                                            context.startActivity(intent)
                                        }
                                    }
                                ) {
                                    Text(item.actionLabel, fontSize = 11.sp, color = MinimalPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Emergency Contact Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                                    .background(MinimalPrimaryAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ContactPhone, null, tint = MinimalPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Emergency Contact",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextPrimary
                                )
                                Text(
                                    text = if (profile.emergencyContact.name.isNotBlank()) profile.emergencyContact.name else "Not Configured",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MinimalTextSecondary
                                )
                            }
                        }

                        ElevatedButton(
                            onClick = { showEmergencyEditDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = MinimalSurfaceVariant,
                                contentColor = MinimalPrimary
                            ),
                            elevation = ButtonDefaults.elevatedButtonElevation(0.dp)
                        ) {
                            Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (profile.emergencyContact.phoneNumber.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Phone: ${profile.emergencyContact.phoneNumber} • Email: ${profile.emergencyContact.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }
        }

        // 3. Android Enterprise / Device Owner Provisioning Guide
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                                    .background(MinimalPrimaryAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Terminal, null, tint = MinimalPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Device Owner Provisioning",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextPrimary
                                )
                                Text(
                                    text = if (profile.deviceOwnerProvisioned) "Provisioned (Maximum Enterprise Level)" else "Not Provisioned (ADB Instructions)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (profile.deviceOwnerProvisioned) MinimalPrimary else MinimalTextSecondary
                                )
                            }
                        }

                        IconButton(onClick = { showDeviceOwnerGuide = !showDeviceOwnerGuide }) {
                            Icon(
                                imageVector = if (showDeviceOwnerGuide) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MinimalTextSecondary
                            )
                        }
                    }

                    AnimatedVisibility(visible = showDeviceOwnerGuide) {
                        Column(
                            modifier = Modifier
                                .padding(top = 14.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MinimalSurfaceVariant)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "To grant GuardianLock Device Owner rights via ADB (Factory reset state / unmanaged device):",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "adb shell dpm set-device-owner com.aistudio.guardianlock.secapp/.receiver.GuardianDeviceAdminReceiver",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MinimalPrimaryDark,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Capabilities unlocked with Device Owner:\n• Prevent uninstallation\n• Hardware reset policy protection\n• Strict screen lock enforcement",
                                fontSize = 11.sp,
                                color = MinimalTextSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // 4. Platform Security Limitations Document
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                                    .background(MinimalWarningContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MenuBook, null, tint = MinimalWarningAmber, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Platform Security Limitations",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextPrimary
                                )
                                Text(
                                    text = "Android OS constraints & design boundaries",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MinimalTextSecondary
                                )
                            }
                        }

                        IconButton(onClick = { showLimitationsDialog = !showLimitationsDialog }) {
                            Icon(
                                imageVector = if (showLimitationsDialog) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MinimalTextSecondary
                            )
                        }
                    }

                    AnimatedVisibility(visible = showLimitationsDialog) {
                        Column(
                            modifier = Modifier
                                .padding(top = 14.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MinimalSurfaceVariant)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "1. Normal Android apps cannot survive arbitrary bootloader unlocks or factory resets without OEM/Device Owner integration.\n" +
                                        "2. Biometric data is never exported to apps (Android verifies against hardware TEE).\n" +
                                        "3. Background camera execution requires proper permissions and foreground service notification.\n" +
                                        "4. Siren volume cannot override broken hardware speakers or certain OEM volume locks without proper permissions.\n" +
                                        "5. Device-wide screen locking relies on Device Administrator / DevicePolicyManager.",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
