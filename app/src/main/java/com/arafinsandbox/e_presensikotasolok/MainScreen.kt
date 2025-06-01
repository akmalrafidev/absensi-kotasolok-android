package com.arafinsandbox.e_presensikotasolok

import TokenValidator
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceHistoryScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceMonitoringScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceViewModel
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.attendance.CheckoutScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.DetailAttendanceScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.manual.ManualAttendanceScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.maps_functionality.AttendanceScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.qrscan_functionality.QRCodeScannerScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.qrscan_functionality.QRCodeViewModel
import com.arafinsandbox.e_presensikotasolok.ui.attendance.qrscan_functionality.QRCodeViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.forgotpassword.ForgotPasswordScreen
import com.arafinsandbox.e_presensikotasolok.ui.home.HomeScreen
import com.arafinsandbox.e_presensikotasolok.ui.home.HomeViewModel
import com.arafinsandbox.e_presensikotasolok.ui.home.HomeViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.leave_history.LeaveScreen
import com.arafinsandbox.e_presensikotasolok.ui.leave_history.LeaveSubmissionFormScreen
import com.arafinsandbox.e_presensikotasolok.ui.leave_history.LeaveSubmissionViewModel
import com.arafinsandbox.e_presensikotasolok.ui.leave_history.LeaveSubmissionViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.leave_history.LeaveViewModel
import com.arafinsandbox.e_presensikotasolok.ui.leave_history.LeaveViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.login.LoginScreen
import com.arafinsandbox.e_presensikotasolok.ui.navigationbar.BottomNavBar
import com.arafinsandbox.e_presensikotasolok.ui.profile.ProfileScreen
import com.arafinsandbox.e_presensikotasolok.ui.profile.ProfileViewModel
import com.arafinsandbox.e_presensikotasolok.ui.profile.ProfileViewModelFactory
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.arafinsandbox.e_presensikotasolok.utils.getDeviceId
import com.google.android.gms.maps.model.LatLng

