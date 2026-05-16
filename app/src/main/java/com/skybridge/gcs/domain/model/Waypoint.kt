// filepath: app/src/main/java/com/skybridge/gcs/domain/model/Waypoint.kt
package com.skybridge.gcs.domain.model

/**
 * Représente un waypoint (point de passage) pour une mission de vol
 */
data class Waypoint(
    val id: Int = 0,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,           // Altitude du waypoint (m)
    val speed: Double = 0.0,         // Vitesse vers ce waypoint (m/s)
    val heading: Double = 0.0,      // Cap à adopter (degrees)
    val hoverTime: Double = 0.0,     // Temps de pause au waypoint (secondes)
    val turnType: TurnType = TurnType.Curve,
    val exitWaypoint: ExitWaypoint = ExitWaypoint.continueStraight,
    val headingFlag: Boolean = false,
    val photoTimeInterval: Double = 0.0,  // Intervalle de photo (secondes)
    val photoDistanceInterval: Double = 0.0, // Distance entre photos (m)
    val gimbalPitch: Double = 0.0,     // Inclinaison gimbal (degrees)
    val gimbalMode: GimbalMode = GimbalMode.Free,
    val actionGroupId: Int = 0,
    val actionWait: Double = 0.0,
    val actions: List<WaypointAction> = emptyList()
)

/**
 * Type de virage entre waypoints
 */
enum class TurnType {
    TurnIn,
    TurnOut,
    Curve,
    Straight
}

/**
 * Action à la sortie du waypoint
 */
enum class ExitWaypoint {
    continueStraight,
    turnAround,
    continueStraightAutoHeading,
    curveToNext
}

/**
 * Mode du gimbal
 */
enum class GimbalMode {
    Free,
    Lock,
    YawFollow
}

/**
 * Actions possibles à un waypoint
 */
sealed class WaypointAction {
    data class TakePhoto(val delay: Double = 0.0) : WaypointAction()
    data class StartRecord(val delay: Double = 0.0) : WaypointAction()
    data class StopRecord(val delay: Double = 0.0) : WaypointAction()
    data class RotateGimbal(val pitch: Double, val delay: Double = 0.0) : WaypointAction()
    data class Focus(val delay: Double = 0.0) : WaypointAction()
    data class Zoom(val factor: Double, val delay: Double = 0.0) : WaypointAction()
    data class Custom(val actionId: Int, val param: Int = 0) : WaypointAction()
}

/**
 * Configuration globale de la mission
 */
data class MissionConfig(
    val autoFlightSpeed: Double = 10.0,      // Vitesse automatique (m/s)
    val exitWaypointAction: ExitWaypoint = ExitWaypoint.continueStraight,
    val heading: Double = 0.0,                // Cap par défaut
    val gimbalPitch: Double = 0.0,            // Inclinaison gimbal par défaut
    val turnType: TurnType = TurnType.Curve,
    val photoInterval: Double = 0.0,          // Intervalle photo (secondes)
    val photoDistance: Double = 0.0,          // Distance photo (m)
    val isFinishedAction: FinishedAction = FinishedAction.goHome,
    val finishedActionAltitude: Double = 20.0 // Altitude pour goHome
)

/**
 * Action à la fin de la mission
 */
enum class FinishedAction {
    noAction,
    goHome,
    landing,
    hover
}