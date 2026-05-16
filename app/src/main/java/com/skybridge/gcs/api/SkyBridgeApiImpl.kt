package com.skybridge.gcs.api

import android.content.Context
import android.view.Surface
import com.skybridge.gcs.domain.controller.DjiDroneController
import com.skybridge.gcs.domain.controller.MavlinkDroneController
import com.skybridge.gcs.domain.controller.WifiDroneController
import com.skybridge.gcs.domain.model.ConnectionState
import com.skybridge.gcs.domain.model.TelemetryData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Implémentation de l'API SkyBridge — utilisée par AgriCam IA.
 * Délègue aux contrôleurs internes selon le protocole choisi.
 */
class SkyBridgeApiImpl(private val context: Context) : SkyBridgeApi {

    private val djiController = DjiDroneController(context)
    private val mavlinkController = MavlinkDroneController(context)
    private val wifiController = WifiDroneController(context)

    private var activeController: com.skybridge.gcs.domain.controller.DroneController? = null
    private var connectedProtocol: DroneProtocol? = null

    private val _noConnectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    private val _noTelemetry = MutableStateFlow(TelemetryData())
    private val _noRecording = MutableStateFlow(false)

    override val connectionState: StateFlow<ConnectionState>
        get() = activeController?.connectionState ?: _noConnectionState

    override val telemetry: StateFlow<TelemetryData>
        get() = activeController?.telemetry ?: _noTelemetry

    override val isRecording: StateFlow<Boolean>
        get() = activeController?.isRecording ?: _noRecording

    override suspend fun connect(protocol: DroneProtocol, config: DroneConfig?): SkyBridgeResult {
        val controller = when (protocol) {
            DroneProtocol.DJI_MSDK -> djiController
            DroneProtocol.MAVLINK_UDP -> {
                if (config?.ipAddress != null) {
                    (mavlinkController as? MavlinkDroneController)
                }
                mavlinkController
            }
            DroneProtocol.WIFI_GENERIC -> {
                config?.let {
                    wifiController.configure(
                        ip = it.ipAddress ?: "192.168.10.1",
                        port = it.port ?: 8889
                    )
                }
                wifiController
            }
            DroneProtocol.BLUETOOTH_BLE -> return SkyBridgeResult.Error(
                -1, "Bluetooth BLE non encore intégré — utilisez WiFi ou MAVLink"
            )
        }

        activeController = controller
        connectedProtocol = protocol
        val result = controller.connect()

        return if (result.isSuccess) {
            SkyBridgeResult.Success(
                droneModel = when (protocol) {
                    DroneProtocol.DJI_MSDK -> "DJI Drone (Simulation)"
                    DroneProtocol.MAVLINK_UDP -> "MAVLink Drone"
                    DroneProtocol.WIFI_GENERIC -> "WiFi Drone"
                    else -> "Drone inconnu"
                },
                protocol = protocol
            )
        } else {
            SkyBridgeResult.Error(-1, result.exceptionOrNull()?.message ?: "Erreur de connexion")
        }
    }

    override suspend fun disconnect() {
        activeController?.disconnect()
        activeController = null
        connectedProtocol = null
    }

    override suspend fun takePhoto(): Result<Unit> =
        activeController?.takePhoto() ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun startRecording(): Result<Unit> =
        activeController?.startVideoRecording() ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun stopRecording(): Result<Unit> =
        activeController?.stopVideoRecording() ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun uploadMission(waypoints: List<WaypointConfig>): Result<Unit> {
        val internal = waypoints.mapIndexed { i, wp -> wp.toInternal(i) }
        return activeController?.uploadMission(internal)
            ?: Result.failure(IllegalStateException("Non connecté"))
    }

    override suspend fun startMission(): Result<Unit> =
        activeController?.startMission() ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun pauseMission(): Result<Unit> =
        activeController?.pauseMission() ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun stopMission(): Result<Unit> =
        activeController?.stopMission() ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun takeOff(altitudeMeters: Double): Result<Unit> =
        activeController?.takeOff(altitudeMeters) ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun land(): Result<Unit> =
        activeController?.land() ?: Result.failure(IllegalStateException("Non connecté"))

    override suspend fun returnToHome(): Result<Unit> =
        activeController?.returnToHome() ?: Result.failure(IllegalStateException("Non connecté"))

    override fun getConnectedDroneInfo(): DroneInfo? {
        val protocol = connectedProtocol ?: return null
        return DroneInfo(
            brand = when (protocol) {
                DroneProtocol.DJI_MSDK -> "DJI"
                DroneProtocol.MAVLINK_UDP -> "Open Source"
                DroneProtocol.WIFI_GENERIC -> "Generic WiFi"
                DroneProtocol.BLUETOOTH_BLE -> "BLE"
            },
            model = "Simulation",
            protocol = protocol
        )
    }

    override fun getSupportedProtocols(): List<DroneProtocol> = listOf(
        DroneProtocol.DJI_MSDK,
        DroneProtocol.MAVLINK_UDP,
        DroneProtocol.WIFI_GENERIC
    )

    override fun setVideoSurface(surface: Surface?) {
        activeController?.setVideoSurface(surface)
    }
}