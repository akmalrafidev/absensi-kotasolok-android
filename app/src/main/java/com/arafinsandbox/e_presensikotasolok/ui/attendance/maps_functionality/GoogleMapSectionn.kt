package com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import kotlin.random.Random

@Composable
fun GoogleMapSection(
    officeLatLng: LatLng,
    userLatLng: LatLng?,
    onLocationUpdated: (LatLng) -> Unit // Callback for external updates
) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) } // Persist MapView across recompositions
    var googleMapInstance: GoogleMap? by remember { mutableStateOf(null) }
    var userMarker: Marker? by remember { mutableStateOf(null) }

    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize(),
        update = { mapView ->
            mapView.onCreate(null)
            mapView.onResume()
            mapView.getMapAsync { googleMap ->
                googleMapInstance = googleMap
                googleMap.uiSettings.isZoomControlsEnabled = true

                // Check permissions before enabling location
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    Log.e("GoogleMapSection", "Location permissions not granted")
                    return@getMapAsync
                }

                googleMap.isMyLocationEnabled = true

                // Add a marker for the office location
                googleMap.addMarker(
                    MarkerOptions()
                        .position(officeLatLng)
                        .title("Office Location")
                        .snippet("Attendance Geofence Center")
                )

                // Add geofence circle
                googleMap.addCircle(
                    CircleOptions()
                        .center(officeLatLng)
                        .radius(15.0) // 15 meters
                        .strokeColor(Color.BLUE)
                        .fillColor(0x30415F91) // Semi-transparent blue
                        .strokeWidth(2f)
                )

                // Center the camera on the geofence and user's location
                userLatLng?.let {
                    googleMap.moveCamera(
                        CameraUpdateFactory.newLatLngBounds(
                            LatLngBounds.builder()
                                .include(officeLatLng) // Include geofence center
                                .include(it) // Include user location
                                .build(),
                            200 // Padding
                        )
                    )
                }
            }
        }
    )

    // Observe user location updates and update marker dynamically
    LaunchedEffect(userLatLng) {
        userLatLng?.let { location ->
            googleMapInstance?.let { googleMap ->
                // Update or add the user marker
                userMarker?.remove() // Remove the previous marker
                userMarker = googleMap.addMarker(
                    MarkerOptions()
                        .position(location)
                        .title("Your Location")
                        .snippet("Current Position")
                )
            }
        }
    }
}




