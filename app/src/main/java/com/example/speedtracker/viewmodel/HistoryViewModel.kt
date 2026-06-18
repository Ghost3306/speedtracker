package com.example.speedtracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.speedtracker.data.entity.Trip
import com.example.speedtracker.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    val trips: List<Trip> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: TripRepository
) : ViewModel() {
    val uiState: StateFlow<HistoryUiState> = repository.observeTrips()
        .map { HistoryUiState(trips = it) }
        .catch { emit(HistoryUiState(errorMessage = it.message ?: "Unable to load trips")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())
}