@Composable
fun MainScreen() {
    val nestedNavController = rememberNavController()
    val context = LocalContext.current

    val attendanceViewModel: AttendanceViewModel =
        viewModel(factory = AttendanceViewModelFactory(context))
    val profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(context))
    val qrCodeViewModel: QRCodeViewModel = viewModel(factory = QRCodeViewModelFactory(context))
    val leaveViewModel: LeaveViewModel = viewModel(factory = LeaveViewModelFactory(context))
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(context))
    val leaveSubmissionViewModel: LeaveSubmissionViewModel =
        viewModel(factory = LeaveSubmissionViewModelFactory(context))

    // Observe token validity
    LaunchedEffect(Unit) {
        val isValidToken = TokenValidator.validateToken(context)
        if (!isValidToken) {
            Log.e("MainScreen", "Token is invalid. Redirecting to login...")
            SharedPreferencesHelper.clearAccessToken(context)
            nestedNavController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }
    }

    // Observe the current route in the nested NavController
    val currentRoute = nestedNavController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
            // Conditionally render the BottomNavigationBar
            if (currentRoute in listOf("home", "attendance", "profile")) {
                BottomNavBar(nestedNavController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = nestedNavController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") {
                HomeScreen(
                    homeViewModel = homeViewModel,
                    navController = nestedNavController,
                    onPermissionsDenied = {
                        // Handle denied permissions
                        Toast.makeText(
                            context,
                            "Permissions denied. Cannot proceed.",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onPermissionsGranted = {
                        // Navigate to Attendance Feature (Geofencing & QR Code)
                        nestedNavController.navigate("attendance_feature")
                    }
                )
            }
            composable("attendance") {
                AttendanceHistoryScreen(
                    viewModel = attendanceViewModel,
                    onRetry = { attendanceViewModel.fetchAttendanceHistory() },
                    navController = nestedNavController
                )
            }

            composable("attendance_feature") {
                AttendanceScreen(
//                    officeLatLng = LatLng(
//                        -0.7990286,
//                        100.6524585,
//                    ), // Example office location
//
//                    onLocationAcquired = { userLatLng ->
//                        Log.d("MainScreen", "User's location: $userLatLng")
//                        // Handle acquired location here if needed
//                    },
//                    onNavigateToQrScan = {
//                        // Make sure the lat/lng are passed in the route parameters
//                        nestedNavController.navigate("qr_scan/${userLat?.latitude}/${userLatLng?.longitude}")
//                    },
//                    onNavigateToForm = {
//                        nestedNavController.navigate("manual_form")
//                    },
                    navController = nestedNavController
//                    onPermissionsDenied = {
//                        // Handle denied permissions
//                        Toast.makeText(context, "Permissions denied. Cannot proceed.", Toast.LENGTH_SHORT).show()
//                    },
//                    onPermissionsGranted = {
//                        // Navigate to Attendance Feature (Geofencing & QR Code)
//                        nestedNavController.navigate("attendance_feature")
//                    }

                )
            }
            composable("attendance-checkout") {
                CheckoutScreen(
                    navController = nestedNavController // Replace with actual user location
                )
            }

            composable("profile") {
                ProfileScreen(navController = nestedNavController)
            }

            composable("qr_scan/{userLat}/{userLong}") { backStackEntry ->
                val context = LocalContext.current
                val deviceId = getDeviceId(context) // Assuming getDeviceId is defined elsewhere

                val userLat =
                    backStackEntry.arguments?.getString("userLat")?.toDoubleOrNull()
                val userLong =
                    backStackEntry.arguments?.getString("userLong")?.toDoubleOrNull()

                // Ensure Lat/Lng are not null
                if (userLat != null && userLong != null) {
                    QRCodeScannerScreen(
                        navController = nestedNavController,
                        qrCodeViewModel = qrCodeViewModel, // Assuming qrCodeViewModel is available
                        userLatLng = LatLng(userLat, userLong), // Pass user location
                        deviceId = deviceId,
                        // CORRECTED: onSubmissionSuccess now accepts message and attendanceId
                        onSubmissionSuccess = { message, attendanceId ->
                            // The QRCodeScannerScreen itself will show "Presensi Berhasil!" dialog
                            // and then trigger navigation. So, we just need to handle the navigation here.
                            // Toast.makeText(context, message, Toast.LENGTH_SHORT).show() // Removed this as dialog handles it
                            nestedNavController.navigate("attendance_monitor/${attendanceId}") {
                                // Pop up to the start destination to clear the QR scanner from back stack
                                popUpTo(nestedNavController.graph.startDestinationId) { inclusive = true }
                            }
                        },
                        onSubmissionError = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                            nestedNavController.popBackStack() // Navigate back on failure
                        },
                        onScanCancel = {
                            nestedNavController.popBackStack()
                        }
                    )
                } else {
                    Toast.makeText(context, "Invalid location data.", Toast.LENGTH_SHORT).show()
                    nestedNavController.popBackStack()
                }
            }

            composable("attendance_monitor/{attendanceId}") { backStackEntry ->
                val attendanceId = backStackEntry.arguments?.getString("attendanceId") ?: ""
                AttendanceMonitoringScreen(navController = nestedNavController, attendanceId = attendanceId)
            }

            composable("manual_form") {
                ManualAttendanceScreen(
                    navController = nestedNavController,
//                    userLatLng = LatLng(-0.7986536209810815, 100.65299127698545) // Replace with actual user location
                )
            }
            composable("attendance_detail/{attendanceId}") { backStackEntry ->
                val attendanceId =
                    backStackEntry.arguments?.getString("attendanceId")?.toIntOrNull()
                if (attendanceId != null) {
                    DetailAttendanceScreen(attendanceId = attendanceId)
                } else {
                    Text("Invalid Attendance ID")
                }
            }
//            composable("home_screen") {
//                HomeScreen(
//                    homeViewModel = homeViewModel,
//                    navController = nestedNavController
//                )
//            }
            composable("profile") {
                ProfileScreen(
                    profileViewModel = profileViewModel,
                    navController = nestedNavController
                )
            }
            composable("leave") {
                LeaveScreen(
                    leaveViewModel = leaveViewModel,
                    navController = nestedNavController
                )
            }
            composable("leave_submission") {
                LeaveSubmissionFormScreen(
                    leaveSubmissionViewModel = leaveSubmissionViewModel,
                    navController = nestedNavController
                )
            }
            composable("login") {
                LoginScreen(
                    loginViewModel = viewModel(), // Provide LoginViewModel
                    navController = nestedNavController // Use the nested NavController
                )
            }
        }
    }
}



