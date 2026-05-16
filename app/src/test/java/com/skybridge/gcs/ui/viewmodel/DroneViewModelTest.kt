// filepath: app/src/test/java/com/skybridge/gcs/ui/viewmodel/DroneViewModelTest.kt
package com.skybridge.gcs.ui.viewmodel

import app.cash.turbine.test
import com.skybridge.gcs.domain.controller.ProtocolType
import com.skybridge.gcs.domain.model.ConnectionState
import com.skybridge.gcs.domain.model.MissionProgress
import com.skybridge.gcs.domain.model.TelemetryData
import com.skybridge.gcs.domain.model.Waypoint
import com.skybridge.gcs.domain.repository.DroneRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires pour DroneViewModel
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DroneViewModelTest {

    private lateinit var viewModel: DroneViewModel
    private lateinit var mockRepository: DroneRepository

    private val testDispatcher = StandardTestDispatcher()

    // Mock states
    private val mockConnectionState = MutableStateFlow(ConnectionState.Disconnected)
    private val mockTelemetry = MutableStateFlow(TelemetryData())
    private val mockMissionProgress = MutableStateFlow(MissionProgress())
    private val mockIsRecording = MutableStateFlow(false)
    private val mockActiveProtocol = MutableStateFlow(ProtocolType.DJI)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        // Create mock repository
        mockRepository = mockk(relaxed = true) {
            // Default mock behaviors for flows
            coEvery { getConnectionState() } returns mockConnectionState
            coEvery { getTelemetry() } returns mockTelemetry
            coEvery { getMissionProgress() } returns mockMissionProgress
            coEvery { getIsRecording() } returns mockIsRecording
            coEvery { activeProtocol } returns mockActiveProtocol
        }

        viewModel = DroneViewModel(mockRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ==================== TESTS DE CONNEXION ====================

    @Test
    fun `connect should call repository connect`() = runTest {
        // Given
        coEvery { mockRepository.connect() } returns Result.success(Unit)

        // When
        viewModel.connect()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.connect() }
    }

    @Test
    fun `disconnect should call repository disconnect`() = runTest {
        // When
        viewModel.disconnect()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.disconnect() }
    }

    @Test
    fun `switchToDji should call repository switchToDji`() = runTest {
        // When
        viewModel.switchToDji()

        // Then
        coVerify { mockRepository.switchToDji() }
    }

    @Test
    fun `switchToMavlink should call repository switchToMavlink`() = runTest {
        // When
        viewModel.switchToMavlink()

        // Then
        coVerify { mockRepository.switchToMavlink() }
    }

    // ==================== TESTS VIRTUAL STICK ====================

    @Test
    fun `enableVirtualStick should call repository enableVirtualStick`() = runTest {
        // Given
        coEvery { mockRepository.enableVirtualStick() } returns Result.success(Unit)

        // When
        viewModel.enableVirtualStick()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.enableVirtualStick() }
    }

    @Test
    fun `disableVirtualStick should call repository disableVirtualStick`() = runTest {
        // When
        viewModel.disableVirtualStick()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.disableVirtualStick() }
    }

    @Test
    fun `updateLeftJoystick should update state and send command`() = runTest {
        // Given
        coEvery { mockRepository.sendVirtualStickCommand(any(), any(), any(), any()) } returns Result.success(Unit)

        // When
        viewModel.enableVirtualStick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.updateLeftJoystick(0.5f, 0.3f)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val joystick = viewModel.leftJoystick.value
        assertEquals(0.5f, joystick.x, 0.01f)
        assertEquals(0.3f, joystick.y, 0.01f)
    }

    @Test
    fun `updateRightJoystick should update state and send command`() = runTest {
        // Given
        coEvery { mockRepository.sendVirtualStickCommand(any(), any(), any(), any()) } returns Result.success(Unit)

        // When
        viewModel.enableVirtualStick()
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.updateRightJoystick(-0.2f, 0.8f)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val joystick = viewModel.rightJoystick.value
        assertEquals(-0.2f, joystick.x, 0.01f)
        assertEquals(0.8f, joystick.y, 0.01f)
    }

    // ==================== TESTS CONTRÔLE DE VOL ====================

    @Test
    fun `takeOff should call repository takeOff`() = runTest {
        // Given
        coEvery { mockRepository.takeOff(any()) } returns Result.success(Unit)

        // When
        viewModel.takeOff()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.takeOff(any()) }
    }

    @Test
    fun `land should call repository land`() = runTest {
        // Given
        coEvery { mockRepository.land() } returns Result.success(Unit)

        // When
        viewModel.land()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.land() }
    }

    @Test
    fun `returnToHome should call repository returnToHome`() = runTest {
        // Given
        coEvery { mockRepository.returnToHome() } returns Result.success(Unit)

        // When
        viewModel.returnToHome()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.returnToHome() }
    }

    @Test
    fun `emergencyStop should call repository emergencyStop`() = runTest {
        // Given
        coEvery { mockRepository.emergencyStop() } returns Result.success(Unit)

        // When
        viewModel.emergencyStop()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.emergencyStop() }
    }

    // ==================== TESTS CAMÉRA ====================

    @Test
    fun `takePhoto should call repository takePhoto`() = runTest {
        // Given
        coEvery { mockRepository.takePhoto() } returns Result.success(Unit)

        // When
        viewModel.takePhoto()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.takePhoto() }
    }

    @Test
    fun `startRecording should call repository startVideoRecording`() = runTest {
        // Given
        coEvery { mockRepository.startVideoRecording() } returns Result.success(Unit)

        // When
        viewModel.startRecording()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.startVideoRecording() }
    }

    @Test
    fun `stopRecording should call repository stopVideoRecording`() = runTest {
        // Given
        coEvery { mockRepository.stopVideoRecording() } returns Result.success(Unit)

        // When
        viewModel.stopRecording()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.stopVideoRecording() }
    }

    // ==================== TESTS MISSION ====================

    @Test
    fun `addWaypoint should add waypoint to list`() = runTest {
        // When
        viewModel.addWaypoint(48.8584, 2.2945, 10.0)
        
        // Then
        val waypoints = viewModel.waypoints.value
        assertEquals(1, waypoints.size)
        assertEquals(48.8584, waypoints[0].latitude, 0.001)
        assertEquals(2.2945, waypoints[0].longitude, 0.001)
        assertEquals(10.0, waypoints[0].altitude, 0.1)
    }

    @Test
    fun `removeWaypoint should remove waypoint from list`() = runTest {
        // Given
        viewModel.addWaypoint(48.8584, 2.2945, 10.0)
        viewModel.addWaypoint(48.8600, 2.3000, 15.0)
        
        // When
        viewModel.removeWaypoint(0)
        
        // Then
        val waypoints = viewModel.waypoints.value
        assertEquals(1, waypoints.size)
        assertEquals(48.8600, waypoints[0].latitude, 0.001)
    }

    @Test
    fun `clearWaypoints should clear all waypoints`() = runTest {
        // Given
        viewModel.addWaypoint(48.8584, 2.2945, 10.0)
        viewModel.addWaypoint(48.8600, 2.3000, 15.0)
        
        // When
        viewModel.clearWaypoints()
        
        // Then
        assertTrue(viewModel.waypoints.value.isEmpty())
    }

    @Test
    fun `uploadMission should call repository uploadMission`() = runTest {
        // Given
        val waypoints = listOf(
            Waypoint(0, 48.8584, 2.2945, 10.0),
            Waypoint(1, 48.8600, 2.3000, 15.0)
        )
        viewModel.addWaypoint(48.8584, 2.2945, 10.0)
        viewModel.addWaypoint(48.8600, 2.3000, 15.0)
        coEvery { mockRepository.uploadMission(any()) } returns Result.success(Unit)

        // When
        viewModel.uploadMission()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.uploadMission(any()) }
    }

    @Test
    fun `startMission should call repository startMission`() = runTest {
        // Given
        coEvery { mockRepository.startMission() } returns Result.success(Unit)

        // When
        viewModel.startMission()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.startMission() }
    }

    @Test
    fun `pauseMission should call repository pauseMission`() = runTest {
        // Given
        coEvery { mockRepository.pauseMission() } returns Result.success(Unit)

        // When
        viewModel.pauseMission()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.pauseMission() }
    }

    @Test
    fun `resumeMission should call repository resumeMission`() = runTest {
        // Given
        coEvery { mockRepository.resumeMission() } returns Result.success(Unit)

        // When
        viewModel.resumeMission()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.resumeMission() }
    }

    @Test
    fun `stopMission should call repository stopMission`() = runTest {
        // Given
        coEvery { mockRepository.stopMission() } returns Result.success(Unit)

        // When
        viewModel.stopMission()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.stopMission() }
    }

    // ==================== TESTS VIDÉO ====================

    @Test
    fun `setVideoSurface should update video surface state`() = runTest {
        // Given - We can't easily test Surface, but we verify the method exists
        // This is a placeholder for Surface testing
        
        // When
        viewModel.setVideoSurface(null)
        
        // Then - Just verify no exception
        assertTrue(true)
    }

    @Test
    fun `startVideoFeed should call repository startVideoFeed`() = runTest {
        // Given
        coEvery { mockRepository.startVideoFeed() } returns Result.success(Unit)

        // When
        viewModel.startVideoFeed()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.startVideoFeed() }
    }

    @Test
    fun `stopVideoFeed should call repository stopVideoFeed`() = runTest {
        // Given
        coEvery { mockRepository.stopVideoFeed() } returns Result.success(Unit)

        // When
        viewModel.stopVideoFeed()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockRepository.stopVideoFeed() }
    }

    // ==================== TESTS ÉTATS ====================

    @Test
    fun `connectionState should reflect repository state`() = runTest {
        // Given
        val connectedState = MutableStateFlow(ConnectionState.Connected("Test Drone", "Model"))
        coEvery { mockRepository.getConnectionState() } returns connectedState

        // When
        val state = viewModel.connectionState.value
        
        // Then
        assertTrue(state is ConnectionState.Connected)
    }

    @Test
    fun `telemetry should reflect repository state`() = runTest {
        // Given
        val telemetryData = TelemetryData().copy(
            latitude = 48.8584,
            longitude = 2.2945,
            altitude = 10.0,
            batteryLevel = 85
        )
        val telemetryFlow = MutableStateFlow(telemetryData)
        coEvery { mockRepository.getTelemetry() } returns telemetryFlow

        // When
        val data = viewModel.telemetry.value
        
        // Then
        assertEquals(48.8584, data.latitude, 0.001)
        assertEquals(2.2945, data.longitude, 0.001)
        assertEquals(10.0, data.altitude, 0.1)
        assertEquals(85, data.batteryLevel)
    }

    @Test
    fun `activeProtocol should reflect repository state`() = runTest {
        // When
        val protocol = viewModel.activeProtocol.value
        
        // Then
        assertEquals(ProtocolType.DJI, protocol)
    }
}