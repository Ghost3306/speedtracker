package com.example.speedtracker.navigation

sealed class Route(val value: String) {
    data object Home : Route("home")
    data object Tracking : Route("tracking")
    data object History : Route("history")
    data object TripDetails : Route("tripDetails/{tripId}") {
        fun create(tripId: Long) = "tripDetails/$tripId"
    }
    data object Statistics : Route("statistics")
    data object Settings : Route("settings")
}
