package com.example.speedtracker.location

import android.annotation.SuppressLint
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationTracker @Inject constructor(
    private val fusedLocationProviderClient: FusedLocationProviderClient
) {
    private val mutableState = MutableStateFlow(TrackingState())
    val state: StateFlow<TrackingState> = mutableState.asStateFlow()

    private var locationCallback: LocationCallback? = null
    private var startedAtMillis: Long = 0L
    private var pausedAtMillis: Long = 0L
    private var accumulatedPausedMillis: Long = 0L
    private var previousLocation: Location? = null

    @SuppressLint("MissingPermission")
    fun start() {
        if (mutableState.value.status == TrackingStatus.TRACKING) return
        val now = System.currentTimeMillis()
        startedAtMillis = now
        pausedAtMillis = 0L
        accumulatedPausedMillis = 0L
        previousLocation = null
        mutableState.value = TrackingState(status = TrackingStatus.TRACKING, startTime = now)
        requestLocationUpdates()
    }

    @SuppressLint("MissingPermission")
    fun resume() {
        if (mutableState.value.status != TrackingStatus.PAUSED) return
        if (pausedAtMillis > 0L) accumulatedPausedMillis += System.currentTimeMillis() - pausedAtMillis
        pausedAtMillis = 0L
        mutableState.value = mutableState.value.copy(status = TrackingStatus.TRACKING, errorMessage = null)
        requestLocationUpdates()
    }

    fun pause() {
        if (mutableState.value.status != TrackingStatus.TRACKING) return
        pausedAtMillis = System.currentTimeMillis()
        stopLocationUpdates()
        mutableState.value = mutableState.value.copy(status = TrackingStatus.PAUSED, currentSpeedKmh = 0.0)
    }

    fun reset() {
        stopLocationUpdates()
        mutableState.value = TrackingState()
        startedAtMillis = 0L
        pausedAtMillis = 0L
        accumulatedPausedMillis = 0L
        previousLocation = null
    }

    fun setError(message: String) {
        stopLocationUpdates()
        mutableState.value = mutableState.value.copy(status = TrackingStatus.ERROR, errorMessage = message)
    }

    @SuppressLint("MissingPermission")
    private fun requestLocationUpdates() {
        if (locationCallback != null) return
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1_000L)
            .setMinUpdateIntervalMillis(1_000L)
            .setWaitForAccurateLocation(false)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(::onLocation)
            }
        }
        fusedLocationProviderClient.requestLocationUpdates(request, locationCallback!!, null)
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { fusedLocationProviderClient.removeLocationUpdates(it) }
        locationCallback = null
    }

    private fun onLocation(location: Location) {
        val current = mutableState.value
        if (current.status != TrackingStatus.TRACKING) return

        val addedKm = previousLocation?.distanceTo(location)?.div(1000.0) ?: 0.0
        previousLocation = location
        val route = current.route + location.toTrackingPoint()
        val distanceKm = current.distanceKm + addedKm.coerceAtLeast(0.0)
        val durationSeconds = ((System.currentTimeMillis() - startedAtMillis - accumulatedPausedMillis) / 1000L).coerceAtLeast(0L)
        val avgSpeed = if (durationSeconds > 0) distanceKm / (durationSeconds / 3600.0) else 0.0
        val speedKmh = location.toTrackingPoint().speedKmh

        // Keep derived stats in one state update so Compose observes a coherent dashboard snapshot.
        mutableState.value = current.copy(
            currentSpeedKmh = speedKmh,
            averageSpeedKmh = avgSpeed,
            maxSpeedKmh = maxOf(current.maxSpeedKmh, speedKmh),
            distanceKm = distanceKm,
            accuracyMeters = location.accuracy,
            durationSeconds = durationSeconds,
            lastPoint = route.lastOrNull(),
            route = route,
            errorMessage = null
        )
    }
}
