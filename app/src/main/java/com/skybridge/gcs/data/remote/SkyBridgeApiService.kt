package com.skybridge.gcs.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface SkyBridgeApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): AuthResponse

    @POST("api/auth/logout")
    suspend fun logout(@Body body: Map<String, String>)
}