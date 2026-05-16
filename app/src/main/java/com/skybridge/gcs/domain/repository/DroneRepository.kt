// filepath: app/src/main/java/com/skybridge/gcs/domain/repository/DroneRepository.kt
package com.skybridge.gcs.domain.repository

import android.view.Surface
import com.skybridge.gcs.domain.controller.DroneController
import com.skybridge.gcs.domain.controller.ProtocolType
import com.skybridge.gcs.domain.model.ConnectionState
import com.skybridge.gcs.domain.model.MissionProgress
import com.skybridge.gcs.domain.model.TelemetryData
import com.skybridge.gcs.domain.model.Waypoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository central pour la gestion des drones
 * Permet de basculer entre les contrôleurs DJI et MAVLink
 */
@Singleton
class DroneRepository @Inject constructor(
    private val djiController: DroneController,
    private val mavlinkController: DroneController
) {
    // Contrôleur actif - initialisé par défaut à DJI
    private val _activeController = MutableStateFlow<DroneController?>(djiController)
    val activeController: StateFlow<DroneController?> = _activeController.asStateFlow()

    // Protocole actif - initialisé par défaut à DJI
    private val _activeProtocol = MutableStateFlow(ProtocolType.DJI)
    val activeProtocol: StateFlow<ProtocolType> = _activeProtocol.asStateFlow()

    init {
        // Initialiser le contrôleur par défaut
        _activeController.value = djiController
    }

    /**
     * Bascule vers le protocole DJI
     */
    fun switchToDji() {
        _activeController.value = djiController
        _activeProtocol.value = ProtocolType.DJI
    }

    /**
     * Bascule vers le protocole MAVLink
     */
    fun switchToMavlink() {
        _activeController.value = mavlinkController
        _activeProtocol.value = ProtocolType.MAVLink
    }

    /**
     * Retourne le contrôleur actif
     */
    fun getController(): DroneController? = _activeController.value

    /**
     * Alias pour connectionState du contrôleur actif
     */
    fun getConnectionState(): StateFlow<ConnectionState> {
        return _activeController.value?.connectionState 
            ?: MutableStateFlow(ConnectionState.Disconnected)
    }

    /**
     * Alias pour telemetry du contrôleur actif
     */
    fun getTelemetry(): StateFlow<TelemetryData> {
        return _activeController.value?.telemetry 
            ?: MutableStateFlow(TelemetryData())
    }

    /**
     * Alias pour missionProgress du contrôleur actif
     */
    fun getMissionProgress(): StateFlow<MissionProgress> {
        return _activeController.value?.missionProgress 
            ?: MutableStateFlow(MissionProgress())
    }

    /**
     * Alias pour isRecording du contrôleur actif
     */
    fun getIsRecording(): StateFlow<Boolean> {
        return _activeController.value?.isRecording 
            ?: MutableStateFlow(false)
    }

    /**
     * Connecte au drone avec le protocole actif
     */
    suspend fun connect(): Result<Unit> {
        return _activeController.value?.connect() 
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Déconnecte du drone
     */
    suspend fun disconnect() {
        _activeController.value?.disconnect()
    }

    /**
     * Active le virtual stick
     */
    suspend fun enableVirtualStick(): Result<Unit> {
        return _activeController.value?.enableVirtualStick()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Désactive le virtual stick
     */
    suspend fun disableVirtualStick(): Result<Unit> {
        return _activeController.value?.disableVirtualStick()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Envoie une commande virtual stick
     */
    suspend fun sendVirtualStickCommand(
        pitch: Float,
        roll: Float,
        yaw: Float,
        throttle: Float
    ): Result<Unit> {
        return _activeController.value?.sendVirtualStickCommand(pitch, roll, yaw, throttle)
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Décolle
     */
    suspend fun takeOff(altitude: Double = 2.0): Result<Unit> {
        return _activeController.value?.takeOff(altitude)
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Atterrit
     */
    suspend fun land(): Result<Unit> {
        return _activeController.value?.land()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Retour maison
     */
    suspend fun returnToHome(): Result<Unit> {
        return _activeController.value?.returnToHome()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Arrêt d'urgence
     */
    suspend fun emergencyStop(): Result<Unit> {
        return _activeController.value?.emergencyStop()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Prend une photo
     */
    suspend fun takePhoto(): Result<Unit> {
        return _activeController.value?.takePhoto()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Démarre l'enregistrement
     */
    suspend fun startVideoRecording(): Result<Unit> {
        return _activeController.value?.startVideoRecording()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Arrête l'enregistrement
     */
    suspend fun stopVideoRecording(): Result<Unit> {
        return _activeController.value?.stopVideoRecording()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Télécharge la mission
     */
    suspend fun uploadMission(waypoints: List<Waypoint>): Result<Unit> {
        return _activeController.value?.uploadMission(waypoints)
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Démarre la mission
     */
    suspend fun startMission(): Result<Unit> {
        return _activeController.value?.startMission()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Met en pause la mission
     */
    suspend fun pauseMission(): Result<Unit> {
        return _activeController.value?.pauseMission()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Reprend la mission
     */
    suspend fun resumeMission(): Result<Unit> {
        return _activeController.value?.resumeMission()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Alias pour videoSurface du contrôleur actif
     */
    fun getVideoSurface(): StateFlow<Surface?> {
        return _activeController.value?.videoSurface 
            ?: MutableStateFlow(null)
    }

    /**
     * Arrête la mission
     */
    suspend fun stopMission(): Result<Unit> {
        return _activeController.value?.stopMission()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    // ==================== VIDÉO ====================

    /**
     * Configure la surface vidéo
     */
    fun setVideoSurface(surface: Surface?) {
        _activeController.value?.setVideoSurface(surface)
    }

    /**
     * Démarre le flux vidéo
     */
    suspend fun startVideoFeed(): Result<Unit> {
        return _activeController.value?.startVideoFeed()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }

    /**
     * Arrête le flux vidéo
     */
    suspend fun stopVideoFeed(): Result<Unit> {
        return _activeController.value?.stopVideoFeed()
            ?: Result.failure(IllegalStateException("Aucun contrôleur actif"))
    }
}