package com.example.vecinovigilante.presentation.map.components

import android.content.Context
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
    onIncidentClick: (IncidentReport) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mapTilerTileSource = remember {
        XYTileSource(
            "MapTiler-Streets",
            1,
            20,
            256,
            ".png?key=6Da2JETjv3rV1czdiPo5",
            arrayOf("https://api.maptiler.com/maps/streets-v2/256/"),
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
            setTileSource(mapTilerTileSource)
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
            map.overlays.clear()

            val userGeo = GeoPoint(userLocation.first, userLocation.second)
            map.controller.animateTo(userGeo)

            val userRedColor = android.graphics.Color.parseColor("#E53935")
            val userMarker = Marker(map).apply {
                position = userGeo
                title = "Tu Ubicación Actual"
                icon = createMarkerDrawable(context, userRedColor, isUser = true)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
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
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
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
    val sizePx = if (isUser) 52 else 44
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    if (isUser) {
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f - 4f, paint)
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f - 4f, borderPaint)
        val innerWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 6f, innerWhitePaint)
    } else {
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f - 4f, paint)
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f - 4f, borderPaint)
    }

    return BitmapDrawable(context.resources, bitmap)
}
