
package com.example.android1.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    var location by remember {
        mutableStateOf<Location?>(null)
    }

    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
            permissionGranted =
                results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    DisposableEffect(permissionGranted) {
        if (!permissionGranted) {
            onDispose { }
        } else {
            val locationManager =
                context.getSystemService(
                    Context.LOCATION_SERVICE
                ) as LocationManager

            val hasFineLocation =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            val provider = when {
                hasFineLocation &&
                        locationManager.isProviderEnabled(
                            LocationManager.GPS_PROVIDER
                        ) -> LocationManager.GPS_PROVIDER

                locationManager.isProviderEnabled(
                    LocationManager.NETWORK_PROVIDER
                ) -> LocationManager.NETWORK_PROVIDER

                else -> null
            }

            if (provider != null) {
                try {
                    @Suppress("MissingPermission")
                    location = locationManager.getLastKnownLocation(provider)

                    val listener = object : LocationListener {
                        override fun onLocationChanged(
                            newLocation: Location
                        ) {
                            location = newLocation
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(
                            provider: String?,
                            status: Int,
                            extras: Bundle?
                        ) = Unit

                        override fun onProviderEnabled(provider: String) = Unit

                        override fun onProviderDisabled(provider: String) = Unit
                    }

                    @Suppress("MissingPermission")
                    locationManager.requestLocationUpdates(
                        provider,
                        3000L,
                        5f,
                        listener
                    )

                    onDispose {
                        locationManager.removeUpdates(listener)
                    }
                } catch (_: SecurityException) {
                    onDispose { }
                }
            } else {
                onDispose { }
            }
        }
    }

    val mapView = remember {
        Configuration.getInstance().userAgentValue =
            "PaintingGallery/1.0 (ro.ubb.paintinggallery)"

        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(5.0)
            controller.setCenter(GeoPoint(46.0, 25.0))
        }
    }

    LaunchedEffect(location) {
        location?.let {
            val point = GeoPoint(it.latitude, it.longitude)

            mapView.overlays.removeAll { overlay ->
                overlay is Marker
            }

            val marker = Marker(mapView).apply {
                position = point
                title = "Your current location"
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
            }

            mapView.overlays.add(marker)
            mapView.controller.setZoom(15.0)
            mapView.controller.animateTo(point)
            mapView.invalidate()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Location & Maps",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Text(
            when {
                !permissionGranted ->
                    "Location permission is required to show your position."

                location == null ->
                    "Waiting for a location fix. Make sure location services are enabled."

                else ->
                    "Latitude: %.5f   Longitude: %.5f".format(
                        location!!.latitude,
                        location!!.longitude
                    )
            },
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(12.dp))

        AndroidView(
            factory = { mapView },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        if (!permissionGranted) {
            Button(
                onClick = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Grant location permission")
            }
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to gallery")
        }
    }

    DisposableEffect(mapView) {
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }
}
