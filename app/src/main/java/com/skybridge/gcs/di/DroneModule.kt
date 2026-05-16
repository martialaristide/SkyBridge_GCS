package com.skybridge.gcs.di

import android.content.Context
import com.skybridge.gcs.domain.controller.DroneController
import com.skybridge.gcs.domain.controller.DjiDroneController
import com.skybridge.gcs.domain.controller.MavlinkDroneController
import com.skybridge.gcs.domain.repository.DroneRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DroneModule {

    @Provides
    @Singleton
    @Named("dji")
    fun provideDjiDroneController(
        @ApplicationContext context: Context
    ): DroneController = DjiDroneController(context)

    @Provides
    @Singleton
    @Named("mavlink")
    fun provideMavlinkDroneController(
        @ApplicationContext context: Context
    ): DroneController = MavlinkDroneController(context)

    @Provides
    @Singleton
    fun provideDroneRepository(
        @Named("dji") djiController: DroneController,
        @Named("mavlink") mavlinkController: DroneController
    ): DroneRepository = DroneRepository(djiController, mavlinkController)
}