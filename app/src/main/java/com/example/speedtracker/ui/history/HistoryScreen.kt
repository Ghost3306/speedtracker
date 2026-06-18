package com.example.speedtracker.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.speedtracker.data.entity.Trip
import com.example.speedtracker.util.formatDateTime
import com.example.speedtracker.util.formatDistance
import com.example.speedtracker.util.formatDuration
import com.example.speedtracker.util.formatSpeed
import com.example.speedtracker.viewmodel.HistoryViewModel

@Composable
fun HistoryScreen(
    onTripSelected: (Long) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Trip history", style = MaterialTheme.typography.headlineMedium)
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.trips.isEmpty()) {
            Text("No saved trips yet.", style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.trips, key = { it.id }) { trip ->
                    TripRow(trip = trip, onClick = { onTripSelected(trip.id) })
                }
            }
        }
    }
}

@Composable
private fun TripRow(trip: Trip, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(trip.startTime.formatDateTime(), fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(trip.distanceKm.formatDistance())
                Text(trip.durationSeconds.formatDuration())
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Avg ${trip.avgSpeed.formatSpeed()}")
                Text("Max ${trip.maxSpeed.formatSpeed()}")
            }
        }
    }
}
