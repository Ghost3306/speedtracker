package com.example.speedtracker.di

import android.content.Context
import androidx.room.Room
import com.example.speedtracker.data.dao.TripDao
import com.example.speedtracker.data.database.SpeedTrackerDatabase
import com.example.speedtracker.data.repository.TripRepository
import com.example.speedtracker.data.repository.TripRepositoryImpl
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTripRepository(impl: TripRepositoryImpl): TripRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SpeedTrackerDatabase =
        Room.databaseBuilder(context, SpeedTrackerDatabase::class.java, "speed_tracker.db")
            .fallbackToDestructiveMigration(false)
            .build()

    @Provides
    fun provideTripDao(database: SpeedTrackerDatabase): TripDao = database.tripDao()

    @Provides
    @Singleton
    fun provideFusedLocationClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
}
