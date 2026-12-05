package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ClinicalTealLight,
    onPrimary = Color(0xFF00251A),
    primaryContainer = ClinicalTealDark,
    onPrimaryContainer = ClinicalTealContainer,
    secondary = Color(0xFF90CDF4),
    onSecondary = Color(0xFF0A192F),
    secondaryContainer = RoyalMedicalNavy,
    onSecondaryContainer = RoyalMedicalNavyContainer,
    tertiary = Color(0xFFFF8A80),
    onTertiary = Color(0xFF4A0E0E),
    tertiaryContainer = Color(0xFF7F1D1D),
    onTertiaryContainer = DiagnosticCoralContainer,
    background = DeepSlateBackground,
    onBackground = Color(0xFFE2E8F0),
    surface = DeepSlateSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF233040),
    onSurfaceVariant = Color(0xFFCBD5E1)
)

private val LightColorScheme = lightColorScheme(
    primary = ClinicalTealPrimary,
    onPrimary = Color.White,
    primaryContainer = ClinicalTealContainer,
    onPrimaryContainer = OnClinicalTealContainer,
    secondary = RoyalMedicalNavy,
    onSecondary = Color.White,
    secondaryContainer = RoyalMedicalNavyContainer,
    onSecondaryContainer = OnRoyalMedicalNavyContainer,
    tertiary = DiagnosticCoral,
    onTertiary = Color.White,
    tertiaryContainer = DiagnosticCoralContainer,
    onTertiaryContainer = OnDiagnosticCoralContainer,
    background = AlabasterSurface,
    onBackground = Color(0xFF0F172A),
    surface = PureWhiteCard,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF334155)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
