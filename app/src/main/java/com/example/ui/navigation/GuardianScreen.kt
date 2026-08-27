package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class GuardianScreen(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isBottomNav: Boolean = true
) {
    HOME("Overview", Icons.Filled.Home, Icons.Outlined.Home),
    SECURITY("Defense", Icons.Filled.Security, Icons.Outlined.Security),
    EVIDENCE("Evidence", Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt),
    EVENTS("Audit Log", Icons.Filled.History, Icons.Outlined.History),
    REMOTE("Remote Web", Icons.Filled.CloudSync, Icons.Outlined.CloudSync),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
    ONBOARDING("Setup", Icons.Filled.Security, Icons.Outlined.Security, isBottomNav = false),
    LOCK_SCREEN("Security Lock", Icons.Filled.Security, Icons.Outlined.Security, isBottomNav = false)
}
