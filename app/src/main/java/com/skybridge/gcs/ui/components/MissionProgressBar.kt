// filepath: app/src/main/java/com/skybridge/gcs/ui/components/MissionProgressBar.kt
package com.skybridge.gcs.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.skybridge.gcs.domain.model.MissionProgress
import com.skybridge.gcs.domain.model.MissionState
import com.skybridge.gcs.ui.theme.SkyBridgeColors

/**
 * Barre de progression de la mission
 */
@Composable
fun MissionProgressBar(
    missionProgress: MissionProgress,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = missionProgress.progressPercent,
        label = "missionProgress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SkyBridgeColors.Surface, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        // En-tête avec état et waypoints
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // État de la mission
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (missionProgress.state) {
                        MissionState.Running -> Icons.Default.PlayArrow
                        MissionState.Paused -> Icons.Default.Pause
                        MissionState.Finished -> Icons.Default.Check
                        MissionState.Idle -> Icons.Default.FlightTakeoff
                        else -> Icons.Default.Warning
                    },
                    contentDescription = null,
                    tint = getMissionStateColor(missionProgress.state),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = getMissionStateText(missionProgress.state),
                    style = MaterialTheme.typography.titleSmall,
                    color = SkyBridgeColors.OnBackground
                )
            }

            // Compteur de waypoints
            Text(
                text = "WP ${missionProgress.currentWaypointIndex + 1}/${missionProgress.totalWaypoints}",
                style = MaterialTheme.typography.bodyMedium,
                color = SkyBridgeColors.OnSurface.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Barre de progression
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SkyBridgeColors.Background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(SkyBridgeColors.Primary)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Informations supplémentaires
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Distance restante
            Column {
                Text(
                    text = "Distance",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "${missionProgress.distanceToEnd.toInt()}m",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SkyBridgeColors.OnBackground
                )
            }

            // Temps restant
            Column {
                Text(
                    text = "Temps",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = formatTime(missionProgress.estimatedTimeRemaining),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SkyBridgeColors.OnBackground
                )
            }

            // Progression
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Progression",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SkyBridgeColors.OnBackground
                )
            }
        }
    }
}

@Composable
private fun getMissionStateColor(state: MissionState) = when (state) {
    MissionState.Running -> SkyBridgeColors.Success
    MissionState.Paused -> SkyBridgeColors.Warning
    MissionState.Finished -> SkyBridgeColors.Primary
    MissionState.Idle -> SkyBridgeColors.OnSurface.copy(alpha = 0.5f)
    MissionState.Uploading -> SkyBridgeColors.Info
    else -> SkyBridgeColors.Error
}

private fun getMissionStateText(state: MissionState) = when (state) {
    MissionState.Idle -> "Prêt"
    MissionState.Ready -> "Mission prête"
    MissionState.Uploading -> "Téléchargement..."
    MissionState.Running -> "En cours"
    MissionState.Paused -> "En pause"
    MissionState.Finished -> "Terminé"
    MissionState.Interrupted -> "Interrompu"
    MissionState.Recovering -> "Récupération..."
}

private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return if (minutes > 0) {
        "${minutes}m ${secs}s"
    } else {
        "${secs}s"
    }
}