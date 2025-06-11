package com.arafinsandbox.e_presensikotasolok.ui.attendance


import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.R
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

    val officeState by officeViewModel.officeState.collectAsState()
    val attendanceUpdateState by attendanceUpdateViewModel.attendanceUpdateViewModelState.collectAsState()


    // State variables for location and geofence monitoring
    var userLatLng by remember { mutableStateOf<LatLng?>(null) }
    var withinGeofence by remember { mutableStateOf(false) }
    var isGeofenceAlertShowing by remember { mutableStateOf(false) } // State to track if geofence alert notification is active

    // State variables for duration tracking
    var timeInGeofenceSeconds by remember { mutableStateOf(0L) }
    var isInitialDurationMet by remember { mutableStateOf(false) }
    var onTimeStatusSent by remember { mutableStateOf(false) }

    var timeOutsideGeofenceSeconds by remember { mutableStateOf(0L) }
    var isGracePeriodActive by remember { mutableStateOf(false) }
    var lastExitTimeMillis by remember { mutableStateOf(0L) }

    // State for UI messages and attendance status
    var monitoringStatusMessage by remember { mutableStateOf("Memulai pemantauan lokasi...") }
    var attendanceUpdateSent by remember { mutableStateOf(false) }

    // States for displaying feedback on attendance status updates
    var updateStatusFeedbackMessage by remember { mutableStateOf("") }
    var updateStatusFeedbackColor by remember { mutableStateOf(Color.Unspecified) }

    // Capture MaterialTheme colors in the Composable scope
    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface


    // Constants for duration
    val REQUIRED_INITIAL_DURATION_SECONDS = 10L // 1800L // For testing, changed from 30 minutes
    val GRACE_PERIOD_SECONDS = 10L

    val isLoading = officeState is OfficeUiState.Loading
    val fusedLocationHelper = remember { FusedLocationHelper(context) }

    // --- Notification Channel Setup ---
    val CHANNEL_ID_MAIN = "attendance_monitoring_channel"
    val CHANNEL_ID_ONGOING = "attendance_monitoring_ongoing_channel" // New channel for ongoing tasks
    val NOTIFICATION_ID_SUCCESS = 1
    val NOTIFICATION_ID_FAILURE = 2
    val NOTIFICATION_ID_GEOFENCE_ALERT = 3 // New ID for geofence exit alert
    val NOTIFICATION_ID_ONGOING_MONITORING = 4 // New ID for ongoing monitoring notification

    // Request POST_NOTIFICATIONS permission for Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Notification permission denied. Cannot show alerts.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        createNotificationChannel(context, CHANNEL_ID_MAIN, "Attendance Monitoring Alerts", "Notifications for attendance status updates")
        createNotificationChannel(context, CHANNEL_ID_ONGOING, "Ongoing Attendance Monitoring", "Persistent notifications for background monitoring")
    }

    // Function to show a notification
    val showNotification: (String, String, Int, Boolean, String) -> Unit = showNotification@{ title, content, id, isOngoing, channelId ->
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            Log.w("Notification", "Notification permission not granted, cannot show notification.")
            return@showNotification
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.logo_eattend_round) // Replace with your notification icon
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(!isOngoing) // AutoCancel false for ongoing notifications
            .setOngoing(isOngoing) // Set true for ongoing notifications

        NotificationManagerCompat.from(context).notify(id, builder.build())
    }

    // Function to dismiss a notification
    val dismissNotification: (Int) -> Unit = { id ->
        NotificationManagerCompat.from(context).cancel(id)
    }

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
//    var showFakeGPSWarning by remember { mutableStateOf(false) }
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
                    val geofenceRadius = office?.geofenceRadius?.toDoubleOrNull() ?: 25.0

                    if (officeLat != null && officeLng != null && location != null) {
                        val officeLatLng = LatLng(officeLat, officeLng)
                        val distance = SphericalUtil.computeDistanceBetween(location, officeLatLng)
                        val wasWithinGeofence = withinGeofence // Capture previous state
                        withinGeofence = distance <= geofenceRadius

                        // --- Notification 1 Logic: Geofence Exit/Re-entry ---
                        if (!wasWithinGeofence && withinGeofence && isGeofenceAlertShowing) {
                            // User re-entered geofence, dismiss alert
                            dismissNotification(NOTIFICATION_ID_GEOFENCE_ALERT)
                            isGeofenceAlertShowing = false
                            Log.d("Notification", "Geofence re-entry, alert dismissed.")
                        } else if (wasWithinGeofence && !withinGeofence && !isGeofenceAlertShowing && !attendanceUpdateSent) {
                            // User exited geofence, show alert
                            showNotification(
                                "Perhatian Lokasi!",
                                "Anda berada di luar area kantor. Mohon segera kembali!",
                                NOTIFICATION_ID_GEOFENCE_ALERT,
                                false,
                                CHANNEL_ID_MAIN
                            )
                            isGeofenceAlertShowing = true
                            Log.d("Notification", "Geofence exit, alert shown.")
                        }

                    } else {
                        withinGeofence = false
                    }
                },
                onError = { error -> Log.e("AttendanceMonitoring", "Location error: $error") }
            )
        }
    }

    // Core monitoring logic: duration tracking and status updates
    LaunchedEffect(withinGeofence) {
        if (withinGeofence) {
            timeOutsideGeofenceSeconds = 0L
            isGracePeriodActive = false

            if (monitoringStatusMessage.contains("Di luar area") && !attendanceUpdateSent) {
                monitoringStatusMessage = "Kembali di dalam area kantor."
            }
        } else {
            if (lastExitTimeMillis == 0L) {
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
                delay(1000L)
                timeInGeofenceSeconds++
                val remainingSeconds = REQUIRED_INITIAL_DURATION_SECONDS - timeInGeofenceSeconds
                val minutes = remainingSeconds / 60
                val seconds = remainingSeconds % 60
                monitoringStatusMessage = "Memantau: Tetap di area selama ${minutes} menit ${seconds} detik lagi."
            }
            if (timeInGeofenceSeconds >= REQUIRED_INITIAL_DURATION_SECONDS && !onTimeStatusSent) {
                isInitialDurationMet = true
                monitoringStatusMessage = "Durasi wajib di area terpenuhi. Status presensi telah diperbarui!"
                onTimeStatusSent = true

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
                monitoringStatusMessage = "Keluar area terlalu lama. Status presensi Anda akan ditinjau kembali."
                attendanceUpdateSent = true

                attendanceUpdateViewModel.updateAttendanceStatus(
                    attendanceId = attendanceId,
                    status = "On Hold",
                    description = "Pegawai ke luar area lokasi kantor selama monitoring lokasi"
                )
            }
        }
    }

    // Reset lastExitTimeMillis if user re-enters
    LaunchedEffect(withinGeofence) {
        if (withinGeofence) {
            lastExitTimeMillis = 0L
        }
    }

    // Observe attendanceUpdateState for feedback messages AND button enablement
    LaunchedEffect(attendanceUpdateState) {
        when (attendanceUpdateState) {
            is CheckoutState.Loading -> {
                updateStatusFeedbackMessage = "Memperbarui status presensi..."
                updateStatusFeedbackColor = onSurfaceColor
            }
            is CheckoutState.Success -> {
                val message = (attendanceUpdateState as CheckoutState.Success).message
                updateStatusFeedbackMessage = "Status presensi berhasil diperbarui: $message"
                updateStatusFeedbackColor = primaryColor
                showNotification("Data presensi telah diperbaharui", message, NOTIFICATION_ID_SUCCESS, false, CHANNEL_ID_MAIN)
                // Dismiss ongoing monitoring notification if monitoring is considered complete
                dismissNotification(NOTIFICATION_ID_ONGOING_MONITORING)
                delay(3000)
                updateStatusFeedbackMessage = ""
            }
            is CheckoutState.Error -> {
                val error = (attendanceUpdateState as CheckoutState.Error).error
                updateStatusFeedbackMessage = "Gagal memperbarui status presensi: $error"
                updateStatusFeedbackColor = errorColor
                showNotification("Presensi Gagal!", error, NOTIFICATION_ID_FAILURE, false, CHANNEL_ID_MAIN)
                // Dismiss ongoing monitoring notification if monitoring is considered complete (e.g., terminated due to error)
                dismissNotification(NOTIFICATION_ID_ONGOING_MONITORING)
                delay(5000)
                updateStatusFeedbackMessage = ""
            }
            else -> { // Idle state
                updateStatusFeedbackMessage = ""
                updateStatusFeedbackColor = Color.Unspecified
            }
        }
    }

    // --- Notification 2 Logic: App Backgrounded/Foregrounded (Monitoring still in progress) ---
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    // App is going to background
                    if (!onTimeStatusSent && !attendanceUpdateSent) { // Only show if monitoring is still active
                        showNotification(
                            "Presensi Berjalan di Latar",
                            "Pemantauan lokasi Anda untuk presensi masih berjalan.",
                            NOTIFICATION_ID_ONGOING_MONITORING,
                            true, // This notification is ongoing
                            CHANNEL_ID_ONGOING
                        )
                        Log.d("Notification", "App paused, ongoing monitoring notification shown.")
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    // App is coming to foreground
                    dismissNotification(NOTIFICATION_ID_ONGOING_MONITORING)
                    Log.d("Notification", "App resumed, ongoing monitoring notification dismissed.")
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            // This is called when the composable leaves the composition.
            // If the app is killed by the user swiping from recents, this might or might not run.
            // For a robust "app killed" notification, a foreground service is needed.
            dismissNotification(NOTIFICATION_ID_ONGOING_MONITORING) // Ensure it's dismissed if composable is gone
            // No direct notification on app killed from here. See explanation below.
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }


