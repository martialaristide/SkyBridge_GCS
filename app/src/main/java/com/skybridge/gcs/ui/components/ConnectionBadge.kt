package com.skybridge.gcs.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.SignalWifi0Bar
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.skybridge.gcs.domain.model.ConnectionState
import com.skybridge.gcs.ui.theme.SkyBridgeColors

@Composable
fun ConnectionBadge(
    connectionState: ConnectionState,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when (connectionState) {
            is ConnectionState.Connected -> SkyBridgeColors.Connected
            is ConnectionState.Connecting -> SkyBridgeColors.Connecting
            is ConnectionState.Reconnecting -> SkyBridgeColors.Connecting
            is ConnectionState.Error -> SkyBridgeColors.Error
            is ConnectionState.Disconnected -> SkyBridgeColors.Disconnected
        }.copy(alpha = 0.9f),
        animationSpec = tween(300),
        label = "connectionColor"
    )

    val text = when (connectionState) {
        is ConnectionState.Connected -> connectionState.droneName
        is ConnectionState.Connecting -> "Connexion..."
        is ConnectionState.Reconnecting -> "Reconnexion ${connectionState.attempt}/${connectionState.maxAttempts}"
        is ConnectionState.Error -> "Erreur: ${connectionState.message}"
        is ConnectionState.Disconnected -> "Déconnecté"
    }

    val icon = when (connectionState) {
        is ConnectionState.Connected -> Icons.Default.SignalWifi4Bar
        is ConnectionState.Connecting -> Icons.Default.Wifi
        is ConnectionState.Reconnecting -> Icons.Default.Wifi
        is ConnectionState.Error -> Icons.Default.WifiOff
        is ConnectionState.Disconnected -> Icons.Default.SignalWifi0Bar
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SkyBridgeColors.OnPrimary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = SkyBridgeColors.OnPrimary,
            maxLines = 1
        )
    }
}
