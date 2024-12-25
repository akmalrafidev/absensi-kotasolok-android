package com.arafinsandbox.e_presensikotasolok.ui.splash_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arafinsandbox.e_presensikotasolok.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    // Show the splash screen for 2 seconds
    LaunchedEffect(Unit) {
        delay(3000) // 2-second delay
        navController.navigate("login") {
            popUpTo("splash") { inclusive = true } // Remove Splash from the back stack
        }
    }

    // Splash screen UI
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Splash Logo",
            modifier = Modifier.size(128.dp)
        )
    }
}
