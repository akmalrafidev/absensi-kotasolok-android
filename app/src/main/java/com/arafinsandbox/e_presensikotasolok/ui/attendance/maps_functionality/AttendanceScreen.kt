package com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality

import android.util.Log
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    officeLatLng: LatLng,
    onLocationAcquired: (LatLng) -> Unit,
    onNavigateToQrScan: () -> Unit,
    onNavigateToForm: () -> Unit
) {
    var userLatLng by remember { mutableStateOf<LatLng?>(null) }

    // Dynamically calculate withinGeofence state based on userLatLng
    val withinGeofence by remember(userLatLng) {
        derivedStateOf {
            userLatLng?.let {
                SphericalUtil.computeDistanceBetween(it, officeLatLng) <= 15
            } ?: false
        }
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
                    onLocationUpdated = { newLocation ->
                        Log.d("AttendanceScreen", "User location updated: $newLocation")
                        userLatLng = newLocation // Update user's location state
                    }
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
                            Log.d("AttendanceScreen", "User's location acquired: $it")
                            onLocationAcquired(it)
                            onNavigateToQrScan()
                        }
                    },
                    enabled = withinGeofence, // Dynamically enable/disable based on geofence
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


