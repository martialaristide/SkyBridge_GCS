// filepath: app/src/main/java/com/skybridge/gcs/ui/components/DroneMapView.kt
package com.skybridge.gcs.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.skybridge.gcs.domain.model.Waypoint
import com.skybridge.gcs.ui.theme.SkyBridgeColors
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/**
 * Vue carte OSMDroid pour l'affichage du drone et des waypoints
 */
@Composable
fun DroneMapView(
    droneLatitude: Double,
    droneLongitude: Double,
    droneHeading: Double,
    homeLatitude: Double,
    homeLongitude: Double,
    waypoints: List<Waypoint>,
    isFlying: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Initialiser OSMDroid
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(
            context,
            context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        )
    }

    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(18.0)

                // Ajouter le overlay de localisation utilisateur
                val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(ctx), this)
                locationOverlay.enableMyLocation()
                overlays.add(locationOverlay)
            }
        },
        update = { mapView ->
            // Effacer les overlays existants (sauf localisation)
            val overlaysToRemove = mapView.overlays.filterIsInstance<Marker>() + 
                mapView.overlays.filterIsInstance<Polyline>()
            mapView.overlays.removeAll(overlaysToRemove)

            // Ajouter le marqueur drone
            if (droneLatitude != 0.0 && droneLongitude != 0.0) {
                val droneMarker = Marker(mapView).apply {
                    position = GeoPoint(droneLatitude, droneLongitude)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "Drone"
                    icon = context.getDrawable(android.R.drawable.ic_menu_mylocation)
                }
                mapView.overlays.add(droneMarker)

                // Centrer sur le drone si en vol
                if (isFlying) {
                    mapView.controller.animateTo(GeoPoint(droneLatitude, droneLongitude))
                }
            }

            // Ajouter le marqueur home
            if (homeLatitude != 0.0 && homeLongitude != 0.0) {
                val homeMarker = Marker(mapView).apply {
                    position = GeoPoint(homeLatitude, homeLongitude)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "Home"
                }
                mapView.overlays.add(homeMarker)
            }

            // Ajouter les waypoints
            if (waypoints.isNotEmpty()) {
                val waypointPoints = waypoints.map { GeoPoint(it.latitude, it.longitude) }

                // Marqueurs numérotés
                waypoints.forEachIndexed { index, waypoint ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(waypoint.latitude, waypoint.longitude)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        title = "Waypoint ${index + 1}"
                    }
                    mapView.overlays.add(marker)
                }

                // Polyline pointillée orange
                val polyline = Polyline().apply {
                    setPoints(waypointPoints)
                    outlinePaint.color = SkyBridgeColors.MapPath.toArgb()
                    outlinePaint.strokeWidth = 4f
                    outlinePaint.style = Paint.Style.STROKE
                    outlinePaint.pathEffect = null // Pointillé géré par Paint
                }
                mapView.overlays.add(polyline)
            }

            mapView.invalidate()
        },
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
    )
}

/**
 * Vue personnalisée pour le marqueur rotatif du drone
 */
class DroneMarkerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val dronePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SkyBridgeColors.MapDrone.toArgb()
        style = Paint.Style.FILL
    }

    private val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SkyBridgeColors.Primary.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SkyBridgeColors.OnBackground.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    var heading: Float = 0f
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = minOf(width, height) / 2f - 8f

        // Sauvegarder et appliquer la rotation
        canvas.save()
        canvas.rotate(heading, centerX, centerY)

        // Dessiner le triangle du drone
        val path = Path().apply {
            moveTo(centerX, centerY - radius)
            lineTo(centerX - radius * 0.7f, centerY + radius * 0.5f)
            lineTo(centerX + radius * 0.7f, centerY + radius * 0.5f)
            close()
        }

        canvas.drawPath(path, dronePaint)
        canvas.drawPath(path, borderPaint)

        // Restaurer
        canvas.restore()
    }
}