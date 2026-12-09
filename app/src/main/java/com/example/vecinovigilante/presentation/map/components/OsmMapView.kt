package com.example.vecinovigilante.presentation.map.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.vecinovigilante.domain.model.IncidentReport
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun OsmMapView(
    userLocation: Pair<Double, Double>,
    incidents: List<IncidentReport>,
    onIncidentClick: (IncidentReport) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
            controller.setCenter(GeoPoint(userLocation.first, userLocation.second))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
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
