package com.skybridge.gcs.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skybridge.gcs.domain.model.TelemetryData
import com.skybridge.gcs.ui.theme.SkyBridgeColors

@Composable
fun TelemetryHud(
    telemetry: TelemetryData,
    modifier: Modifier = Modifier
) {
    // Infinite transition partagée pour toutes les animations de pulsation
    val infiniteTransition = rememberInfiniteTransition(label = "hud_pulse")
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val batteryColor = when {
        telemetry.batteryLevel > 50 -> SkyBridgeColors.BatteryHigh
        telemetry.batteryLevel > 20 -> SkyBridgeColors.BatteryMedium
        else -> SkyBridgeColors.BatteryLow
    }
    val batteryLow = telemetry.batteryLevel in 1..20
    val batteryAlpha = if (batteryLow) pulseFactor else 1f
    val gpsAlpha = if (!telemetry.gpsFix && telemetry.gpsSignal > 0) pulseFactor else 1f

    Column(
        modifier = modifier
            .background(SkyBridgeColors.Surface, RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Ligne principale: métriques critiques
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TelemetryItem(
                icon = if (batteryLow) Icons.Default.BatteryAlert else Icons.Default.BatteryFull,
                value = "${telemetry.batteryLevel}%",
                subValue = batteryTimeText(telemetry.batteryRemaining),
                label = "BAT",
                color = batteryColor,
                alpha = batteryAlpha
            )
            VerticalDivider()
            TelemetryItem(
                icon = Icons.Default.Satellite,
                value = "${telemetry.gpsSignal}sat",
                subValue = if (telemetry.gpsFix) "FIX" else "NO FIX",
                label = "GPS",
                color = if (telemetry.gpsFix) SkyBridgeColors.Success else SkyBridgeColors.Warning,
                alpha = gpsAlpha
            )
            VerticalDivider()
            TelemetryItem(
                icon = Icons.Default.Height,
                value = "${telemetry.altitude.toInt()}m",
                subValue = "ABS ${telemetry.absoluteAltitude.toInt()}m",
                label = "ALT",
                color = SkyBridgeColors.Primary
            )
            VerticalDivider()
            TelemetryItem(
                icon = Icons.Default.Speed,
                value = "${telemetry.groundSpeed.toInt()}m/s",
                subValue = vSpeedText(telemetry.verticalSpeed),
                label = "SPD",
                color = SkyBridgeColors.Primary
            )
            VerticalDivider()
            TelemetryItem(
                icon = Icons.Default.Explore,
                value = "${telemetry.heading.toInt()}°",
                subValue = headingToCardinal(telemetry.heading),
                label = "CAP",
                color = SkyBridgeColors.Primary
            )
            VerticalDivider()
            TelemetryItem(
                icon = Icons.Default.FlightTakeoff,
                value = getFlightModeShort(telemetry.flightMode.name),
                subValue = if (telemetry.isFlying) "EN VOL" else "SOL",
                label = "MODE",
                color = if (telemetry.isFlying) SkyBridgeColors.Secondary else SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
            )
            VerticalDivider()
            TelemetryItem(
                icon = Icons.Default.Home,
                value = "${telemetry.distanceToHome.toInt()}m",
                subValue = "${telemetry.rcSignal}% RC",
                label = "HOME",
                color = SkyBridgeColors.Info
            )
        }
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(SkyBridgeColors.OnSurface.copy(alpha = 0.1f))
    )
}

@Composable
private fun TelemetryItem(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color,
    subValue: String? = null,
    alpha: Float = 1f
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .widthIn(min = 52.dp)
            .alpha(alpha)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            ),
            color = SkyBridgeColors.OnBackground
        )
        if (subValue != null) {
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = color.copy(alpha = 0.75f)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = SkyBridgeColors.OnSurface.copy(alpha = 0.45f)
        )
    }
}

private fun batteryTimeText(seconds: Int): String {
    if (seconds <= 0) return "--"
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0) "${m}m${s}s" else "${s}s"
}

private fun vSpeedText(vspeed: Double): String {
    val sign = if (vspeed >= 0) "+" else ""
    return "${sign}${String.format("%.1f", vspeed)}m/s"
}

private fun headingToCardinal(heading: Double): String {
    val dirs = arrayOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")
    return dirs[((heading + 22.5) / 45).toInt() % 8]
}

private fun getFlightModeShort(mode: String): String = when (mode) {
    "GPS" -> "GPS"
    "SPORT" -> "SPT"
    "MANUAL" -> "MAN"
    "ATTI" -> "ATTI"
    "AUTO_TAKEOFF" -> "TOFF"
    "AUTO_LANDING" -> "LND"
    "HOME_LOCK" -> "HLK"
    "COURSE_LOCK" -> "CLK"
    "HOVER" -> "HOV"
    "WAYPOINT" -> "WP"
    "FOLLOW_ME" -> "FLW"
    "ACTIVE_TRACK" -> "TRK"
    "PANO" -> "PNO"
    else -> "---"
}
