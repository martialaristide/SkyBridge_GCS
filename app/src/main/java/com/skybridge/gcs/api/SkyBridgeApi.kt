package com.skybridge.gcs.api

import android.content.Context
import android.view.Surface
import com.skybridge.gcs.domain.controller.ProtocolType
import com.skybridge.gcs.domain.model.ConnectionState
import com.skybridge.gcs.domain.model.TelemetryData
import com.skybridge.gcs.domain.model.Waypoint
import kotlinx.coroutines.flow.StateFlow

/**
 * API publique SkyBridge — interface pour AgriCam IA et applications tierces.
 *
 * Usage dans AgriCam IA :
 *   val skyBridge = SkyBridgeApiFactory.create(context)
 *   skyBridge.connect(DroneProtocol.MAVLINK)
 *   skyBridge.telemetry.collect { data -> updateMap(data) }
 */
interface SkyBridgeApi {

    // ── Connexion ─────────────────────────────────────────────────────
    suspend fun connect(protocol: DroneProtocol, config: DroneConfig? = null): SkyBridgeResult
    suspend fun disconnect()
    val connectionState: StateFlow<ConnectionState>

    // ── Télémétrie temps réel ─────────────────────────────────────────
    val telemetry: StateFlow<TelemetryData>

    // ── Contrôle caméra ───────────────────────────────────────────────
    suspend fun takePhoto(): Result<Unit>
    suspend fun startRecording(): Result<Unit>
    suspend fun stopRecording(): Result<Unit>
    val isRecording: StateFlow<Boolean>

    // ── Missions ──────────────────────────────────────────────────────
    suspend fun uploadMission(waypoints: List<WaypointConfig>): Result<Unit>
    suspend fun startMission(): Result<Unit>
    suspend fun pauseMission(): Result<Unit>
    suspend fun stopMission(): Result<Unit>

    // ── Vol ───────────────────────────────────────────────────────────
    suspend fun takeOff(altitudeMeters: Double = 2.0): Result<Unit>
    suspend fun land(): Result<Unit>
    suspend fun returnToHome(): Result<Unit>

    // ── Informations ──────────────────────────────────────────────────
    fun getConnectedDroneInfo(): DroneInfo?
    fun getSupportedProtocols(): List<DroneProtocol>

    // ── Vidéo ─────────────────────────────────────────────────────────
    fun setVideoSurface(surface: Surface?)
}

// ── Types de protocoles ────────────────────────────────────────────────
enum class DroneProtocol {
    DJI_MSDK,       // DJI via SDK (USB OTG, RC-N1)
    MAVLINK_UDP,    // ArduPilot, PX4, Parrot (WiFi UDP port 14550)
    WIFI_GENERIC,   // Tello, drones WiFi personnalisés
    BLUETOOTH_BLE   // Mini-drones BLE
}

// ── Config de connexion ────────────────────────────────────────────────
data class DroneConfig(
    val ipAddress: String? = null,
    val port: Int? = null,
    val bluetoothDeviceName: String? = null
)

// ── Config waypoint ────────────────────────────────────────────────────
data class WaypointConfig(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Float,
    val speedMps: Float = 5f,
    val hoverSeconds: Float = 0f
)

// ── Résultat connexion ─────────────────────────────────────────────────
sealed class SkyBridgeResult {
    data class Success(val droneModel: String, val protocol: DroneProtocol) : SkyBridgeResult()
    data class Error(val code: Int, val message: String) : SkyBridgeResult()
}

// ── Informations drone ─────────────────────────────────────────────────
data class DroneInfo(
    val brand: String,
    val model: String,
    val protocol: DroneProtocol,
    val firmwareVersion: String = "Unknown"
)

// ── Point d'entrée unique pour AgriCam IA ─────────────────────────────
object SkyBridgeApiFactory {
    fun create(context: Context): SkyBridgeApi = SkyBridgeApiImpl(context)
}

// ── Extension: convertir ProtocolType interne → DroneProtocol public ──
fun ProtocolType.toPublicProtocol(): DroneProtocol = when (this) {
    ProtocolType.DJI -> DroneProtocol.DJI_MSDK
    ProtocolType.MAVLink -> DroneProtocol.MAVLINK_UDP
}

// ── Extension: convertir WaypointConfig → Waypoint interne ────────────
fun WaypointConfig.toInternal(id: Int) = Waypoint(
    id = id,
    latitude = latitude,
    longitude = longitude,
    altitude = altitudeMeters.toDouble()
)