package com.example.speedtracker.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.speedtracker.MainActivity
import com.example.speedtracker.R
import com.example.speedtracker.data.entity.LocationPoint
import com.example.speedtracker.data.entity.Trip
import com.example.speedtracker.data.repository.TripRepository
import com.example.speedtracker.location.LocationTracker
import com.example.speedtracker.location.TrackingState
import com.example.speedtracker.location.TrackingStatus
import com.example.speedtracker.util.formatDistance
import com.example.speedtracker.util.formatSpeed
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LocationTrackingService : Service() {
    @Inject lateinit var locationTracker: LocationTracker
    @Inject lateinit var tripRepository: TripRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var notificationJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            TrackingActions.ACTION_START -> startTracking()
            TrackingActions.ACTION_PAUSE -> locationTracker.pause()
            TrackingActions.ACTION_RESUME -> locationTracker.resume()
            TrackingActions.ACTION_STOP -> stopTracking()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        notificationJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startTracking() {
        if (!hasLocationPermission()) {
            locationTracker.setError("Location permission denied")
            stopSelf()
            return
        }
        startForeground(NOTIFICATION_ID, buildNotification(locationTracker.state.value))
        observeNotificationUpdates()
        locationTracker.start()
    }

    private fun stopTracking() {
        val finalState = locationTracker.state.value.copy(status = TrackingStatus.STOPPING)
        serviceScope.launch(Dispatchers.IO) {
            saveCompletedTrip(finalState)
            locationTracker.reset()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private suspend fun saveCompletedTrip(state: TrackingState) {
        val startTime = state.startTime ?: return
        if (state.route.size < 2 || state.distanceKm <= 0.0) return
        val endTime = System.currentTimeMillis()
        val trip = Trip(
            startTime = startTime,
            endTime = endTime,
            durationSeconds = state.durationSeconds,
            distanceKm = state.distanceKm,
            avgSpeed = state.averageSpeedKmh,
            maxSpeed = state.maxSpeedKmh
        )
        val points = state.route.map {
            LocationPoint(
                tripId = 0,
                latitude = it.latitude,
                longitude = it.longitude,
                speed = it.speedKmh,
                timestamp = it.timestamp
            )
        }
        tripRepository.saveTrip(trip, points)
    }

    private fun observeNotificationUpdates() {
        if (notificationJob != null) return
        val manager = getSystemService(NotificationManager::class.java)
        notificationJob = serviceScope.launch {
            locationTracker.state.collectLatest { state ->
                manager.notify(NOTIFICATION_ID, buildNotification(state))
            }
        }
    }

    private fun buildNotification(state: TrackingState) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SpeedTracker is recording")
            .setContentText("${state.currentSpeedKmh.formatSpeed()} - ${state.distanceKm.formatDistance()}")
            .setOngoing(state.status == TrackingStatus.TRACKING || state.status == TrackingStatus.PAUSED)
            .setOnlyAlertOnce(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            .build()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Location tracking",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    companion object {
        private const val CHANNEL_ID = "tracking"
        private const val NOTIFICATION_ID = 42
    }
}
