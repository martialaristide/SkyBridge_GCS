package com.skybridge.gcs.domain.controller

import android.content.Context
import android.util.Log
import android.view.Surface
import com.skybridge.gcs.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Contrôleur DJI — implémentation de simulation (mock) pour le développement.
 * Fournit des données de télémétrie réalistes sans nécessiter le SDK DJI.
 * Le vrai SDK DJI sera intégré une fois la clé API configurée dans gradle.properties.
 */
class DjiDroneController(
    private val context: Context
) : DroneController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val tag = "DjiController"

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _telemetry = MutableStateFlow(TelemetryData())
    override val telemetry: StateFlow<TelemetryData> = _telemetry.asStateFlow()

    private val _missionProgress = MutableStateFlow(MissionProgress())
    override val missionProgress: StateFlow<MissionProgress> = _missionProgress.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    override val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _videoSurface = MutableStateFlow<Surface?>(null)
    override val videoSurface: StateFlow<Surface?> = _videoSurface.asStateFlow()

    private var telemetryJob: Job? = null
    private var isFlying = false

    // Position de base simulée (Paris par défaut)
    private var baseLat = 48.8566
    private var baseLon = 2.3522
    private var simAlt = 0.0
    private var simHeading = 0.0
    private var simSpeed = 0.0
    private var simBattery = 85
    private var simBatterySeconds = 1800
    private var simTick = 0

    override fun getProtocolType(): ProtocolType = ProtocolType.DJI

    // ==================== CONNEXION ====================

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _connectionState.value = ConnectionState.Connecting("Connexion DJI simulée...")
            delay(1500)

            _connectionState.value = ConnectionState.Connected("DJI Mavic Mini 3 (Mock)", "Mavic Mini 3")
            Log.d(tag, "Connexion DJI mock établie")

            startTelemetrySimulation()
        }
    }

    override suspend fun disconnect() {
        withContext(Dispatchers.IO) {
            telemetryJob?.cancel()
            isFlying = false
            _connectionState.value = ConnectionState.Disconnected
            _telemetry.value = TelemetryData()
            Log.d(tag, "Déconnexion DJI mock")
        }
    }

    private fun startTelemetrySimulation() {
        telemetryJob = scope.launch {
            while (isActive) {
                delay(500)
                simTick++
                updateSimulatedTelemetry()
            }
        }
    }

    private fun updateSimulatedTelemetry() {
        // Décharge batterie lentement en vol
        if (isFlying && simTick % 60 == 0) {
            simBattery = (simBattery - 1).coerceAtLeast(0)
            simBatterySeconds = (simBatterySeconds - 30).coerceAtLeast(0)
        }

        // Variation légère du cap en vol
        if (isFlying) {
            simHeading = (simHeading + Random.nextDouble(-0.5, 0.5) + 360) % 360
            simSpeed = if (isFlying) Random.nextDouble(2.0, 8.0) else 0.0
            // Déplacement léger
            val dLat = cos(Math.toRadians(simHeading)) * 0.000001
            val dLon = sin(Math.toRadians(simHeading)) * 0.000001
            baseLat += dLat
            baseLon += dLon
            // Altitude simulée: monte vers 50m au décollage puis oscille
            if (simAlt < 50.0) simAlt = (simAlt + 0.5).coerceAtMost(50.0)
        } else {
            simSpeed = 0.0
            if (simAlt > 0.0) simAlt = (simAlt - 0.3).coerceAtLeast(0.0)
        }

        val pitch = if (isFlying) Random.nextDouble(-3.0, 3.0) else 0.0
        val roll  = if (isFlying) Random.nextDouble(-2.0, 2.0) else 0.0
        val vspeed = if (isFlying) Random.nextDouble(-0.5, 0.5) else 0.0

        _telemetry.value = TelemetryData(
            latitude = baseLat,
            longitude = baseLon,
            altitude = simAlt,
            absoluteAltitude = simAlt + 35.0,
            groundSpeed = simSpeed,
            verticalSpeed = vspeed,
            heading = simHeading,
            pitch = pitch,
            roll = roll,
            speedX = simSpeed * sin(Math.toRadians(simHeading)),
            speedY = simSpeed * cos(Math.toRadians(simHeading)),
            speedZ = vspeed,
            batteryLevel = simBattery,
            batteryVoltage = (simBattery * 42 + 1200),
            batteryTemperature = 22f + simBattery * 0.05f,
            batteryRemaining = simBatterySeconds,
            gpsSignal = if (isFlying) 14 else 12,
            gpsFix = true,
            homeLatitude = 48.8566,
            homeLongitude = 2.3522,
            homeAltitude = 35.0,
            distanceToHome = if (isFlying) simAlt * 0.8 + simTick * 0.1 else 0.0,
            isFlying = isFlying,
            isHovering = isFlying && simSpeed < 1.0,
            flightMode = if (!isFlying) FlightMode.MANUAL
                         else if (simSpeed < 1.0) FlightMode.HOVER
                         else FlightMode.GPS,
            rcSignal = if (isFlying) 98 else 85,
            videoSignal = if (isFlying) 95 else 0,
            motorStarted = isFlying,
            armState = if (isFlying) ArmState.ARMED else ArmState.DISARMED,
            goHomeStatus = GoHomeStatus.IDLE,
            lowBatteryWarning = simBattery < 20,
            criticalBattery = simBattery < 10,
            timestamp = System.currentTimeMillis()
        )
    }

    // ==================== CONTRÔLE VIRTUAL STICK ====================

    override suspend fun enableVirtualStick(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Virtual Stick activé (mock)")
            Unit
        }
    }

    override suspend fun disableVirtualStick(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Virtual Stick désactivé (mock)")
            Unit
        }
    }

    override suspend fun sendVirtualStickCommand(
        pitch: Float, roll: Float, yaw: Float, throttle: Float
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (isFlying) {
                // Appliquer les commandes joystick à la simulation
                simHeading = (simHeading + yaw * 2.0 + 360) % 360
                simSpeed = (simSpeed + pitch * 0.5).coerceIn(0.0, 15.0)
            }
            Unit
        }
    }

    // ==================== CONTRÔLE DE VOL ====================

    override suspend fun takeOff(altitude: Double): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Décollage mock vers ${altitude}m")
            isFlying = true
            _telemetry.value = _telemetry.value.copy(
                isFlying = true,
                armState = ArmState.ARMED,
                motorStarted = true,
                flightMode = FlightMode.AUTO_TAKEOFF
            )
            Unit
        }
    }

    override suspend fun land(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Atterrissage mock")
            _telemetry.value = _telemetry.value.copy(flightMode = FlightMode.AUTO_LANDING)
            delay(2000)
            isFlying = false
            _telemetry.value = _telemetry.value.copy(
                isFlying = false,
                armState = ArmState.DISARMED,
                motorStarted = false,
                altitude = 0.0,
                flightMode = FlightMode.MANUAL
            )
            simAlt = 0.0
            Unit
        }
    }

    override suspend fun returnToHome(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "RTH mock")
            _telemetry.value = _telemetry.value.copy(
                flightMode = FlightMode.HOME_LOCK,
                goHomeStatus = GoHomeStatus.EXECUTING
            )
            Unit
        }
    }

    override suspend fun emergencyStop(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "ARRÊT D'URGENCE mock")
            isFlying = false
            simAlt = 0.0
            simSpeed = 0.0
            _telemetry.value = _telemetry.value.copy(
                isFlying = false,
                armState = ArmState.DISARMED,
                motorStarted = false,
                groundSpeed = 0.0,
                verticalSpeed = 0.0,
                altitude = 0.0
            )
            Unit
        }
    }

    // ==================== CAMÉRA ====================

    override suspend fun takePhoto(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Photo mock prise")
            Unit
        }
    }

    override suspend fun startVideoRecording(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _isRecording.value = true
            Log.d(tag, "Enregistrement mock démarré")
            Unit
        }
    }

    override suspend fun stopVideoRecording(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _isRecording.value = false
            Log.d(tag, "Enregistrement mock arrêté")
            Unit
        }
    }

    // ==================== MISSION ====================

    override suspend fun uploadMission(waypoints: List<Waypoint>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Upload mock de ${waypoints.size} waypoints")
            delay(800)
            _missionProgress.value = _missionProgress.value.copy(
                state = MissionState.Ready,
                totalWaypoints = waypoints.size
            )
            Unit
        }
    }

    override suspend fun startMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Mission mock démarrée")
            _missionProgress.value = _missionProgress.value.copy(
                state = MissionState.Running,
                currentWaypointIndex = 0
            )
            _telemetry.value = _telemetry.value.copy(flightMode = FlightMode.WAYPOINT)
            Unit
        }
    }

    override suspend fun pauseMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _missionProgress.value = _missionProgress.value.copy(state = MissionState.Paused, isPaused = true)
            Unit
        }
    }

    override suspend fun resumeMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _missionProgress.value = _missionProgress.value.copy(state = MissionState.Running, isPaused = false)
            Unit
        }
    }

    override suspend fun stopMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _missionProgress.value = _missionProgress.value.copy(state = MissionState.Idle, currentWaypointIndex = 0)
            _telemetry.value = _telemetry.value.copy(flightMode = FlightMode.GPS)
            Unit
        }
    }

    // ==================== VIDÉO ====================

    override fun setVideoSurface(surface: Surface?) {
        _videoSurface.value = surface
    }

    override suspend fun startVideoFeed(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Flux vidéo mock démarré")
            Unit
        }
    }

    override suspend fun stopVideoFeed(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Flux vidéo mock arrêté")
            Unit
        }
    }
}