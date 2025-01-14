package com.arafinsandbox.e_presensikotasolok

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.arafinsandbox.e_presensikotasolok.ui.forgotpassword.ForgotPasswordScreen
import com.arafinsandbox.e_presensikotasolok.ui.login.LoginScreen
import com.arafinsandbox.e_presensikotasolok.ui.login.LoginViewModel
import com.arafinsandbox.e_presensikotasolok.ui.splash_screen.SplashScreen

@Composable
fun AppNavigation(loginViewModel: LoginViewModel) {
    val navController = rememberNavController() // Create the root NavController

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(navController)
        }
        composable("login") {
            LoginScreen(loginViewModel, navController)
        }
        composable("home") {
            MainScreen() // Pass the root NavController to MainScreen
        }
        composable("forgot_password_form") {
            ForgotPasswordScreen(navController = navController)
        }
    }
}