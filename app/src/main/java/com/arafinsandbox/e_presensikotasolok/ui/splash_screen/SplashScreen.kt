package com.arafinsandbox.e_presensikotasolok.ui.splash_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.R
import com.arafinsandbox.e_presensikotasolok.utils.AuthHelper
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current


    LaunchedEffect(Unit) {
        val isAuthenticated = AuthHelper.isUserAuthenticated(context)
        if (isAuthenticated) {
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        } else {
            // Show the splash screen for 3 seconds
            delay(3000) // 3-second delay
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true } // Remove Splash from the back stack
            }
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }


    // Splash screen UI
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_eattend_round),
            contentDescription = "Splash Logo",
            modifier = Modifier.size(128.dp)
        )
    }
}
