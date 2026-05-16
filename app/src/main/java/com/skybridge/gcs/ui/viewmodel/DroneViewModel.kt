// filepath: app/src/main/java/com/skybridge/gcs/ui/viewmodel/DroneViewModel.kt
package com.skybridge.gcs.ui.viewmodel

import android.view.Surface
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybridge.gcs.domain.controller.ProtocolType
import com.skybridge.gcs.domain.model.*
import com.skybridge.gcs.domain.repository.DroneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel principal pour la gestion du drone
 * Gère tous les états et actions liés au drone
 */
@HiltViewModel
class DroneViewModel @Inject constructor(
    private val droneRepository: DroneRepository
) : ViewModel() {

    // ==================== ÉTATS PRINCIPAUX ====================

    /**
     * État de connexion actuel
     */
    val connectionState: StateFlow<ConnectionState> = droneRepository.getConnectionState()

    /**
     * Données de télémétrie
     */
    val telemetry: StateFlow<TelemetryData> = droneRepository.getTelemetry()

    /**
     * Progression de la mission
     */
    val missionProgress: StateFlow<MissionProgress> = droneRepository.getMissionProgress()

    /**
     * État d'enregistrement vidéo
     */
    val isRecording: StateFlow<Boolean> = droneRepository.getIsRecording()

    /**
     * Protocole actif
     */
    val activeProtocol: StateFlow<ProtocolType> = droneRepository.activeProtocol

    // ==================== ÉTATS UI ====================

    /**
     * Mode joystick actif
     */
    private val _joystickMode = MutableStateFlow(JoystickMode.CENTER)
    val joystickMode: StateFlow<JoystickMode> = _joystickMode.asStateFlow()

    /**
     * Valeurs du joystick gauche (pitch/roll)
     */
    private val _leftJoystick = MutableStateFlow(JoystickValue(0f, 0f))
    val leftJoystick: StateFlow<JoystickValue> = _leftJoystick.asStateFlow()

    /**
     * Valeurs du joystick droit (yaw/throttle)
     */
    private val _rightJoystick = MutableStateFlow(JoystickValue(0f, 0f))
    val rightJoystick: StateFlow<JoystickValue> = _rightJoystick.asStateFlow()

    /**
     * Surface vidéo
     */
    private val _videoSurface = MutableStateFlow<Surface?>(null)
    val videoSurface: StateFlow<Surface?> = _videoSurface.asStateFlow()

    /**
     * Waypoints de la mission
     */
    private val _waypoints = MutableStateFlow<List<Waypoint>>(emptyList())
    val waypoints: StateFlow<List<Waypoint>> = _waypoints.asStateFlow()

    /**
     * Erreurs UI
     */
    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    /**
     * Indicateur de chargement
     */
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // ==================== ACTIONS DE CONNEXION ====================

    /**
     * Connecte au drone avec le protocole actif
     */
    fun connect() {
        viewModelScope.launch {
            _isLoading.value = true
            droneRepository.connect()
                .onSuccess {
                    _uiEvent.emit(UiEvent.ConnectionSuccess)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.ConnectionError(error.message ?: "Erreur inconnue"))
                }
            _isLoading.value = false
        }
    }

    /**
     * Déconnecte du drone
     */
    fun disconnect() {
        viewModelScope.launch {
            droneRepository.disconnect()
            _uiEvent.emit(UiEvent.Disconnected)
        }
    }

    /**
     * Bascule vers le protocole DJI
     */
    fun switchToDji() {
        droneRepository.switchToDji()
        viewModelScope.launch {
            _uiEvent.emit(UiEvent.ProtocolChanged("DJI"))
        }
    }

    /**
     * Bascule vers le protocole MAVLink
     */
    fun switchToMavlink() {
        droneRepository.switchToMavlink()
        viewModelScope.launch {
            _uiEvent.emit(UiEvent.ProtocolChanged("MAVLink"))
        }
    }

    // ==================== ACTIONS VIRTUAL STICK ====================

    /**
     * Active le virtual stick
     */
    fun enableVirtualStick() {
        viewModelScope.launch {
            droneRepository.enableVirtualStick()
                .onSuccess {
                    _joystickMode.value = JoystickMode.VIRTUAL_STICK
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur virtual stick"))
                }
        }
    }

    /**
     * Désactive le virtual stick
     */
    fun disableVirtualStick() {
        viewModelScope.launch {
            droneRepository.disableVirtualStick()
            _joystickMode.value = JoystickMode.CENTER
            _leftJoystick.value = JoystickValue(0f, 0f)
            _rightJoystick.value = JoystickValue(0f, 0f)
        }
    }

    /**
     * Met à jour les valeurs du joystick gauche
     */
    fun updateLeftJoystick(x: Float, y: Float) {
        _leftJoystick.value = JoystickValue(x, y)
        sendVirtualStickCommand()
    }

    /**
     * Met à jour les valeurs du joystick droit
     */
    fun updateRightJoystick(x: Float, y: Float) {
        _rightJoystick.value = JoystickValue(x, y)
        sendVirtualStickCommand()
    }

    /**
     * Envoie la commande virtual stick
     */
    private fun sendVirtualStickCommand() {
        if (_joystickMode.value != JoystickMode.VIRTUAL_STICK) return

        viewModelScope.launch {
            val pitch = _leftJoystick.value.y  // Avant/arrière
            val roll = _leftJoystick.value.x   // Gauche/droite
            val yaw = _rightJoystick.value.x   // Rotation
            val throttle = (_rightJoystick.value.y + 1f) / 2f  // 0-1

            droneRepository.sendVirtualStickCommand(pitch, roll, yaw, throttle)
        }
    }

    // ==================== ACTIONS DE VOL ====================

    /**
     * Décolle
     */
    fun takeOff() {
        viewModelScope.launch {
            _isLoading.value = true
            droneRepository.takeOff()
                .onSuccess {
                    _uiEvent.emit(UiEvent.TakeOffSuccess)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur décollage"))
                }
            _isLoading.value = false
        }
    }

    /**
     * Atterrit
     */
    fun land() {
        viewModelScope.launch {
            _isLoading.value = true
            droneRepository.land()
                .onSuccess {
                    _uiEvent.emit(UiEvent.LandSuccess)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur atterrissage"))
                }
            _isLoading.value = false
        }
    }

    /**
     * Retour à la maison
     */
    fun returnToHome() {
        viewModelScope.launch {
            _isLoading.value = true
            droneRepository.returnToHome()
                .onSuccess {
                    _uiEvent.emit(UiEvent.ReturnToHomeStarted)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur RTH"))
                }
            _isLoading.value = false
        }
    }

    /**
     * Arrêt d'urgence
     */
    fun emergencyStop() {
        viewModelScope.launch {
            droneRepository.emergencyStop()
                .onSuccess {
                    _uiEvent.emit(UiEvent.EmergencyStop)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur stop"))
                }
        }
    }

    // ==================== ACTIONS CAMÉRA ====================

    /**
     * Prend une photo
     */
    fun takePhoto() {
        viewModelScope.launch {
            droneRepository.takePhoto()
                .onSuccess {
                    _uiEvent.emit(UiEvent.PhotoTaken)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur photo"))
                }
        }
    }

    /**
     * Démarre l'enregistrement vidéo
     */
    fun startRecording() {
        viewModelScope.launch {
            droneRepository.startVideoRecording()
                .onSuccess {
                    _uiEvent.emit(UiEvent.RecordingStarted)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur enregistrement"))
                }
        }
    }

    /**
     * Arrête l'enregistrement vidéo
     */
    fun stopRecording() {
        viewModelScope.launch {
            droneRepository.stopVideoRecording()
                .onSuccess {
                    _uiEvent.emit(UiEvent.RecordingStopped)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur stop"))
                }
        }
    }

    // ==================== ACTIONS MISSION ====================

    /**
     * Ajoute un waypoint à la mission
     */
    fun addWaypoint(latitude: Double, longitude: Double, altitude: Double) {
        val newWaypoint = Waypoint(
            id = _waypoints.value.size,
            latitude = latitude,
            longitude = longitude,
            altitude = altitude
        )
        _waypoints.value = _waypoints.value + newWaypoint
    }

    /**
     * Supprime un waypoint
     */
    fun removeWaypoint(index: Int) {
        if (index in _waypoints.value.indices) {
            _waypoints.value = _waypoints.value.toMutableList().apply {
                removeAt(index)
                // Réindexer
                forEachIndexed { i, wp -> wp.copy(id = i) }
            }
        }
    }

    /**
     * Efface tous les waypoints
     */
    fun clearWaypoints() {
        _waypoints.value = emptyList()
    }

    /**
     * Met à jour un waypoint
     */
    fun updateWaypoint(index: Int, waypoint: Waypoint) {
        if (index in _waypoints.value.indices) {
            _waypoints.value = _waypoints.value.toMutableList().apply {
                set(index, waypoint.copy(id = index))
            }
        }
    }

    /**
     * Télécharge la mission vers le drone
     */
    fun uploadMission() {
        viewModelScope.launch {
            _isLoading.value = true
            droneRepository.uploadMission(_waypoints.value)
                .onSuccess {
                    _uiEvent.emit(UiEvent.MissionUploaded)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur upload"))
                }
            _isLoading.value = false
        }
    }

    /**
     * Démarre la mission
     */
    fun startMission() {
        viewModelScope.launch {
            _isLoading.value = true
            droneRepository.startMission()
                .onSuccess {
                    _uiEvent.emit(UiEvent.MissionStarted)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur start"))
                }
            _isLoading.value = false
        }
    }

    /**
     * Met en pause la mission
     */
    fun pauseMission() {
        viewModelScope.launch {
            droneRepository.pauseMission()
                .onSuccess {
                    _uiEvent.emit(UiEvent.MissionPaused)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur pause"))
                }
        }
    }

    /**
     * Reprend la mission
     */
    fun resumeMission() {
        viewModelScope.launch {
            droneRepository.resumeMission()
                .onSuccess {
                    _uiEvent.emit(UiEvent.MissionResumed)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur resume"))
                }
        }
    }

    /**
     * Arrête la mission
     */
    fun stopMission() {
        viewModelScope.launch {
            droneRepository.stopMission()
                .onSuccess {
                    _uiEvent.emit(UiEvent.MissionStopped)
                }
                .onFailure { error ->
                    _uiEvent.emit(UiEvent.Error(error.message ?: "Erreur stop"))
                }
        }
    }

    // ==================== ACTIONS VIDÉO ====================

    /**
     * Configure la surface vidéo
     */
    fun setVideoSurface(surface: Surface?) {
        _videoSurface.value = surface
    }

    /**
     * Démarre le flux vidéo
     */
    fun startVideoFeed() {
        viewModelScope.launch {
            droneRepository.startVideoFeed()
        }
    }

    /**
     * Arrête le flux vidéo
     */
    fun stopVideoFeed() {
        viewModelScope.launch {
            droneRepository.stopVideoFeed()
        }
    }

    // ==================== ÉTATS ====================

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            droneRepository.disconnect()
        }
    }
}

