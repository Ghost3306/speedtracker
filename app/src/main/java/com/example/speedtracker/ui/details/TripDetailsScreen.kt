package com.example.speedtracker.ui.details

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.speedtracker.location.TrackingPoint
import com.example.speedtracker.ui.components.RouteMap
import com.example.speedtracker.ui.components.SpeedLineChart
import com.example.speedtracker.ui.components.StatCard
import com.example.speedtracker.util.formatDateTime
import com.example.speedtracker.util.formatDistance
import com.example.speedtracker.util.formatDuration
import com.example.speedtracker.util.formatSpeed
import com.example.speedtracker.viewmodel.TripDetailsViewModel

@Composable
fun TripDetailsScreen(viewModel: TripDetailsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Trip details", style = MaterialTheme.typography.headlineMedium)
        state.errorMessage?.let { Text(it, color = colors.error) }
        val tripWithPoints = state.tripWithPoints
        if (tripWithPoints == null) {
            Text("Trip not found.")
        } else {
            val trip = tripWithPoints.trip
            val points = tripWithPoints.points.map {
                TrackingPoint(it.latitude, it.longitude, it.speed, Float.NaN, it.timestamp)
            }
            val playbackPoint = points.getOrNull(state.playbackIndex)
            RouteMap(
                points = points,
                autoCenter = state.isPlaying,
                playbackPoint = playbackPoint,
                completedPointCount = state.playbackIndex + 1,
                routeColor = colors.outline,
                completedRouteColor = colors.primary,
                modifier = Modifier.fillMaxWidth().height(280.dp)
            )
            PlaybackControls(
                isPlaying = state.isPlaying,
                playbackSpeed = state.playbackSpeed,
                canPlay = points.size > 1,
                onPlayPause = { viewModel.playOrPause(points.size) },
                onFastForward = { viewModel.fastForward(points.size) },
                onRestart = { viewModel.restartPlayback(points.size) }
            )
            playbackPoint?.let {
                Text("Replay speed: ${if (state.playbackIndex == 0) 0.0.formatSpeed() else it.speedKmh.formatSpeed()}")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Distance", trip.distanceKm.formatDistance(), Modifier.weight(1f))
                StatCard("Duration", trip.durationSeconds.formatDuration(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Average", trip.avgSpeed.formatSpeed(), Modifier.weight(1f))
                StatCard("Maximum", trip.maxSpeed.formatSpeed(), Modifier.weight(1f))
            }
            Text("Start: ${trip.startTime.formatDateTime()}")
            Text("End: ${trip.endTime.formatDateTime()}")
            SpeedLineChart(points = points, lineColor = colors.primary, textColor = colors.onSurface, modifier = Modifier.fillMaxWidth().height(240.dp))
            Button(
                onClick = {
                    viewModel.shareCsv { context.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Export CSV")
            }
        }
    }
}

@Composable
private fun PlaybackControls(
    isPlaying: Boolean,
    playbackSpeed: Int,
    canPlay: Boolean,
    onPlayPause: () -> Unit,
    onFastForward: () -> Unit,
    onRestart: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = onPlayPause, enabled = canPlay, modifier = Modifier.weight(1f)) {
            Text(if (isPlaying) "Pause" else "Play")
        }
        OutlinedButton(onClick = onFastForward, enabled = canPlay, modifier = Modifier.weight(1f)) {
            Text("Fast forward ${playbackSpeed}x")
        }
        OutlinedButton(onClick = onRestart, enabled = canPlay, modifier = Modifier.weight(1f)) {
            Text("Restart")
        }
    }
}
