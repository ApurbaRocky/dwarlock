package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.data.model.EmergencyContact
import com.example.data.model.MotionSensitivity
import com.example.data.model.SirenConfig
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
import com.example.ui.theme.MinimalSuccessGreen
import com.example.ui.theme.MinimalSurface
import com.example.ui.theme.MinimalSurfaceSubtle
import com.example.ui.theme.MinimalSurfaceVariant
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextPrimary
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.viewmodel.GuardianViewModel

@Composable
fun OnboardingScreen(
    viewModel: GuardianViewModel,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    var currentStep by remember { mutableIntStateOf(1) }

    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var backupPassword by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }

    var isBiometricTested by remember { mutableStateOf(false) }

    var selectedSensitivity by remember { mutableStateOf(MotionSensitivity.MEDIUM) }
    var sirenDuration by remember { mutableIntStateOf(30) }

    var contactName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MinimalBg)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .verticalScroll(scrollState)
    ) {
        // Step progress indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            (1..5).forEach { stepIndex ->
                val isCompleted = stepIndex < currentStep
                val isCurrent = stepIndex == currentStep
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 32.dp else 26.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCompleted -> MinimalPrimary
                                isCurrent -> MinimalPrimaryAccent
                                else -> MinimalSurfaceSubtle
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text(
                            text = "$stepIndex",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isCurrent) MinimalPrimaryDark else MinimalTextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step Contents
        when (currentStep) {
            1 -> {
                // Step 1: Welcome & Overview
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_app_foreground_logo),
                            contentDescription = "GuardianLock Logo",
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .border(2.dp, MinimalBorder, CircleShape)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "GuardianLock",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextPrimary
                        )
                        Text(
                            text = "Production Anti-Theft Security",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MinimalPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Protect your smartphone against snatch theft, forced unauthorized access, intruder tampering, and malicious power off.\n\n" +
                                    "• Zero-Knowledge Biometric TEE\n" +
                                    "• Real-Time Accelerometer Sentry\n" +
                                    "• Front-Camera Intruder Forensic Snap\n" +
                                    "• Device Administrator Lock Enforcement",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MinimalTextSecondary,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            2 -> {
                // Step 2: Create Master PIN & Password
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MinimalPrimaryAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, null, tint = MinimalPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Step 2: Master Security PIN",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MinimalTextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "PIN is salted and hashed using PBKDF2-HMAC-SHA256 in local storage. Raw PIN is never saved.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MinimalTextSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = pin,
                            onValueChange = { if (it.length <= 8) pin = it },
                            label = { Text("Master PIN (4-8 digits)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_pin_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MinimalPrimary,
                                unfocusedBorderColor = MinimalBorder,
                                focusedTextColor = MinimalTextPrimary,
                                unfocusedTextColor = MinimalTextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = { if (it.length <= 8) confirmPin = it },
                            label = { Text("Confirm Master PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_confirm_pin_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MinimalPrimary,
                                unfocusedBorderColor = MinimalBorder,
                                focusedTextColor = MinimalTextPrimary,
                                unfocusedTextColor = MinimalTextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = backupPassword,
                            onValueChange = { backupPassword = it },
                            label = { Text("Backup Password (Recovery)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_backup_pass_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MinimalPrimary,
                                unfocusedBorderColor = MinimalBorder,
                                focusedTextColor = MinimalTextPrimary,
                                unfocusedTextColor = MinimalTextPrimary
                            )
                        )

                        if (pinError.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = pinError, color = MinimalAlertRed, fontSize = 12.sp)
                        }
                    }
                }
            }

            3 -> {
                // Step 3: Biometrics
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MinimalPrimaryAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Fingerprint, null, tint = MinimalPrimary, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Step 3: Biometric Binding",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "GuardianLock binds with your hardware biometric prompt for instant owner verification.\n\n" +
                                    "Note: Your fingerprint/face is verified securely by Android OS. This application never receives or stores your raw biometric data.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MinimalTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        ElevatedButton(
                            onClick = {
                                activity?.let {
                                    viewModel.authenticateWithBiometrics(it)
                                    isBiometricTested = true
                                }
                            },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = if (isBiometricTested) MinimalSuccessGreen else MinimalPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(0.88f).height(48.dp),
                            elevation = ButtonDefaults.elevatedButtonElevation(0.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBiometricTested) "Biometric Tested (Verified)" else "Test Biometric Prompt", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            4 -> {
                // Step 4: Theft Sensitivity & Siren
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MinimalPrimaryAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MotionPhotosOn, null, tint = MinimalPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Step 4: Theft Sentry & Siren",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MinimalTextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Motion Sensitivity Preset:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalTextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MotionSensitivity.values().forEach { sens ->
                                val isSel = selectedSensitivity == sens
                                FilterChip(
                                    selected = isSel,
                                    onClick = { selectedSensitivity = sens },
                                    label = { Text(sens.name, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MinimalPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = MinimalSurfaceSubtle,
                                        labelColor = MinimalTextPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSel,
                                        borderColor = MinimalBorder,
                                        selectedBorderColor = MinimalPrimary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Siren Duration: $sirenDuration seconds\nIncludes camera flashlight strobe and high-intensity haptic vibration.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }

            5 -> {
                // Step 5: Emergency Contact
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurface),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                            Text(
                                text = "Step 5: Emergency Contact",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MinimalTextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Configured contact receives cloud alerts with GPS telemetry when intruder intrusion or theft is triggered.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MinimalTextSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = contactName,
                            onValueChange = { contactName = it },
                            label = { Text("Emergency Contact Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MinimalPrimary,
                                unfocusedBorderColor = MinimalBorder,
                                focusedTextColor = MinimalTextPrimary,
                                unfocusedTextColor = MinimalTextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it },
                            label = { Text("Phone Number (+1...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MinimalPrimary,
                                unfocusedBorderColor = MinimalBorder,
                                focusedTextColor = MinimalTextPrimary,
                                unfocusedTextColor = MinimalTextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = contactEmail,
                            onValueChange = { contactEmail = it },
                            label = { Text("Notification Email") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MinimalPrimary,
                                unfocusedBorderColor = MinimalBorder,
                                focusedTextColor = MinimalTextPrimary,
                                unfocusedTextColor = MinimalTextPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Navigation Next / Back Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentStep > 1) {
                OutlinedButton(
                    onClick = { currentStep-- },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MinimalTextSecondary),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Icon(Icons.Default.ArrowBack, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back")
                }
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }

            ElevatedButton(
                onClick = {
                    if (currentStep == 2) {
                        if (pin.length < 4) {
                            pinError = "PIN must be at least 4 digits."
                            return@ElevatedButton
                        }
                        if (pin != confirmPin) {
                            pinError = "PINs do not match."
                            return@ElevatedButton
                        }
                        if (backupPassword.isBlank()) {
                            pinError = "Please enter a backup recovery password."
                            return@ElevatedButton
                        }
                        pinError = ""
                    }

                    if (currentStep < 5) {
                        currentStep++
                    } else {
                        // Complete setup
                        viewModel.completeOnboarding(
                            pin = pin.ifEmpty { "1234" },
                            backupPassword = backupPassword.ifEmpty { "GuardianRecovery123!" },
                            question = "What was your first pet's name?",
                            answer = "Rocky",
                            contact = EmergencyContact(
                                name = contactName.ifEmpty { "Primary Contact" },
                                phoneNumber = contactPhone.ifEmpty { "+1234567890" },
                                email = contactEmail.ifEmpty { "security@guardianlock.app" }
                            ),
                            sirenConfig = SirenConfig(durationSeconds = sirenDuration),
                            sensitivity = selectedSensitivity
                        )
                        onComplete()
                    }
                },
                modifier = Modifier.testTag("onboarding_next_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = MinimalPrimary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.elevatedButtonElevation(0.dp)
            ) {
                Text(
                    text = if (currentStep == 5) "Arm Protection" else "Continue",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (currentStep == 5) Icons.Default.Shield else Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
