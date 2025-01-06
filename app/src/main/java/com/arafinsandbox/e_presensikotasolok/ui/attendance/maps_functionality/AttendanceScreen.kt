package com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality

import android.Manifest
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    officeLatLng: LatLng,
    onLocationAcquired: (LatLng) -> Unit,
    onNavigateToQrScan: () -> Unit,
    onNavigateToForm: () -> Unit,
    navController: NavController
) {
    val context = LocalContext.current
    var userLatLng by remember { mutableStateOf<LatLng?>(null) }
    var withinGeofence by remember { mutableStateOf(false) }

    // Initialize FusedLocationHelper
    val fusedLocationHelper = remember { FusedLocationHelper(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }


    // Start location updates when the screen loads
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        fusedLocationHelper.startLocationUpdates(
            onLocationUpdated = { location ->
                userLatLng = location
                withinGeofence = SphericalUtil.computeDistanceBetween(location, officeLatLng) <= 15
                Log.d("AttendanceScreen", "User location updated: $location, Within geofence: $withinGeofence")
            },
            onError = { error ->
                Log.e("AttendanceScreen", "Location error: $error")
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Attendance") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Map Section (3/5 of the screen)
            Box(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxWidth()
            ) {
                GoogleMapSection(
                    officeLatLng = officeLatLng,
                    userLatLng = userLatLng,
                    onLocationUpdated = {} // Location is now managed by FusedLocationHelper
                )
            }

            // Button Section (2/5 of the screen)
            Column(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        userLatLng?.let {
                            onLocationAcquired(it)
//                            onNavigateToQrScan()

                            val lat = it.latitude
                            val lng = it.longitude

                            // Navigate to the QR Scanner screen with user's location
                            navController.navigate("qr_scan/$lat/$lng")
                        }
                    },
                    enabled = withinGeofence,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Get Location & Proceed to Scan QR Code")
                }

                TextButton(onClick = onNavigateToForm) {
                    Text("Having trouble? Submit attendance manually.")
                }
            }
        }
    }
}


fun isWithinGeofence(userLatLng: LatLng?, officeLatLng: LatLng, radius: Double): Boolean {
    return userLatLng?.let {
        SphericalUtil.computeDistanceBetween(it, officeLatLng) <= radius
    } ?: false
}


@Composable
fun ButtonSection(
    withinGeofence: Boolean,
    onLocationAcquired: () -> Unit,
    onNavigateToQrScan: () -> Unit,
    onNavigateToForm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Get Location Button
        Button(
            onClick = {
                Log.d("ButtonSection", "Proceeding to Scan QR Code")
                onLocationAcquired()
                onNavigateToQrScan()
            },
            enabled = withinGeofence, // Dynamically enable/disable based on geofence
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Get Location & Proceed to Scan QR Code")
        }

        // Manual Attendance Text Button
        TextButton(onClick = onNavigateToForm) {
            Text("Having trouble? Submit attendance manually.")
        }
    }
}


