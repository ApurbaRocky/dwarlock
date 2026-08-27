package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.GuardianScreen
import com.example.ui.screens.EventsLogScreen
import com.example.ui.screens.EvidenceGalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.RemoteConsoleScreen
import com.example.ui.screens.SecurityHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GuardianLockTheme
import com.example.ui.theme.MinimalBg
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalPrimary
import com.example.ui.theme.MinimalPrimaryAccent
import com.example.ui.theme.MinimalPrimaryContainer
import com.example.ui.theme.MinimalSurface
import com.example.ui.theme.MinimalTextPrimary
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.viewmodel.GuardianViewModel
import com.example.ui.viewmodel.GuardianViewModelFactory

class MainActivity : FragmentActivity() {

    private lateinit var viewModel: GuardianViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val app = application as GuardianApplication
        val factory = GuardianViewModelFactory(app)
        viewModel = ViewModelProvider(this, factory)[GuardianViewModel::class.java]

        // Bind front camera for intruder capture
        app.intruderCameraManager.bindCamera(this)

        setContent {
            GuardianLockTheme(darkTheme = false) {
                GuardianAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun GuardianAppContent(viewModel: GuardianViewModel) {
    val profile by viewModel.securityProfile.collectAsStateWithLifecycle()
    val toastMsg by viewModel.uiToastMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentScreen by remember {
        mutableStateOf(if (profile.isSetupComplete) GuardianScreen.HOME else GuardianScreen.ONBOARDING)
    }

    // Permission launcher for Camera, Location, Notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val locGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        if (cameraGranted && locGranted) {
            viewModel.showToast("All security permissions granted")
        }
    }

    LaunchedEffect(Unit) {
        val neededPermissions = mutableListOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            neededPermissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(neededPermissions.toTypedArray())
    }

    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    if (!profile.isSetupComplete && currentScreen != GuardianScreen.ONBOARDING) {
        currentScreen = GuardianScreen.ONBOARDING
    }

    // Pulse animation for header status dot
    val infiniteTransition = rememberInfiniteTransition(label = "headerPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MinimalBg)
    ) {
        val isExpandedWidth = maxWidth >= 600.dp

        if (currentScreen == GuardianScreen.ONBOARDING) {
            OnboardingScreen(
                viewModel = viewModel,
                onComplete = { currentScreen = GuardianScreen.HOME }
            )
        } else {
            Scaffold(
                containerColor = MinimalBg,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    // Clean Minimalist App Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MinimalBg)
                            .padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GuardianLock",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MinimalTextPrimary,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = "ANTI-THEFT PRO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MinimalTextSecondary,
                                letterSpacing = 1.5.sp
                            )
                        }

                        // Status Pulse Badge
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MinimalPrimaryAccent)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(MinimalPrimary)
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!isExpandedWidth) {
                        NavigationBar(
                            containerColor = MinimalBg,
                            contentColor = MinimalTextPrimary,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .testTag("bottom_nav_bar")
                                .border(
                                    width = 1.dp,
                                    color = MinimalBorder,
                                    shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp)
                                )
                        ) {
                            GuardianScreen.values().filter { it.isBottomNav }.forEach { screen ->
                                val isSelected = currentScreen == screen
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { currentScreen = screen },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                            contentDescription = screen.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = screen.title.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            letterSpacing = 0.5.sp
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MinimalPrimary,
                                        selectedTextColor = MinimalPrimary,
                                        indicatorColor = MinimalPrimaryContainer,
                                        unselectedIconColor = MinimalTextSecondary.copy(alpha = 0.6f),
                                        unselectedTextColor = MinimalTextSecondary.copy(alpha = 0.6f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpandedWidth) {
                        NavigationRail(
                            containerColor = MinimalBg,
                            contentColor = MinimalTextPrimary,
                            modifier = Modifier.border(1.dp, MinimalBorder)
                        ) {
                            GuardianScreen.values().filter { it.isBottomNav }.forEach { screen ->
                                val isSelected = currentScreen == screen
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { currentScreen = screen },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                            contentDescription = screen.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = screen.title.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MinimalPrimary,
                                        selectedTextColor = MinimalPrimary,
                                        indicatorColor = MinimalPrimaryContainer,
                                        unselectedIconColor = MinimalTextSecondary.copy(alpha = 0.6f),
                                        unselectedTextColor = MinimalTextSecondary.copy(alpha = 0.6f)
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MinimalBg)
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "screen_transition"
                        ) { target ->
                            when (target) {
                                GuardianScreen.HOME -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigate = { currentScreen = it }
                                )
                                GuardianScreen.SECURITY -> SecurityHubScreen(viewModel = viewModel)
                                GuardianScreen.EVIDENCE -> EvidenceGalleryScreen(viewModel = viewModel)
                                GuardianScreen.EVENTS -> EventsLogScreen(viewModel = viewModel)
                                GuardianScreen.REMOTE -> RemoteConsoleScreen(viewModel = viewModel)
                                GuardianScreen.SETTINGS -> SettingsScreen(viewModel = viewModel)
                                GuardianScreen.ONBOARDING -> OnboardingScreen(
                                    viewModel = viewModel,
                                    onComplete = { currentScreen = GuardianScreen.HOME }
                                )
                                else -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigate = { currentScreen = it }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
