# SkyBridge GCS - Documentation API

## Vue d'Ensemble

L'application utilise une architecture propre avec trois couches principales :
- **UI Layer** : Composants et écrans Compose
- **Domain Layer** : Contrôleurs, modèles et repository
- **Data Layer** : Intégration avec les SDK externes

---

## DroneController Interface

Interface principale pour le contrôle des drones.

### Propriétés

| Propriété | Type | Description |
|-----------|------|-------------|
| `connectionState` | `StateFlow<ConnectionState>` | État de connexion |
| `telemetry` | `StateFlow<TelemetryData>` | Données de télémétrie |
| `missionProgress` | `StateFlow<MissionProgress>` | Progression mission |
| `isRecording` | `StateFlow<Boolean>` | Enregistrement vidéo |
| `videoSurface` | `StateFlow<Surface?>` | Surface vidéo |

### Méthodes de Connexion

```kotlin
suspend fun connect(): Result<Unit>
suspend fun disconnect()
fun getProtocolType(): ProtocolType
```

### Contrôle Virtual Stick

```kotlin
suspend fun enableVirtualStick(): Result<Unit>
suspend fun disableVirtualStick(): Result<Unit>
suspend fun sendVirtualStickCommand(
    pitch: Float,    // -1.0 à 1.0
    roll: Float,    // -1.0 à 1.0
    yaw: Float,     // -1.0 à 1.0
    throttle: Float // 0.0 à 1.0
): Result<Unit>
```

### Contrôle de Vol

```kotlin
suspend fun takeOff(altitude: Double = 2.0): Result<Unit>
suspend fun land(): Result<Unit>
suspend fun returnToHome(): Result<Unit>
suspend fun emergencyStop(): Result<Unit>
```

### Caméra

```kotlin
suspend fun takePhoto(): Result<Unit>
suspend fun startVideoRecording(): Result<Unit>
suspend fun stopVideoRecording(): Result<Unit>
```

### Mission

```kotlin
suspend fun uploadMission(waypoints: List<Waypoint>): Result<Unit>
suspend fun startMission(): Result<Unit>
suspend fun pauseMission(): Result<Unit>
suspend fun resumeMission(): Result<Unit>
suspend fun stopMission(): Result<Unit>
```

### Vidéo

```kotlin
fun setVideoSurface(surface: Surface?)
suspend fun startVideoFeed(): Result<Unit>
suspend fun stopVideoFeed(): Result<Unit>
```

---

## Modèles de Données

### ConnectionState

```kotlin
sealed class ConnectionState {
    data object Disconnected
    data class Connecting(val message: String)
    data class Connected(val droneName: String, val model: String)
    data class Error(val code: Int, val message: String)
}
```

### TelemetryData

```kotlin
data class TelemetryData(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val altitude: Double = 0.0,
    val absoluteAltitude: Double = 0.0,
    val batteryLevel: Int = 0,
    val batteryVoltage: Int = 0,
    val speedX: Double = 0.0,
    val speedY: Double = 0.0,
    val speedZ: Double = 0.0,
    val groundSpeed: Double = 0.0,
    val verticalSpeed: Double = 0.0,
    val heading: Double = 0.0,
    val flightMode: FlightMode = FlightMode.UNKNOWN,
    val isFlying: Boolean = false,
    val gpsSignal: Int = 0,
    val gpsFix: Boolean = false,
    val rcSignal: Int = 0,
    val distanceToHome: Double = 0.0,
    val goHomeStatus: GoHomeStatus = GoHomeStatus.IDLE
)
```

### Waypoint

```kotlin
data class Waypoint(
    val id: Int,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val speed: Float = 0f,
    val gimbalPitch: Float = 0f,
    val gimbalYaw: Float = 0f,
    val gimbalRoll: Float = -90f,
    val hoverTime: Int = 0,
    val heading: Float = 0f,
    val turnMode: WaypointTurnMode = WaypointTurnMode.CLOCKWISE,
    val actionRepeat: Int = 1,
    val actionTimeout: Int = 30,
    val actions: List<WaypointAction> = emptyList()
)
```

### MissionProgress

```kotlin
data class MissionProgress(
    val currentWaypointIndex: Int = 0,
    val totalWaypoints: Int = 0,
    val progressPercent: Float = 0f,
    val state: MissionState = MissionState.IDLE,
    val isPaused: Boolean = false,
    val distanceToEnd: Double = 0.0,
    val estimatedTimeRemaining: Int = 0
)
```

---

## DroneViewModel

ViewModel principal pour la gestion de l'UI.

### Propriétés Collectables

```kotlin
val connectionState: StateFlow<ConnectionState>
val telemetry: StateFlow<TelemetryData>
val missionProgress: StateFlow<MissionProgress>
val isRecording: StateFlow<Boolean>
val activeProtocol: StateFlow<ProtocolType>
val waypoints: StateFlow<List<Waypoint>>
val isLoading: StateFlow<Boolean>
val leftJoystick: StateFlow<JoystickValue>
val rightJoystick: StateFlow<JoystickValue>
```

### Actions

```kotlin
// Connexion
fun connect()
fun disconnect()
fun switchToDji()
fun switchToMavlink()

// Virtual Stick
fun enableVirtualStick()
fun disableVirtualStick()
fun updateLeftJoystick(x: Float, y: Float)
fun updateRightJoystick(x: Float, y: Float)

// Vol
fun takeOff()
fun land()
fun returnToHome()
fun emergencyStop()

// Caméra
fun takePhoto()
fun startRecording()
fun stopRecording()

// Mission
fun addWaypoint(latitude: Double, longitude: Double, altitude: Double)
fun removeWaypoint(index: Int)
fun clearWaypoints()
fun updateWaypoint(index: Int, waypoint: Waypoint)
fun uploadMission()
fun startMission()
fun pauseMission()
fun resumeMission()
fun stopMission()

// Vidéo
fun setVideoSurface(surface: Surface?)
fun startVideoFeed()
fun stopVideoFeed()
```

---

## Énumérations

### FlightMode

```kotlin
enum class FlightMode {
    MANUAL, ATTI, GPS, SPORT, AUTO_TAKEOFF, AUTO_LANDING,
    HOME_LOCK, COURSE_LOCK, HOVER, WAYPOINT, FOLLOW_ME,
    ACTIVE_TRACK, PANO, UNKNOWN
}
```

### MissionState

```kotlin
enum class MissionState {
    IDLE, READY, UPLOADING, RUNNING, PAUSED, FINISHED, INTERRUPTED, RECOVERING
}
```

### GoHomeStatus

```kotlin
enum class GoHomeStatus {
    IDLE, PREPARING, EXECUTING, FINISHED, CANCELLED
}
```

### ProtocolType

```kotlin
enum class ProtocolType {
    DJI, MAVLink
}
```

---

## Configuration Build

### Build Types

- **debug** : Logs activés, minification désactivée
- **release** : Minification activée, logs désactivés

### Product Flavors

- **dev** : API mock, développement
- **staging** : API staging, tests
- **prod** : API production

### Variables BuildConfig

```kotlin
MAVLINK_HOST: String    // IP du drone MAVLink
MAVLINK_PORT: Int      // Port MAVLink (14550)
ENABLE_LOGGING: Boolean // Logs activés
API_BASE_URL: String   // URL de l'API
USE_MOCK_DATA: Boolean // Données mock
```