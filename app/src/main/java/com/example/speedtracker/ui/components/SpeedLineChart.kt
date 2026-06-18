package com.example.speedtracker.ui.components

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.example.speedtracker.location.TrackingPoint
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

@Composable
fun SpeedLineChart(
    points: List<TrackingPoint>,
    lineColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                axisRight.isEnabled = false
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                setNoDataText("No speed samples")
                setTouchEnabled(true)
                setPinchZoom(true)
            }
        },
        update = { chart ->
            val start = points.firstOrNull()?.timestamp ?: 0L
            val entries = points.map {
                Entry(((it.timestamp - start) / 1000f), it.speedKmh.toFloat())
            }
            val dataSet = LineDataSet(entries, "Speed").apply {
                color = lineColor.toArgb()
                setDrawCircles(false)
                setDrawValues(false)
                lineWidth = 2.5f
                mode = LineDataSet.Mode.CUBIC_BEZIER
            }
            chart.data = LineData(dataSet)
            val axisColor = textColor.toArgb()
            chart.xAxis.textColor = axisColor
            chart.axisLeft.textColor = axisColor
            chart.setNoDataTextColor(axisColor)
            chart.setBackgroundColor(Color.TRANSPARENT)
            chart.invalidate()
        }
    )
}
