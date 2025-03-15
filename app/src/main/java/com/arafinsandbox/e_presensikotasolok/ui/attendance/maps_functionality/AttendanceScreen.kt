package com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.Settings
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.FakeGPSWarningDialog
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.isFakeGPSAppInstalled
import com.arafinsandbox.e_presensikotasolok.utils.isDeveloperModeEnabled
import com.arafinsandbox.e_presensikotasolok.utils.isMockLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil
import kotlinx.coroutines.delay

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
    val lifecycleOwner = LocalLifecycleOwner.current
    val fusedLocationProviderClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var userLatLng by remember { mutableStateOf<LatLng?>(null) }
    var withinGeofence by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var shouldNavigateHome by remember { mutableStateOf(false) }
    var isDevModeEnabled by remember { mutableStateOf(false) }

    // Initialize FusedLocationHelper
    val fusedLocationHelper = remember { FusedLocationHelper(context) }

    // Permission launcher for location
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            Log.d("AttendanceScreen", "Location permission granted")
            fusedLocationHelper.startLocationUpdates(
                onLocationUpdated = { location ->
                    userLatLng = location
                    withinGeofence = SphericalUtil.computeDistanceBetween(location, officeLatLng) <= 25
                    Log.d("AttendanceScreen", "User location updated: $location, Within geofence: $withinGeofence")
                },
                onError = { error ->
                    Log.e("AttendanceScreen", "Location error: $error")
                }
            )
        } else {
            Log.e("AttendanceScreen", "Location permission denied")
            Toast.makeText(context, "Location permission is required!", Toast.LENGTH_SHORT).show()
        }
    }

    // Request permissions when the screen loads
    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // ✅ Ensure GPS is enabled before proceeding
    LaunchedEffect(Unit) {
        if (!isGpsEnabled(context)) {
            Toast.makeText(context, "GPS is disabled. Please enable it.", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            context.startActivity(intent)
        }
    }

    // ✅ Detect Mock Location Usage & Developer Mode
//    LaunchedEffect(Unit) {
//        if (ActivityCompat.checkSelfPermission(
//                context,
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) == PackageManager.PERMISSION_GRANTED
//        ) {
//            fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->
//                if (location != null && location.isMockLocation()) {
//                    shouldNavigateHome = true
//                    showDialog = true
//                    Log.w("AttendanceScreen", "Mock Location Detected! Redirecting user.")
//                }
//            }.addOnFailureListener {
//                Log.e("AttendanceScreen", "Failed to fetch location: ${it.message}")
//            }
//        }
//
//        if (isDeveloperModeEnabled(context)) {
//            Log.w("AttendanceScreen", "Developer Mode is Enabled!")
//            shouldNavigateHome = true
//            showDialog = true
//            isDevModeEnabled = true
//        }
//    }

    // ✅ Handle Lifecycle Changes (User Leaving the App)
    DisposableEffect(lifecycleOwner) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> shouldNavigateHome = true
                Lifecycle.Event.ON_START -> if (shouldNavigateHome) showDialog = true
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose { lifecycleOwner.lifecycle.removeObserver(lifecycleObserver) }
    }

    // ✅ Redirect to home safely if a rule is violated
    LaunchedEffect(showDialog) {
        if (showDialog) {
            delay(2000) // Short delay before redirection
            navController.navigate("home") {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
            showDialog = false
        }
    }

    // ✅ Detect Fake GPS Apps Before Proceeding

    var showFakeGPSWarning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (isFakeGPSAppInstalled(context)) {
            Log.e("AttendanceScreen", "🚨 Fake GPS detected! Blocking access.")
            showFakeGPSWarning = true
        } else {
            // Request permissions if no fake GPS is detected
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // 🚨 Show Warning Dialog if Fake GPS is detected
    if (showFakeGPSWarning) {
        FakeGPSWarningDialog(context)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Presensi") }) }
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
                    Text("Mulai Scan QR Code")
                }

                TextButton(onClick = onNavigateToForm) {
                    Text("Rekam data presensi secara manual.")
                }
            }
        }
    }

    // Show warning dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Peringatan!", style = MaterialTheme.typography.titleLarge) },
            text = {
                   if (isDevModeEnabled) {
                       Text("Pastikan Anda mematikan mode developer terlebih dahulu.")
                   } else {
                       Text("Mohon tetap berada di aplikasi selama proses presensi dan pastikan Anda berada di lokasi kantor.")
                   }
            },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    navController.navigate("home") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }) {
                    Text("Tutup")
                }
            }
        )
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

fun isGpsEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
}
