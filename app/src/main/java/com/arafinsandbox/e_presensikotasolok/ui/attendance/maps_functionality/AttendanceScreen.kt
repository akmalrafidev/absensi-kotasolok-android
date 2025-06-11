package com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality

import android.Manifest
import android.annotation.SuppressLint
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceViewModel
import com.arafinsandbox.e_presensikotasolok.ui.attendance.OfficeUiState
import com.arafinsandbox.e_presensikotasolok.ui.attendance.OfficeViewModel
import com.arafinsandbox.e_presensikotasolok.ui.attendance.OfficeViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.FakeGPSWarningDialog
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.isFakeGPSAppInstalled
import com.arafinsandbox.e_presensikotasolok.utils.AuthHelper
import com.arafinsandbox.e_presensikotasolok.utils.isDeveloperModeEnabled
import com.arafinsandbox.e_presensikotasolok.utils.isMockLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil
import kotlinx.coroutines.delay

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    navController: NavController,
    officeViewModel: OfficeViewModel = viewModel(factory = OfficeViewModelFactory(LocalContext.current))
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val fusedLocationProviderClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val officeState by officeViewModel.officeState.collectAsState()

    var userLatLng by remember { mutableStateOf<LatLng?>(null) }
    var withinGeofence by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var shouldNavigateHome by remember { mutableStateOf(false) }
    var isDevModeEnabled by remember { mutableStateOf(false) }
    // REMOVED: Duplicate showFakeGPSWarning variable.

    val isLoading = officeState is OfficeUiState.Loading
    val fusedLocationHelper = remember { FusedLocationHelper(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            Log.d("AttendanceScreen", "Location permission granted")
        } else {
            Toast.makeText(context, "Location permission is required!", Toast.LENGTH_SHORT).show()
        }
    }

    // FIX: Single source of truth for Fake GPS detection and dialog state
    var detectedFakeGpsApps by remember { mutableStateOf<List<String>>(emptyList()) }
    var showFakeGpsWarningDialog by remember { mutableStateOf(false) } // Renamed for clarity

    LaunchedEffect(Unit) {
        val detectedApps = isFakeGPSAppInstalled(context)
        if (detectedApps.isNotEmpty()) {
            detectedFakeGpsApps = detectedApps
            showFakeGpsWarningDialog = true // Trigger the dialog
        }
    }

    // FIX: Display the FakeGPSWarningDialog if showFakeGpsWarningDialog is true
    if (showFakeGpsWarningDialog) {
        FakeGPSWarningDialog(context, detectedFakeGpsApps)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    LaunchedEffect(Unit) {
        if (!isGpsEnabled(context)) {
            Toast.makeText(context, "GPS is disabled. Please enable it.", Toast.LENGTH_LONG).show()
            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        }
    }

    // Commented out the old, redundant check as the new one handles it
    //    LaunchedEffect(Unit) {
    //        if (isFakeGPSAppInstalled(context)) {
    //            showFakeGPSWarning = true
    //        }
    //    }

    // Start location updates when office data is ready
    LaunchedEffect(officeState) {
        if (officeState is OfficeUiState.Success) {
            fusedLocationHelper.startLocationUpdates(
                onLocationUpdated = { location ->
                    userLatLng = location

                    val office = (officeState as? OfficeUiState.Success)?.office?.firstOrNull()
                    val officeLat = office?.latitude?.replace("−", "-")?.toDoubleOrNull()
                    val officeLng = office?.longitude?.replace("−", "-")?.toDoubleOrNull()

                    if (officeLat != null && officeLng != null && location != null) {
                        val officeLatLng = LatLng(officeLat, officeLng)
                        val distance = SphericalUtil.computeDistanceBetween(location, officeLatLng)
                        Log.d("GeoCheck", "Distance to office: $distance")
                        withinGeofence = distance <= (office.geofenceRadius.toDoubleOrNull() ?: 25.0)
                    }

                    Log.d("GeofenceDebug", "User: $location, Office: $officeLat,$officeLng, Radius: ${office?.geofenceRadius}")

                },
                onError = { error -> Log.e("AttendanceScreen", "Location error: $error") }
            )
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> shouldNavigateHome = true
                Lifecycle.Event.ON_START -> if (shouldNavigateHome) showDialog = true
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(showDialog) {
        if (showDialog) {
            delay(2000)
            navController.navigate("home") {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
            showDialog = false
        }
    }


    Scaffold(topBar = { TopAppBar(title = { Text("Presensi") }) }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.fillMaxSize())
            } else {
                val office = (officeState as? OfficeUiState.Success)?.office?.firstOrNull()
                val officeLat = office?.latitude?.replace("−", "-")?.toDoubleOrNull()
                val officeLng = office?.longitude?.replace("−", "-")?.toDoubleOrNull()
                val officeLatLng = if (officeLat != null && officeLng != null) {
                    LatLng(officeLat, officeLng)
                } else {
                    LatLng(0.0, 0.0)
                }

                Log.d("LatLong Data", office.toString())

                Box(
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxWidth()
                ) {
                    GoogleMapSection(
                        officeLatLng = officeLatLng,
                        userLatLng = userLatLng,
                        onLocationUpdated = { newLocation -> userLatLng = newLocation }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Button: Only enabled if within geofence
                    Button(
                        onClick = {
                            userLatLng?.let {
                                val lat = it.latitude
                                val lng = it.longitude
                                navController.navigate("qr_scan/$lat/$lng")
                            }
                        },
                        enabled = withinGeofence,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mulai Scan QR Code")
                    }

                    // Text-based debug info (optional)
                    Text("Status: ${if (withinGeofence) "Di dalam area kantor" else "Di luar area"}")
                    userLatLng?.let {
                        Text("Lokasi Anda: ${it.latitude}, ${it.longitude}")
                    }

                    TextButton(onClick = { navController.navigate("manual_form") }) {
                        Text("Rekam data presensi secara manual.")
                    }
                }
            }
        }
    }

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

fun isGpsEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
}
