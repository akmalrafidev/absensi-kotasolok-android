package com.arafinsandbox.e_presensikotasolok

import TokenValidator
import android.util.Log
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
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceViewModel
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.attendance.DetailAttendanceScreen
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

@Composable
fun MainScreen() {
    val nestedNavController = rememberNavController()
    val context = LocalContext.current

    val attendanceViewModel: AttendanceViewModel = viewModel(factory = AttendanceViewModelFactory(context))
    val profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModelFactory(context))
    val leaveViewModel: LeaveViewModel = viewModel(factory = LeaveViewModelFactory(context))
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(context))
    val leaveSubmissionViewModel: LeaveSubmissionViewModel = viewModel(factory = LeaveSubmissionViewModelFactory(context))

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
            composable("home") { HomeScreen(
                homeViewModel = homeViewModel,
                navController = nestedNavController
            ) }
            composable("attendance") {
                AttendanceHistoryScreen(
                    viewModel = attendanceViewModel,
                    onRetry = { attendanceViewModel.fetchAttendanceHistory() },
                    navController = nestedNavController
                )
            }
            composable("attendance_detail/{attendanceId}") { backStackEntry ->
                val attendanceId = backStackEntry.arguments?.getString("attendanceId")?.toIntOrNull()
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



