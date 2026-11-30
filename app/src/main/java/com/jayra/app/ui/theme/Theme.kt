package com.jayra.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Soft, clean Sage + Warm Alabaster + Muted Sky palette
val SagePrimary = Color(0xFF2D6A5B)
val SageSoft = Color(0xFFE3F1EC)
val SageDark = Color(0xFF81C7B5)
val WarmBackground = Color(0xFFF7F8F6)
val SoftCardSurface = Color(0xFFFFFFFF)
val SoftOutline = Color(0xFFE5EAE7)
val SoftPeach = Color(0xFFFAECE4)
val SoftSky = Color(0xFFE6F0FA)
val SoftLavender = Color(0xFFEEEAF9)
val InkPrimary = Color(0xFF1A2421)
val InkSecondary = Color(0xFF5A6B65)

private val LightColors = lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SageSoft,
    onPrimaryContainer = Color(0xFF12362D),
    secondary = Color(0xFF4A6572),
    secondaryContainer = SoftSky,
    tertiary = Color(0xFF7B61A8),
    tertiaryContainer = SoftLavender,
    background = WarmBackground,
    onBackground = InkPrimary,
    surface = SoftCardSurface,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFEEF2F0),
    onSurfaceVariant = InkSecondary,
    outlineVariant = SoftOutline
)

private val DarkColors = darkColorScheme(
    primary = SageDark,
    onPrimary = Color(0xFF0A2E25),
    primaryContainer = Color(0xFF1D493E),
    onPrimaryContainer = Color(0xFFD2F2E8),
    secondary = Color(0xFF9AB8C7),
    secondaryContainer = Color(0xFF253742),
    tertiary = Color(0xFFC2B0E8),
    tertiaryContainer = Color(0xFF392D54),
    background = Color(0xFF111614),
    onBackground = Color(0xFFECF2EF),
    surface = Color(0xFF19201D),
    onSurface = Color(0xFFECF2EF),
    surfaceVariant = Color(0xFF222B27),
    onSurfaceVariant = Color(0xFFA7B8B2),
    outlineVariant = Color(0xFF2D3833)
)

@Composable
fun JayraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
