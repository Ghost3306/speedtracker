package com.example.speedtracker.data.repository

import com.example.speedtracker.data.entity.LocationPoint
import com.example.speedtracker.data.entity.Trip
import com.example.speedtracker.data.entity.TripWithPoints
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>
    fun observeTripWithPoints(tripId: Long): Flow<TripWithPoints?>
    suspend fun getTripWithPoints(tripId: Long): TripWithPoints?
    suspend fun saveTrip(trip: Trip, points: List<LocationPoint>): Long
}
