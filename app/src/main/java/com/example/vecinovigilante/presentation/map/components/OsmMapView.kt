package com.example.vecinovigilante.presentation.map.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.vecinovigilante.domain.model.IncidentReport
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

            val userMarker = Marker(map).apply {
                position = userGeo
                title = "Tu Ubicación Actual"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(userMarker)

            incidents.forEach { incident ->
                val incidentGeo = GeoPoint(incident.latitude, incident.longitude)
                val marker = Marker(map).apply {
                    position = incidentGeo
                    title = "${incident.title} [${incident.category}]"
                    snippet = incident.description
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
