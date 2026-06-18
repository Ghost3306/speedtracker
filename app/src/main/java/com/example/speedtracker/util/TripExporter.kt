package com.example.speedtracker.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.speedtracker.data.entity.TripWithPoints
import java.io.File
import java.util.Locale

object TripExporter {
    fun createCsv(context: Context, tripWithPoints: TripWithPoints): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "trip-${tripWithPoints.trip.id}.csv")
        val rows = buildString {
            appendLine("tripId,startTime,endTime,durationSeconds,distanceKm,avgSpeed,maxSpeed")
            with(tripWithPoints.trip) {
                appendLine("$id,$startTime,$endTime,$durationSeconds,${distanceKm.csv()},${avgSpeed.csv()},${maxSpeed.csv()}")
            }
            appendLine()
            appendLine("timestamp,latitude,longitude,speedKmh")
            tripWithPoints.points.forEach {
                appendLine("${it.timestamp},${it.latitude.csv()},${it.longitude.csv()},${it.speed.csv()}")
            }
        }
        file.writeText(rows)
        return file
    }

    fun shareIntent(context: Context, file: File): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun Double.csv(): String = String.format(Locale.US, "%.6f", this)
}
