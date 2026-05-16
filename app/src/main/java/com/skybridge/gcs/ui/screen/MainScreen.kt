package com.skybridge.gcs.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skybridge.gcs.domain.controller.ProtocolType
import com.skybridge.gcs.domain.model.ConnectionState
import com.skybridge.gcs.domain.model.MissionProgress
import com.skybridge.gcs.domain.model.MissionState
import com.skybridge.gcs.domain.model.TelemetryData
import com.skybridge.gcs.domain.model.Waypoint
import com.skybridge.gcs.ui.components.*
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import com.skybridge.gcs.ui.theme.SkyBridgeTheme
import com.skybridge.gcs.ui.viewmodel.DroneViewModel
import com.skybridge.gcs.ui.viewmodel.JoystickMode
import com.skybridge.gcs.ui.viewmodel.JoystickValue
import com.skybridge.gcs.ui.viewmodel.UiEvent
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: DroneViewModel = hiltViewModel(),
    onNavigateToMission: () -> Unit = {}
) {
    val connectionState by viewModel.connectionState.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()
    val missionProgress by viewModel.missionProgress.collectAsState()
    val isRecording by viewModel.isRecording.collectAsState()
    val activeProtocol by viewModel.activeProtocol.collectAsState()
    val waypoints by viewModel.waypoints.collectAsState()
    val leftJoystick by viewModel.leftJoystick.collectAsState()
    val rightJoystick by viewModel.rightJoystick.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val joystickMode by viewModel.joystickMode.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val isConnected = connectionState is ConnectionState.Connected
    val isVirtualStickActive = joystickMode == JoystickMode.VIRTUAL_STICK

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            val msg = when (event) {
                is UiEvent.ConnectionSuccess -> "Drone connecté"
                is UiEvent.Disconnected -> "Déconnecté"
                is UiEvent.ConnectionError -> "Erreur: ${event.message}"
                is UiEvent.ProtocolChanged -> "Protocole: ${event.protocol}"
                is UiEvent.TakeOffSuccess -> "Décollage initié"
                is UiEvent.LandSuccess -> "Atterrissage initié"
                is UiEvent.ReturnToHomeStarted -> "Retour maison"
                is UiEvent.EmergencyStop -> "ARRÊT D'URGENCE"
                is UiEvent.PhotoTaken -> "Photo prise"
                is UiEvent.RecordingStarted -> "Enregistrement démarré"
                is UiEvent.RecordingStopped -> "Enregistrement arrêté"
                is UiEvent.MissionUploaded -> "Mission chargée"
                is UiEvent.MissionStarted -> "Mission démarrée"
                is UiEvent.MissionPaused -> "Mission en pause"
                is UiEvent.MissionResumed -> "Mission reprise"
                is UiEvent.MissionStopped -> "Mission arrêtée"
                is UiEvent.Error -> "Erreur: ${event.message}"
            }
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
        }
    }

    SkyBridgeTheme {
        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState, modifier = Modifier.padding(bottom = 8.dp)) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SkyBridgeColors.Surface,
                        contentColor = SkyBridgeColors.OnBackground,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            containerColor = SkyBridgeColors.Background
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(SkyBridgeColors.Background)
            ) {
                val isPortrait = maxHeight > maxWidth

                if (isPortrait) {
                    PortraitLayout(
                        connectionState = connectionState,
                        telemetry = telemetry,
                        missionProgress = missionProgress,
                        isRecording = isRecording,
                        activeProtocol = activeProtocol,
                        waypoints = waypoints,
                        leftJoystick = leftJoystick,
                        rightJoystick = rightJoystick,
                        isConnected = isConnected,
                        isVirtualStickActive = isVirtualStickActive,
                        viewModel = viewModel,
                        onNavigateToMission = onNavigateToMission
                    )
                } else {
                    LandscapeLayout(
                        connectionState = connectionState,
                        telemetry = telemetry,
                        missionProgress = missionProgress,
                        isRecording = isRecording,
                        activeProtocol = activeProtocol,
                        waypoints = waypoints,
                        leftJoystick = leftJoystick,
                        rightJoystick = rightJoystick,
                        isConnected = isConnected,
                        isVirtualStickActive = isVirtualStickActive,
                        viewModel = viewModel,
                        onNavigateToMission = onNavigateToMission
                    )
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SkyBridgeColors.Surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = SkyBridgeColors.Primary, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("En cours...", style = MaterialTheme.typography.bodyMedium, color = SkyBridgeColors.OnBackground)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Layout PORTRAIT (téléphone vertical) ─────────────────────────────────────
@Composable
private fun PortraitLayout(
    connectionState: ConnectionState,
    telemetry: TelemetryData,
    missionProgress: MissionProgress,
    isRecording: Boolean,
    activeProtocol: ProtocolType,
    waypoints: List<Waypoint>,
    leftJoystick: JoystickValue,
    rightJoystick: JoystickValue,
    isConnected: Boolean,
    isVirtualStickActive: Boolean,
    viewModel: DroneViewModel,
    onNavigateToMission: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        TopBar(
            connectionState = connectionState,
            activeProtocol = activeProtocol,
            isRecording = isRecording,
            onProtocolToggle = {
                if (activeProtocol == ProtocolType.DJI) viewModel.switchToMavlink()
                else viewModel.switchToDji()
            },
            onConnect = { viewModel.connect() },
            onDisconnect = { viewModel.disconnect() },
            onNavigateToMission = onNavigateToMission
        )

        if (missionProgress.state != MissionState.Idle) {
            MissionProgressBar(
                missionProgress = missionProgress,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Vidéo + attitude (fixe 190dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(0.68f)
                    .fillMaxHeight()
            ) {
                VideoFeedView(
                    isRecording = isRecording,
                    isConnected = isConnected,
                    onStartRecording = { viewModel.startRecording() },
                    onStopRecording = { viewModel.stopRecording() }
                )
            }
            Spacer(Modifier.width(3.dp))
            Column(
                modifier = Modifier
                    .weight(0.32f)
                    .fillMaxHeight()
                    .padding(end = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AttitudeIndicator(
                    pitch = telemetry.pitch,
                    roll = telemetry.roll,
                    heading = telemetry.heading,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )
                Text(
                    "ATTITUDE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                    color = SkyBridgeColors.OnSurface.copy(alpha = 0.4f)
                )
            }
        }

        // Télémétrie HUD compact
        TelemetryHud(
            telemetry = telemetry,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
        )

        // Carte (prend l'espace restant)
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
            ConnectionBadge(
                connectionState = connectionState,
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
            )
            if (waypoints.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(SkyBridgeColors.Secondary.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("${waypoints.size} WP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = Color.White)
                }
            }
        }

        // Contrôles de vol
        FlightControls(
            isFlying = telemetry.isFlying,
            isConnected = isConnected,
            isVirtualStickActive = isVirtualStickActive,
            onTakeOff = { viewModel.takeOff() },
            onLand = { viewModel.land() },
            onReturnToHome = { viewModel.returnToHome() },
            onEmergencyStop = { viewModel.emergencyStop() },
            onTakePhoto = { viewModel.takePhoto() },
            onToggleVirtualStick = {
                if (isVirtualStickActive) viewModel.disableVirtualStick()
                else viewModel.enableVirtualStick()
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 3.dp)
        )

        // Joysticks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            DualJoystickControl(
                title = "ROLL / PITCH",
                joystickValue = leftJoystick,
                onJoystickChange = { x, y -> viewModel.updateLeftJoystick(x, y) },
                isActive = isVirtualStickActive,
                axisXLabel = "Roll",
                axisYLabel = "Pitch",
                modifier = Modifier.weight(1f).fillMaxHeight().padding(end = 3.dp)
            )
            DualJoystickControl(
                title = "YAW / THROTTLE",
                joystickValue = rightJoystick,
                onJoystickChange = { x, y -> viewModel.updateRightJoystick(x, y) },
                isActive = isVirtualStickActive,
                axisXLabel = "Yaw",
                axisYLabel = "Thrust",
                modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 3.dp)
            )
        }
    }
}

