package com.arafinsandbox.e_presensikotasolok.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.services.LocationService
import com.example.compose.primaryLight
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(LocalContext.current)),
    navController: NavController,
    onPermissionsDenied: () -> Unit,
    onPermissionsGranted: () -> Unit,
    nextGeofenceCompletionTime: String? = null
) {
    val homeState by homeViewModel.homeState.collectAsState()
    val context = LocalContext.current
    var hasCameraPermission by remember { mutableStateOf(false) }

    // Fetch home data when the screen is first loaded
    LaunchedEffect(Unit) {
        Log.d("HomeScreen", "LaunchedEffect triggered")
        homeViewModel.fetchHomeData()
    }

    // Launcher for requesting multiple permissions
    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allPermissionsGranted = permissions.all { it.value }
        if (allPermissionsGranted) {
            Log.d("HomeScreen", "All permissions granted")
            onPermissionsGranted()
        } else {
            Log.e("HomeScreen", "Some permissions denied")
            onPermissionsDenied()
        }
    }

    LaunchedEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return@LaunchedEffect
        }
    }

    // Request permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Camera permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    // Request camera permission on screen load
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Home") }) },
        floatingActionButton = {
            when (homeState) {
                is HomeState.Success -> {
                    val attendanceData = (homeState as HomeState.Success).data?.todayAttendanceData
                    when {
                        attendanceData?.attendanceEntryTime != null &&
                                attendanceData.attendanceExitTime == null -> {
                            // Show FAB for checkout
                            FloatingActionButton(
                                onClick = {
                                    navController.navigate("attendance-checkout")
                                },
                                containerColor = Color.LightGray,
                                contentColor = Color.Red
                            ) {
                                Icon(Icons.Default.ExitToApp, contentDescription = "Checkout")
                            }
                        }

                        attendanceData?.attendanceEntryTime != null &&
                                attendanceData.attendanceExitTime != null -> {
                            // Attendance complete: Show Toast and no FAB
                            Toast.makeText(
                                context,
                                "Presensi hari ini sudah selesai.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        else -> {
                            // Default FAB for check-in - okay
                            FloatingActionButton(
                                onClick = {
                                    navController.navigate("attendance_feature")
                                }
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = "Take Attendance")
                            }
                        }
                    }
                }

                else -> {
                    // Default FAB when loading or error state
                    FloatingActionButton(
                        onClick = {
                            navController.navigate("attendance_feature")
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Take Attendance")
                    }
                }
            }
        }
    ) { paddingValues ->
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = homeState is HomeState.Loading),
            onRefresh = {
                Log.d("HomeScreen", "Pull-to-refresh triggered")
                homeViewModel.fetchHomeData()
            }
        ) {
            when (homeState) {
                is HomeState.Loading -> {
                    Log.d("HomeScreen", "State: Loading")
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is HomeState.Error -> {
                    val errorMessage = (homeState as HomeState.Error).message
                    Log.e("HomeScreen", "State: Error -> $errorMessage")
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { homeViewModel.fetchHomeData() }) {
                                Text("Retry")
                            }
                        }
                    }
                }

                is HomeState.Success -> {
                    Log.d("HomeScreen", "State: Success")
                    val homeData = (homeState as HomeState.Success).data
                    val attendanceData = homeData?.todayAttendanceData

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp)
                    ) {
                        LiveClock()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Selamat datang!",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Semangat bekerja untuk hari ini!",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Attendance Data Section
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(primaryLight)
                                .padding(16.dp)
                                .clickable {
                                    if (attendanceData?.attendanceEntryTime != null) {
                                        navController.navigate("attendance_detail/${attendanceData?.attendanceId}")
                                    } else {
                                        Toast.makeText(context, "Data presensi hari ini belum tersedia", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = "Jam Masuk",
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${attendanceData?.attendanceEntryTime ?: "-"}",
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Jam Pulang",
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${attendanceData?.attendanceExitTime ?: "-"}",
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White
                                    )
                                }
                            }
                            // Only show if attendanceEntryTime exists and attendanceExitTime is null
                            if (attendanceData?.attendanceEntryTime != null && attendanceData.attendanceExitTime == null) {
                                val entryTime = try {
                                    LocalTime.parse(attendanceData.attendanceEntryTime, DateTimeFormatter.ofPattern("HH:mm"))
                                } catch (e: Exception) {
                                    Log.e("HomeScreen", "Error parsing attendanceEntryTime: ${e.message}")
                                    null
                                }

                                if (entryTime != null) {
                                    // Calculate the completion time (entry time + 1 hour)
                                    val completionTime = entryTime.plus(LocationService.REQUIRED_STAY_DURATION_SECONDS, ChronoUnit.SECONDS)
                                    val formattedCompletionTime = completionTime.format(
                                        DateTimeFormatter.ofPattern("HH:mm"))

                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Mohon tetap di area kantor sampai: ",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = formattedCompletionTime,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveClock() {
    val time = remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            time.value = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            delay(1000) // Update every second
        }
    }

    Text(
        text = time.value,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

