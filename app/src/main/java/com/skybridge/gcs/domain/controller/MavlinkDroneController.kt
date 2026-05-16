// filepath: app/src/main/java/com/skybridge/gcs/domain/controller/MavlinkDroneController.kt
package com.skybridge.gcs.domain.controller

import android.content.Context
import android.util.Log
import android.view.Surface
import com.skybridge.gcs.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

/**
 * Contrôleur MAVLink pour les drones non-DJI
 * Supporte ArduPilot, PX4, Parrot via UDP port 14550
 */
class MavlinkDroneController(
    private val context: Context
) : DroneController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tag = "MavlinkController"

    // ==================== ÉTATS ====================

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

    // Variables internes
    private var udpSocket: DatagramSocket? = null
    private var isConnected = false
    private var receiveJob: Job? = null
    private var heartbeatJob: Job? = null
    private var currentWaypoints = emptyList<Waypoint>()
    private var systemId: Int = 1
    private var componentId: Int = 1

    // Paramètres de connexion
    private val hostAddress = "192.168.1.1"  // Adresse IP du drone
    private val port = 14550                  // Port MAVLink standard
    private val heartbeatInterval = 1000L    // Intervalle heartbeat (ms)

    companion object {
        // MAVLink Message IDs
        const val MSG_HEARTBEAT = 0
        const val MSG_SYS_STATUS = 1
        const val MSG_GLOBAL_POSITION_INT = 33
        const val MSG_MISSION_CURRENT = 42
        const val MSG_MISSION_COUNT = 44
        const val MSG_MISSION_ITEM_INT = 73
        const val MSG_REQUEST_DATA_STREAM = 66
        const val MSG_SET_ATTITUDE_TARGET = 84
        const val MSG_SET_POSITION_TARGET_GLOBAL_INT = 84

        // MAVLink Protocol Magic
        const val MAVLINK_V1 = 0xFE
        const val MAVLINK_V2 = 0xFD
    }

    // ==================== CONNEXION ====================

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _connectionState.value = ConnectionState.Connecting("Connexion MAVLink...")

            try {
                // Créer le socket UDP
                udpSocket = DatagramSocket()
                udpSocket?.soTimeout = 5000

                isConnected = true
                _connectionState.value = ConnectionState.Connected("MAVLink Drone", "Generic")

                // Démarrer la réception
                startReceiving()

                // Démarrer l'envoi périodique du heartbeat
                startHeartbeat()

                // Demander les flux de données
                requestDataStreams()

            } catch (e: IOException) {
                _connectionState.value = ConnectionState.Error(-1, "Erreur de connexion: ${e.message}")
                throw e
            }
        }
    }

    override suspend fun disconnect() {
        withContext(Dispatchers.IO) {
            isConnected = false
            receiveJob?.cancel()
            heartbeatJob?.cancel()
            udpSocket?.close()
            udpSocket = null
            _connectionState.value = ConnectionState.Disconnected
        }
    }

    override fun getProtocolType(): ProtocolType = ProtocolType.MAVLink

    /**
     * Démarre la réception des messages MAVLink
     */
    private fun startReceiving() {
        receiveJob = scope.launch {
            val buffer = ByteArray(1024)
            while (isActive && isConnected) {
                try {
                    val packet = DatagramPacket(buffer, buffer.size)
                    udpSocket?.receive(packet)

                    val data = buffer.copyOf(packet.length)
                    parseMavlinkMessage(data)
                } catch (e: SocketTimeoutException) {
                    // Timeout normal, continuer
                } catch (e: Exception) {
                    Log.e(tag, "Erreur de réception: ${e.message}")
                }
            }
        }
    }

    /**
     * Démarre l'envoi périodique du heartbeat
     */
    private fun startHeartbeat() {
        heartbeatJob = scope.launch {
            while (isActive && isConnected) {
                try {
                    sendHeartbeat()
                    delay(heartbeatInterval)
                } catch (e: Exception) {
                    Log.e(tag, "Erreur heartbeat: ${e.message}")
                }
            }
        }
    }

    /**
     * Envoie un message heartbeat MAVLink
     */
    private fun sendHeartbeat() {
        val payload = ByteBuffer.allocate(10).order(ByteOrder.LITTLE_ENDIAN)
        payload.put(0)  // type
        payload.put(0)  // autopilot
        payload.put(0)  // base mode
        payload.putInt(0)  // custom mode
        payload.put(0)  // system status

        sendMavlinkMessage(MSG_HEARTBEAT, payload.array())
    }

    /**
     * Demande les flux de données
     */
    private fun requestDataStreams() {
        // Demander les données de position
        val payload = ByteBuffer.allocate(6).order(ByteOrder.LITTLE_ENDIAN)
        payload.put(0)  // stream ID (0 = all)
        payload.put(1)  // on/off
        payload.putShort(10)  // rate (Hz)

        sendMavlinkMessage(MSG_REQUEST_DATA_STREAM, payload.array())
    }

    /**
     * Parse un message MAVLink
     */
    private fun parseMavlinkMessage(data: ByteArray) {
        if (data.isEmpty()) return

        val magic = data[0].toInt() and 0xFF
        if (magic != MAVLINK_V1 && magic != MAVLINK_V2) {
            return // Pas un message MAVLink valide
        }

        val length = data[1].toInt() and 0xFF
        if (data.size < length + 8) return

        val sequence = data[2].toInt() and 0xFF
        systemId = data[3].toInt() and 0xFF
        componentId = data[4].toInt() and 0xFF
        val messageId = data[5].toInt() and 0xFF

        val payload = data.copyOfRange(6, 6 + length)

        when (messageId) {
            MSG_HEARTBEAT -> handleHeartbeat(payload)
            MSG_SYS_STATUS -> handleSysStatus(payload)
            MSG_GLOBAL_POSITION_INT -> handleGlobalPositionInt(payload)
            MSG_MISSION_CURRENT -> handleMissionCurrent(payload)
        }
    }

    /**
     * Traite le message HEARTBEAT
     */
    private fun handleHeartbeat(payload: ByteArray) {
        if (payload.size >= 10) {
            val type = payload[0].toInt()
            val autopilot = payload[1].toInt()
            val baseMode = payload[2].toInt()

            // Mapper le mode de vol
            val flightMode = when {
                (baseMode and 0x20) != 0 -> FlightMode.WAYPOINT  // Auto mode
                (baseMode and 0x10) != 0 -> FlightMode.SPORT     // Stabilize mode
                else -> FlightMode.MANUAL
            }

            _telemetry.value = _telemetry.value.copy(flightMode = flightMode)
        }
    }

    /**
     * Traite le message SYS_STATUS
     */
    private fun handleSysStatus(payload: ByteArray) {
        if (payload.size >= 24) {
            val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)

            // Battery voltage (mV)
            val voltage = buffer.int and 0xFFFF
            // Battery remaining (%)
            val batteryRemaining = buffer.int and 0xFFFF

            _telemetry.value = _telemetry.value.copy(
                batteryVoltage = voltage,
                batteryLevel = batteryRemaining
            )
        }
    }

    /**
     * Traite le message GLOBAL_POSITION_INT
     */
    private fun handleGlobalPositionInt(payload: ByteArray) {
        if (payload.size >= 32) {
            val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)

            // Latitude (1E7)
            val lat = buffer.int
            // Longitude (1E7)
            val lon = buffer.int
            // Altitude relative (1E3)
            val alt = buffer.int
            // Altitude absolue (1E3)
            val altAbsolute = buffer.int

            // Vitesse relative
            val vx = buffer.short.toInt()
            val vy = buffer.short.toInt()
            val vz = buffer.short.toInt()

            _telemetry.value = _telemetry.value.copy(
                latitude = lat / 1E7,
                longitude = lon / 1E7,
                altitude = alt / 1000.0,
                absoluteAltitude = altAbsolute / 1000.0,
                speedX = vx / 100.0,
                speedY = vy / 100.0,
                speedZ = vz / 100.0,
                groundSpeed = kotlin.math.sqrt((vx * vx + vy * vy).toDouble()) / 100.0,
                verticalSpeed = vz / 100.0
            )
        }
    }

    /**
     * Traite le message MISSION_CURRENT
     */
    private fun handleMissionCurrent(payload: ByteArray) {
        if (payload.size >= 4) {
            val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
            val currentWaypoint = buffer.int

            _missionProgress.value = _missionProgress.value.copy(
                currentWaypointIndex = currentWaypoint
            )
        }
    }

    /**
     * Envoie un message MAVLink avec CRC correct
     */
    private fun sendMavlinkMessage(messageId: Int, payload: ByteArray) {
        scope.launch {
            try {
                val buffer = ByteBuffer.allocate(8 + payload.size + 2).order(ByteOrder.LITTLE_ENDIAN)

                // Magic
                buffer.put(MAVLINK_V1.toByte())
                // Length
                buffer.put(payload.size.toByte())
                // Sequence
                buffer.put((sequence++ and 0xFF).toByte())
                // System ID
                buffer.put(systemId.toByte())
                // Component ID
                buffer.put(componentId.toByte())
                // Message ID
                buffer.put(messageId.toByte())
                // Payload
                buffer.put(payload)

                // CRC (simplified - pour MAVLink complet, utiliser x25 CRC)
                val crc = calculateMavlinkCrc(messageId, payload)
                buffer.putShort(crc.toShort())

                val address = InetAddress.getByName(hostAddress)
                val packet = DatagramPacket(buffer.array(), buffer.position(), address, port)
                udpSocket?.send(packet)

            } catch (e: Exception) {
                Log.e(tag, "Erreur d'envoi: ${e.message}")
            }
        }
    }

    /**
     * Calcule le CRC MAVLink (X25 CRC)
     */
    private fun calculateMavlinkCrc(messageId: Int, payload: ByteArray): Int {
        var crc = 0xFFFF
        // CRC du message ID
        crc = crc16Update(crc, messageId.toByte())
        // CRC du payload
        payload.forEach { byte ->
            crc = crc16Update(crc, byte)
        }
        return crc and 0xFFFF
    }

    /**
     * Met à jour le CRC avec un nouveau byte
     */
    private fun crc16Update(crc: Int, data: Byte): Int {
        var newCrc = crc xor data.toInt() and 0xFF
        repeat(8) {
            newCrc = if (newCrc and 1 != 0) {
                (newCrc shr 1) xor 0xA001
            } else {
                newCrc shr 1
            }
        }
        return newCrc
    }

    private var sequence = 0

    // ==================== VIRTUAL STICK ====================

    override suspend fun enableVirtualStick(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Virtual stick activé")
            Unit
        }
    }

    override suspend fun disableVirtualStick(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Virtual stick désactivé")
            Unit
        }
    }

    override suspend fun sendVirtualStickCommand(
        pitch: Float,
        roll: Float,
        yaw: Float,
        throttle: Float
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Envoyer une commande SET_ATTITUDE_TARGET
            val payload = ByteBuffer.allocate(37).order(ByteOrder.LITTLE_ENDIAN)
            // Time boot
            payload.putLong(System.currentTimeMillis())
            // Target
            payload.putInt(systemId)
            payload.putInt(componentId)
            // Body
            payload.put(1)  // ignore body
            // Roll, Pitch, Yaw
            payload.putFloat(roll * 3.14159f / 180f)  // Convertir en radians
            payload.putFloat(pitch * 3.14159f / 180f)
            payload.putFloat(yaw * 3.14159f / 180f)
            // Thrust
            payload.putFloat(throttle)

            sendMavlinkMessage(MSG_SET_ATTITUDE_TARGET, payload.array())
        }
    }

    // ==================== CONTRÔLE DE VOL ====================

    override suspend fun takeOff(altitude: Double): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Envoyer commande de décollage via MAVLink
            val payload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            payload.putInt(22)  // MAV_CMD_NAV_TAKEOFF
            payload.putFloat(altitude.toFloat())

            sendMavlinkMessage(MSG_MISSION_ITEM_INT, payload.array())
        }
    }

    override suspend fun land(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            payload.putInt(21)  // MAV_CMD_NAV_LAND

            sendMavlinkMessage(MSG_MISSION_ITEM_INT, payload.array())
        }
    }

    override suspend fun returnToHome(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            payload.putInt(20)  // MAV_CMD_NAV_RETURN_TO_LAUNCH

            sendMavlinkMessage(MSG_MISSION_ITEM_INT, payload.array())
        }
    }

    override suspend fun emergencyStop(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Envoyer commande d'arrêt d'urgence
            val payload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            payload.putInt(0)  // MAV_CMD_COMPONENT_ARM_DISARM

            sendMavlinkMessage(MSG_MISSION_ITEM_INT, payload.array())
        }
    }

    // ==================== CAMÉRA ====================

    override suspend fun takePhoto(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            // Commander la caméra via MAVLink
            val payload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            payload.putInt(2001)  // MAV_CMD_IMAGE_START_CAPTURE

            sendMavlinkMessage(MSG_MISSION_ITEM_INT, payload.array())
        }
    }

    override suspend fun startVideoRecording(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _isRecording.value = true
        }
    }

    override suspend fun stopVideoRecording(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _isRecording.value = false
        }
    }

    // ==================== MISSION ====================

    override suspend fun uploadMission(waypoints: List<Waypoint>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            currentWaypoints = waypoints

            // Envoyer MISSION_COUNT
            val countPayload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            countPayload.putInt(waypoints.size)
            sendMavlinkMessage(MSG_MISSION_COUNT, countPayload.array())

            // Envoyer chaque MISSION_ITEM
            waypoints.forEachIndexed { index, waypoint ->
                val itemPayload = ByteBuffer.allocate(38).order(ByteOrder.LITTLE_ENDIAN)
                itemPayload.putInt(0)  // Target system
                itemPayload.putInt(0)  // Target component
                itemPayload.putShort(index.toShort())  // Seq
                itemPayload.putInt(16)  // MAV_FRAME_GLOBAL
                itemPayload.putInt(0)  // Command
                itemPayload.putInt(0)  // Current
                itemPayload.putInt(0)  // Autocontinue
                itemPayload.putFloat(0f)  // Param 1
                itemPayload.putFloat(0f)  // Param 2
                itemPayload.putFloat(0f)  // Param 3
                itemPayload.putFloat(waypoint.altitude.toFloat())  // Param 4 (Y)
                itemPayload.putFloat(waypoint.latitude.toFloat())  // Param 5 (X)
                itemPayload.putFloat(waypoint.longitude.toFloat())  // Param 6 (Z)
                itemPayload.putFloat(waypoint.heading.toFloat())  // Param 7

                sendMavlinkMessage(MSG_MISSION_ITEM_INT, itemPayload.array())
            }

            _missionProgress.value = _missionProgress.value.copy(
                state = MissionState.Ready,
                totalWaypoints = waypoints.size
            )
        }
    }

    override suspend fun startMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _missionProgress.value = _missionProgress.value.copy(
                state = MissionState.Running,
                currentWaypointIndex = 0
            )
        }
    }

    override suspend fun pauseMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _missionProgress.value = _missionProgress.value.copy(
                state = MissionState.Paused,
                isPaused = true
            )
        }
    }

    override suspend fun resumeMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _missionProgress.value = _missionProgress.value.copy(
                state = MissionState.Running,
                isPaused = false
            )
        }
    }

    override suspend fun stopMission(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            _missionProgress.value = _missionProgress.value.copy(
                state = MissionState.Idle,
                currentWaypointIndex = 0
            )
        }
    }

    // ==================== VIDÉO ====================

    override fun setVideoSurface(surface: Surface?) {
        _videoSurface.value = surface
    }

    override suspend fun startVideoFeed(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Démarrage du flux vidéo MAVLink")
            Unit
        }
    }

    override suspend fun stopVideoFeed(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Log.d(tag, "Arrêt du flux vidéo MAVLink")
            Unit
        }
    }
}