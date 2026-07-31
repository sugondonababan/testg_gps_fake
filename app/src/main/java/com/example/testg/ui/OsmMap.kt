package com.example.testg.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.testg.BuildConfig
import org.osmdroid.events.DelayedMapListener
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import kotlin.math.abs

private const val DEFAULT_ZOOM = 16.0

/** Perbedaan koordinat di bawah nilai ini (~1 meter) dianggap posisi yang sama. */
private const val SAME_POINT_EPSILON = 1e-5

/**
 * tile.openstreetmap.org secara eksplisit melarang "heavy use" seperti aplikasi
 * yang didistribusikan publik (osmfoundation.org/wiki/Tile_usage_policy) dan akan
 * mem-blokir IP yang melanggar. Stadia Maps mengizinkan pemakaian di aplikasi
 * mobile dengan API key gratis (stadiamaps.com) dan datanya tetap dari OpenStreetMap.
 */
private val stadiaAlidadeSmooth = XYTileSource(
    "StadiaAlidadeSmooth",
    0,
    20,
    512,
    "@2x.png?api_key=${BuildConfig.STADIA_MAPS_API_KEY}",
    arrayOf("https://tiles.stadiamaps.com/tiles/alidade_smooth/")
)

private const val MAP_ATTRIBUTION = "© Stadia Maps, © OpenMapTiles © OpenStreetMap contributors"

@Composable
fun OsmMap(
    pinLatitude: Double,
    pinLongitude: Double,
    cameraTarget: Pair<Double, Double>?,
    onCenterChanged: (Double, Double) -> Unit,
    onCameraTargetConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Nilai terbaru dibaca di dalam listener tanpa memicu pembuatan ulang MapView.
    val currentOnCenterChanged by rememberUpdatedState(onCenterChanged)
    val currentPin by rememberUpdatedState(pinLatitude to pinLongitude)

    val mapView = remember {
        MapView(context).apply {
            setTileSource(stadiaAlidadeSmooth)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(DEFAULT_ZOOM)
            controller.setCenter(GeoPoint(pinLatitude, pinLongitude))
            overlays.add(CopyrightOverlay(context).apply { setCopyrightNotice(MAP_ATTRIBUTION) })
        }
    }

    DisposableEffect(lifecycleOwner) {
        val listener = DelayedMapListener(
            object : MapListener {
                override fun onScroll(event: ScrollEvent?): Boolean {
                    publishCenter()
                    return false
                }

                override fun onZoom(event: ZoomEvent?): Boolean {
                    publishCenter()
                    return false
                }

                private fun publishCenter() {
                    val center = mapView.mapCenter
                    val (lat, lon) = currentPin
                    // Gerakan kamera programatik akan berhenti tepat di pin; jangan
                    // laporkan balik supaya reverse geocode tidak berjalan dua kali.
                    if (abs(center.latitude - lat) < SAME_POINT_EPSILON &&
                        abs(center.longitude - lon) < SAME_POINT_EPSILON
                    ) {
                        return
                    }
                    currentOnCenterChanged(center.latitude, center.longitude)
                }
            },
            250L
        )
        mapView.addMapListener(listener)

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.removeMapListener(listener)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            cameraTarget?.let { (lat, lon) ->
                view.controller.animateTo(GeoPoint(lat, lon))
                onCameraTargetConsumed()
            }
        }
    )
}
