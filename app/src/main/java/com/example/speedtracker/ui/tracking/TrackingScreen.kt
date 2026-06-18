package com.example.speedtracker.ui.tracking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.speedtracker.location.TrackingStatus
import com.example.speedtracker.ui.components.RouteMap
import com.example.speedtracker.ui.components.StatCard
import com.example.speedtracker.util.formatAccuracy
import com.example.speedtracker.util.formatDistance
import com.example.speedtracker.util.formatDuration
import com.example.speedtracker.util.formatSpeed
import com.example.speedtracker.viewmodel.TrackingViewModel

@Composable
fun TrackingScreen(viewModel: TrackingViewModel = hiltViewModel()) {
    val state by viewModel.trackingState.collectAsStateWithLifecycle()
    val stats = listOf(
        "Current" to state.currentSpeedKmh.formatSpeed(),
        "Average" to state.averageSpeedKmh.formatSpeed(),
        "Maximum" to state.maxSpeedKmh.formatSpeed(),
        "Distance" to state.distanceKm.formatDistance(),
        "Accuracy" to state.accuracyMeters.formatAccuracy(),
        "Duration" to state.durationSeconds.formatDuration(),
        "Status" to state.status.name.lowercase().replaceFirstChar { it.titlecase() }
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Live tracking", style = MaterialTheme.typography.headlineMedium)
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        RouteMap(points = state.route, modifier = Modifier.fillMaxWidth().height(260.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(stats) { (label, value) -> StatCard(label, value) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            when (state.status) {
                TrackingStatus.IDLE, TrackingStatus.ERROR -> Button(onClick = viewModel::startTrip, modifier = Modifier.weight(1f)) { Text("Start Trip") }
                TrackingStatus.TRACKING -> OutlinedButton(onClick = viewModel::pauseTrip, modifier = Modifier.weight(1f)) { Text("Pause Trip") }
                TrackingStatus.PAUSED -> Button(onClick = viewModel::resumeTrip, modifier = Modifier.weight(1f)) { Text("Resume Trip") }
                TrackingStatus.STOPPING -> Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Stopping") }
            }
            OutlinedButton(onClick = viewModel::stopTrip, enabled = state.status == TrackingStatus.TRACKING || state.status == TrackingStatus.PAUSED, modifier = Modifier.weight(1f)) {
                Text("Stop Trip")
            }
        }
    }
}
