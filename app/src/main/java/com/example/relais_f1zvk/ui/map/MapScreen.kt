package com.example.relais_f1zvk.ui.map

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.relais_f1zvk.AppConstants
import com.example.relais_f1zvk.R
import com.example.relais_f1zvk.model.Radioamateur
import com.example.relais_f1zvk.model.Relais
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

private fun createRelaisMarker(mapView: MapView, relais: Relais, context: Context): Marker {
    return Marker(mapView).apply {
        position = GeoPoint(relais.latitude, relais.longitude)
        title = "${relais.indicatif} - ${relais.nom}"
        subDescription = "Fréquence: ${relais.frequence}"
        icon = ContextCompat.getDrawable(context, R.drawable.ic_relais_antenne)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        isDraggable = false
    }
}

@Composable
fun MapScreen(
    relais: Relais,
    radioamateurs: List<Radioamateur>,
    context: Context,
    onMapLongPress: (GeoPoint) -> Unit,
    onRadioamateurMarkerClick: (Radioamateur) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = {
            MapView(it).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                controller.setZoom(AppConstants.MAP_ZOOM_LEVEL)
                controller.setCenter(GeoPoint(relais.latitude, relais.longitude))
                setMultiTouchControls(true)

                // Overlay pour détecter l'appui long sur la carte
                val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint?) = false
                    override fun longPressHelper(p: GeoPoint?): Boolean {
                        p?.let { onMapLongPress(it) }
                        return true
                    }
                })
                overlays.add(0, eventsOverlay)

                // Le relais est ajouté en dernier pour rester toujours au premier plan.
                overlays.add(createRelaisMarker(this, relais, context))
            }
        },
        modifier = modifier.fillMaxSize(),
        update = { mapView ->
            // Conserver uniquement l'overlay de détection; reconstruire les markers.
            while (mapView.overlays.size > 1) {
                mapView.overlays.removeAt(1)
            }
            // Ajouter les marqueurs des radioamateurs
            radioamateurs.forEach { ra ->
                val distance = ra.distanceKm(relais)
                val marker = Marker(mapView).apply {
                    position = GeoPoint(ra.latitude, ra.longitude)
                    title = ra.indicatif
                    subDescription = String.format("Distance: %.1f km", distance)
                    relatedObject = ra
                    setOnMarkerClickListener { markerClicked, _ ->
                        val selected = markerClicked.relatedObject as? Radioamateur
                        if (selected != null) {
                            onRadioamateurMarkerClick(selected)
                        }
                        true
                    }
                    isDraggable = false
                }
                mapView.overlays.add(marker)
            }
            // Ajouter le relais en dernier pour qu'il reste devant tous les RA.
            mapView.overlays.add(createRelaisMarker(mapView, relais, context))
            mapView.invalidate()
        }
    )
}
