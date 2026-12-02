package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_fishing_spots")
data class SavedFishingSpot(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val depthMeters: Double,
    val distanceToShoreMeters: Double,
    val weatherDesc: String,
    val tempC: Double,
    val windSpeedKmh: Double,
    val waveHeightM: Double,
    val fishSpecies: String = "",
    val fishWeightKg: Double = 0.0,
    val catchCount: Int = 0,
    val notes: String = "",
    val photoUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "fishing_trips")
data class FishingTrip(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val durationSeconds: Long,
    val distanceMeters: Double,
    val maxSpeedKmh: Double,
    val avgSpeedKmh: Double,
    val avgDepthMeters: Double,
    val catchCount: Int = 0,
    val routePointsCount: Int = 0,
    val title: String = "Рыбалка"
)
