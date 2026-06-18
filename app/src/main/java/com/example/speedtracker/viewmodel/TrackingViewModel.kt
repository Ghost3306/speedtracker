package com.example.speedtracker.viewmodel

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import com.example.speedtracker.location.LocationTracker
import com.example.speedtracker.service.LocationTrackingService
import com.example.speedtracker.service.TrackingActions
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class TrackingViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    locationTracker: LocationTracker
) : ViewModel() {
    val trackingState = locationTracker.state

    fun startTrip() = sendAction(TrackingActions.ACTION_START)
    fun pauseTrip() = sendAction(TrackingActions.ACTION_PAUSE)
    fun resumeTrip() = sendAction(TrackingActions.ACTION_RESUME)
    fun stopTrip() = sendAction(TrackingActions.ACTION_STOP)

    private fun sendAction(action: String) {
        val intent = Intent(context, LocationTrackingService::class.java).setAction(action)
        if (action == TrackingActions.ACTION_START && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(context, intent)
        } else {
            context.startService(intent)
        }
    }
}
