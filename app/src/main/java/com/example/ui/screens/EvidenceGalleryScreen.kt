package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.EvidenceEntity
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
import com.example.ui.theme.MinimalSurface
import com.example.ui.theme.MinimalSurfaceSubtle
import com.example.ui.theme.MinimalSurfaceVariant
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextPrimary
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.viewmodel.GuardianViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EvidenceGalleryScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val evidenceList by viewModel.allEvidence.collectAsStateWithLifecycle()
    val isOwnerAuth by viewModel.isOwnerAuthenticated.collectAsStateWithLifecycle()

    var showPinDialog by remember { mutableStateOf(false) }
    var selectedEvidenceForDetail by remember { mutableStateOf<EvidenceEntity?>(null) }

    if (showPinDialog) {
        PinEntryDialog(
            title = "Forensic Vault Access",
            subtitle = "Authenticate to unlock encrypted biometric captures",
            onVerifyPin = { pin ->
                val ok = viewModel.verifyMasterPin(pin)
                if (ok) {
                    viewModel.setOwnerAuthenticated(true)
                }
                ok
            },
            onBiometricClick = {
                activity?.let {
                    viewModel.authenticateWithBiometrics(it) {
                        viewModel.setOwnerAuthenticated(true)
                        showPinDialog = false
                    }
                }
            },
            onDismiss = { showPinDialog = false }
        )
    }

    if (selectedEvidenceForDetail != null) {
        EvidenceDetailDialog(
            evidence = selectedEvidenceForDetail!!,
            onDismiss = { selectedEvidenceForDetail = null },
            onDelete = {
                viewModel.deleteEvidence(selectedEvidenceForDetail!!.id)
                selectedEvidenceForDetail = null
            }
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Forensic Vault",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextPrimary
                        )
                        Text(
                            text = "AES-GCM-256 Encrypted Front-Camera Intrusions",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MinimalTextSecondary
                        )
                    }

                    if (!isOwnerAuth) {
                        ElevatedButton(
                            onClick = { showPinDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = MinimalPrimary,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.elevatedButtonElevation(0.dp)
                        ) {
                            Icon(Icons.Default.Lock, null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Unlock", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (!isOwnerAuth) {
            item(span = { GridItemSpan(2) }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurfaceVariant),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(MinimalPrimaryAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MinimalPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Vault Locked for Privacy",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Intruder captures are protected on-device. Master biometric or PIN authentication is required.",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        ElevatedButton(
                            onClick = { showPinDialog = true },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = MinimalPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.elevatedButtonElevation(0.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Authenticate to View (${evidenceList.size} Photos)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (evidenceList.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MinimalSurfaceVariant),
                    border = BorderStroke(1.dp, MinimalBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = MinimalPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Forensic Captures Recorded",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "When unauthorized access or failed PINs are detected, front-camera snaps appear here.",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(evidenceList, key = { it.id }) { evidence ->
                EvidenceGridCard(
                    evidence = evidence,
                    onClick = { selectedEvidenceForDetail = evidence }
                )
            }
        }

        item(span = { GridItemSpan(2) }) {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun EvidenceGridCard(
    evidence: EvidenceEntity,
    onClick: () -> Unit
) {
    val bitmap = remember(evidence.filePath) {
        val file = File(evidence.filePath)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }

    val timeFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val formattedTime = remember(evidence.timestamp) { timeFormat.format(Date(evidence.timestamp)) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.85f)
            .testTag("evidence_card_${evidence.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = BorderStroke(1.dp, MinimalBorder),
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MinimalSurfaceSubtle),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Intruder snapshot",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Trigger chip badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MinimalAlertContainer)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = evidence.triggerCause.take(16),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MinimalAlertText
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = formattedTime,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextPrimary
                )
                Text(
                    text = if (evidence.latitude != null) "GPS Tagged" else "Sensor Trigger",
                    fontSize = 10.sp,
                    color = MinimalPrimary
                )
            }
        }
    }
}

@Composable
fun EvidenceDetailDialog(
    evidence: EvidenceEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val bitmap = remember(evidence.filePath) {
        val file = File(evidence.filePath)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }

    val timeFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm:ss", Locale.getDefault())
    val formattedTime = remember(evidence.timestamp) { timeFormat.format(Date(evidence.timestamp)) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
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
                    Text(
                        text = "Forensic Capture Record",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MinimalTextPrimary
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MinimalAlertRed)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MinimalSurfaceSubtle),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Intruder Evidence",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.CameraAlt, null, tint = MinimalTextMuted, modifier = Modifier.size(48.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MinimalSurfaceVariant)
                        .padding(12.dp)
                ) {
                    Text("Trigger: ${evidence.triggerCause}", fontSize = 12.sp, color = MinimalTextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("Timestamp: $formattedTime", fontSize = 11.sp, color = MinimalTextSecondary)
                    if (evidence.latitude != null) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Location: %.4f, %.4f".format(evidence.latitude, evidence.longitude), fontSize = 11.sp, color = MinimalPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                ElevatedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MinimalPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.elevatedButtonElevation(0.dp)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