/**
 * Mode de contrôle du joystick
 */
enum class JoystickMode {
    CENTER,          // Mode centre (pas de contrôle)
    VIRTUAL_STICK   // Contrôle virtuel actif
}

/**
 * Valeurs du joystick
 */
data class JoystickValue(
    val x: Float,   // Gauche/droite (-1.0 à 1.0)
    val y: Float    // Avant/arrière (-1.0 à 1.0)
)

/**
 * Événements UI
 */
sealed class UiEvent {
    data object ConnectionSuccess : UiEvent()
    data object Disconnected : UiEvent()
    data class ConnectionError(val message: String) : UiEvent()
    data class ProtocolChanged(val protocol: String) : UiEvent()
    data object TakeOffSuccess : UiEvent()
    data object LandSuccess : UiEvent()
    data object ReturnToHomeStarted : UiEvent()
    data object EmergencyStop : UiEvent()
    data object PhotoTaken : UiEvent()
    data object RecordingStarted : UiEvent()
    data object RecordingStopped : UiEvent()
    data object MissionUploaded : UiEvent()
    data object MissionStarted : UiEvent()
    data object MissionPaused : UiEvent()
    data object MissionResumed : UiEvent()
    data object MissionStopped : UiEvent()
    data class Error(val message: String) : UiEvent()
}