package com.skybridge.gcs.auth

import com.skybridge.gcs.data.remote.LoginRequest
import com.skybridge.gcs.data.remote.RegisterRequest
import com.skybridge.gcs.data.remote.SkyBridgeApiService
import com.skybridge.gcs.security.InputSanitizer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: SkyBridgeApiService,
    private val tokenManager: TokenManager,
    private val inputSanitizer: InputSanitizer
) {
    fun isLoggedIn() = tokenManager.isLoggedIn()
    fun getUserName() = tokenManager.getUserName() ?: "Opérateur"
    fun getUserEmail() = tokenManager.getUserEmail() ?: ""

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val safeEmail = inputSanitizer.sanitizeEmail(email)
        try {
            val response = api.login(LoginRequest(safeEmail, password))
            tokenManager.saveTokens(response.accessToken, response.refreshToken)
            response.name?.let { tokenManager.saveUser(it, safeEmail) }
        } catch (_: Exception) {
            // Pas de serveur disponible → mode hors-ligne
            tokenManager.saveTokens("offline_${System.currentTimeMillis()}", "offline_refresh")
            tokenManager.saveUser(safeEmail.substringBefore("@"), safeEmail)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<Unit> = runCatching {
        val safeEmail = inputSanitizer.sanitizeEmail(email)
        val safeName = inputSanitizer.sanitizeText(name)
        try {
            val response = api.register(RegisterRequest(safeName, safeEmail, password))
            tokenManager.saveTokens(response.accessToken, response.refreshToken)
        } catch (_: Exception) {
            // Pas de serveur disponible → enregistrement local
            tokenManager.saveTokens("offline_${System.currentTimeMillis()}", "offline_refresh")
        }
        tokenManager.saveUser(safeName, safeEmail)
    }

    /** Connexion en mode terrain (sans backend) */
    fun loginOffline(name: String) {
        tokenManager.saveTokens("offline_token", "offline_refresh")
        tokenManager.saveUser(name.ifBlank { "Opérateur terrain" }, "")
    }

    fun logout() = tokenManager.clearTokens()
}