//    if (showFakeGPSWarning) {
//        FakeGPSWarningDialog(context)
//    }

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
                                        attendanceUpdateSent -> Color.Red // For "On Hold" due to extended exit
                                        isGracePeriodActive -> Color.Red
                                        !withinGeofence && !isGracePeriodActive -> Color.Red
                                        onTimeStatusSent -> primaryColor // "On Time" status confirmed
                                        isInitialDurationMet -> primaryColor // Initial duration met, but status might still be pending
                                        else -> onSurfaceColor
                                    },
                                    fontSize = 18.sp
                                ),
                                modifier = Modifier.padding(bottom = 8.dp),
                                softWrap = true
                            )

                            // Display feedback for attendance status updates
                            if (updateStatusFeedbackMessage.isNotEmpty()) {
                                Text(
                                    text = updateStatusFeedbackMessage,
                                    style = MaterialTheme.typography.bodySmall.copy(color = updateStatusFeedbackColor),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }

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
                                        popUpTo(navController.graph.startDestinationId) { inclusive = true } // Clears all stack routes and navigates to home
                                    }
                                },
                                enabled = attendanceUpdateState is CheckoutState.Success || attendanceUpdateState is CheckoutState.Error,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Kembali ke Halaman Utama")
                            }
                        }
                    }
                }
            }
        }
    }
}

fun createNotificationChannel(context: Context, channelId: String, name: String, description: String) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(channelId, name, importance).apply {
            this.description = description
        }
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}