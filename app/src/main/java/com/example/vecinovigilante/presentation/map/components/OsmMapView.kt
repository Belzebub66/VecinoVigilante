package com.example.vecinovigilante.presentation.map.components

import android.content.Context
import android.graphics.Path
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.vecinovigilante.domain.model.IncidentReport
import com.example.vecinovigilante.presentation.common.CategoryTheme
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

@Composable
fun OsmMapView(
    userLocation: Pair<Double, Double>,
    incidents: List<IncidentReport>,
    mapStyleNumber: Int = 1,
    onIncidentClick: (IncidentReport) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mapTilerTileSource = remember(mapStyleNumber) {
        val stylePath = when (mapStyleNumber) {
            2 -> "basic-v2"
            3 -> "openstreetmap"
            4 -> "winter-v2"
            5 -> "topo-v2"
            else -> "streets-v2"
        }
        XYTileSource(
            "MapTiler-$stylePath",
            1,
            20,
            256,
            ".png?key=6Da2JETjv3rV1czdiPo5",
            arrayOf("https://api.maptiler.com/maps/$stylePath/256/"),
            "© MapTiler © OpenStreetMap contributors"
        )
    }

    val mapView = remember {
        val config = Configuration.getInstance()
        val prefs = context.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
        config.load(context, prefs)
        config.userAgentValue = "VecinoVigilanteApp/1.0 (contact: support@vecinovigilante.org; Android)"
        config.osmdroidBasePath = context.cacheDir
        config.osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")

        MapView(context).apply {
            setMultiTouchControls(true)
            controller.setZoom(15.0)
            controller.setCenter(GeoPoint(userLocation.first, userLocation.second))
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.setTileSource(mapTilerTileSource)
            map.overlays.clear()

            val userGeo = GeoPoint(userLocation.first, userLocation.second)

            val userRedColor = android.graphics.Color.parseColor("#E53935")
            val userMarker = Marker(map).apply {
                position = userGeo
                title = "Tu Ubicación Actual"
                icon = createMarkerDrawable(context, userRedColor, isUser = true)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(userMarker)

            incidents.forEach { incident ->
                val incidentGeo = GeoPoint(incident.latitude, incident.longitude)
                val catColor = CategoryTheme.getCategoryColorInt(incident.category)
                val marker = Marker(map).apply {
                    position = incidentGeo
                    title = "${incident.title} [${incident.category}]"
                    snippet = incident.description
                    icon = createMarkerDrawable(context, catColor, isUser = false)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    setOnMarkerClickListener { m, _ ->
                        m.showInfoWindow()
                        onIncidentClick(incident)
                        true
                    }
                }
                map.overlays.add(marker)
            }

            map.invalidate()
        }
    )
}

private fun createMarkerDrawable(context: Context, colorInt: Int, isUser: Boolean = false): Drawable {
    val density = context.resources.displayMetrics.density
    val widthDp = if (isUser) 36f else 32f
    val heightDp = if (isUser) 48f else 42f

    val w = (widthDp * density).toInt().coerceAtLeast(1)
    val h = (heightDp * density).toInt().coerceAtLeast(1)

    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = w / 2f
    val headRadius = (w / 2f) - (3f * density)
    val cy = headRadius + (3f * density)

    val pinPath = Path().apply {
        // Tip at bottom center
        moveTo(cx, h.toFloat() - (2f * density))
        // Curve left to head
        cubicTo(
            cx - headRadius, h * 0.55f,
            2f * density, cy + (headRadius * 0.5f),
            2f * density, cy
        )
        // Top circle arc
        arcTo(
            2f * density, 2f * density,
            w - (2f * density), cy + headRadius,
            180f, 180f, false
        )
        // Curve right back to tip
        cubicTo(
            w - (2f * density), cy + (headRadius * 0.5f),
            cx + headRadius, h * 0.55f,
            cx, h.toFloat() - (2f * density)
        )
        close()
    }

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
    }
    val innerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }

    canvas.drawPath(pinPath, fillPaint)
    canvas.drawPath(pinPath, borderPaint)

    // Inner dot inside top head circle
    val innerRadius = if (isUser) headRadius * 0.45f else headRadius * 0.35f
    canvas.drawCircle(cx, cy, innerRadius, innerDotPaint)

    return BitmapDrawable(context.resources, bitmap)
}
