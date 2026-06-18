package com.example.speedtracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onStartTracking: () -> Unit,
    onHistory: () -> Unit,
    onStatistics: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("SpeedTracker", style = MaterialTheme.typography.displaySmall)
        Text("Record GPS trips, inspect speed trends, and export route data.", style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onStartTracking) { Text("Start tracking") }
        OutlinedButton(onClick = onHistory) { Text("Trip history") }
        OutlinedButton(onClick = onStatistics) { Text("Statistics") }
        OutlinedButton(onClick = onSettings) { Text("Settings") }
    }
}
