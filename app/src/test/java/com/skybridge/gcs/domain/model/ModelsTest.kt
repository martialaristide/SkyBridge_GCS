// filepath: app/src/test/java/com/skybridge/gcs/domain/model/ModelsTest.kt
package com.skybridge.gcs.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires pour les modèles de domaine
 */
class ModelsTest {

    // ==================== ConnectionState Tests ====================

    @Test
    fun `ConnectionState Disconnected should have correct properties`() {
        val state = ConnectionState.Disconnected
        
        assertTrue(state is ConnectionState.Disconnected)
    }

    @Test
    fun `ConnectionState Connecting should store message`() {
        val state = ConnectionState.Connecting("Test message")
        
        assertTrue(state is ConnectionState.Connecting)
        assertEquals("Test message", (state as ConnectionState.Connecting).message)
    }

    @Test
    fun `ConnectionState Connected should store drone info`() {
        val state = ConnectionState.Connected("Test Drone", "Mini 4 Pro")
        
        assertTrue(state is ConnectionState.Connected)
        val connected = state as ConnectionState.Connected
        assertEquals("Test Drone", connected.droneName)
        assertEquals("Mini 4 Pro", connected.model)
    }

    @Test
    fun `ConnectionState Error should store error info`() {
        val state = ConnectionState.Error(123, "Test error")
        
        assertTrue(state is ConnectionState.Error)
        val error = state as ConnectionState.Error
        assertEquals(123, error.code)
        assertEquals("Test error", error.message)
    }

    // ==================== TelemetryData Tests ====================

    @Test
    fun `TelemetryData should have default values`() {
        val telemetry = TelemetryData()
        
        assertEquals(0.0, telemetry.latitude, 0.001)
        assertEquals(0.0, telemetry.longitude, 0.001)
        assertEquals(0.0, telemetry.altitude, 0.001)
        assertEquals(0, telemetry.batteryLevel)
        assertEquals(0.0, telemetry.speedX, 0.001)
        assertEquals(0.0, telemetry.speedY, 0.001)
        assertEquals(0.0, telemetry.speedZ, 0.001)
    }

    @Test
    fun `TelemetryData copy should work correctly`() {
        val original = TelemetryData()
        val copy = original.copy(
            latitude = 48.8584,
            longitude = 2.2945,
            altitude = 10.0,
            batteryLevel = 85
        )
        
        assertEquals(48.8584, copy.latitude, 0.001)
        assertEquals(2.2945, copy.longitude, 0.001)
        assertEquals(10.0, copy.altitude, 0.1)
        assertEquals(85, copy.batteryLevel)
    }

    // ==================== Waypoint Tests ====================

    @Test
    fun `Waypoint should store all properties`() {
        val waypoint = Waypoint(
            id = 1,
            latitude = 48.8584,
            longitude = 2.2945,
            altitude = 10.0,
            speed = 5.0f,
            gimbalPitch = 0f,
            gimbalYaw = 0f,
            gimbalRoll = -90f,
            hoverTime = 0,
            heading = 0f,
            turnMode = WaypointTurnMode.CLOCKWISE,
            actionRepeat = 1,
            actionTimeout = 30,
            actions = emptyList()
        )
        
        assertEquals(1, waypoint.id)
        assertEquals(48.8584, waypoint.latitude, 0.001)
        assertEquals(2.2945, waypoint.longitude, 0.001)
        assertEquals(10.0, waypoint.altitude, 0.1)
        assertEquals(5.0f, waypoint.speed, 0.1f)
    }

    @Test
    fun `Waypoint default values should be correct`() {
        val waypoint = Waypoint(
            id = 0,
            latitude = 0.0,
            longitude = 0.0,
            altitude = 0.0
        )
        
        assertEquals(0f, waypoint.speed, 0.1f)
        assertEquals(0f, waypoint.gimbalPitch, 0.1f)
        assertEquals(0f, waypoint.gimbalYaw, 0.1f)
        assertEquals(-90f, waypoint.gimbalRoll, 0.1f)
        assertEquals(0, waypoint.hoverTime)
        assertEquals(0f, waypoint.heading, 0.1f)
        assertEquals(WaypointTurnMode.CLOCKWISE, waypoint.turnMode)
        assertEquals(1, waypoint.actionRepeat)
        assertEquals(30, waypoint.actionTimeout)
    }

    // ==================== MissionProgress Tests ====================

    @Test
    fun `MissionProgress should have default values`() {
        val progress = MissionProgress()
        
        assertEquals(0, progress.currentWaypointIndex)
        assertEquals(0, progress.totalWaypoints)
        assertEquals(0f, progress.progressPercent, 0.1f)
        assertEquals(MissionState.IDLE, progress.state)
    }

    @Test
    fun `MissionProgress copy should work correctly`() {
        val original = MissionProgress()
        val copy = original.copy(
            currentWaypointIndex = 3,
            totalWaypoints = 10,
            progressPercent = 30f,
            state = MissionState.EXECUTING
        )
        
        assertEquals(3, copy.currentWaypointIndex)
        assertEquals(10, copy.totalWaypoints)
        assertEquals(30f, copy.progressPercent, 0.1f)
        assertEquals(MissionState.EXECUTING, copy.state)
    }

    // ==================== FlightMode Tests ====================

    @Test
    fun `FlightMode enum should have all values`() {
        assertTrue(FlightMode.values().size >= 10)
        assertTrue(FlightMode.MANUAL.name.isNotEmpty())
        assertTrue(FlightMode.GPS.name.isNotEmpty())
        assertTrue(FlightMode.SPORT.name.isNotEmpty())
    }

    // ==================== GoHomeStatus Tests ====================

    @Test
    fun `GoHomeStatus enum should have all values`() {
        assertTrue(GoHomeStatus.values().size >= 4)
        assertTrue(GoHomeStatus.IDLE.name.isNotEmpty())
        assertTrue(GoHomeStatus.PREPARING.name.isNotEmpty())
        assertTrue(GoHomeStatus.EXECUTING.name.isNotEmpty())
        assertTrue(GoHomeStatus.FINISHED.name.isNotEmpty())
    }

    // ==================== MissionState Tests ====================

    @Test
    fun `MissionState enum should have all values`() {
        assertTrue(MissionState.values().size >= 5)
        assertTrue(MissionState.IDLE.name.isNotEmpty())
        assertTrue(MissionState.UPLOADING.name.isNotEmpty())
        assertTrue(MissionState.EXECUTING.name.isNotEmpty())
        assertTrue(MissionState.PAUSED.name.isNotEmpty())
        assertTrue(MissionState.COMPLETED.name.isNotEmpty())
    }
}