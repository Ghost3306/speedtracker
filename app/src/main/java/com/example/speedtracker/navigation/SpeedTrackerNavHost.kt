package com.example.speedtracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.speedtracker.ui.details.TripDetailsScreen
import com.example.speedtracker.ui.history.HistoryScreen
import com.example.speedtracker.ui.home.HomeScreen
import com.example.speedtracker.ui.settings.SettingsScreen
import com.example.speedtracker.ui.statistics.StatisticsScreen
import com.example.speedtracker.ui.tracking.TrackingScreen

@Composable
fun SpeedTrackerNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Route.Home.value, modifier = modifier) {
        composable(Route.Home.value) {
            HomeScreen(
                onStartTracking = { navController.navigate(Route.Tracking.value) },
                onHistory = { navController.navigate(Route.History.value) },
                onStatistics = { navController.navigate(Route.Statistics.value) },
                onSettings = { navController.navigate(Route.Settings.value) }
            )
        }
        composable(Route.Tracking.value) { TrackingScreen() }
        composable(Route.History.value) {
            HistoryScreen(onTripSelected = { navController.navigate(Route.TripDetails.create(it)) })
        }
        composable(
            route = Route.TripDetails.value,
            arguments = listOf(navArgument("tripId") { type = NavType.LongType })
        ) {
            TripDetailsScreen()
        }
        composable(Route.Statistics.value) { StatisticsScreen() }
        composable(Route.Settings.value) { SettingsScreen() }
    }
}
