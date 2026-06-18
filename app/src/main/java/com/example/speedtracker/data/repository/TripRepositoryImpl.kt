package com.example.speedtracker.data.repository

import com.example.speedtracker.data.dao.TripDao
import com.example.speedtracker.data.entity.LocationPoint
import com.example.speedtracker.data.entity.Trip
import com.example.speedtracker.data.entity.TripWithPoints
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripRepositoryImpl @Inject constructor(
    private val tripDao: TripDao
) : TripRepository {
    override fun observeTrips(): Flow<List<Trip>> = tripDao.observeTrips()

    override fun observeTripWithPoints(tripId: Long): Flow<TripWithPoints?> =
        tripDao.observeTripWithPoints(tripId)

    override suspend fun getTripWithPoints(tripId: Long): TripWithPoints? =
        tripDao.getTripWithPoints(tripId)

    override suspend fun saveTrip(trip: Trip, points: List<LocationPoint>): Long {
        val tripId = tripDao.insertTrip(trip)
        tripDao.insertLocationPoints(points.map { it.copy(tripId = tripId) })
        return tripId
    }
}
