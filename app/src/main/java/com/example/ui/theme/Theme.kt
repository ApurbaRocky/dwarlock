package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CleanMinimalLightColorScheme = lightColorScheme(
    primary = MinimalPrimary,
    onPrimary = Color.White,
    primaryContainer = MinimalPrimaryContainer,
    onPrimaryContainer = MinimalPrimary,
    secondary = MinimalTextSecondary,
    onSecondary = Color.White,
    secondaryContainer = MinimalSurfaceSubtle,
    onSecondaryContainer = MinimalTextPrimary,
    tertiary = MinimalSuccessGreen,
    onTertiary = Color.White,
    background = MinimalBg,
    onBackground = MinimalTextPrimary,
    surface = MinimalSurface,
    onSurface = MinimalTextPrimary,
    surfaceVariant = MinimalSurfaceVariant,
    onSurfaceVariant = MinimalTextSecondary,
    outline = MinimalBorder,
    error = MinimalAlertRed,
    onError = Color.White
)

private val CleanMinimalDarkColorScheme = darkColorScheme(
    primary = MinimalPrimaryAccent,
    onPrimary = MinimalPrimaryDark,
    primaryContainer = Color(0xFF204412),
    onPrimaryContainer = MinimalPrimaryAccent,
    secondary = Color(0xFFC1C9BE),
    onSecondary = Color(0xFF2C322B),
    secondaryContainer = Color(0xFF424940),
    onSecondaryContainer = Color(0xFFDDE5D9),
    tertiary = MinimalPrimaryAccent,
    onTertiary = MinimalPrimaryDark,
    background = Color(0xFF111411),
    onBackground = Color(0xFFE1E3DF),
    surface = Color(0xFF191C19),
    onSurface = Color(0xFFE1E3DF),
    surfaceVariant = Color(0xFF252B24),
    onSurfaceVariant = Color(0xFFC1C9BE),
    outline = Color(0xFF424940),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun GuardianLockTheme(
    darkTheme: Boolean = false, // Clean Minimalism uses crisp light theme as primary
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> CleanMinimalDarkColorScheme
        else -> CleanMinimalLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
