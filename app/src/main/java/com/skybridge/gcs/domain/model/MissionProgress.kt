// filepath: app/src/main/java/com/skybridge/gcs/domain/model/MissionProgress.kt
package com.skybridge.gcs.domain.model

/**
 * Progression d'une mission de vol
 */
data class MissionProgress(
    val state: MissionState = MissionState.Idle,
    val totalWaypoints: Int = 0,
    val currentWaypointIndex: Int = 0,
    val currentWaypoint: Waypoint? = null,
    val distanceToNext: Double = 0.0,      // Distance au prochain waypoint (m)
    val distanceToEnd: Double = 0.0,        // Distance totale restante (m)
    val estimatedTimeRemaining: Int = 0,    // Temps restant estimé (secondes)
    val progressPercent: Float = 0f,        // Pourcentage de progression (0-1)
    val isPaused: Boolean = false,
    val error: MissionError? = null,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * État de la mission
 */
enum class MissionState {
    Idle,           // Pas de mission chargée
    Ready,          // Mission chargée, prête à démarrer
    Uploading,      // Téléchargement de la mission vers le drone
    Running,        // Mission en cours
    Paused,         // Mission en pause
    Finished,       // Mission terminée
    Interrupted,    // Mission interrompue (erreur ou stop)
    Recovering      // Récupération après une erreur
}

/**
 * Erreurs de mission
 */
sealed class MissionError {
    data class UploadFailed(val message: String) : MissionError()
    data class ExecutionFailed(val message: String) : MissionError()
    data class WaypointReachedFailed(val waypointIndex: Int, val message: String) : MissionError()
    data class ConnectionLost(val message: String) : MissionError()
    data class InvalidWaypoints(val message: String) : MissionError()
    data class DroneNotReady(val message: String) : MissionError()
}