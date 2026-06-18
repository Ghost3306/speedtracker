package com.example.speedtracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.speedtracker.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class StatisticsUiState(
    val totalTrips: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val longestTripKm: Double = 0.0,
    val highestSpeedKmh: Double = 0.0,
    val averageSpeedKmh: Double = 0.0,
    val totalTrackingSeconds: Long = 0,
    val errorMessage: String? = null
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    repository: TripRepository
) : ViewModel() {
    val uiState: StateFlow<StatisticsUiState> = repository.observeTrips()
        .map { trips ->
            val totalSeconds = trips.sumOf { it.durationSeconds }
            val totalDistance = trips.sumOf { it.distanceKm }
            StatisticsUiState(
                totalTrips = trips.size,
                totalDistanceKm = totalDistance,
                longestTripKm = trips.maxOfOrNull { it.distanceKm } ?: 0.0,
                highestSpeedKmh = trips.maxOfOrNull { it.maxSpeed } ?: 0.0,
                averageSpeedKmh = if (totalSeconds > 0) totalDistance / (totalSeconds / 3600.0) else 0.0,
                totalTrackingSeconds = totalSeconds
            )
        }
        .catch { emit(StatisticsUiState(errorMessage = it.message ?: "Unable to load statistics")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsUiState())
}
