// filepath: app/src/main/java/com/skybridge/gcs/domain/model/TelemetryData.kt
package com.skybridge.gcs.domain.model

/**
 * Données de télémétrie du drone
 * Contient toutes les informations de vol en temps réel
 */
data class TelemetryData(
    // Position
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val altitude: Double = 0.0,           // Altitude relative au point de décollage (m)
    val absoluteAltitude: Double = 0.0,    // Altitude absolue (m) - par rapport au niveau de la mer

    // Vitesse
    val speedX: Double = 0.0,              // Vitesse X (m/s) - Est
    val speedY: Double = 0.0,              // Vitesse Y (m/s) - Nord
    val speedZ: Double = 0.0,              // Vitesse Z (m/s) - Haut
    val groundSpeed: Double = 0.0,          // Vitesse au sol (m/s)
    val verticalSpeed: Double = 0.0,       // Vitesse verticale (m/s)

    // Orientation
    val heading: Double = 0.0,              // Cap (degrees, 0-360)
    val pitch: Double = 0.0,               // Tangage (degrees)
    val roll: Double = 0.0,                // Roulis (degrees)

    // Batterie
    val batteryLevel: Int = 0,             // Niveau de batterie (0-100%)
    val batteryVoltage: Int = 0,            // Tension de batterie (mV)
    val batteryTemperature: Float = 0f,    // Température de batterie (°C)
    val batteryRemaining: Int = 0,         // Temps de vol restant estimé (secondes)

    // GPS
    val gpsSignal: Int = 0,                // Nombre de satellites GPS
    val gpsFix: Boolean = false,           // Fix GPS acquis
    val homeLatitude: Double = 0.0,
    val homeLongitude: Double = 0.0,
    val homeAltitude: Double = 0.0,
    val distanceToHome: Double = 0.0,       // Distance au point d'origine (m)

    // État du drone
    val isFlying: Boolean = false,        // Drone en vol
    val isHovering: Boolean = false,       // Drone en stationnaire
    val flightMode: FlightMode = FlightMode.UNKNOWN,
    val rcSignal: Int = 0,                 // Signal RC (0-100%)
    val videoSignal: Int = 0,              // Signal vidéo (0-100%)

    // Moteur
    val motorStarted: Boolean = false,      // Moteurs démarrés
    val armState: ArmState = ArmState.DISARMED,

    // Protection
    val goHomeStatus: GoHomeStatus = GoHomeStatus.IDLE,
    val lowBatteryWarning: Boolean = false,
    val criticalBattery: Boolean = false,

    // Timestamp
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Modes de vol DJI
 */
enum class FlightMode {
    UNKNOWN,
    MANUAL,
    ATTI,
    GPS,
    SPORT,
    AUTO_TAKEOFF,
    AUTO_LANDING,
    HOME_LOCK,
    COURSE_LOCK,
    HOVER,
    WAYPOINT,
    FOLLOW_ME,
    TRIPOLI,
    ACTIVE_TRACK,
    PANO,
    FREE,
    INDOOR,
    TOWER,
    TRAINING,
    Gimbal,
    Factory,
    Escape,
    Clear,
    Factory2,
    Center,
    CourseLock,
    HomeLock,
    Catapult
}

/**
 * État d'armement des moteurs
 */
enum class ArmState {
    DISARMED,
    ARMED,
    ERROR
}

/**
 * Statut de retour à la maison
 */
enum class GoHomeStatus {
    IDLE,
    PREPARING,
    EXECUTING,
    FINISHED,
    CANCELLED
}