package com.arafinsandbox.e_presensikotasolok

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.arafinsandbox.e_presensikotasolok.ui.navigationbar.BottomNavBar
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper

@Composable
fun MainScreen(navController: NavHostController) {
    // Create a new NavController for the nested navigation graph
    val nestedNavController = rememberNavController()
    val context = LocalContext.current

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
            composable("attendance") { Text("Attendance History Screen") }
            composable("profile") { Text("Profile Screen") }
        }
    }
}