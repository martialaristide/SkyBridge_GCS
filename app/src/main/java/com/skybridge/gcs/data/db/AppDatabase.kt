package com.skybridge.gcs.data.db

import androidx.room.*

@Entity(tableName = "drones")
data class DroneEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val brand: String,
    val model: String,
    val protocol: String,
    val connectionMethod: String,
    val ipAddress: String? = null,
    val port: Int? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flight_logs")
data class FlightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val droneName: String,
    val protocol: String,
    val startTime: Long,
    val endTime: Long? = null,
    val maxAltitude: Float = 0f,
    val maxSpeed: Float = 0f,
    val totalDistance: Float = 0f,
    val batteryUsed: Int = 0,
    val waypointsCompleted: Int = 0,
    val notes: String? = null
)

@Dao
interface DroneDao {
    @Query("SELECT * FROM drones ORDER BY createdAt DESC")
    suspend fun getAll(): List<DroneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(drone: DroneEntity): Long

    @Delete
    suspend fun delete(drone: DroneEntity)

    @Query("DELETE FROM drones WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface FlightLogDao {
    @Query("SELECT * FROM flight_logs ORDER BY startTime DESC")
    suspend fun getAll(): List<FlightLogEntity>

    @Query("SELECT * FROM flight_logs ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 50): List<FlightLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FlightLogEntity): Long

    @Query("UPDATE flight_logs SET endTime = :endTime, maxAltitude = :maxAlt, maxSpeed = :maxSpeed, totalDistance = :dist, batteryUsed = :battery, waypointsCompleted = :wps WHERE id = :id")
    suspend fun update(id: Int, endTime: Long, maxAlt: Float, maxSpeed: Float, dist: Float, battery: Int, wps: Int)

    @Query("DELETE FROM flight_logs")
    suspend fun clearAll()
}

@Database(
    entities = [DroneEntity::class, FlightLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun droneDao(): DroneDao
    abstract fun flightLogDao(): FlightLogDao
}