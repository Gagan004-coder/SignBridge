package com.accessicomm.app.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * AccessiComm Light Color Scheme
 */
private val LightColorScheme = lightColorScheme(
    primary = AccessiCommPrimary,
    onPrimary = AccessiCommOnPrimary,
    primaryContainer = AccessiCommPrimaryVariant,
    onPrimaryContainer = AccessiCommOnPrimary,
    secondary = AccessiCommSecondary,
    onSecondary = AccessiCommOnSecondary,
    secondaryContainer = AccessiCommSecondaryVariant,
    onSecondaryContainer = AccessiCommOnSecondary,
    tertiary = AccessiCommInfo,
    onTertiary = AccessiCommOnPrimary,
    tertiaryContainer = AccessiCommSelected,
    onTertiaryContainer = AccessiCommOnSurface,
    error = AccessiCommError,
    onError = AccessiCommOnError,
    errorContainer = AccessiCommEmergencySecondary,
    onErrorContainer = AccessiCommEmergencyOnSurface,
    background = AccessiCommBackground,
    onBackground = AccessiCommOnBackground,
    surface = AccessiCommSurface,
    onSurface = AccessiCommOnSurface,
    surfaceVariant = AccessiCommSelected,
    onSurfaceVariant = AccessiCommOnSurface,
    outline = AccessiCommDisabled,
    outlineVariant = AccessiCommDisabled,
    scrim = SemiTransparentBlack,
    inverseSurface = AccessiCommOnSurface,
    inverseOnSurface = AccessiCommSurface,
    inversePrimary = AccessiCommPrimary,
    surfaceDim = AccessiCommDisabled,
    surfaceBright = AccessiCommSurface,
    surfaceContainerLowest = AccessiCommBackground,
    surfaceContainerLow = AccessiCommSelected,
    surfaceContainer = AccessiCommSurface,
    surfaceContainerHigh = AccessiCommSurface,
    surfaceContainerHighest = AccessiCommSurface
)

/**
 * AccessiComm Dark Color Scheme
 */
private val DarkColorScheme = darkColorScheme(
    primary = AccessiCommPrimaryDark,
    onPrimary = AccessiCommOnPrimaryDark,
    primaryContainer = AccessiCommPrimaryVariantDark,
    onPrimaryContainer = AccessiCommOnPrimaryDark,
    secondary = AccessiCommSecondaryDark,
    onSecondary = AccessiCommOnSecondaryDark,
    secondaryContainer = AccessiCommSecondaryVariantDark,
    onSecondaryContainer = AccessiCommOnSecondaryDark,
    tertiary = AccessiCommInfo,
    onTertiary = AccessiCommOnPrimaryDark,
    tertiaryContainer = AccessiCommSelected,
    onTertiaryContainer = AccessiCommOnSurfaceDark,
    error = AccessiCommErrorDark,
    onError = AccessiCommOnErrorDark,
    errorContainer = AccessiCommEmergencySecondary,
    onErrorContainer = AccessiCommEmergencyOnSurface,
    background = AccessiCommBackgroundDark,
    onBackground = AccessiCommOnBackgroundDark,
    surface = AccessiCommSurfaceDark,
    onSurface = AccessiCommOnSurfaceDark,
    surfaceVariant = AccessiCommSelected,
    onSurfaceVariant = AccessiCommOnSurfaceDark,
    outline = AccessiCommDisabled,
    outlineVariant = AccessiCommDisabled,
    scrim = SemiTransparentBlack,
    inverseSurface = AccessiCommOnSurfaceDark,
    inverseOnSurface = AccessiCommSurfaceDark,
    inversePrimary = AccessiCommPrimaryDark,
    surfaceDim = AccessiCommDisabled,
    surfaceBright = AccessiCommSurfaceDark,
    surfaceContainerLowest = AccessiCommBackgroundDark,
    surfaceContainerLow = AccessiCommSelected,
    surfaceContainer = AccessiCommSurfaceDark,
    surfaceContainerHigh = AccessiCommSurfaceDark,
    surfaceContainerHighest = AccessiCommSurfaceDark
)

/**
 * AccessiComm High Contrast Color Scheme
 */
