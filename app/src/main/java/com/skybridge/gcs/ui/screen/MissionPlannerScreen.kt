// filepath: app/src/main/java/com/skybridge/gcs/ui/screen/MissionPlannerScreen.kt
package com.skybridge.gcs.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skybridge.gcs.domain.model.MissionState
import com.skybridge.gcs.domain.model.Waypoint
import com.skybridge.gcs.ui.components.DroneMapView
import com.skybridge.gcs.ui.components.MissionProgressBar
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme
import com.skybridge.gcs.ui.viewmodel.DroneViewModel

/**
 * Écran de planification de mission
 * Carte plein écran + sliders altitude/vitesse + boutons upload/start/pause/stop
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionPlannerScreen(
    viewModel: DroneViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val waypoints by viewModel.waypoints.collectAsState()
    val missionProgress by viewModel.missionProgress.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()

    // Paramètres de mission
    var missionAltitude by remember { mutableStateOf(50f) }
    var missionSpeed by remember { mutableStateOf(10f) }

    // Waypoint en cours d'édition
    var editingWaypoint by remember { mutableStateOf<Waypoint?>(null) }

    SkyBridgeTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SkyBridgeColors.Background)
        ) {
            // Barre supérieure
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(SkyBridgeColors.Surface)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        tint = SkyBridgeColors.OnBackground
                    )
                }

                Text(
                    text = "Planificateur de Mission",
                    style = MaterialTheme.typography.titleMedium,
                    color = SkyBridgeColors.OnBackground
                )

                Spacer(modifier = Modifier.weight(1f))

                // Nombre de waypoints
                Text(
                    text = "${waypoints.size} waypoints",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.7f)
                )
            }

            // Carte plein écran
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                DroneMapView(
                    droneLatitude = telemetry.latitude,
                    droneLongitude = telemetry.longitude,
                    droneHeading = telemetry.heading,
                    homeLatitude = telemetry.homeLatitude,
                    homeLongitude = telemetry.homeLongitude,
                    waypoints = waypoints,
                    isFlying = telemetry.isFlying
                )

                // Bouton ajouter waypoint sur la carte
                FloatingActionButton(
                    onClick = {
                        // Ajouter un waypoint à la position actuelle du drone
                        if (telemetry.latitude != 0.0 && telemetry.longitude != 0.0) {
                            viewModel.addWaypoint(
                                telemetry.latitude,
                                telemetry.longitude,
                                missionAltitude.toDouble()
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = SkyBridgeColors.Primary,
                    contentColor = SkyBridgeColors.OnPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.AddLocation,
                        contentDescription = "Ajouter waypoint"
                    )
                }
            }

            // Panneau de contrôle de mission
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SkyBridgeColors.Surface)
                    .padding(16.dp)
            ) {
                // Sliders de configuration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Slider altitude
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Altitude: ${missionAltitude.toInt()}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBridgeColors.OnSurface
                        )
                        Slider(
                            value = missionAltitude,
                            onValueChange = { missionAltitude = it },
                            valueRange = 10f..500f,
                            colors = SliderDefaults.colors(
                                thumbColor = SkyBridgeColors.Primary,
                                activeTrackColor = SkyBridgeColors.Primary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Slider vitesse
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Vitesse: ${missionSpeed.toInt()}m/s",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBridgeColors.OnSurface
                        )
                        Slider(
                            value = missionSpeed,
                            onValueChange = { missionSpeed = it },
                            valueRange = 1f..20f,
                            colors = SliderDefaults.colors(
                                thumbColor = SkyBridgeColors.Secondary,
                                activeTrackColor = SkyBridgeColors.Secondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Barre de progression
                if (missionProgress.state != MissionState.Idle) {
                    MissionProgressBar(
                        missionProgress = missionProgress,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Boutons de contrôle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Effacer
                    OutlinedButton(
                        onClick = { viewModel.clearWaypoints() },
                        enabled = waypoints.isNotEmpty(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = SkyBridgeColors.Error
                        )
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Effacer")
                    }

                    // Télécharger
                    Button(
                        onClick = { viewModel.uploadMission() },
                        enabled = waypoints.isNotEmpty() && missionProgress.state == MissionState.Idle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SkyBridgeColors.Info,
                            contentColor = SkyBridgeColors.OnPrimary
                        )
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Télécharger")
                    }

                    // Démarrer/Pause/Arrêter
                    when (missionProgress.state) {
                        MissionState.Ready -> {
                            Button(
                                onClick = { viewModel.startMission() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SkyBridgeColors.Success,
                                    contentColor = SkyBridgeColors.OnPrimary
                                )
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Démarrer")
                            }
                        }
                        MissionState.Running -> {
                            Button(
                                onClick = { viewModel.pauseMission() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SkyBridgeColors.Warning,
                                    contentColor = SkyBridgeColors.OnPrimary
                                )
                            ) {
                                Icon(Icons.Default.Pause, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pause")
                            }
                        }
                        MissionState.Paused -> {
                            Button(
                                onClick = { viewModel.resumeMission() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SkyBridgeColors.Success,
                                    contentColor = SkyBridgeColors.OnPrimary
                                )
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reprendre")
                            }
                        }
                        else -> {
                            Button(
                                onClick = { viewModel.stopMission() },
                                enabled = missionProgress.state == MissionState.Running || 
                                    missionProgress.state == MissionState.Paused,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SkyBridgeColors.Error,
                                    contentColor = SkyBridgeColors.OnPrimary
                                )
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Arrêter")
                            }
                        }
                    }
                }
            }

            // Liste des waypoints
            if (waypoints.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(SkyBridgeColors.Surface)
                        .padding(horizontal = 16.dp)
                ) {
                    itemsIndexed(waypoints) { index, waypoint ->
                        WaypointItem(
                            waypoint = waypoint,
                            index = index,
                            onDelete = { viewModel.removeWaypoint(index) },
                            onUpdate = { viewModel.updateWaypoint(index, waypoint) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WaypointItem(
    waypoint: Waypoint,
    index: Int,
    onDelete: () -> Unit,
    onUpdate: (Waypoint) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Numéro
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(SkyBridgeColors.Primary, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.titleSmall,
                color = SkyBridgeColors.OnPrimary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Coordonnées
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Lat: ${String.format("%.6f", waypoint.latitude)}",
                style = MaterialTheme.typography.bodySmall,
                color = SkyBridgeColors.OnSurface
            )
            Text(
                text = "Lon: ${String.format("%.6f", waypoint.longitude)}",
                style = MaterialTheme.typography.bodySmall,
                color = SkyBridgeColors.OnSurface
            )
            Text(
                text = "Alt: ${waypoint.altitude.toInt()}m",
                style = MaterialTheme.typography.bodySmall,
                color = SkyBridgeColors.OnSurface.copy(alpha = 0.7f)
            )
        }

        // Supprimer
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Supprimer",
                tint = SkyBridgeColors.Error
            )
        }
    }
}