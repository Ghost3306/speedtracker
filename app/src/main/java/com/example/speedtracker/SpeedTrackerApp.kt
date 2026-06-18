package com.example.speedtracker

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration

@HiltAndroidApp
class SpeedTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // OSMDroid requires a user agent and writable cache paths before any MapView is created.
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = packageName
    }
}
