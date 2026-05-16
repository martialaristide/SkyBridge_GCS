package com.skybridge.gcs.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SkyBridgeColors {
    val Primary = Color(0xFF4FC3F7)
    val PrimaryVariant = Color(0xFF29B6F6)
    val OnPrimary = Color(0xFF000000)

    val Secondary = Color(0xFFFF6B35)
    val SecondaryVariant = Color(0xFFE55A2B)
    val OnSecondary = Color(0xFF000000)

    val Background = Color(0xFF080C10)
    val Surface = Color(0xFF0F1923)
    val OnBackground = Color(0xFFFFFFFF)
    val OnSurface = Color(0xFFFFFFFF)

    val Error = Color(0xFFCF6679)
    val OnError = Color(0xFF000000)

    val Success = Color(0xFF4CAF50)
    val Warning = Color(0xFFFFC107)
    val Info = Color(0xFF2196F3)

    val Connected = Color(0xFF4CAF50)
    val Connecting = Color(0xFFFFC107)
    val Disconnected = Color(0xFFF44336)

    val BatteryHigh = Color(0xFF4CAF50)
    val BatteryMedium = Color(0xFFFFC107)
    val BatteryLow = Color(0xFFF44336)

    val MapWaypoint = Color(0xFFFF6B35)
    val MapHome = Color(0xFF4FC3F7)
    val MapPath = Color(0xFFFF9800)
    val MapDrone = Color(0xFF4CAF50)

    val JoystickBackground = Color(0xFF111820)
    val JoystickThumb = Color(0xFF4FC3F7)
    val JoystickBorder = Color(0xFF2A3A4A)

    val VideoRec = Color(0xFFF44336)
    val VideoOverlay = Color(0x80000000)
}

private val SkyBridgeDarkColorScheme = darkColorScheme(
    primary = SkyBridgeColors.Primary,
    onPrimary = SkyBridgeColors.OnPrimary,
    primaryContainer = SkyBridgeColors.PrimaryVariant,
    onPrimaryContainer = SkyBridgeColors.OnPrimary,
    secondary = SkyBridgeColors.Secondary,
    onSecondary = SkyBridgeColors.OnSecondary,
    secondaryContainer = SkyBridgeColors.SecondaryVariant,
    onSecondaryContainer = SkyBridgeColors.OnSecondary,
    background = SkyBridgeColors.Background,
    onBackground = SkyBridgeColors.OnBackground,
    surface = SkyBridgeColors.Surface,
    onSurface = SkyBridgeColors.OnSurface,
    surfaceVariant = Color(0xFF1A2332),
    onSurfaceVariant = Color(0xFFB0BEC5),
    error = SkyBridgeColors.Error,
    onError = SkyBridgeColors.OnError,
    outline = Color(0xFF455A64),
    outlineVariant = Color(0xFF37474F)
)

val LocalSkyBridgeColors = staticCompositionLocalOf { SkyBridgeColors }

@Composable
fun SkyBridgeTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSkyBridgeColors provides SkyBridgeColors) {
        MaterialTheme(
            colorScheme = SkyBridgeDarkColorScheme,
            typography = SkyBridgeTypography,
            content = content
        )
    }
}

private val SkyBridgeTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 57.sp, color = SkyBridgeColors.OnBackground),
    displayMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 45.sp, color = SkyBridgeColors.OnBackground),
    displaySmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 36.sp, color = SkyBridgeColors.OnBackground),
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 32.sp, color = SkyBridgeColors.OnBackground),
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 28.sp, color = SkyBridgeColors.OnBackground),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = SkyBridgeColors.OnBackground),
    titleLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 22.sp, color = SkyBridgeColors.OnBackground),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, color = SkyBridgeColors.OnBackground),
    titleSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = SkyBridgeColors.OnBackground),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, color = SkyBridgeColors.OnBackground),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = SkyBridgeColors.OnBackground),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, color = SkyBridgeColors.OnSurface),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = SkyBridgeColors.OnBackground),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, color = SkyBridgeColors.OnBackground),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, color = SkyBridgeColors.OnSurface)
)