// ── Layout PAYSAGE (tablette / téléphone horizontal) ─────────────────────────
@Composable
private fun LandscapeLayout(
    connectionState: ConnectionState,
    telemetry: TelemetryData,
    missionProgress: MissionProgress,
    isRecording: Boolean,
    activeProtocol: ProtocolType,
    waypoints: List<Waypoint>,
    leftJoystick: JoystickValue,
    rightJoystick: JoystickValue,
    isConnected: Boolean,
    isVirtualStickActive: Boolean,
    viewModel: DroneViewModel,
    onNavigateToMission: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(
            connectionState = connectionState,
            activeProtocol = activeProtocol,
            isRecording = isRecording,
            onProtocolToggle = {
                if (activeProtocol == ProtocolType.DJI) viewModel.switchToMavlink()
                else viewModel.switchToDji()
            },
            onConnect = { viewModel.connect() },
            onDisconnect = { viewModel.disconnect() },
            onNavigateToMission = onNavigateToMission
        )

        if (missionProgress.state != MissionState.Idle) {
            MissionProgressBar(
                missionProgress = missionProgress,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
            // Panneau gauche: carte
            Box(modifier = Modifier.weight(0.5f).fillMaxHeight()) {
                DroneMapView(
                    droneLatitude = telemetry.latitude,
                    droneLongitude = telemetry.longitude,
                    droneHeading = telemetry.heading,
                    homeLatitude = telemetry.homeLatitude,
                    homeLongitude = telemetry.homeLongitude,
                    waypoints = waypoints,
                    isFlying = telemetry.isFlying
                )
                ConnectionBadge(connectionState = connectionState, modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
                if (waypoints.isNotEmpty()) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                            .background(SkyBridgeColors.Secondary.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("${waypoints.size} WP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = Color.White)
                    }
                }
            }

            // Panneau droit: vidéo + attitude + telemetry + contrôles
            Column(modifier = Modifier.weight(0.5f).fillMaxHeight().padding(start = 4.dp)) {
                Row(modifier = Modifier.fillMaxWidth().weight(0.42f)) {
                    Box(modifier = Modifier.weight(0.7f).fillMaxHeight()) {
                        VideoFeedView(
                            isRecording = isRecording,
                            isConnected = isConnected,
                            onStartRecording = { viewModel.startRecording() },
                            onStopRecording = { viewModel.stopRecording() }
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(
                        modifier = Modifier.weight(0.3f).fillMaxHeight().padding(end = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AttitudeIndicator(
                            pitch = telemetry.pitch,
                            roll = telemetry.roll,
                            heading = telemetry.heading,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                        Text("ATTITUDE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = SkyBridgeColors.OnSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 2.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                TelemetryHud(telemetry = telemetry, modifier = Modifier.fillMaxWidth().padding(end = 4.dp))
                Spacer(Modifier.height(4.dp))
                FlightControls(
                    isFlying = telemetry.isFlying,
                    isConnected = isConnected,
                    isVirtualStickActive = isVirtualStickActive,
                    onTakeOff = { viewModel.takeOff() },
                    onLand = { viewModel.land() },
                    onReturnToHome = { viewModel.returnToHome() },
                    onEmergencyStop = { viewModel.emergencyStop() },
                    onTakePhoto = { viewModel.takePhoto() },
                    onToggleVirtualStick = {
                        if (isVirtualStickActive) viewModel.disableVirtualStick()
                        else viewModel.enableVirtualStick()
                    },
                    modifier = Modifier.fillMaxWidth().padding(end = 4.dp, bottom = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(185.dp).padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            DualJoystickControl(
                title = "ROLL / PITCH", joystickValue = leftJoystick,
                onJoystickChange = { x, y -> viewModel.updateLeftJoystick(x, y) },
                isActive = isVirtualStickActive, axisXLabel = "Roll", axisYLabel = "Pitch",
                modifier = Modifier.weight(1f).fillMaxHeight().padding(end = 4.dp)
            )
            DualJoystickControl(
                title = "YAW / THROTTLE", joystickValue = rightJoystick,
                onJoystickChange = { x, y -> viewModel.updateRightJoystick(x, y) },
                isActive = isVirtualStickActive, axisXLabel = "Yaw", axisYLabel = "Thrust",
                modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 4.dp)
            )
        }
    }
}

// ── TopBar ────────────────────────────────────────────────────────────────────
@Composable
private fun TopBar(
    connectionState: ConnectionState,
    activeProtocol: ProtocolType,
    isRecording: Boolean,
    onProtocolToggle: () -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onNavigateToMission: () -> Unit
) {
    val statusColor by animateColorAsState(
        targetValue = when (connectionState) {
            is ConnectionState.Connected -> SkyBridgeColors.Connected
            is ConnectionState.Connecting, is ConnectionState.Reconnecting -> SkyBridgeColors.Connecting
            else -> SkyBridgeColors.Disconnected
        },
        animationSpec = tween(400), label = "statusColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(SkyBridgeColors.Surface)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Default.FlightTakeoff, contentDescription = null, tint = SkyBridgeColors.Primary, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(6.dp))
        Column {
            Text("SkyBridge GCS", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = SkyBridgeColors.OnBackground)
            Text(
                text = when (connectionState) {
                    is ConnectionState.Connected -> connectionState.droneName
                    is ConnectionState.Connecting -> "Connexion..."
                    is ConnectionState.Reconnecting -> "Reconnexion ${connectionState.attempt}/${connectionState.maxAttempts}"
                    is ConnectionState.Error -> connectionState.message
                    is ConnectionState.Disconnected -> "Non connecté"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = statusColor
            )
        }
        Spacer(Modifier.width(6.dp))
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(statusColor))

        Spacer(Modifier.weight(1f))

        DroneProtocolSelector(activeProtocol = activeProtocol, onToggle = onProtocolToggle)
        Spacer(Modifier.width(6.dp))
        IconButton(onClick = onNavigateToMission, modifier = Modifier.size(38.dp)) {
            Icon(Icons.Default.Map, contentDescription = "Mission", tint = SkyBridgeColors.Primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(4.dp))

        when (connectionState) {
            is ConnectionState.Connected -> OutlinedButton(
                onClick = onDisconnect,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyBridgeColors.Disconnected),
                border = androidx.compose.foundation.BorderStroke(1.dp, SkyBridgeColors.Disconnected),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(Icons.Default.LinkOff, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Déconnecter", fontSize = 11.sp)
            }
            is ConnectionState.Connecting, is ConnectionState.Reconnecting -> OutlinedButton(
                onClick = {}, enabled = false,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = SkyBridgeColors.Connecting)
                Spacer(Modifier.width(6.dp))
                Text("Connexion...", fontSize = 11.sp)
            }
            else -> Button(
                onClick = onConnect,
                colors = ButtonDefaults.buttonColors(containerColor = SkyBridgeColors.Primary, contentColor = SkyBridgeColors.OnPrimary),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(Icons.Default.Link, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Connecter", fontSize = 11.sp)
            }
        }
    }
}

// ── Contrôles de vol ──────────────────────────────────────────────────────────
@Composable
private fun FlightControls(
    isFlying: Boolean,
    isConnected: Boolean,
    isVirtualStickActive: Boolean,
    onTakeOff: () -> Unit,
    onLand: () -> Unit,
    onReturnToHome: () -> Unit,
    onEmergencyStop: () -> Unit,
    onTakePhoto: () -> Unit,
    onToggleVirtualStick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(SkyBridgeColors.Surface, RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FlightButton(
            icon = if (!isFlying) Icons.Default.FlightTakeoff else Icons.Default.FlightLand,
            label = if (!isFlying) "Décoller" else "Atterrir",
            color = if (!isFlying) SkyBridgeColors.Primary else SkyBridgeColors.Warning,
            enabled = isConnected,
            onClick = if (!isFlying) onTakeOff else onLand
        )
        FlightButton(
            icon = Icons.Default.Home, label = "Maison",
            color = SkyBridgeColors.Info, enabled = isConnected && isFlying,
            onClick = onReturnToHome
        )
        FlightButton(
            icon = Icons.Default.CameraAlt, label = "Photo",
            color = SkyBridgeColors.Secondary, enabled = isConnected,
            onClick = onTakePhoto
        )
        FlightButton(
            icon = if (isVirtualStickActive) Icons.Default.Gamepad else Icons.Default.SportsEsports,
            label = if (isVirtualStickActive) "VS ON" else "VS OFF",
            color = if (isVirtualStickActive) SkyBridgeColors.Success else SkyBridgeColors.OnSurface.copy(alpha = 0.5f),
            enabled = isConnected, onClick = onToggleVirtualStick, isActive = isVirtualStickActive
        )
        FlightButton(
            icon = Icons.Default.Warning, label = "STOP",
            color = SkyBridgeColors.Error, enabled = isConnected,
            onClick = onEmergencyStop
        )
    }
}

@Composable
private fun FlightButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    isActive: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick, enabled = enabled,
            modifier = Modifier
                .size(44.dp)
                .background(color.copy(alpha = if (isActive) 0.3f else 0.15f), RoundedCornerShape(10.dp))
                .then(if (isActive) Modifier.border(1.dp, color, RoundedCornerShape(10.dp)) else Modifier)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = if (enabled) color else color.copy(alpha = 0.35f), modifier = Modifier.size(22.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = if (enabled) color.copy(alpha = 0.8f) else SkyBridgeColors.OnSurface.copy(alpha = 0.3f))
    }
}