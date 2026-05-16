package com.skybridge.gcs.domain.controller

import android.content.Context
import android.util.Log
import android.view.Surface
import com.skybridge.gcs.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

/**
 * Contrôleur pour drones WiFi génériques (Ryze Tello, drones custom, etc.)
 * Protocole UDP sur réseau WiFi direct.
 */
class WifiDroneController(
    private val context: Context,
    private var droneIp: String = "192.168.10.1",
    private var dronePort: Int = 8889
) : DroneController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tag = "WifiDroneController"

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

    private var socket: DatagramSocket? = null
    private var telemetryJob: Job? = null

    fun configure(ip: String, port: Int) {
        droneIp = ip
        dronePort = port
    }

    override fun getProtocolType(): ProtocolType = ProtocolType.MAVLink // Mapped as generic

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _connectionState.value = ConnectionState.Connecting("Connexion WiFi vers $droneIp...")
            socket = DatagramSocket()
            socket?.soTimeout = 3000
            socket?.connect(InetAddress.getByName(droneIp), dronePort)
            send("command")
            delay(200)
            _connectionState.value = ConnectionState.Connected("Drone WiFi", droneIp)
            startTelemetryPolling()
            Log.i(tag, "Connecté à $droneIp:$dronePort")
            Unit
        }.onFailure { e ->
            _connectionState.value = ConnectionState.Error(-1, "WiFi: ${e.message}")
            Log.e(tag, "Erreur connexion WiFi", e)
        }
    }

    override suspend fun disconnect() {
        telemetryJob?.cancel()
        try {
            send("land")
            delay(100)
        } catch (_: Exception) {}
        socket?.close()
        socket = null
        _connectionState.value = ConnectionState.Disconnected
    }

    private fun send(command: String): Boolean {
        return try {
            val data = command.toByteArray()
            socket?.send(DatagramPacket(data, data.size))
            true
        } catch (e: Exception) {
            Log.w(tag, "Erreur envoi commande '$command': ${e.message}")
            false
        }
    }

    private fun startTelemetryPolling() {
        telemetryJob = scope.launch {
            while (isActive && socket != null) {
                try {
                    send("battery?")
                    delay(1000)
                } catch (e: CancellationException) { break }
                catch (_: Exception) {}
            }
        }
    }

    override suspend fun enableVirtualStick(): Result<Unit> = Result.success(Unit)
    override suspend fun disableVirtualStick(): Result<Unit> = Result.success(Unit)

    override suspend fun sendVirtualStickCommand(
        pitch: Float, roll: Float, yaw: Float, throttle: Float
    ): Result<Unit> = runCatching {
        // Commande Tello rc a b c d (left-right, forward-backward, up-down, yaw)
        val lr = (roll * 100).toInt().coerceIn(-100, 100)
        val fb = (pitch * 100).toInt().coerceIn(-100, 100)
        val ud = ((throttle * 2 - 1) * 100).toInt().coerceIn(-100, 100)
        val yw = (yaw * 100).toInt().coerceIn(-100, 100)
        send("rc $lr $fb $ud $yw")
    }

    override suspend fun takeOff(altitude: Double): Result<Unit> = runCatching {
        send("takeoff")
        delay(3000)
        _telemetry.value = _telemetry.value.copy(isFlying = true, altitude = altitude)
    }

    override suspend fun land(): Result<Unit> = runCatching {
        send("land")
        delay(2000)
        _telemetry.value = _telemetry.value.copy(isFlying = false, altitude = 0.0)
    }

    override suspend fun returnToHome(): Result<Unit> = land()

    override suspend fun emergencyStop(): Result<Unit> = runCatching {
        send("emergency")
        _telemetry.value = _telemetry.value.copy(isFlying = false)
    }

    override suspend fun takePhoto(): Result<Unit> = runCatching {
        send("takepic")
    }

    override suspend fun startVideoRecording(): Result<Unit> = runCatching {
        send("streamon")
        _isRecording.value = true
    }

    override suspend fun stopVideoRecording(): Result<Unit> = runCatching {
        send("streamoff")
        _isRecording.value = false
    }

    override suspend fun uploadMission(waypoints: List<com.skybridge.gcs.domain.model.Waypoint>): Result<Unit> =
        Result.failure(UnsupportedOperationException("Missions non supportées en mode WiFi générique"))

    override suspend fun startMission(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Non supporté"))

    override suspend fun pauseMission(): Result<Unit> = Result.success(Unit)
    override suspend fun resumeMission(): Result<Unit> = Result.success(Unit)
    override suspend fun stopMission(): Result<Unit> = Result.success(Unit)

    override fun setVideoSurface(surface: Surface?) {
        _videoSurface.value = surface
    }

    override suspend fun startVideoFeed(): Result<Unit> = Result.success(Unit)
    override suspend fun stopVideoFeed(): Result<Unit> = Result.success(Unit)
}