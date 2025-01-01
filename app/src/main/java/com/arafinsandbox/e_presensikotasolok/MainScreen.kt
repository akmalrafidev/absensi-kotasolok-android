package com.arafinsandbox.e_presensikotasolok

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.arafinsandbox.e_presensikotasolok.data.model.AttendanceHistoryItem
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceDetailScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceHistoryScreen
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceViewModel
import com.arafinsandbox.e_presensikotasolok.ui.attendance.AttendanceViewModelFactory
import com.arafinsandbox.e_presensikotasolok.ui.navigationbar.BottomNavBar
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import com.google.gson.Gson

@Composable
fun MainScreen(navController: NavHostController) {
    // Create a new NavController for the nested navigation graph
    val nestedNavController = rememberNavController()
    val context = LocalContext.current

    val attendanceViewModel: AttendanceViewModel = viewModel(
        factory = AttendanceViewModelFactory(context)
    )



    LaunchedEffect(Unit) {
        val isValidToken = TokenValidator.validateToken(context)
        if (!isValidToken) {
            Log.e("MainScreen", "Token is invalid. Redirecting to login...")
            SharedPreferencesHelper.clearAccessToken(context)
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }
    }

    Scaffold(
        bottomBar = { BottomNavBar(nestedNavController) }
    ) { paddingValues ->
        NavHost(
            navController = nestedNavController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") { Text("Home Screen") }
            composable("attendance") {
                AttendanceHistoryScreen(
                    viewModel = attendanceViewModel, // Replace with your ViewModel setup
                    onRetry = { attendanceViewModel.fetchAttendanceHistory() },
                    onNavigateToDetail = { record ->
                        navController.currentBackStackEntry?.savedStateHandle?.set("record", record)
                        navController.navigate("attendance_detail")
                    }
                )
            }
//            composable("attendance_detail/{attendanceId}") { backStackEntry ->
//                val attendanceId = backStackEntry.arguments?.getString("attendanceId")
//                Text("Detail Screen for Attendance ID: $attendanceId")
//            }
            composable("attendance_detail") {
                val record = navController.previousBackStackEntry?.savedStateHandle?.get<AttendanceHistoryItem>("record")
                record?.let {
                    AttendanceDetailScreen(record = it)
                }
            }

            composable("profile") { Text("Profile Screen") }
        }
    }
}