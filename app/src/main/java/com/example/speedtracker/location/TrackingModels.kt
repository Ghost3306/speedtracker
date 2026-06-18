package com.example.speedtracker.location

import android.location.Location

enum class TrackingStatus {
    IDLE,
    TRACKING,
    PAUSED,
    STOPPING,
    ERROR
}

data class TrackingPoint(
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Double,
    val accuracyMeters: Float,
    val timestamp: Long
)

data class TrackingState(
    val status: TrackingStatus = TrackingStatus.IDLE,
    val currentSpeedKmh: Double = 0.0,
    val averageSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val distanceKm: Double = 0.0,
    val accuracyMeters: Float = Float.NaN,
    val durationSeconds: Long = 0,
    val startTime: Long? = null,
    val lastPoint: TrackingPoint? = null,
    val route: List<TrackingPoint> = emptyList(),
    val errorMessage: String? = null
)

fun Location.toTrackingPoint(): TrackingPoint = TrackingPoint(
    latitude = latitude,
    longitude = longitude,
    speedKmh = (speed.coerceAtLeast(0f) * 3.6).toDouble(),
    accuracyMeters = accuracy,
    timestamp = time.takeIf { it > 0 } ?: System.currentTimeMillis()
)
