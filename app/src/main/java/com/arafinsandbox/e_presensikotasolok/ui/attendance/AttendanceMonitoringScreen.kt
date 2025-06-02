package com.arafinsandbox.e_presensikotasolok.ui.attendance


import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality.FusedLocationHelper
import com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality.GoogleMapSection
import com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality.isGpsEnabled
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.FakeGPSWarningDialog
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.isFakeGPSAppInstalled
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil
import kotlinx.coroutines.delay

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceMonitoringScreen(
    navController: NavController,
    attendanceId: String, // Attendance ID passed from the QR scan screen
    officeViewModel: OfficeViewModel = viewModel(factory = OfficeViewModelFactory(LocalContext.current)),
    attendanceUpdateViewModel: AttendanceUpdateViewModel = viewModel(factory = AttendanceUpdateViewModelFactory(LocalContext.current)) // Use AttendanceUpdateViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val fusedLocationProviderClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val attendanceUpdateState by attendanceUpdateViewModel.attendanceUpdateViewModelState.collectAsState()

    val officeState by officeViewModel.officeState.collectAsState()

    // State variables for location and geofence monitoring
    var userLatLng by remember { mutableStateOf<LatLng?>(null) }
    var withinGeofence by remember { mutableStateOf(false) }

    // State variables for duration tracking
    var timeInGeofenceSeconds by remember { mutableStateOf(0L) }
    var isInitialDurationMet by remember { mutableStateOf(false) } // True after 30 seconds in geofence
    var onTimeStatusSent by remember { mutableStateOf(false) } // To ensure "On Time" status is sent only once

    var timeOutsideGeofenceSeconds by remember { mutableStateOf(0L) }
    var isGracePeriodActive by remember { mutableStateOf(false) } // True during the 10-second grace period
    var lastExitTimeMillis by remember { mutableStateOf(0L) } // Timestamp of when user last exited

    // State for UI messages and attendance status
    var monitoringStatusMessage by remember { mutableStateOf("Memulai pemantauan lokasi...") }
    var attendanceUpdateSent by remember { mutableStateOf(false) } // To prevent multiple API calls (e.g., On Hold)

    // Constants for duration
    val REQUIRED_INITIAL_DURATION_SECONDS = 5L // 1800L // For testing, changed from 30 minutes
    val GRACE_PERIOD_SECONDS = 10L

    val isLoading = officeState is OfficeUiState.Loading
    val fusedLocationHelper = remember { FusedLocationHelper(context) }

    // Request location permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            Log.d("AttendanceMonitoring", "Location permission granted")
        } else {
            Toast.makeText(context, "Location permission is required!", Toast.LENGTH_SHORT).show()
            // Potentially navigate back or show a persistent warning
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // Check if GPS is enabled
    LaunchedEffect(Unit) {
        if (!isGpsEnabled(context)) {
            Toast.makeText(context, "GPS is disabled. Please enable it.", Toast.LENGTH_LONG).show()
            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        }
    }

    // Check for Fake GPS apps
    var showFakeGPSWarning by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (isFakeGPSAppInstalled(context)) {
            showFakeGPSWarning = true
        }
    }

    // Start location updates when office data is ready
    LaunchedEffect(officeState) {
        if (officeState is OfficeUiState.Success) {
            fusedLocationHelper.startLocationUpdates(
                onLocationUpdated = { location ->
                    userLatLng = location

                    val office = (officeState as? OfficeUiState.Success)?.office?.firstOrNull()
                    val officeLat = office?.latitude?.replace("−", "-")?.toDoubleOrNull()
                    val officeLng = office?.longitude?.replace("−", "-")?.toDoubleOrNull()
                    val geofenceRadius = office?.geofenceRadius?.toDoubleOrNull() ?: 25.0 // Default to 25m

                    if (officeLat != null && officeLng != null && location != null) {
                        val officeLatLng = LatLng(officeLat, officeLng)
                        val distance = SphericalUtil.computeDistanceBetween(location, officeLatLng)
                        withinGeofence = distance <= geofenceRadius
                        Log.d("GeoMonitor", "Distance: $distance, Within: $withinGeofence")
                    } else {
                        withinGeofence = false // Cannot determine if office data or location is missing
                    }
                },
                onError = { error -> Log.e("AttendanceMonitoring", "Location error: $error") }
            )
        }
    }

    // Core monitoring logic: duration tracking and status updates
    LaunchedEffect(withinGeofence) {
        // This LaunchedEffect will re-run whenever `withinGeofence` changes.
        // We use a separate LaunchedEffect for the timer to avoid re-starting the timer on every location update.

        // If user is inside geofence
        if (withinGeofence) {
            // Reset outside timer and grace period
            timeOutsideGeofenceSeconds = 0L
            isGracePeriodActive = false

            // Update status message if previously outside
            if (monitoringStatusMessage.contains("Di luar area") && !attendanceUpdateSent) {
                monitoringStatusMessage = "Kembali di dalam area kantor."
            }

        } else { // If user is outside geofence
            if (lastExitTimeMillis == 0L) { // First time exiting
                lastExitTimeMillis = System.currentTimeMillis()
                monitoringStatusMessage = "Anda keluar dari area kantor. Mohon segera kembali."
                isGracePeriodActive = true
            }
        }
    }

    // Timer for initial duration inside geofence and "On Time" status update
    LaunchedEffect(isInitialDurationMet, withinGeofence) {
        if (!isInitialDurationMet && withinGeofence) {
            while (timeInGeofenceSeconds < REQUIRED_INITIAL_DURATION_SECONDS && withinGeofence) {
                delay(1000L) // Wait for 1 second
                timeInGeofenceSeconds++
                val remainingSeconds = REQUIRED_INITIAL_DURATION_SECONDS - timeInGeofenceSeconds
                val minutes = remainingSeconds / 60
                val seconds = remainingSeconds % 60
                monitoringStatusMessage = "Memantau: Tetap di area selama ${minutes} menit ${seconds} detik lagi."
            }
            if (timeInGeofenceSeconds >= REQUIRED_INITIAL_DURATION_SECONDS && !onTimeStatusSent) {
                isInitialDurationMet = true
                monitoringStatusMessage = "Durasi wajib di area terpenuhi. Status presensi diperbarui menjadi On Time."
                onTimeStatusSent = true // Mark as sent

                // Call API to update attendance status to "On Time"
                attendanceUpdateViewModel.updateAttendanceStatus(
                    attendanceId = attendanceId,
                    status = "On Time",
                    description = "Pegawai telah berada di area kantor selama durasi yang ditentukan."
                )
            }
        }
    }

    // Timer for grace period when outside geofence and "On Hold" status update
    LaunchedEffect(isGracePeriodActive, timeOutsideGeofenceSeconds) {
        if (isGracePeriodActive && !withinGeofence && !attendanceUpdateSent) {
            while (timeOutsideGeofenceSeconds < GRACE_PERIOD_SECONDS && !withinGeofence) {
                delay(1000L)
                timeOutsideGeofenceSeconds++
                monitoringStatusMessage = "Anda keluar dari area kantor! Kembali dalam ${GRACE_PERIOD_SECONDS - timeOutsideGeofenceSeconds} detik."
            }
            if (timeOutsideGeofenceSeconds >= GRACE_PERIOD_SECONDS && !withinGeofence && !attendanceUpdateSent) {
                // Grace period expired, user is still outside
                monitoringStatusMessage = "Keluar area terlalu lama. Status presensi diperbarui menjadi On Hold."
                attendanceUpdateSent = true // Prevent multiple updates

                // Call API to update attendance status using AttendanceUpdateViewModel
                attendanceUpdateViewModel.updateAttendanceStatus( // Changed from officeViewModel to attendanceUpdateViewModel
                    attendanceId = attendanceId,
                    status = "On Hold",
                    description = "Pegawai ke luar area lokasi kantor"
                )
                // Navigate back to home after a short delay
                delay(3000L) // Give time for user to read message
//                navController.navigate("home") {
//                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
//                }
                navController.navigate("home") {
                    popUpTo(0) { inclusive = true } // Clears all stack routes and navigates to home
                }
            }
        }
    }

    // Reset lastExitTimeMillis if user re-enters
    LaunchedEffect(withinGeofence) {
        if (withinGeofence) {
            lastExitTimeMillis = 0L
        }
    }


    if (showFakeGPSWarning) {
        FakeGPSWarningDialog(context)
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Pemantauan Presensi") }) }) { paddingValues ->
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
                    LatLng(0.0, 0.0) // Default if office data is not available
                }
                val geofenceRadius = office?.geofenceRadius?.toDoubleOrNull() ?: 25.0

                Box(
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxWidth()
                ) {
                    GoogleMapSection(
                        officeLatLng = officeLatLng,
                        userLatLng = userLatLng,
                        geofenceRadius = geofenceRadius, // Pass radius to map section
                        onLocationUpdated = { newLocation -> userLatLng = newLocation }
                    )
                }

                // New information row/column for monitoring status
                Column(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Status Pemantauan:",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = monitoringStatusMessage,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = when {
                                        attendanceUpdateSent -> MaterialTheme.colorScheme.error
                                        isGracePeriodActive -> Color.Red
                                        !withinGeofence && !isGracePeriodActive -> Color.Red
                                        onTimeStatusSent -> MaterialTheme.colorScheme.primary // "On Time" status
                                        isInitialDurationMet -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    fontSize = 18.sp
                                ),
                                modifier = Modifier.padding(bottom = 8.dp),
                                softWrap = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Display current user location
                            userLatLng?.let {
                                Text("Lokasi Anda: ${String.format("%.6f", it.latitude)}, ${String.format("%.6f", it.longitude)}")
                            } ?: Text("Mencari lokasi Anda...")

                            Text("ID Presensi: $attendanceId", style = MaterialTheme.typography.bodySmall)

                            Spacer(modifier = Modifier.height(8.dp))

                            // Progress bar for initial duration
                            if (!isInitialDurationMet) {
                                LinearProgressIndicator(
                                    progress = timeInGeofenceSeconds.toFloat() / REQUIRED_INITIAL_DURATION_SECONDS,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Waktu di area: ${timeInGeofenceSeconds} / ${REQUIRED_INITIAL_DURATION_SECONDS} detik",
                                    style = MaterialTheme.typography.bodySmall)
                            }

                            // Progress bar for grace period
                            if (isGracePeriodActive) {
                                LinearProgressIndicator(
                                    progress = timeOutsideGeofenceSeconds.toFloat() / GRACE_PERIOD_SECONDS,
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color.Red
                                )
                                Text("Waktu di luar area: ${timeOutsideGeofenceSeconds} / ${GRACE_PERIOD_SECONDS} detik",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Red))
                            }

                                Button(
                                    onClick = {
                                        navController.navigate("home") {
                                            popUpTo(0) { inclusive = true } // Clears all stack routes and navigates to home
                                        }
                                    },
                                    enabled = attendanceUpdateState is CheckoutState.Success || attendanceUpdateState is CheckoutState.Error,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Kembali ke home")
                                }
                            }
                        }

                }
            }
        }
    }
}