package com.example.speedtracker.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.speedtracker.ui.components.StatCard
import com.example.speedtracker.util.formatDistance
import com.example.speedtracker.util.formatDuration
import com.example.speedtracker.util.formatSpeed
import com.example.speedtracker.viewmodel.StatisticsViewModel

@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stats = listOf(
        "Total trips" to state.totalTrips.toString(),
        "Total distance" to state.totalDistanceKm.formatDistance(),
        "Longest trip" to state.longestTripKm.formatDistance(),
        "Highest speed" to state.highestSpeedKmh.formatSpeed(),
        "Average speed" to state.averageSpeedKmh.formatSpeed(),
        "Tracking time" to state.totalTrackingSeconds.formatDuration()
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Statistics", style = MaterialTheme.typography.headlineMedium)
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(stats) { (label, value) -> StatCard(label, value) }
        }
    }
}
