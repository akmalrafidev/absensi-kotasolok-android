package com.arafinsandbox.e_presensikotasolok

import android.window.SplashScreen
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.arafinsandbox.e_presensikotasolok.ui.login.LoginScreen
import com.arafinsandbox.e_presensikotasolok.ui.login.LoginViewModel
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.SplashScreen

@Composable
fun AppNavigation(loginViewModel: LoginViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash" // Start with the Splash Screen
    ) {
        composable("splash") {
            SplashScreen(navController)
        }
        composable("login") {
            LoginScreen(loginViewModel, navController) // Your Login Screen Composable
        }
        composable("home") { // change it from main to home
            MainScreen(navController) // Main Screen with BottomNavigationBar
        }
    }
}

