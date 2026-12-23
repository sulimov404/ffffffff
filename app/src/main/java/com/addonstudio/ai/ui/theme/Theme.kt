package com.addonstudio.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ScreenBackground = Color(0xFF0E1712)
val CardBackground = Color(0xFF192920)
val CardBorder = Color(0xFF263D30)
val AccentGreen = Color(0xFF22C55E)
val AccentLight = Color(0xFF4ADE80)
val PrimaryText = Color(0xFFF3F4F6)
val SecondaryText = Color(0xFF9CA3AF)
val WarningAmber = Color(0xFFF59E0B)
val TopBarGreen = Color(0xFF166534)
val ProfileCardGreen = Color(0xFF1B4D32)
val PreviewBackground = Color(0xFF101C15)

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

private val DarkColors = darkColorScheme(
    primary = AccentGreen,
    onPrimary = ScreenBackground,
    primaryContainer = CardBackground,
    onPrimaryContainer = PrimaryText,
    secondary = AccentLight,
    onSecondary = ScreenBackground,
    background = ScreenBackground,
    onBackground = PrimaryText,
    surface = CardBackground,
    onSurface = PrimaryText,
    surfaceVariant = CardBorder,
    onSurfaceVariant = SecondaryText,
    error = WarningAmber,
    onError = ScreenBackground
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF15803D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCFCE7),
    onPrimaryContainer = Color(0xFF14532D),
    secondary = Color(0xFF16A34A),
    background = Color(0xFFF3F4F6),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE5E7EB),
    onSurfaceVariant = Color(0xFF4B5563),
    error = Color(0xFFB45309),
    onError = Color.White
)

@Composable
fun AddonStudioTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
