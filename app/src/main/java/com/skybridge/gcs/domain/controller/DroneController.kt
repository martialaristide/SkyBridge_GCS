// filepath: app/src/main/java/com/skybridge/gcs/domain/controller/DroneController.kt
package com.skybridge.gcs.domain.controller

import android.view.Surface
import com.skybridge.gcs.domain.model.ConnectionState
import com.skybridge.gcs.domain.model.MissionProgress
import com.skybridge.gcs.domain.model.TelemetryData
import com.skybridge.gcs.domain.model.Waypoint
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface abstraite pour le contrôle des drones
 * Implémentée par DjiDroneController et MavlinkDroneController
 * Fournit une API unifiée pour tous les types de drones
 */
interface DroneController {

    // ==================== ÉTATS ====================

    /**
     * État de connexion au drone
     */
    val connectionState: StateFlow<ConnectionState>

    /**
     * Données de télémétrie en temps réel
     */
    val telemetry: StateFlow<TelemetryData>

    /**
     * Progression de la mission en cours
     */
    val missionProgress: StateFlow<MissionProgress>

    /**
     * Indique si un enregistrement vidéo est en cours
     */
    val isRecording: StateFlow<Boolean>

    /**
     * Surface pour le flux vidéo
     */
    val videoSurface: StateFlow<Surface?>

    // ==================== CONNEXION ====================

    /**
     * Connecte au drone
     * @return Result<Void> succès ou erreur
     */
    suspend fun connect(): Result<Unit>

    /**
     * Déconnecte du drone
     */
    suspend fun disconnect()

    /**
     * Retourne le type de protocole utilisé
     */
    fun getProtocolType(): ProtocolType

    // ==================== VIRTUAL STICK ====================

    /**
     * Active le contrôle virtuel (virtual stick)
     * Permet de contrôler le drone via des commandes software
     */
    suspend fun enableVirtualStick(): Result<Unit>

    /**
     * Désactive le contrôle virtuel
     */
    suspend fun disableVirtualStick(): Result<Unit>

    /**
     * Envoie une commande de virtual stick
     * @param pitch Tangage (-1.0 à 1.0)
     * @param roll Roulis (-1.0 à 1.0)
     * @param yaw Lacet (-1.0 à 1.0)
     * @param throttle Gaz (0.0 à 1.0)
     */
    suspend fun sendVirtualStickCommand(
        pitch: Float,
        roll: Float,
        yaw: Float,
        throttle: Float
    ): Result<Unit>

    // ==================== CONTRÔLE DE VOL ====================

    /**
     * Décolle automatiquement
     * @param altitude Altitude de décollage (m)
     */
    suspend fun takeOff(altitude: Double = 2.0): Result<Unit>

    /**
     * Atterrit automatiquement
     */
    suspend fun land(): Result<Unit>

    /**
     * Retourne au point de départ (Return to Home)
     */
    suspend fun returnToHome(): Result<Unit>

    /**
     * Arrête les moteurs immédiatement (urgence)
     */
    suspend fun emergencyStop(): Result<Unit>

    // ==================== CAMÉRA ====================

    /**
     * Prend une photo
     */
    suspend fun takePhoto(): Result<Unit>

    /**
     * Démarre l'enregistrement vidéo
     */
    suspend fun startVideoRecording(): Result<Unit>

    /**
     * Arrête l'enregistrement vidéo
     */
    suspend fun stopVideoRecording(): Result<Unit>

    // ==================== MISSION ====================

    /**
     * Télécharge une mission vers le drone
     * @param waypoints Liste des waypoints
     * @return Result<Unit> succès ou erreur
     */
    suspend fun uploadMission(waypoints: List<Waypoint>): Result<Unit>

    /**
     * Démarre la mission
     */
    suspend fun startMission(): Result<Unit>

    /**
     * Met la mission en pause
     */
    suspend fun pauseMission(): Result<Unit>

    /**
     * Reprend la mission
     */
    suspend fun resumeMission(): Result<Unit>

    /**
     * Arrête la mission
     */
    suspend fun stopMission(): Result<Unit>

    // ==================== VIDÉO ====================

    /**
     * Configure la surface vidéo pour l'affichage
     * @param surface Surface pour le rendu vidéo
     */
    fun setVideoSurface(surface: Surface?)

    /**
     * Démarre la diffusion vidéo
     */
    suspend fun startVideoFeed(): Result<Unit>

    /**
     * Arrête la diffusion vidéo
     */
    suspend fun stopVideoFeed(): Result<Unit>
}

/**
 * Type de protocole de communication
 */
enum class ProtocolType {
    DJI,        // DJI Mobile SDK
    MAVLink     // Protocole MAVLink standard
}