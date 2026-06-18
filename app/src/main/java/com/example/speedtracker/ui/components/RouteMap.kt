package com.example.speedtracker.ui.components

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.speedtracker.location.TrackingPoint
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun RouteMap(
    points: List<TrackingPoint>,
    modifier: Modifier = Modifier,
    autoCenter: Boolean = true,
    playbackPoint: TrackingPoint? = null,
    completedPointCount: Int = points.size,
    routeColor: Color = Color(0xFF6B7280),
    completedRouteColor: Color = Color(0xFF2563EB)
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            MapView(context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
                controller.setZoom(17.0)
            }
        },
        update = { map ->
            val geoPoints = points.map { GeoPoint(it.latitude, it.longitude) }
            val routeLine = Polyline().apply {
                setPoints(geoPoints)
                color = routeColor.toArgb()
                width = 6f
            }
            val completedLine = Polyline().apply {
                setPoints(geoPoints.take(completedPointCount.coerceIn(0, points.size)))
                color = completedRouteColor.toArgb()
                width = 8f
            }
            map.overlays.clear()
            map.overlays.add(routeLine)
            map.overlays.add(completedLine)
            (playbackPoint ?: points.lastOrNull())?.let {
                val current = GeoPoint(it.latitude, it.longitude)
                val marker = Marker(map)
                marker.position = current
                marker.title = "Speed ${"%.1f".format(it.speedKmh)} km/h"
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                map.overlays.add(marker)
                if (autoCenter) map.controller.animateTo(current)
            }
            map.invalidate()
        }
    )
}
