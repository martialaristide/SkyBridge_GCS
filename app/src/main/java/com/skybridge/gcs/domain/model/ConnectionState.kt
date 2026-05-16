// filepath: app/src/main/java/com/skybridge/gcs/domain/model/ConnectionState.kt
package com.skybridge.gcs.domain.model

/**
 * États de connexion possibles pour un drone
 */
sealed class ConnectionState {
    /**
     * Drone déconnecté
     */
    data object Disconnected : ConnectionState()

    /**
     * Connexion en cours
     */
    data class Connecting(val message: String = "Connexion en cours...") : ConnectionState()

    /**
     * Connecté et prêt
     */
    data class Connected(val droneName: String, val model: String) : ConnectionState()

    /**
     * Erreur de connexion
     */
    data class Error(val code: Int, val message: String) : ConnectionState()

    /**
     * Connexion perdue, tentative de reconnexion
     */
    data class Reconnecting(val attempt: Int, val maxAttempts: Int) : ConnectionState()
}