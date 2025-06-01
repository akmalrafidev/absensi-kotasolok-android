package com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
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
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

@Composable
fun GoogleMapSection(
    officeLatLng: LatLng,
    userLatLng: LatLng?,
    geofenceRadius: Double? = 25.0, // Now takes radius as a parameter
    onLocationUpdated: (LatLng) -> Unit // Callback for external updates
) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) } // Persist MapView across recompositions
    var googleMapInstance: GoogleMap? by remember { mutableStateOf(null) }
    var userMarker: Marker? by remember { mutableStateOf(null) }
    var geofenceCircle: com.google.android.gms.maps.model.Circle? by remember { mutableStateOf(null) }


    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize(),
        update = { mapView ->
            mapView.onCreate(null)
            mapView.onResume()
            mapView.getMapAsync { googleMap ->
                googleMapInstance = googleMap
                googleMap.uiSettings.isZoomControlsEnabled = true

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

                // Add or update a marker for the office location
                googleMap.addMarker(
                    MarkerOptions()
                        .position(officeLatLng)
                        .title("Office Location")
                        .snippet("Attendance Geofence Center")
                )

                // Add or update geofence circle
                geofenceCircle?.remove() // Remove previous circle if exists
                geofenceCircle = googleMap.addCircle(
                    CircleOptions()
                        .center(officeLatLng)
                        .radius(geofenceRadius!!) // Use dynamic radius
                        .strokeColor(Color.BLUE)
                        .fillColor(0x30415F91) // Semi-transparent blue
                        .strokeWidth(2f)
                )

                // Move the camera to the office location initially
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(officeLatLng, 17f))
            }
        }
    )

    // Fetch and Update User Location on Screen Load
    LaunchedEffect(Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val userLatLng = LatLng(location.latitude, location.longitude)
                    onLocationUpdated(userLatLng) // Send the location to AttendanceMonitoringScreen
                }
            }.addOnFailureListener {
                Log.e("GoogleMapSection", "Failed to fetch initial location: ${it.message}")
            }
        }
    }

    // Observe user location updates and update marker dynamically
    LaunchedEffect(userLatLng) {
        userLatLng?.let { location ->
            googleMapInstance?.let { googleMap ->
                userMarker?.remove() // Remove previous marker before adding a new one
                userMarker = googleMap.addMarker(
                    MarkerOptions()
                        .position(location)
                        .title("Your Location")
                        .snippet("Current Position")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)) // Blue Pinpoint
                )
                // Animate camera to user's location, but only if it's a significant change or initially
                // To avoid constant camera movement, you might add a check here.
                // For now, it will move on every update.
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 17f))
            }
        }
    }
}





