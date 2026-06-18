package com.example.speedtracker.util

import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun Double.formatSpeed(): String = String.format(Locale.getDefault(), "%.1f km/h", this)
fun Double.formatDistance(): String = String.format(Locale.getDefault(), "%.2f km", this)
fun Float.formatAccuracy(): String = if (isFinite()) "${roundToInt()} m" else "Waiting"

fun Long.formatDuration(): String {
    val hours = this / 3600
    val minutes = (this % 3600) / 60
    val seconds = this % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%02d:%02d".format(minutes, seconds)
}

fun Long.formatDateTime(): String = DateFormat.getDateTimeInstance().format(Date(this))