private val HighContrastColorScheme = lightColorScheme(
    primary = AccessiCommHighContrastPrimary,
    onPrimary = AccessiCommOnPrimary,
    primaryContainer = AccessiCommHighContrastPrimary,
    onPrimaryContainer = AccessiCommOnPrimary,
    secondary = AccessiCommHighContrastSecondary,
    onSecondary = AccessiCommOnSecondary,
    secondaryContainer = AccessiCommHighContrastSecondary,
    onSecondaryContainer = AccessiCommOnSecondary,
    tertiary = AccessiCommInfo,
    onTertiary = AccessiCommOnPrimary,
    tertiaryContainer = AccessiCommSelected,
    onTertiaryContainer = AccessiCommHighContrastOnSurface,
    error = AccessiCommHighContrastError,
    onError = AccessiCommOnError,
    errorContainer = AccessiCommHighContrastError,
    onErrorContainer = AccessiCommOnError,
    background = AccessiCommHighContrastSurface,
    onBackground = AccessiCommHighContrastOnSurface,
    surface = AccessiCommHighContrastSurface,
    onSurface = AccessiCommHighContrastOnSurface,
    surfaceVariant = AccessiCommHighContrastSurface,
    onSurfaceVariant = AccessiCommHighContrastOnSurface,
    outline = AccessiCommHighContrastOnSurface,
    outlineVariant = AccessiCommHighContrastOnSurface,
    scrim = SemiTransparentBlack,
    inverseSurface = AccessiCommHighContrastOnSurface,
    inverseOnSurface = AccessiCommHighContrastSurface,
    inversePrimary = AccessiCommHighContrastPrimary,
    surfaceDim = AccessiCommDisabled,
    surfaceBright = AccessiCommHighContrastSurface,
    surfaceContainerLowest = AccessiCommHighContrastSurface,
    surfaceContainerLow = AccessiCommHighContrastSurface,
    surfaceContainer = AccessiCommHighContrastSurface,
    surfaceContainerHigh = AccessiCommHighContrastSurface,
    surfaceContainerHighest = AccessiCommHighContrastSurface
)

/**
 * AccessiComm Emergency Color Scheme
 */
private val EmergencyColorScheme = lightColorScheme(
    primary = AccessiCommEmergencyPrimary,
    onPrimary = AccessiCommOnPrimary,
    primaryContainer = AccessiCommEmergencyPrimary,
    onPrimaryContainer = AccessiCommOnPrimary,
    secondary = AccessiCommEmergencySecondary,
    onSecondary = AccessiCommOnSecondary,
    secondaryContainer = AccessiCommEmergencySecondary,
    onSecondaryContainer = AccessiCommOnSecondary,
    tertiary = AccessiCommInfo,
    onTertiary = AccessiCommOnPrimary,
    tertiaryContainer = AccessiCommSelected,
    onTertiaryContainer = AccessiCommEmergencyOnSurface,
    error = AccessiCommHighContrastError,
    onError = AccessiCommOnError,
    errorContainer = AccessiCommHighContrastError,
    onErrorContainer = AccessiCommOnError,
    background = AccessiCommEmergencySurface,
    onBackground = AccessiCommEmergencyOnSurface,
    surface = AccessiCommEmergencySurface,
    onSurface = AccessiCommEmergencyOnSurface,
    surfaceVariant = AccessiCommEmergencySecondary,
    onSurfaceVariant = AccessiCommEmergencyOnSurface,
    outline = AccessiCommEmergencyPrimary,
    outlineVariant = AccessiCommEmergencyPrimary,
    scrim = SemiTransparentBlack,
    inverseSurface = AccessiCommEmergencyOnSurface,
    inverseOnSurface = AccessiCommEmergencySurface,
    inversePrimary = AccessiCommEmergencyPrimary,
    surfaceDim = AccessiCommDisabled,
    surfaceBright = AccessiCommEmergencySurface,
    surfaceContainerLowest = AccessiCommEmergencySurface,
    surfaceContainerLow = AccessiCommEmergencySecondary,
    surfaceContainer = AccessiCommEmergencySurface,
    surfaceContainerHigh = AccessiCommEmergencySurface,
    surfaceContainerHighest = AccessiCommEmergencySurface
)

@Composable
fun AccessiCommTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    emergencyMode: Boolean = false,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        emergencyMode -> EmergencyColorScheme
        highContrast -> HighContrastColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AccessiCommTypography,
        content = content
    )
}
