package com.example.speedtracker.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.speedtracker.data.entity.LocationPoint
import com.example.speedtracker.data.entity.Trip
import com.example.speedtracker.data.entity.TripWithPoints
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Insert
    suspend fun insertTrip(trip: Trip): Long

    @Insert
    suspend fun insertLocationPoints(points: List<LocationPoint>)

    @Query("SELECT * FROM trips ORDER BY startTime DESC")
    fun observeTrips(): Flow<List<Trip>>

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :tripId")
    fun observeTripWithPoints(tripId: Long): Flow<TripWithPoints?>

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :tripId")
    suspend fun getTripWithPoints(tripId: Long): TripWithPoints?

    @Query("SELECT COUNT(*) FROM trips")
    fun observeTripCount(): Flow<Int>
}
