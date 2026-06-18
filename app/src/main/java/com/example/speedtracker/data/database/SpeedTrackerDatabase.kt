package com.example.speedtracker.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.speedtracker.data.dao.TripDao
import com.example.speedtracker.data.entity.LocationPoint
import com.example.speedtracker.data.entity.Trip

@Database(
    entities = [Trip::class, LocationPoint::class],
    version = 1,
    exportSchema = false
)
abstract class SpeedTrackerDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
}
