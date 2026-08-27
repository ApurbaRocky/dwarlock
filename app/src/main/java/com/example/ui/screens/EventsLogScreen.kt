package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.SecurityEventEntity
import com.example.data.model.ThreatLevel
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EventsLogScreen(
    viewModel: GuardianViewModel,
    modifier: Modifier = Modifier
) {
    val events by viewModel.allEvents.collectAsStateWithLifecycle()
    var selectedThreatFilter by remember { mutableStateOf<ThreatLevel?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    val filteredEvents = remember(events, selectedThreatFilter) {
        if (selectedThreatFilter == null) events
        else events.filter { it.threatLevel == selectedThreatFilter?.name }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = MinimalSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text("Clear Security Audit Logs?", color = MinimalTextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "This action permanently deletes all logged security events and intrusion attempts from on-device storage.",
                    color = MinimalTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                ElevatedButton(
                    onClick = {
                        viewModel.clearAllEvents()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MinimalAlertRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete All Logs", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearDialog = false },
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Security Audit Trail",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MinimalTextPrimary
                    )
                    Text(
                        text = "Tamper-evident logs of sensor triggers, auth attempts & directives",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MinimalTextSecondary
                    )
                }

                if (events.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("clear_logs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear audit logs",
                            tint = MinimalTextMuted
                        )
                    }
                }
            }
        }

        // Filter chips row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedThreatFilter == null,
                        onClick = { selectedThreatFilter = null },
                        label = { Text("All (${events.size})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MinimalPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = MinimalSurfaceSubtle,
                            labelColor = MinimalTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedThreatFilter == null,
                            borderColor = MinimalBorder,
                            selectedBorderColor = MinimalPrimary
                        )
                    )
                }

                items(ThreatLevel.entries.toTypedArray()) { threat ->
                    val isSelected = selectedThreatFilter == threat
                    val count = events.count { it.threatLevel == threat.name }
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedThreatFilter = if (isSelected) null else threat },
                        label = { Text("${threat.name} ($count)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (threat) {
                                ThreatLevel.CRITICAL, ThreatLevel.INTRUDER -> MinimalAlertRed
                                ThreatLevel.WARNING -> MinimalWarningAmber
                                ThreatLevel.INFO -> MinimalPrimary
                            },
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

        if (filteredEvents.isEmpty()) {
            item {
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
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MinimalPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No audit log records found",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MinimalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "All security sensors and perimeter modules are operating normally.",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredEvents, key = { it.id }) { event ->
                LogEventCard(event = event)
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun LogEventCard(event: SecurityEventEntity) {
    val timeFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm:ss", Locale.getDefault())
    val formattedTime = remember(event.timestamp) { timeFormat.format(Date(event.timestamp)) }

    val (indicatorColor, chipBg, chipText) = when (event.threatLevel) {
        ThreatLevel.CRITICAL.name, ThreatLevel.INTRUDER.name -> Triple(MinimalAlertRed, MinimalAlertContainer, MinimalAlertText)
        ThreatLevel.WARNING.name -> Triple(MinimalWarningAmber, MinimalWarningContainer, MinimalWarningAmber)
        else -> Triple(MinimalPrimary, MinimalPrimaryContainer, MinimalPrimaryDark)
    }

    val locationDisplay = remember(event.locationAddress, event.latitude, event.longitude) {
        event.locationAddress?.takeIf { it.isNotBlank() && !it.contains("Retrieving") }
            ?: if (event.latitude != null && event.longitude != null) "Lat: %.4f, Lng: %.4f".format(event.latitude, event.longitude) else null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("log_event_${event.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        border = BorderStroke(1.dp, MinimalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left color bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(indicatorColor)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MinimalTextPrimary
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(chipBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = event.threatLevel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = chipText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = event.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MinimalTextSecondary,
                    lineHeight = 18.sp
                )

                if (locationDisplay != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MinimalPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = locationDisplay,
                            fontSize = 11.sp,
                            color = MinimalPrimary,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formattedTime,
                    fontSize = 10.sp,
                    color = MinimalTextMuted
                )
            }
        }
    }
}
